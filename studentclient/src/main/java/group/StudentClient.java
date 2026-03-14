package group;

import java.util.UUID;
import org.zeromq.*;
import org.zeromq.ZMQ.*;

import com.google.gson.Gson;

public class StudentClient {

  private final String clientId = UUID.randomUUID().toString();
  private ZContext context;
  private Socket reqSocket;
  private Socket subSocket;
  private StudentGUI gui;
  private Student[] students;
  private Supervisor[] supervisors;
  private Message message;
  private Gson gson;
  private Student currentStudent;
  private Runnable heartbeatTask;
  private Runnable updateTask;
  private String server;
  private String listeningPort;
  private String replyPort;
  private boolean guiInitialized = false;
  private String reply;

  public void execute() {
    gson = new Gson();
    gui = new StudentGUI(this);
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
        gui.enterQueueWindow();
        guiInitialized = true;
      }

      listenForUpdates();
    } catch (Exception ex) {
      ex.printStackTrace();
      gui.showDialog("Error: could not connect to server", "Connection Error");
    }
  }

  public void enterQueue(Student s) {
    synchronized(reqSocket) {
      currentStudent = s;
      String requestJson = String.format(
        "{\"clientId\":\"%s\",\"name\":\"%s\",\"enterQueue\":true}",
        clientId, s.name
      );
      reqSocket.send(requestJson);
      String reply = reqSocket.recvStr();
      System.out.println("Server reply: " + reply);
      subSocket.subscribe(s.name);
      gui.toggleLeaveButton();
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
          } else if (currentStudent.getName().equals(topic)) {
            message = gson.fromJson(msg, Message.class);
            gui.displayMessage(message);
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

          if (currentStudent != null && currentStudent.getName() != null) {
              subSocket.subscribe(currentStudent.getName());
          }

          gui.hideDisconnectDialog();

      } catch (Exception e) {
          e.printStackTrace();
      }
  }
}