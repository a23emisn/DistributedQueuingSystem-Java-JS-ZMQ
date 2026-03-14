package group;

import java.util.UUID;
import org.zeromq.*;
import org.zeromq.ZMQ.*;

import com.google.gson.Gson;

public class SupervisorClient {

  private final String clientId = UUID.randomUUID().toString();
  private ZContext context;
  private Socket reqSocket;
  private Socket subSocket;
  private SupervisorGUI gui;
  private Student[] students;
  private Supervisor[] supervisors;
  private Supervisor currentSupervisor;
  private Gson gson;
  private Runnable heartbeatTask;
  private Runnable updateTask;
  private String server;
  private String listeningPort;
  private String replyPort;
  private String reply;
  private boolean guiInitialized = false;


  public void execute() {
    gson = new Gson();
    gui = new SupervisorGUI(this);
    gui.startupArgument();
  }

  public void connect(String server, String listeningPort, String replyPort) {
    try {
      this.server = server;
      this.listeningPort = listeningPort;
      this.replyPort = replyPort;

      context = new ZContext();
      subSocket = context.createSocket(SocketType.SUB);
      subSocket.connect("tcp://" + server + ":" + listeningPort);
      subSocket.subscribe("queue");
      subSocket.subscribe("supervisors");

      reqSocket = context.createSocket(SocketType.REQ);
      reqSocket.connect("tcp://" + server + ":" + replyPort);

      reqSocket.setReceiveTimeOut(2000);

      reqSocket.send("{\"clientId\":\"" + clientId + "\"}");
      reply = reqSocket.recvStr();
      System.out.println("Server reply: " + reply);

      if (reply == null) {
        tryToReconnect();
        return;
      }

      startHeartbeat();

      if (!guiInitialized) {
        gui.exitServerWindow();
        gui.enterMainWindow();
        guiInitialized = true;
      }

      listenForUpdates();
    } catch (Exception ex) {
      ex.printStackTrace();
      if (gui != null) {
        gui.showDialog("Error: could not connect to server", "Connection Error");
      }
    }
  }

  public void enterList(Supervisor s) {
    synchronized(reqSocket) {
      currentSupervisor = s;

      String requestJson;
      if (s.getClient() != null) {
        requestJson = String.format(
          "{\"clientId\":\"%s\",\"name\":\"%s\",\"type\":\"supervisor\",\"status\":\"occupied\",\"student\":\"%s\"}",
          clientId, s.getName(), s.getClient().getName()
        );
      } else {
        requestJson = String.format(
          "{\"clientId\":\"%s\",\"name\":\"%s\",\"type\":\"supervisor\",\"status\":\"available\"}",
          clientId, s.getName()
        );
      }

      reqSocket.send(requestJson);
      String reply = reqSocket.recvStr();
      System.out.println("Server reply: " + reply);

      subSocket.subscribe(s.getName());
      gui.toggleLeaveButton();
    }
  }

  public void attendStudent(Student s) {
    synchronized(reqSocket) {
      currentSupervisor.setClient(s);
      currentSupervisor.setStatus("occupied");
      String requestJson = String.format(
        "{\"clientId\":\"%s\",\"name\":\"%s\",\"type\":\"attend\",\"student\":\"%s\"}",
        clientId, currentSupervisor.getName(), s.getName()
      );
      reqSocket.send(requestJson);
      String reply = reqSocket.recvStr();
      System.out.println("Server reply: " + reply);
    }
  }

  public void sendMessage(Student s, String body) {
    synchronized(reqSocket) {
      String requestJson = String.format(
        "{\"clientId\":\"%s\",\"name\":\"%s\",\"message\":{\"recipient\":\"%s\",\"body\":\"%s\"}}",
        clientId, currentSupervisor.getName(), s.getName(), body
      );
      reqSocket.send(requestJson);
      String reply = reqSocket.recvStr();
      System.out.println("Server reply: " + reply);
    }
  }

  public void cancelAttending() {
    synchronized(reqSocket) {
      currentSupervisor.setClient(null);
      currentSupervisor.setStatus("available");
      String requestJson = String.format(
        "{\"type\":\"cancel\",\"name\":\"%s\"}",
        currentSupervisor.getName()
      );
      reqSocket.send(requestJson);
      String reply = reqSocket.recvStr();
      System.out.println("Server reply: " + reply);
    }
  }

  private void startHeartbeat() {
    heartbeatTask = new Runnable() {
      @Override
      public void run() {
        try {
          while (true) {
            Thread.sleep(3500);
            synchronized(reqSocket) {
              reqSocket.send("{\"clientId\":\"" + clientId + "\"}");
              String reply = reqSocket.recvStr();
              System.out.println("Server reply: " + reply);
              if (reply == null) {
                tryToReconnect();
                break;
              }
            }
          }
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      }
    };
    new Thread(heartbeatTask).start();
  }

  private void listenForUpdates() {
    updateTask = new Runnable() {
      @Override
      public void run() {
        while (true) {
          String topic = subSocket.recvStr();
          String msg = subSocket.recvStr();

          if ("queue".equals(topic)) {
            students = gson.fromJson(msg, Student[].class);
            gui.updateStudentList(students);
          } else if ("supervisors".equals(topic)) {
            supervisors = gson.fromJson(msg, Supervisor[].class);
            gui.updateSupervisorList(supervisors);

          }
        }
      }
    };
    new Thread(updateTask).start();
  }

  private void tryToReconnect() {
    gui.showDisconnectedDialog();
    try {
      if (reqSocket != null) reqSocket.close();
      if (subSocket != null) subSocket.close();
      if (context != null) context.close();

      Thread.sleep(100);

      connect(server, listeningPort, replyPort);

      if (currentSupervisor != null) {
        enterList(currentSupervisor);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    gui.hideDisconnectDialog();
  }
}