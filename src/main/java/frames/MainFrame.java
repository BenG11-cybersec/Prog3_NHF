package frames;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Iterator;

import javax.swing.*;
import javax.swing.text.NumberFormatter;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nodes.*;
import protocols.HTTP;
import protocols.MQTT;
import protocols.Protocol;

public class MainFrame extends JFrame {
    
    // Visual Components
    private JMenuItem menuNew, menuSave, menuLoad;
    private JButton btnAddRoom, btnAddDevice, btnSendMsg, btnSuscribe;
    private JButton btnRemoveModel, btnRemoveRoom, btnRemoveDevice;
    private JButton btnAddConnection, btnRemoveConnection;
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

        JPanel topPanel = new JPanel(new BorderLayout());
        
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

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        btnAddRoom = new JButton("New Room");
        btnAddDevice = new JButton("New Device");
        btnSendMsg = new JButton("Send Message");
        btnRemoveModel = new JButton("Remove Model");
        btnRemoveRoom = new JButton("Remove Room");
        btnRemoveDevice = new JButton("Remove Device");
        btnSuscribe = new JButton("Suscribe");
        btnAddConnection = new JButton("Add Connection");
        btnRemoveConnection = new JButton("Remove Connection");

        toolBar.add(btnAddRoom);
        toolBar.addSeparator();
        toolBar.add(btnAddDevice);
        toolBar.addSeparator();
        toolBar.add(btnSendMsg);
        toolBar.addSeparator();
        toolBar.add(btnRemoveModel);
        toolBar.addSeparator();
        toolBar.add(btnRemoveRoom);
        toolBar.addSeparator();
        toolBar.add(btnRemoveDevice);
        toolBar.addSeparator();
        toolBar.add(btnSuscribe);
        toolBar.addSeparator();
        toolBar.add(btnAddConnection);
        toolBar.addSeparator();
        toolBar.add(btnRemoveConnection);
        
        topPanel.add(toolBar, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        projectTree = new JTree();
        JScrollPane treeScroll = new JScrollPane(projectTree);
        treeScroll.setPreferredSize(new Dimension(220, 0));
        add(treeScroll, BorderLayout.WEST);

        canvas = new NetworkCanvas(controller, this);
        add(canvas, BorderLayout.CENTER);

        logArea = new JTextArea(10, 20);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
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
                try{
                    controller.saveModels(name);
                } catch(IOException io){
                    appendLog("Unsuccessful save");
                }
            }
        });
        menuLoad.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Give the name of the file you want to load from: ");
            if (name != null && !name.isBlank()){
                try{
                    controller.loadModels(name);
                } catch(Exception io){
                    appendLog("Unsuccessful load(Maybe you have given invalid name)");
                }
            }
            refreshTree();
        });

        btnAddRoom.addActionListener(e -> {
            if (controller.getCurrentModel() == null) {
                JOptionPane.showMessageDialog(this, "First create a model in the tree!", "No Model Created!", JOptionPane.WARNING_MESSAGE);
                return;
            }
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
        btnRemoveModel.addActionListener(e-> {
            if(!(controller.removeModel())){
                JOptionPane.showMessageDialog(this, "Unsuccessfull model delete", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful model delete at model!");  
                return;              
            }
            appendLog("Successful model delete");
            refreshTree();
        });
        btnRemoveRoom.addActionListener(e-> {
            if(!controller.removeRoom()){
                JOptionPane.showMessageDialog(this, "Unsuccessfull room delete", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessfull room delete");
                return;
            }
            appendLog("Successful room delete");
            refreshTree();
        });
        btnRemoveDevice.addActionListener(e-> {
            if(!controller.removeDevice(this)){
                JOptionPane.showMessageDialog(this, "Unsuccessfull device delete", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful device delete");
                return;
            }
            appendLog("Successful device delete");
            refreshTree();
        });

        btnSendMsg.addActionListener(e-> SendMessage());

        projectTree.addTreeSelectionListener(e -> {
            ActionTreeNode clickedNode = (ActionTreeNode) projectTree.getLastSelectedPathComponent();
            if (clickedNode != null) {
                clickedNode.select();
                canvas.repaint();
            }
        });

        btnSuscribe.addActionListener(e -> {
            if(controller.getSelectedNode() == null || !controller.getSelectedNode().isClient()){
                JOptionPane.showMessageDialog(this, "Unsuccessfull Suscription, as only ClientNodes can suscribe to a topic", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful Suscribe");
                return;
            }
            if(controller.getSelectedNode().isClient()){
                ClientNode cn = (ClientNode) controller.getSelectedNode();
                if(!cn.getProtocols().contains(new MQTT(""))){
                    JOptionPane.showMessageDialog(this, "Unsuccessfull Suscription, it does not support MQTT", "Fault", JOptionPane.ERROR_MESSAGE);
                    appendLog("Unsuccessful Suscribe");
                    return;
                }
            }

            DefaultListModel<String> listModel = new DefaultListModel<>();
            Set<NetworkNode> servers = controller.getSelectedNode().getConnections();
            Map<ServerNode, Set<String>> topics = new HashMap<>();
            for(NetworkNode nn : servers){
                ServerNode sn = (ServerNode) nn;
                topics.put(sn, sn.getTopics());
            }
            List<String> alreadyused = new ArrayList<>();
            for(Map.Entry<ServerNode, Set<String>> entry : topics.entrySet()){
                for(String s : entry.getValue()){
                    if(!alreadyused.contains(s)){
                        listModel.addElement(s);
                        alreadyused.add(s);
                    }
                }
            }

            JList<String> itemList = new JList<>(listModel);
            itemList.setSelectionModel(new DefaultListSelectionModel() {
                @Override
                public void setSelectionInterval(int index0, int index1) {
                    if (super.isSelectedIndex(index0)) {
                        super.removeSelectionInterval(index0, index1);
                    } else {
                        super.addSelectionInterval(index0, index1);
                    }
                }
            });

            JScrollPane listScroll = new JScrollPane(itemList);
            listScroll.setPreferredSize(new Dimension(200, 120));

            JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.add(new JLabel("Select items:"), BorderLayout.NORTH);
            panel.add(listScroll, BorderLayout.CENTER);
            int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Suscripton",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            List<String> selected = itemList.getSelectedValuesList();
            for(Map.Entry<ServerNode, Set<String>> entry : topics.entrySet()){
                for(String s: selected){
                    if(entry.getValue().contains(s)){
                        entry.getKey().suscribes(s, controller.getSelectedNode());
                        appendLog("ip: " + controller.getSelectedNode().getIp() + " suscribed to server(ip: " 
                        + entry.getKey().getIp() + ") on topic: " + s);
                    }
                }
            }
        }
        });
        btnAddConnection.addActionListener(e -> {
            NetworkNode selected = controller.getSelectedNode();
            if(selected == null){
                JOptionPane.showMessageDialog(this, "Unsuccessfull Connection as No Device Was Selected", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful Connecting");
                return;
            }
            if(selected.isServer()){
                JOptionPane.showMessageDialog(this, "Unsuccessfull Connection as Only CleverNode and ClientNode can use this", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful Connecting");
                return;
            }
            DefaultListModel<String> serverNode = new DefaultListModel<>();
            for(Room room : controller.getCurrentModel().getRooms()){
                for(NetworkNode nn : room.getNodes()){
                    if(nn.isServer() && !selected.getConnections().contains(nn)) serverNode.addElement(nn.getName() + " - " + nn.getIp());
                }
            }
            JList<String> serverList = new JList<>(serverNode);
            serverList.setSelectionModel(new DefaultListSelectionModel() {
                @Override
                public void setSelectionInterval(int index0, int index1) {
                    if (super.isSelectedIndex(index0)) {
                        super.removeSelectionInterval(index0, index1);
                    } else {
                        super.addSelectionInterval(index0, index1);
                    }
                }
            });
            serverList.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    String node = (String) value;
                    setText(node);
                    return this;
                }
            });
            JScrollPane serverScroll = new JScrollPane(serverList);
            serverScroll.setPreferredSize(new Dimension(180, 80));

            JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.add(new JLabel("Select items:"), BorderLayout.NORTH);
            panel.add(serverScroll, BorderLayout.CENTER);
            int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add Connection",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                List<String> serverips = serverList.getSelectedValuesList();
                NetworkModel nm = controller.getCurrentModel();
                for(String str : serverips){
                    int idx = str.lastIndexOf('-');
                    str = (idx != -1) ? str.substring(idx + 2, str.length()) : null;
                    if(str == null){
                        JOptionPane.showConfirmDialog(this,"Some of the the choosen nodes were invalid","Invalid ip",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
                    }
                    NetworkNode nn = nm.findNode(str);
                    //We know that these are only servers
                    ServerNode sn = (ServerNode) nn;
                    if(selected.isClient()){
                        ClientNode sel = (ClientNode) selected;
                        sel.connect(sn);
                    }
                    else{
                        CleverNode sel = (CleverNode) selected;
                        sel.connect(sn);
                    }
                }
            }
            canvas.repaint();
        });
        btnRemoveConnection.addActionListener(e -> {
            NetworkNode selected = controller.getSelectedNode();
            if(selected == null){
                JOptionPane.showMessageDialog(this, "Unsuccessfull Removing as No Device Was Selected", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful Removing");
                return;
            }
            if(selected.isServer()){
                JOptionPane.showMessageDialog(this, "Unsuccessfull Removing as Only CleverNode and ClientNode can use this", "Fault", JOptionPane.ERROR_MESSAGE);
                appendLog("Unsuccessful Removing");
                return;
            }
            DefaultListModel<ServerNode> serverNode = new DefaultListModel<>();
            for(NetworkNode nn : selected.getConnections()){
                ServerNode sn = (ServerNode) nn;
                serverNode.addElement(sn);
            }
            JList<ServerNode> serverList = new JList<>(serverNode);
            serverList.setSelectionModel(new DefaultListSelectionModel() {
                @Override
                public void setSelectionInterval(int index0, int index1) {
                    if (super.isSelectedIndex(index0)) {
                        super.removeSelectionInterval(index0, index1);
                    } else {
                        super.addSelectionInterval(index0, index1);
                    }
                }
            });
            serverList.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    ServerNode node = (ServerNode) value;
                    setText(node.getName() + "-" + node.getIp());
                    return this;
                }
            });
            JScrollPane serverScroll = new JScrollPane(serverList);
            serverScroll.setPreferredSize(new Dimension(180, 80));

            JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.add(new JLabel("Select servers:"), BorderLayout.NORTH);
            panel.add(serverScroll, BorderLayout.CENTER);
            int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Remove Connection",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                List<ServerNode> servers = serverList.getSelectedValuesList();
                for(ServerNode ser : servers){                 
                    if(selected.isClient()){
                        ClientNode sel = (ClientNode) selected;
                        sel.disconnect(ser);
                    }
                    else{
                        CleverNode sel = (CleverNode) selected;
                        sel.disconnect(ser);
                    }
                    //we have to take the selected node out of the broker if its in there
                    ser.removeFromBroker(selected);

                }
            }
            canvas.repaint();
        });
    }
    
    private void SendMessage(){
        if (controller.getSelectedNode() == null) {
            JOptionPane.showMessageDialog(this, "There is no device selected!", "No Device Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controller.getSelectedNode().isServer() == true) {
            JOptionPane.showMessageDialog(this, "Can't send message from a server", "Invalid Device", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(!controller.getSelectedNode().status()){
            JOptionPane.showMessageDialog(this, "Can't send message as the device is offline", "Offline Device", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField messageField = new JTextField(40);
        
        /*for(NetworkModel nm : controller.getModels()){
            for(Room room : nm.getRooms()){
                for(NetworkNode n : room.getNodes()){
                    if(!n.equals(controller.getSelectedNode())) goalNode.addElement(n);
                }
            }
        }*/
        DefaultListModel<String> goalNode = new DefaultListModel<>();
        DefaultListModel<ServerNode> serverNode = new DefaultListModel<>();

        //I add the servers the choosen device is connected to
        for(NetworkNode nn : controller.getSelectedNode().getConnections()){
            ServerNode sn = (ServerNode) nn;
            serverNode.addElement(sn);
        }
        JList<ServerNode> serverList = new JList<>(serverNode);
        serverList.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                if (super.isSelectedIndex(index0)) {
                    super.removeSelectionInterval(index0, index1);
                } else {
                    super.addSelectionInterval(index0, index1);
                }
            }
        });
        serverList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                ServerNode node = (ServerNode) value;
                setText(node.getName() + " [" + node.getIp() + "]");
                return this;
            }
        });
        JScrollPane serverScroll = new JScrollPane(serverList);
        serverScroll.setPreferredSize(new Dimension(180, 80));
        Map<ServerNode, List<NetworkNode>> list = new HashMap<>();

        List<String> ls = new ArrayList<>();
        Boolean btemp = false;
        if(controller.getSelectedNode().isClever()){
            btemp = true;
            ls.add(((CleverNode) controller.getSelectedNode()).protocol.getName());
        }
        else{
            ClientNode cl = (ClientNode) controller.getSelectedNode();
            List<Protocol> prs = cl.getProtocols();
            for(Protocol p : prs){
                ls.add(p.getName());
            } 
        }
        JComboBox<String> protocolCombo = new JComboBox<>(ls.toArray(new String[0]));
        if(btemp) protocolCombo.setVisible(false);
        final boolean selNodeClever = btemp;

        // ActionListener for protocol combobox
        ActionListener protocolListener = e -> {
            String selprot = (String) protocolCombo.getSelectedItem();
            if(selprot == null) return;
            List<ServerNode> sers;
            goalNode.clear();
            //if there is something choosen from servers only then we proceed
            if(!(sers = serverList.getSelectedValuesList()).isEmpty()){
                //if the sender is a Client
                if(!selNodeClever){
                    //We itaerate through the servers
                    for(ServerNode sn : sers){
                        // We iterate thorugh the devices connected to the server
                        for(NetworkNode nn : sn.getConnections()){
                            //The target device should be clever
                            if(nn.isClever()){
                                CleverNode cl = (CleverNode) nn;
                                // if the clever device has the same protocol that the user set then we proceed
                                if(cl.protocol.getName().equals(selprot)){
                                    //if its an MQTT
                                    if("MQTT".equals(selprot)){
                                        for(String t : sn.getTopics()){
                                            if(!goalNode.contains(t)){
                                                goalNode.addElement(t);
                                            }
                                        }
                                    }
                                    //if its an HTTP
                                    else{
                                        String item = nn.getName() + "-" + nn.getIp();
                                        if (!goalNode.contains(item)) goalNode.addElement(item);
                                    }
                                }
                            }
                        }
                    }
                }
                //if the sender is Clever
                else{
                    for(ServerNode sn : sers){
                        // We find the the NetworkNode based on the known ip
                        for(NetworkNode nn : sn.getConnections()){
                            if(nn.isClient()){
                                ClientNode cl = (ClientNode) nn;
                                if("MQTT".equals(selprot)){
                                    Protocol temp = new MQTT("");
                                    if(cl.getProtocols().contains(temp)){
                                        for(String t : sn.getTopics()){
                                            if(!goalNode.contains(t)){
                                                goalNode.addElement(t);
                                            }
                                        }
                                    }
                                }else{
                                    Protocol temp = new HTTP("");
                                    if(cl.getProtocols().contains(temp)){
                                        String item = nn.getName() + "-" + nn.getIp();
                                        if (!goalNode.contains(item)) goalNode.addElement(item);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        };
        protocolCombo.addActionListener(protocolListener);

        serverList.addListSelectionListener( e -> {
            //Wait until user did not finish action
            if (e.getValueIsAdjusting()) {
                return;
            }
            List<ServerNode> selectedServers = serverList.getSelectedValuesList();
            protocolListener.actionPerformed(
                new ActionEvent(protocolCombo, ActionEvent.ACTION_PERFORMED, "serverSelectionChanged")
            );
            /* 
            //Choose the right devices
            list.clear();
            list.putAll(updateNextFieldBasedOnServers(selectedServers));
            goalNode.clear();
            for(Map.Entry<ServerNode,List<NetworkNode>> entry : list.entrySet()){
                for(NetworkNode nn : entry.getValue()){
                    goalNode.addElement(nn.getName() + "-" + nn.getIp());
                }
            }*/

        });


        JList<String> goalList = new JList<>(goalNode);
        goalList.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                if (super.isSelectedIndex(index0)) {
                    super.removeSelectionInterval(index0, index1);
                } else {
                    super.addSelectionInterval(index0, index1);
                }
            }
        });
        goalList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String node = (String) value;
                setText(node);
                return this;
            }
        });
        JScrollPane goalScroll = new JScrollPane(goalList);
        goalScroll.setPreferredSize(new Dimension(180, 80));

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Message:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(messageField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Protocol:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(protocolCombo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Which servers send to: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(serverScroll, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Which devices/topics send to: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(goalScroll, gbc);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Write new Message",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String message = (String) messageField.getText().trim();
            String protocol = (String) protocolCombo.getSelectedItem();
            List<ServerNode> servers = serverList.getSelectedValuesList();
            List<String> goals = goalList.getSelectedValuesList();
            if(servers.size() == 0){
                JOptionPane.showMessageDialog(this, "You need to choose atleast one server!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if(goals.size() == 0){
                JOptionPane.showMessageDialog(this, "You need to choose atleast one target device!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if(message.length() == 0){
                JOptionPane.showMessageDialog(this, "You need to write a message!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if(controller.getSelectedNode().isClient() && (protocol == null || protocol.isEmpty())){
                JOptionPane.showMessageDialog(this, "You need to choose a protocol!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            for (ServerNode sn : servers) {
                for (String target : goals) {
                    String where = "";
                    //If this is not its servers we go to the next one
                    if(protocol.equals("MQTT")){
                        if (!sn.getTopics().contains(target)) {
                            continue;
                        }
                        where = target;
                    }
                    else{
                        int idx = target.lastIndexOf('-');
                        String after = (idx != -1) ? target.substring(idx+1, target.length()) : target;
                        if(sn.find(after) == null) continue;
                        where = after;
                    }
                    try{
                        Boolean skip;
                        String res;
                        if (controller.getSelectedNode().isClient()) {
                            Protocol pr = "MQTT".equals(protocol) ? new MQTT("MQTT") : new HTTP("HTTP");
                            res = controller.sendClever(message, where, sn.getIp(), pr, this);
                            
                        } else if (controller.getSelectedNode().isClever()) {
                            res = controller.sendClient(message, where, sn.getIp(), this);
                        }else{
                            res = null;
                        }
                        NetworkNode sender = controller.getSelectedNode();
                        String targetWhere = where;
                        skip = res != null && "Fault".equals(res.substring(0,5));
                        if(res == null) return;
                        appendLog(res);

                        //Here starts the animation, but only if the sending was correct
                        if ("MQTT".equals(protocol)) {
                            // 1. jump : sender to broker then 2. jump: broker to all receiver once
                            canvas.animateMessage(sender, sn, () -> {
                                Set<NetworkNode> subscribers = sn.getBroker().get(targetWhere);
                                if(skip){
                                    //If there is a deactivated device among subscribers we remove it
                                    Iterator<NetworkNode> it = subscribers.iterator();
                                    while(it.hasNext()){
                                        NetworkNode nn = it.next();
                                        if(!nn.status()) it.remove();
                                    }
                                }
                                if (subscribers != null) {
                                    for (NetworkNode sub : subscribers) {
                                        canvas.animateMessage(sn, sub);
                                    }
                                }
                            });
                        } 
                        else if(!skip){
                            // 1. from sender to server and if it finished the 2. jump comes from server and goes to the receiver
                            NetworkNode targetNode = sn.find(targetWhere);
                            canvas.animateMessage(sender, sn, () -> {
                                canvas.animateMessage(sn, targetNode);
                            });
                        }
                    } catch(Exception ex){
                        appendLog("Send failed: " + ex.getMessage());
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Send Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

            
        }

    }

    // This method chooses the ips of the devices the choosen servers connects to
    // Only connect if they can communicate with each other so both have the same 
    // form of communication
    private Map<ServerNode,List<NetworkNode>> updateNextFieldBasedOnServers(List<ServerNode> list){
            Map<ServerNode, List<NetworkNode>> list2 = new HashMap<>();
            Boolean client = controller.getSelectedNode().isClient();
        
            for(ServerNode sn : list){
                list2.put(sn, new ArrayList<>());
                for(NetworkNode nn : sn.getConnections()){
                    if(client && nn.isClever() && !list2.get(sn).contains(nn)){
                        ClientNode cl = (ClientNode) controller.getSelectedNode();
                        CleverNode cn = (CleverNode) nn;
                        if(cl.getProtocols().contains(cn.protocol)) list2.get(sn).add(nn);
                    }
                    else if(!client && nn.isClient() && !list2.get(sn).contains(nn)){
                        CleverNode cn = (CleverNode) controller.getSelectedNode();
                        ClientNode cl = (ClientNode) nn;
                        if(cl.getProtocols().contains(cn.protocol)) list2.get(sn).add(cn);
                    }
                }
            }
            return list2;
    }

    //Add device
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

        NumberFormat format = NumberFormat.getIntegerInstance();
        format.setGroupingUsed(true);

        NumberFormatter formatter = new NumberFormatter(format);
        formatter.setValueClass(Integer.class);
        formatter.setMinimum(5);
        formatter.setMaximum(1000);

        JFormattedTextField numberField = new JFormattedTextField(formatter);
        numberField.setColumns(10);
        numberField.setValue(5);
        numberField.setFocusLostBehavior(JFormattedTextField.PERSIST);

        DefaultListModel<ServerNode> listModel = new DefaultListModel<>();
        NetworkModel selmodel = controller.getCurrentModel();
        if (selmodel != null) {
            for (Room room : selmodel.getRooms()) {
                for (NetworkNode n : room.getNodes()) {
                    if (n.isServer()) {
                        ServerNode sn = (ServerNode) n;
                        listModel.addElement(sn);
                    }
                }
            }
        }
        JList<ServerNode> serverList = new JList<>(listModel);
        serverList.setEnabled(false);
        serverList.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                if (super.isSelectedIndex(index0)) {
                    super.removeSelectionInterval(index0, index1);
                } else {
                    super.addSelectionInterval(index0, index1);
                }
            }
        });
        serverList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                ServerNode node = (ServerNode) value;
                setText(node.getName() + " [" + node.getIp() + "]");
                return this;
            }
        });
        JScrollPane listScroll = new JScrollPane(serverList);
        listScroll.setPreferredSize(new Dimension(180, 80));

        JLabel topicLabel = new JLabel("MQTT Topics (max 3):");
        DefaultListModel<String> topicModel = new DefaultListModel<>();
        JList<String> topicList = new JList<>(topicModel);
        JScrollPane topicScroll = new JScrollPane(topicList);
        topicScroll.setPreferredSize(new Dimension(180, 60));
        JTextField topicField = new JTextField(12);
        JButton btnAddTopic = new JButton("+");
        JButton btnRemoveTopic = new JButton("-");

        btnAddTopic.addActionListener(e -> {
            String topic = topicField.getText().trim();
            if (!topic.isEmpty() && topicModel.getSize() < 3 && !topicModel.contains(topic)) {
                topicModel.addElement(topic);
                topicField.setText("");
                if (topicModel.getSize() == 3) {
                    btnAddTopic.setEnabled(false);
                }
            }
        });

        btnRemoveTopic.addActionListener(e -> {
            int idx = topicList.getSelectedIndex();
            if (idx != -1) {
                topicModel.remove(idx);
                if (topicModel.getSize() < 3) {
                    btnAddTopic.setEnabled(true);
                }
            }
        });

        JPanel topicBtnPanel = new JPanel(new GridLayout(1, 2, 4, 0));
        topicBtnPanel.add(btnAddTopic);
        topicBtnPanel.add(btnRemoveTopic);

        JPanel topicInputPanel = new JPanel(new BorderLayout(4, 0));
        topicInputPanel.add(topicField, BorderLayout.CENTER);
        topicInputPanel.add(topicBtnPanel, BorderLayout.EAST);

        JPanel topicPanel = new JPanel(new BorderLayout(0, 4));
        topicPanel.add(topicInputPanel, BorderLayout.NORTH);
        topicPanel.add(topicScroll, BorderLayout.CENTER);

        topicLabel.setVisible(false);
        topicPanel.setVisible(false);

        Runnable updateTopicVisibility = () -> {
            boolean showTopics = "CleverNode".equals(typeCombo.getSelectedItem())
                    && "MQTT".equals(protocolCombo.getSelectedItem());
            topicLabel.setVisible(showTopics);
            topicPanel.setVisible(showTopics);
            Window dialogWindow = SwingUtilities.getWindowAncestor(topicPanel);
            if (dialogWindow != null) {
                dialogWindow.pack();
            }
        };

        typeCombo.addActionListener(e -> {
            String selectedType = (String) typeCombo.getSelectedItem();
            if ("ServerNode".equals(selectedType)) {
                protocolCombo.setEnabled(false);
                serverList.setEnabled(false);
                serverList.clearSelection();
                numberField.setVisible(true);
            } else if ("CleverNode".equals(selectedType)) {
                protocolCombo.setEnabled(true);
                serverList.setEnabled(true);
                numberField.setVisible(false);
                if (protocolCombo.getSelectedIndex() == 2) {
                    protocolCombo.setSelectedIndex(0);
                }
            } else {
                protocolCombo.setEnabled(true);
                serverList.setEnabled(true);
                numberField.setVisible(false);
            }
            updateTopicVisibility.run();
        });

        protocolCombo.addActionListener(e -> {
            if ("CleverNode".equals(typeCombo.getSelectedItem()) && protocolCombo.getSelectedIndex() == 2) {
                protocolCombo.setSelectedIndex(0);
            }
            updateTopicVisibility.run();
        });

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Device Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(nameField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("IP Address:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(ipField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Node Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(typeCombo, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Which servers should it connect to: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(listScroll, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Protocol:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(protocolCombo, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(topicLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(topicPanel, gbc);

        gbc.gridy = 6;
        gbc.gridx = 0; gbc.weightx = 0; panel.add(new JLabel("Server Capacity:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; panel.add(numberField, gbc);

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
            List<ServerNode> selectedServers = serverList.getSelectedValuesList();
            int capacity;
            try {
                numberField.commitEdit();
                capacity = (int) numberField.getValue();
            } catch (java.text.ParseException ex) {
                JOptionPane.showMessageDialog(this, "Give an integer number (min 5)!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (selectedServers.isEmpty() && !"ServerNode".equals(type)) {
                JOptionPane.showMessageDialog(this, "You need to choose atleast one server!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (name.isEmpty() || ip.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and IP cannot be empty!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }


            support.Position defaultPos = new support.Position(100, 100);
            NetworkNode newNode = null;
            boolean notserver = false;

            switch (type) {
                case "ServerNode" -> newNode = new ServerNode(name, ip, defaultPos, capacity);
                case "CleverNode" -> {
                    notserver = true;
                    protocols.Protocol p = "MQTT".equals(protoSelection)
                            ? new protocols.MQTT("MQTT") : new protocols.HTTP("HTTP");
                    newNode = new CleverNode(name, ip, defaultPos, p);
                }
                case "ClientNode" -> {
                    notserver = true;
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

            if (newNode != null) {
                try {
                    if (notserver) {
                        try{
                            controller.addClientOrClever(newNode, selectedServers);
                        }catch(IllegalStateException ies){
                            controller.getSelectedRoom().getNodes().remove(newNode);
                            JOptionPane.showMessageDialog(this, ies.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    } else {
                        ServerNode ser = (ServerNode) newNode;
                        controller.addServer(ser);
                    }
                    if ("CleverNode".equals(type) && "MQTT".equals(protoSelection)) {
                        for (ServerNode sn : selectedServers) {
                            for (int i = 0; i < topicModel.getSize(); i++) {
                                sn.suscribes(topicModel.getElementAt(i), newNode);
                            }
                        }
                    }
                    refreshTree();
                    canvas.repaint();
                    appendLog("Added " + type + ": " + name + " (" + ip + ") to room " + controller.getSelectedRoom().getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void refreshTree() {
        projectTree.setModel(controller.buildTreeModel());
        for (int i = 0; i < projectTree.getRowCount(); i++) {
            projectTree.expandRow(i);
        }
        canvas.repaint();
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