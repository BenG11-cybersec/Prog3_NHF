package frames;

import java.awt.*;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import nodes.*;

public class MainFrame extends JFrame {
    
    // Visual Components
    private JMenuItem menuNew, menuSave, menuLoad;
    private JButton btnAddRoom, btnAddDevice, btnSendMsg;
    private JTree projectTree;
    private NetworkCanvas canvas; // A saját rajzvásznunk
    private JTextArea logArea;
    private NetworkController controller;

    public MainFrame() {
        super("Clever Home");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Egy hálózati szimulátornak kell a hely, 500x200 nagyon kicsi lenne
        setSize(1000, 700); 
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null); // Középre teszi az ablakot a képernyőn
        controller = new NetworkController();
        initComponents();
        initListeners();
        refreshTree();
    } 

    private void initComponents() {
        setLayout(new BorderLayout());

        // 1. FELSŐ SÁV (Észak): Menü és Eszköztár
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 1.A. Menüsor (Fájl műveletek)
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        menuNew = new JMenuItem("New Model");
        menuSave = new JMenuItem("Save (JSON)...");
        menuLoad = new JMenuItem("Load (JSON)...");
        fileMenu.add(menuNew);
        fileMenu.addSeparator();
        fileMenu.add(menuSave);
        fileMenu.add(menuLoad);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // 1.B. Eszköztár (Gyorsgombok a munkához)
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        btnAddRoom = new JButton("New Room");
        btnAddDevice = new JButton("New Device");
        btnSendMsg = new JButton("Test Message");
        
        toolBar.add(btnAddRoom);
        toolBar.add(btnAddDevice);
        toolBar.addSeparator();
        toolBar.add(btnSendMsg);
        
        topPanel.add(toolBar, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        projectTree = new JTree();
        JScrollPane treeScroll = new JScrollPane(projectTree);
        treeScroll.setPreferredSize(new Dimension(220, 0)); // Fix szélesség
        add(treeScroll, BorderLayout.WEST);

        // 3. KÖZÉPSŐ RÉSZ (Center): A Rajzvászon
        canvas = new NetworkCanvas(controller);
        add(canvas, BorderLayout.CENTER);

        // 4. ALSÓ SÁV (Dél): Szimulációs Napló
        logArea = new JTextArea(6, 20); // 6 soros napló
        logArea.setEditable(false); // A user ne tudjon beleírni
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12)); // Profi "terminálos" betűtípus
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Simulation log and events"));
        add(logScroll, BorderLayout.SOUTH);
    }
    private void initListeners(){
        menuNew.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Give the name of the new model: ");
            if (name != null && !name.isBlank()) {
                controller.createNewModel(name);
                refreshTree();
            }
        });
        menuSave.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Give the name of the file you want to save: ");
            if (name != null && !name.isBlank()){
                controller.createNewModel(name);
                refreshTree();
            }
        });

        btnAddRoom.addActionListener(e -> {
            String roomName = JOptionPane.showInputDialog(this, "Give the name of the new room:");
            if (roomName != null && !roomName.isBlank()) {
                try {
                    controller.addRoom(roomName);
                    refreshTree();
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Fault", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnAddDevice.addActionListener(e -> showAddDeviceDialog());


        projectTree.addTreeSelectionListener(e -> {
            ActionTreeNode clickedNode = (ActionTreeNode) projectTree.getLastSelectedPathComponent();
            if (clickedNode != null) {
                clickedNode.select();
                canvas.repaint();
            }
        });
    }
    
    private void showAddDeviceDialog() {
    if (controller.getSelectedRoom() == null) {
        JOptionPane.showMessageDialog(this, "First select a room in the tree!", "No Room Selected", JOptionPane.WARNING_MESSAGE);
        return;
    }
    JTextField nameField = new JTextField(15);
    JTextField ipField = new JTextField("192.168.1.", 15);

    String[] nodeTypes = {"ServerNode", "CleverNode", "ClientNode"};
    JComboBox<String> typeCombo = new JComboBox<>(nodeTypes);

    String[] protocolOptions = {"HTTP", "MQTT", "Both (HTTP & MQTT)"};
    JComboBox<String> protocolCombo = new JComboBox<>(protocolOptions);
    protocolCombo.setEnabled(false);

    typeCombo.addActionListener(e -> {
        String selectedType = (String) typeCombo.getSelectedItem();
        if ("ServerNode".equals(selectedType)) {
            protocolCombo.setEnabled(false);
        } else if ("CleverNode".equals(selectedType)) {
            protocolCombo.setEnabled(true);
            if (protocolCombo.getSelectedIndex() == 2) {
                protocolCombo.setSelectedIndex(0);
            }
        } else {
            protocolCombo.setEnabled(true);
        }
    });

    JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
    panel.add(new JLabel("Device Name:"));
    panel.add(nameField);
    panel.add(new JLabel("IP Address:"));
    panel.add(ipField);
    panel.add(new JLabel("Node Type:"));
    panel.add(typeCombo);
    panel.add(new JLabel("Protocol:"));
    panel.add(protocolCombo);

    int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Add New Device",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {
        String name = nameField.getText().trim();
        String ip = ipField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();
        String protoSelection = (String) protocolCombo.getSelectedItem();

        if (name.isEmpty() || ip.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and IP cannot be empty!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        support.Position defaultPos = new support.Position(100, 100);
        NetworkNode newNode;

        switch (type) {
            case "ServerNode" -> newNode = new ServerNode(name, ip, defaultPos);
            case "CleverNode" -> {
                protocols.Protocol p = "MQTT".equals(protoSelection)
                        ? new protocols.MQTT("MQTT") : new protocols.HTTP("HTTP");
                newNode = new CleverNode(name, ip, defaultPos, p);
            }
            case "ClientNode" -> {
                java.util.List<protocols.Protocol> protoList = new java.util.ArrayList<>();
                if ("HTTP".equals(protoSelection)) {
                    protoList.add(new protocols.HTTP("HTTP"));
                } else if ("MQTT".equals(protoSelection)) {
                    protoList.add(new protocols.MQTT("MQTT"));
                } else {
                    protoList.add(new protocols.HTTP("HTTP"));
                    protoList.add(new protocols.MQTT("MQTT"));
                }
                newNode = new ClientNode(name, ip, defaultPos, protoList);
            }
            default -> throw new IllegalArgumentException("Unknown node type: " + type);
        }

        try {
            controller.addDeviceToSelectedRoom(newNode);
            refreshTree();
            canvas.repaint();
            appendLog("Added " + type + ": " + name + " (" + ip + ") to room " + controller.getSelectedRoom().getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    private void refreshTree() {
        projectTree.setModel(controller.buildTreeModel());
        for (int i = 0; i < projectTree.getRowCount(); i++) {
            projectTree.expandRow(i);
        }
    }

    //Controller can set message for the log and event bar
    public void appendLog(String message) {
        logArea.append(message + "\n");
        // Automatikus görgetés a legalsó sorhoz:
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }



    // Csak a tesztelés kedvéért:
    public static void main(String[] args) {
        // A GUI-t a Java szabvány szerint az Event Dispatch Thread-en indítjuk!
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}