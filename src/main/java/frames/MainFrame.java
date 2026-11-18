package frames;

import java.awt.*;
import javax.swing.*;
import nodes.*; // A te modelled

public class MainFrame extends JFrame {
    
    // Visual Components
    private JMenuItem menuNew, menuSave, menuLoad;
    private JButton btnAddRoom, btnAddDevice, btnSendMsg;
    private JTree projectTree;
    private NetworkCanvas canvas; // A saját rajzvásznunk
    private JTextArea logArea;

    public MainFrame() {
        super("Clever Home");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Egy hálózati szimulátornak kell a hely, 500x200 nagyon kicsi lenne
        setSize(1000, 700); 
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null); // Középre teszi az ablakot a képernyőn
        
        initComponents();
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
        canvas = new NetworkCanvas();
        add(canvas, BorderLayout.CENTER);

        // 4. ALSÓ SÁV (Dél): Szimulációs Napló
        logArea = new JTextArea(6, 20); // 6 soros napló
        logArea.setEditable(false); // A user ne tudjon beleírni
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12)); // Profi "terminálos" betűtípus
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Simulation log and events"));
        add(logScroll, BorderLayout.SOUTH);
    }

    // --- SEGÉDMETÓDUSOK A CONTROLLERNEK ---

    // Ezzel a Controller tud üzenetet küldeni a lenti naplóba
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