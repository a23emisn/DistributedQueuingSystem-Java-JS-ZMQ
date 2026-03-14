package group;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class StudentGUI {

  private final StudentClient client;
  private Student student;
  private JFrame guiMenu;
  private JFrame connectionMenu;
  private JPanel mainGUIPanel;
  private JPanel mainPanel;
  private JPanel leftPanel;
  private JPanel rightPanel;
  private JPanel enterQueuePanel;
  private JPanel currentPositionInQueuePanel;
  private JPanel studentsPanel;
  private JPanel supervisorsPanel;
  private JPanel notificationsPanel;
  private JPanel notificationsBox;
  private JPanel buttonPanel;
  private JPanel formPanel;
  private JPanel glass;
  private JTextField serverAddress;
  private JTextField serverListeningPort;
  private JTextField serverReplyPort;
  private JTextField textField;
  private JButton connect;
  private JButton button;
  private JButton leaveButton;
  private JLabel serverSelectionInfo;
  private JLabel titleLabel;
  private JLabel currentPosition;
  private JLabel studentsInQueue;
  private JLabel availableSupervisors;
  private JLabel supervisorNotificationsLabel;
  private JLabel notification; 
  private DefaultListModel<Student> studentListModel;
  private JList<Student> queueList;
  private DefaultListModel<Supervisor> supervisorListModel;
  private JList<Supervisor> supervisorList;

  private GridBagConstraints gbc;
  private Color borderColor;

  public StudentGUI(StudentClient client) {
    this.client = client;
  }

  public void startupArgument() {
    connectionMenu = new JFrame("Server Selection");
    connectionMenu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    connectionMenu.setSize(400, 230);
    connectionMenu.setResizable(false);
    connectionMenu.setLocationRelativeTo(null);

    mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    serverSelectionInfo = new JLabel("Specify server and ports to connect to:", SwingConstants.CENTER);
    serverSelectionInfo.setFont(new Font("Arial", Font.BOLD, 16));
    mainPanel.add(serverSelectionInfo, BorderLayout.NORTH);

    formPanel = new JPanel(new GridBagLayout());
    gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Server address:"), gbc);

    serverAddress = new JTextField("localhost", 15);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(serverAddress, gbc);

    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Listening port:"), gbc);

    serverListeningPort = new JTextField("5555", 6);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(serverListeningPort, gbc);

    gbc.gridx = 0;
    gbc.gridy = 2;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Reply port:"), gbc);

    serverReplyPort = new JTextField("5556", 6);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(serverReplyPort, gbc);

    mainPanel.add(formPanel, BorderLayout.CENTER);

    buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    connect = new JButton("Connect");
    connect.setPreferredSize(new Dimension(120, 30));
    buttonPanel.add(connect);

    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    connectionMenu.add(mainPanel);
    connectionMenu.setVisible(true);

    connect.addActionListener(this::onConnectClicked);
  }

  public void enterQueueWindow() {
    student = new Student();
    guiMenu = new JFrame("Student Client");
    guiMenu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    guiMenu.setSize(500, 500);
    guiMenu.setLocationRelativeTo(null);

    glass = (JPanel) guiMenu.getGlassPane();
    glass.setLayout(new GridBagLayout());
    glass.setOpaque(false);

    mainGUIPanel = new JPanel(new BorderLayout());

    leftPanel = new JPanel(new BorderLayout());

    enterQueuePanel = new JPanel(new BorderLayout());
    titleLabel = new JLabel("Enter name:");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
    textField = new JTextField(10);
    button = new JButton("Enter queue:");
    enterQueuePanel.add(titleLabel, BorderLayout.WEST);
    enterQueuePanel.add(textField, BorderLayout.CENTER);
    enterQueuePanel.add(button, BorderLayout.EAST);

    button.addActionListener(this::onEnterQueueClicked);

    leftPanel.add(enterQueuePanel, BorderLayout.NORTH);

    studentsPanel = new JPanel(new BorderLayout());
    studentsInQueue = new JLabel("Students in queue");
    studentsPanel.add(studentsInQueue, BorderLayout.NORTH);

    studentListModel = new DefaultListModel < > ();
    queueList = new JList < > (studentListModel);
    queueList.setLayoutOrientation(JList.VERTICAL);
    studentsPanel.add(new JScrollPane(queueList), BorderLayout.CENTER);

    currentPositionInQueuePanel = new JPanel(new BorderLayout());
    currentPositionInQueuePanel.setBackground(Color.YELLOW);
    currentPosition = new JLabel("");
    currentPositionInQueuePanel.add(currentPosition, BorderLayout.CENTER);
    currentPositionInQueuePanel.setVisible(false);

    studentsPanel.add(currentPositionInQueuePanel, BorderLayout.SOUTH);

    leftPanel.add(studentsPanel, BorderLayout.CENTER);

    rightPanel = new JPanel(new BorderLayout());

    supervisorsPanel = new JPanel(new BorderLayout());
    availableSupervisors = new JLabel("Supervisor status");
    supervisorListModel = new DefaultListModel < > ();
    supervisorList = new JList < > (supervisorListModel);
    supervisorsPanel.add(availableSupervisors, BorderLayout.NORTH);
    supervisorsPanel.add(new JScrollPane(supervisorList), BorderLayout.CENTER);

    notificationsPanel = new JPanel(new BorderLayout());
    supervisorNotificationsLabel = new JLabel("Supervisor notifications");
    notificationsBox = new JPanel(new BorderLayout());
    notificationsBox.setBorder(BorderFactory.createLineBorder(Color.black));
    notification = new JLabel("No notifications yet");
    notificationsBox.add(notification, BorderLayout.NORTH);
    notificationsPanel.add(supervisorNotificationsLabel, BorderLayout.NORTH);
    notificationsPanel.add(notificationsBox, BorderLayout.CENTER);

    JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
      supervisorsPanel, notificationsPanel);
    rightSplit.setResizeWeight(0.5);
    rightSplit.setDividerLocation(250);

    rightPanel.add(rightSplit, BorderLayout.CENTER);

    JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
      leftPanel, rightPanel);
    mainSplit.setResizeWeight(0.5);
    mainSplit.setDividerLocation(250);

    borderColor = UIManager.getColor("control");

    mainGUIPanel.add(mainSplit, BorderLayout.CENTER);

    guiMenu.add(mainGUIPanel);
    guiMenu.setVisible(true);
  }

  public void exitServerWindow() {
    connectionMenu.setVisible(false);
  }

  public void exitEnterQueueWindow() {
    guiMenu.setVisible(false);
  }

  public JTextField getTextField() {
    return textField;
  }

  public JTextField getServer() {
    return serverAddress;
  }

  public JTextField getListeningPort() {
    return serverListeningPort;
  }

  public JTextField getReplyPort() {
    return serverReplyPort;
  }

  public JButton getConnectButton() {
    return connect;
  }

  public void updateStudentList(final Student[] students) {
    if (studentListModel == null) return;

    javax.swing.SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        studentListModel.clear();
        int i = 1;
        for (Student s: students) {
          s.setTicket(i);
          if (s.name.equals(getTextField().getText())) {
            updateStudentTicket(i);
          }
          i++;
          studentListModel.addElement(s);
        }
      }
    });
  }

  public void updateSupervisorList(final Supervisor[] supervisors) {
    if (supervisorListModel == null) return;

    javax.swing.SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        supervisorListModel.clear();
        boolean beingSupervised = false;

        for (Supervisor s: supervisors) {
          supervisorListModel.addElement(s);

          if (s.getClient() != null && student != null) {
            if (s.getClient().getName().equals(student.getName())) {
              beingSupervised = true;
            }
          }
        }

        if (beingSupervised && !student.getUnderSupervision()) {
          displayQueuePositionOrEvent("yourturn");
        }
      }
    });
  }

  public void displayQueuePositionOrEvent(String flag) {
    switch (flag) {
    case "update":
      currentPosition.setText(student.getTicket() + ". " + student.getName());
      currentPositionInQueuePanel.setVisible(true);
      break;
    case "yourturn":
      currentPositionInQueuePanel.setBackground(Color.GREEN);
      currentPosition.setText("Your turn!");
      student.setUnderSupervision(true);
      break;
    case "finished":
      currentPositionInQueuePanel.setBackground(Color.CYAN);
      currentPosition.setText("Supervision complete.");
      break;
    default:
      break;
    }
  }

  public void updateStudentTicket(int ticket) {
    student.setTicket(ticket);
    currentPosition.setText(ticket + ". " + student.getName());
  }

  public void displayMessage(Message message) {
    if (message.message.equals("finished")) {
      notification.setText(message.supervisor + ": " + "Supervision complete." + "\n");
      displayQueuePositionOrEvent("finished");
    } else {
      notification.setText(message.supervisor + ": " + message.message + "\n");
    }
  }

  public void toggleLeaveButton() {
    enterQueuePanel.remove(titleLabel);
    enterQueuePanel.remove(button);
    enterQueuePanel.remove(textField);
    leaveButton = new JButton("Leave Queue");
    enterQueuePanel.add(leaveButton);
    leaveButton.addActionListener(this::onLeaveClicked);
    enterQueuePanel.revalidate();
    enterQueuePanel.repaint();
  }

  public void showDialog(String message, String title) {
    JFrame parent = (connectionMenu != null && connectionMenu.isVisible()) ?
      connectionMenu : guiMenu;
    JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
  }

  public void showDisconnectedDialog() {
    glass = (JPanel) guiMenu.getGlassPane();
    glass.setLayout(new BorderLayout());

    JPanel shadowPanel = new JPanel(new GridBagLayout());
    shadowPanel.setBackground(new Color(0, 0, 0, 128));

    JPanel messagePanel = new JPanel(new BorderLayout());
    messagePanel.setBackground(borderColor);

    messagePanel.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(Color.BLACK, 1),
      BorderFactory.createEmptyBorder(20, 40, 20, 40)
    ));

    JLabel label = new JLabel("Server disconnected, trying to reconnect.", SwingConstants.CENTER);
    label.setForeground(Color.BLACK);

    messagePanel.add(label, BorderLayout.CENTER);

    shadowPanel.add(messagePanel, new GridBagConstraints());

    glass.removeAll();
    glass.add(shadowPanel, BorderLayout.CENTER);
    glass.setVisible(true);

    glass.addMouseListener(new java.awt.event.MouseAdapter() {});
  }

  public void hideDisconnectDialog() {
    glass = (JPanel) guiMenu.getGlassPane();
    glass.setVisible(false);
    glass.removeAll();
  }

  private void onConnectClicked(ActionEvent e) {
    String server = serverAddress.getText();
    String listen = serverListeningPort.getText();
    String reply = serverReplyPort.getText();
    client.connect(server, listen, reply);
  }

  private void onEnterQueueClicked(ActionEvent e) {
    String name = textField.getText().trim();
    if (name.isEmpty()) {
      showDialog("Please enter your name first!", "Missing name");
      return;
    }
    student.setName(name);
    client.enterQueue(student);
    displayQueuePositionOrEvent("update");
  }

  private void onLeaveClicked(ActionEvent e) {
    System.exit(0);
  }
}