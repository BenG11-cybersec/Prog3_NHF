package frames;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nodes.CleverNode;
import nodes.ClientNode;
import nodes.NetworkModel;
import nodes.NetworkNode;
import nodes.Room;
import nodes.ServerNode;
import protocols.Protocol;

public class NetworkCanvas extends JPanel {

    private static final int NODE_SIZE = 48;
    private static final int NODE_RADIUS = NODE_SIZE / 2;
    private static final long PACKET_DURATION_MS = 700;

    private NetworkModel model;
    private final NetworkController controller;

    private JFrame frame;

    //Icons for each device type
    private BufferedImage serverIcon;
    private BufferedImage clientIcon;
    private BufferedImage cleverIcon;

    //Drag-and-drop state
    private NetworkNode draggedNode = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private NetworkNode lastclicked;
    private long lastclickedtime;

    //Active message animations
    private final List<PacketAnimation> activePackets = new ArrayList<>();
    private Timer animationTimer;

    //For dynamic status feedback on the double-click pop up window 
    private String res;
    private JTextArea textArea;

    private static class PacketAnimation{
        final NetworkNode from;
        final NetworkNode to;
        final long startTime;
        final long durationMs;
        final Runnable onFinished;

        PacketAnimation(NetworkNode from, NetworkNode to, long durationMs, Runnable onFinished) {
            this.from = from;
            this.to = to;
            this.startTime = System.currentTimeMillis();
            this.durationMs = durationMs;
            this.onFinished = onFinished;
        }

        double getProgress(long now) {
            return Math.min(1.0, (double) (now - startTime) / durationMs);
        }
    }

    public NetworkCanvas(NetworkController ctr, JFrame f) {
        this.controller = ctr;
        this.frame = f;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        loadIcons();
        initMouseListeners();
        initAnimationTimer();

        //Keeps the online/offline status glow smoothly pulsing
        new Timer(50, e -> {
            if (getActiveModel() != null) {
                repaint();
            }
        }).start();
    }

    //Initializes the Swing timer that drives packet animations
    private void initAnimationTimer() {
        animationTimer = new Timer(16, e -> {
            long now = System.currentTimeMillis();
            List<Runnable> callbacks = new ArrayList<>();

            Iterator<PacketAnimation> it = activePackets.iterator();
            while (it.hasNext()) {
                PacketAnimation packet = it.next();
                if (now - packet.startTime >= packet.durationMs) {
                    it.remove();
                    if (packet.onFinished != null) {
                        callbacks.add(packet.onFinished);
                    }
                }
            }

            //Run chained animations after iteration to avoid ConcurrentModificationException
            for (Runnable cb : callbacks) {
                cb.run();
            }

            if (activePackets.isEmpty()) {
                animationTimer.stop();
            }
            repaint();
        });
    }

    // Animates a red dot traveling from one connected node to another
    public void animateMessage(NetworkNode from, NetworkNode to) {
        animateMessage(from, to, null);
    }

    // Animates a red dot and optionally runs a callback once it arrives
    public void animateMessage(NetworkNode from, NetworkNode to, Runnable onFinished) {
        if (from == null || to == null || from.equals(to)) {
            return;
        }
        if (from.pos == null || to.pos == null) {
            return;
        }
        if (from.getConnections() == null || !from.getConnections().contains(to)) {
            return;
        }

        activePackets.add(new PacketAnimation(from, to, PACKET_DURATION_MS, onFinished));
        if (!animationTimer.isRunning()) {
            animationTimer.start();
        }
        repaint();
    }

    private void loadIcons() {
        serverIcon = loadImage("/icons/server.png");
        clientIcon = loadImage("/icons/client.png");
        cleverIcon = loadImage("/icons/clever.png");
    }

    private BufferedImage loadImage(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        if (url == null) {
            //if image not found, basic shapes will be placed there
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            return null;
        }
    }

    //Enables selecting and dragging devices directly on the canvas
    private void initMouseListeners(){
        MouseAdapter mouseHandler = new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e) {
                NetworkNode hit = findNodeAt(e.getX(), e.getY());
                if (hit != null){
                    draggedNode = hit;
                    dragOffsetX = e.getX() - hit.pos.x;
                    dragOffsetY = e.getY() - hit.pos.y;
                    controller.setSelectedNode(hit);
                    if(lastclicked != null && lastclicked.equals(hit) && ((System.nanoTime() - lastclickedtime) / 1_000_000_000.0) < 1){
                        List<Protocol> prs = new ArrayList<>();
                        res = "";
                        res += "Status: ";
                        if(hit.status()) res += "Online\n";
                        else res += "Offline\n";
                        if(hit.isClient()){
                            ClientNode cn = (ClientNode) hit;
                            res += "Lastmessage: " + cn.lastmessage + "\n";
                            prs = cn.getProtocols();
                            res += "Protocol(s):   ";
                            for(Protocol p : prs){
                                res += p.getName() + ", ";
                            }
                            res = res.substring(0,res.length()-2);
                        }
                        else if(hit.isClever()){
                            CleverNode cl = (CleverNode) hit;
                            res += "State: " + cl.state + "\n";
                            res += "Protocol:   ";
                            res += cl.protocol.getName();
                        }
                        else{
                            ServerNode sn = (ServerNode) hit;
                            res += "Capacity/Used: " + sn.getCapacity() + "/" + sn.getUsed() + "\n";
                            res += "broker(topic, brokers):\n";
                            Map<String, Set<NetworkNode>> topip = sn.getBroker();
                            for(Map.Entry<String, Set<NetworkNode>> entry : topip.entrySet()){
                                res += "    " + entry.getKey() + ": \n";
                                for(NetworkNode str : entry.getValue()){
                                    res += "        " + str.getName() + " - " + str.getIp() + "\n";
                                }
                            }
                        }
                        lastclicked = null;

                        JPanel infopanel = new JPanel(new BorderLayout(0, 8));

                        JButton activate = new JButton("Activate");
                        JButton deactivate = new JButton("Deactivate");
                        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
                        //The two buttons to be in the middle
                        btnWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 50));
                        btnWrapper.setOpaque(false);

                        String info = "Name:   " + hit.getName() + "\nIp:   " + hit.getIp() + "\n" + res;

                        textArea = new JTextArea(info);
                        textArea.setEditable(false);
                        textArea.setLineWrap(true);
                        textArea.setWrapStyleWord(true);
                        textArea.setOpaque(false);

                        activate.addActionListener(al -> {
                            if(!hit.status()){
                                String temp = "Status: Online" + res.substring(15);
                                res = temp;
                                textArea.setText("Name:   " + hit.getName() + "\nIp:   " + hit.getIp() + "\n" + res);
                                textArea.setCaretPosition(0);
                            }
                            controller.getSelectedNode().activate();
                        });
                        deactivate.addActionListener(al -> {
                            if(hit.status()){
                                String temp = "Status: Offline" + res.substring(14);
                                res = temp;
                                textArea.setText("Name:   " + hit.getName() + "\nIp:   " + hit.getIp() + "\n" + res);
                                textArea.setCaretPosition(0);
                            }
                            controller.getSelectedNode().deactivate();
                        });


                        btnWrapper.add(activate);
                        btnWrapper.add(deactivate);

                        JScrollPane scrollPane = new JScrollPane(textArea);
                        scrollPane.setPreferredSize(new Dimension(350, 200));
                        scrollPane.setBorder(null);
                        infopanel.add(scrollPane, BorderLayout.CENTER);
                        infopanel.add(btnWrapper, BorderLayout.SOUTH);

                        JOptionPane.showMessageDialog(frame, infopanel, "Infos", JOptionPane.INFORMATION_MESSAGE);
                    }else{
                        lastclicked = hit;
                        lastclickedtime = System.nanoTime();
                    }
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedNode != null) {
                    int newX = e.getX() - dragOffsetX;
                    int newY = e.getY() - dragOffsetY;

                    //Keep the node inside the visible canvas bounds
                    newX = Math.max(NODE_RADIUS, Math.min(getWidth() - NODE_RADIUS, newX));
                    newY = Math.max(NODE_RADIUS, Math.min(getHeight() - NODE_RADIUS - 30, newY));

                    draggedNode.pos.x = newX;
                    draggedNode.pos.y = newY;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedNode = null;
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    //controller can use this when switching to a specific network model
    public void setModel(NetworkModel model) {
        this.model = model;
        repaint();
    }

    //always prefer the controller's active model so the canvas stays in sync automatically
    private NetworkModel getActiveModel() {
        NetworkModel current = controller.getCurrentModel();
        return (current != null) ? current : this.model;
    }

    //Collects every node from every room of the active model
    private List<NetworkNode> getAllNodes(NetworkModel activeModel) {
        List<NetworkNode> nodes = new ArrayList<>();
        if (activeModel == null || activeModel.getRooms() == null) {
            return nodes;
        }
        for (Room room : activeModel.getRooms()) {
            if (room.getNodes() != null) {
                nodes.addAll(room.getNodes());
            }
        }
        return nodes;
    }

    //Finds the topmost node under the given mouse coordinates
    private NetworkNode findNodeAt(int mouseX, int mouseY) {
        List<NetworkNode> nodes = getAllNodes(getActiveModel());
        
        //Iterate backwards so the node drawn on top is picked first
        for (int i = nodes.size() - 1; i >= 0; i--) {
            NetworkNode node = nodes.get(i);
            if (node.pos == null) {
                continue;
            }
            int dx = mouseX - node.pos.x;
            int dy = mouseY - node.pos.y;
            if (dx * dx + dy * dy <= NODE_RADIUS * NODE_RADIUS) {
                return node;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        //Smooth edges for lines, shapes, text, and scaled icons
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        NetworkModel activeModel = getActiveModel();
        if (activeModel == null) {
            g2d.setColor(Color.GRAY);
            g2d.drawString("Create a New Model or Load one from File!", 20, 30);
            return;
        }

        List<NetworkNode> allNodes = getAllNodes(activeModel);
        if (allNodes.isEmpty()) {
            g2d.setColor(Color.GRAY);
            g2d.drawString("Add a Room and some Devices to start building the network.", 20, 30);
            return;
        }

        //Draw connection lines first so they appear behind the device icons
        drawConnections(g2d, allNodes);

        //Draw traveling message packets along the connection lines
        drawPackets(g2d, allNodes);

        //Draw devices (icons or fallback shapes) and their labels
        for (Room room : activeModel.getRooms()) {
            boolean isSelectedRoom = room.equals(controller.getSelectedRoom());
            for (NetworkNode node : room.getNodes()) {
                if (node.pos != null) {
                    drawNode(g2d, node, room.getName(), isSelectedRoom);
                }
            }
        }
    }

    private void drawConnections(Graphics2D g2d, List<NetworkNode> allNodes) {
        Set<NetworkNode> visited = new HashSet<>();
        g2d.setStroke(new BasicStroke(2.0f));

        for (NetworkNode node : allNodes) {
            if (node.pos == null || node.getConnections() == null) {
                continue;
            }
            for (NetworkNode neighbor : node.getConnections()) {
                //Draw each bidirectional edge only once
                if (neighbor.pos != null && !visited.contains(neighbor)) {
                    boolean highlighted = node.equals(controller.getSelectedNode())
                            || neighbor.equals(controller.getSelectedNode());
                    g2d.setColor(highlighted ? new Color(52, 120, 246) : new Color(160, 160, 160));
                    g2d.drawLine(node.pos.x, node.pos.y, neighbor.pos.x, neighbor.pos.y);
                }
            }
            visited.add(node);
        }
    }

    //Draws each active red dot interpolated along the line between from and to
    private void drawPackets(Graphics2D g2d, List<NetworkNode> allNodes) {
        if (activePackets.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (PacketAnimation packet : activePackets) {
            if (!allNodes.contains(packet.from) || !allNodes.contains(packet.to)) {
                continue;
            }
            double progress = packet.getProgress(now);
            int x = (int) Math.round(packet.from.pos.x + (packet.to.pos.x - packet.from.pos.x) * progress);
            int y = (int) Math.round(packet.from.pos.y + (packet.to.pos.y - packet.from.pos.y) * progress);

            g2d.setColor(new Color(235, 50, 50, 80));
            g2d.fillOval(x - 10, y - 10, 20, 20);

            g2d.setColor(new Color(220, 38, 38));
            g2d.fillOval(x - 6, y - 6, 12, 12);
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval(x - 6, y - 6, 12, 12);
        }
    }

    private void drawNode(Graphics2D g2d, NetworkNode node, String roomName, boolean isSelectedRoom) {
        int cx = node.pos.x;
        int cy = node.pos.y;
        int topLeftX = cx - NODE_RADIUS;
        int topLeftY = cy - NODE_RADIUS;

        boolean isSelected = node.equals(controller.getSelectedNode());

        //Highlight ring for the selected node
        if (isSelected) {
            g2d.setColor(new Color(52, 120, 246, 50));
            g2d.fillOval(topLeftX - 6, topLeftY - 6, NODE_SIZE + 12, NODE_SIZE + 12);
            g2d.setColor(new Color(52, 120, 246));
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawOval(topLeftX - 6, topLeftY - 6, NODE_SIZE + 12, NODE_SIZE + 12);
        } else if (isSelectedRoom) {
            g2d.setColor(new Color(46, 160, 67, 120));
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval(topLeftX - 4, topLeftY - 4, NODE_SIZE + 8, NODE_SIZE + 8);
        }

        BufferedImage icon = getIconForNode(node);
        if (icon != null) {
            g2d.drawImage(icon, topLeftX, topLeftY, NODE_SIZE, NODE_SIZE, null);
        } else {
            drawFallbackShape(g2d, node, topLeftX, topLeftY, cx, cy);
        }
        drawStatusDot(g2d, node, topLeftX, topLeftY);
        drawNodeLabels(g2d, node, roomName, cx, topLeftY + NODE_SIZE + 14);
    }

    //drawing the status dots with pusling if its green
    private void drawStatusDot(Graphics2D g2d, NetworkNode node, int topLeftX, int topLeftY) {
        int dotSize = 10;
        int cx = topLeftX + NODE_SIZE - 4;
        int cy = topLeftY + 4;

        if (node.status()) {
            double pulse = (Math.sin(System.currentTimeMillis() / 350.0) + 1.0) / 2.0;

            int glowSize = (int) (dotSize + 4 + pulse * 6);
            int glowAlpha = (int) (40 + pulse * 110);
            g2d.setColor(new Color(34, 197, 94, glowAlpha));
            g2d.fillOval(cx - glowSize / 2, cy - glowSize / 2, glowSize, glowSize);

            g2d.setColor(new Color(34, 197, 94));
        } else {
            g2d.setColor(new Color(220, 38, 38));
        }

        g2d.fillOval(cx - dotSize / 2, cy - dotSize / 2, dotSize, dotSize);

        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(cx - dotSize / 2, cy - dotSize / 2, dotSize, dotSize);
    }

    private BufferedImage getIconForNode(NetworkNode node) {
        if (node.isServer()) {
            return serverIcon;
        }
        if (node.isClient()) {
            return clientIcon;
        }
        if (node.isClever()) {
            return cleverIcon;
        }
        return null;
    }

    private void drawFallbackShape(Graphics2D g2d, NetworkNode node, int x, int y, int cx, int cy) {
        Color fill;
        String letter;
        if (node.isServer()) {
            fill = new Color(66, 133, 244);
            letter = "S";
        } else if (node.isClient()) {
            fill = new Color(52, 168, 83);
            letter = "C";
        } else {
            fill = new Color(251, 188, 5);
            letter = "D";
        }

        g2d.setColor(fill);
        g2d.fillOval(x, y, NODE_SIZE, NODE_SIZE);
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(x, y, NODE_SIZE, NODE_SIZE);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(letter, cx - fm.stringWidth(letter) / 2, cy + fm.getAscent() / 2 - 2);
    }

    private void drawNodeLabels(Graphics2D g2d, NetworkNode node, String roomName, int centerX, int startY) {
        // Device name
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fmName = g2d.getFontMetrics();
        String name = node.getName();
        g2d.drawString(name, centerX - fmName.stringWidth(name) / 2, startY);

        // IP address and room name
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics fmSub = g2d.getFontMetrics();
        String sub = node.getIp() + " (" + roomName + ")";
        g2d.drawString(sub, centerX - fmSub.stringWidth(sub) / 2, startY + 13);
    }
}