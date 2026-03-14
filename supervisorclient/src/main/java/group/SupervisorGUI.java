package group;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class SupervisorGUI {

private final SupervisorClient client;
private Student student;
private Supervisor supervisor;
private JFrame guiMenu;
private JFrame connectionMenu;
private JPanel mainGUIPanel;
private JPanel mainPanel;
private JPanel startSupervisingPanel;
private JPanel supervisorActionsPanel;
private JPanel appendMessagePanel;
private JPanel buttonsPanel;
private JPanel buttonPanel;
private JPanel formPanel;
private JPanel glass;
private JTextField serverAddress;
private JTextField serverListeningPort;
private JTextField serverReplyPort;
private JTextField textField;
private JButton connect;
private JButton button;
private JButton attend;
private JButton finishAttending;
private JButton leaveButton;
private JLabel serverSelectionInfo;
private JLabel titleLabel;
private JLabel currentPosition;
private JLabel appendNotfication;
private JLabel actionsLabel;
private DefaultListModel<Student> studentListModel;
private JList<Student> queueList;
private DefaultListModel<Supervisor> supervisorListModel;
private JList<Supervisor> supervisorList;
private JTextArea notification;
private GridBagConstraints gbc;
private CardLayout cl;
private Color borderColor;
private boolean isSupervising = false;
private boolean hasStudents = false;


  public SupervisorGUI(SupervisorClient client) {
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

  public void enterMainWindow() {
    supervisor = new Supervisor();
    guiMenu = new JFrame("Supervisor Client");
    guiMenu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    guiMenu.setSize(700, 500);
    guiMenu.setResizable(true);
    guiMenu.setLocationRelativeTo(null);

    glass = (JPanel) guiMenu.getGlassPane();
    glass.setLayout(new GridBagLayout());
    glass.setOpaque(false);

    mainGUIPanel = new JPanel(new BorderLayout(10, 10));

    startSupervisingPanel = new JPanel(new BorderLayout());
    titleLabel = new JLabel("Enter name:");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

    textField = new JTextField(10);
    button = new JButton("Supervise:");

    startSupervisingPanel.add(titleLabel, BorderLayout.WEST);
    startSupervisingPanel.add(textField, BorderLayout.CENTER);
    startSupervisingPanel.add(button, BorderLayout.EAST);

    mainGUIPanel.add(startSupervisingPanel, BorderLayout.NORTH);

    button.addActionListener(this::onSuperviseClicked);

    JPanel studentsPanel = new JPanel(new BorderLayout());
    JLabel studentsInQueue = new JLabel("Students in queue");
    studentListModel = new DefaultListModel < > ();
    queueList = new JList < > (studentListModel);
    studentsPanel.add(studentsInQueue, BorderLayout.NORTH);
    studentsPanel.add(new JScrollPane(queueList), BorderLayout.CENTER);

    JPanel supervisorsPanel = new JPanel(new BorderLayout());
    JLabel availableSupervisors = new JLabel("Supervisor status");
    supervisorListModel = new DefaultListModel < > ();
    supervisorList = new JList < > (supervisorListModel);
    supervisorsPanel.add(availableSupervisors, BorderLayout.NORTH);
    supervisorsPanel.add(new JScrollPane(supervisorList), BorderLayout.CENTER);

    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
      studentsPanel, supervisorsPanel);
    splitPane.setDividerLocation(350);
    splitPane.setResizeWeight(0.5);

    mainGUIPanel.add(splitPane, BorderLayout.CENTER);

    supervisorActionsPanel = new JPanel(new BorderLayout());
    actionsLabel = new JLabel("Supervisor actions");
    buttonsPanel = new JPanel(new CardLayout());
    attend = new JButton("Attend next student");
    attend.setEnabled(false);
    finishAttending = new JButton("Finish Attending");
    buttonsPanel.add(attend, "ATTEND");
    buttonsPanel.add(finishAttending, "FINISH");
    cl = (CardLayout)(buttonsPanel.getLayout());
    cl.show(buttonsPanel, "ATTEND");

    appendMessagePanel = new JPanel(new BorderLayout());
    appendNotfication = new JLabel("Append a message for the student below");
    notification = new JTextArea(3, 0);
    borderColor = UIManager.getColor("control");
    notification.setBorder(BorderFactory.createLineBorder(borderColor, 3));
    appendMessagePanel.add(appendNotfication, BorderLayout.NORTH);
    appendMessagePanel.add(notification, BorderLayout.CENTER);

    attend.addActionListener(this::onAttendClicked);

    finishAttending.addActionListener(this::onFinishAttendingClicked);

    supervisorActionsPanel.add(actionsLabel, BorderLayout.NORTH);
    supervisorActionsPanel.add(buttonsPanel, BorderLayout.CENTER);
    supervisorActionsPanel.add(appendMessagePanel, BorderLayout.SOUTH);

    mainGUIPanel.add(supervisorActionsPanel, BorderLayout.SOUTH);

    guiMenu.add(mainGUIPanel, BorderLayout.CENTER);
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
          i++;
          studentListModel.addElement(s);
        }
        updateAttendButtonState();
      }
    });
  }

  public void updateSupervisorList(final Supervisor[] supervisors) {
    if (supervisorListModel == null) return;

    javax.swing.SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        supervisorListModel.clear();
        for (Supervisor s: supervisors) {
          supervisorListModel.addElement(s);
        }
      }
    });
  }

  public void updateStudentTicket(int ticket) {
    student.setTicket(ticket);
    currentPosition.setText(ticket + ". " + student.getName());
  }

  private void updateAttendButtonState() {
    hasStudents = studentListModel != null && studentListModel.size() > 0;
    attend.setEnabled(isSupervising && hasStudents);
  }

  public void toggleLeaveButton() {
    startSupervisingPanel.remove(titleLabel);
    startSupervisingPanel.remove(button);
    startSupervisingPanel.remove(textField);
    leaveButton = new JButton("Stop supervising");
    startSupervisingPanel.add(leaveButton);
    leaveButton.addActionListener(this::onLeaveClicked);
    startSupervisingPanel.revalidate();
    startSupervisingPanel.repaint();
  }

  private void onConnectClicked(ActionEvent e) {
    String server = serverAddress.getText();
    String listen = serverListeningPort.getText();
    String reply = serverReplyPort.getText();

    client.connect(server, listen, reply);
  }

  private void onSuperviseClicked(ActionEvent e) {
    String name = textField.getText().trim();
    if (name.isEmpty()) {
      showDialog("Please enter your name first!", "Missing name");
      return;
    }
    supervisor.setName(name);
    client.enterList(supervisor);
    isSupervising = true;
    updateAttendButtonState();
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

  private void onAttendClicked(ActionEvent e) {
    Student s = queueList.getModel().getElementAt(0);

    client.attendStudent(s);

    String msg = notification.getText().trim();
    if (!msg.isEmpty()) {
      client.sendMessage(s, msg);
      notification.setText(""); 
    }

    cl.show(buttonsPanel, "FINISH");
    notification.setEditable(false);
  }

  private void onFinishAttendingClicked(ActionEvent e) {
    client.cancelAttending();
    supervisor.setClient(null);
    cl.show(buttonsPanel, "ATTEND");
    notification.setEditable(true);
  }

  private void onLeaveClicked(ActionEvent e) {
    System.exit(0);
  }
}