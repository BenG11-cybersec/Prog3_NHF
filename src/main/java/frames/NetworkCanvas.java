package frames;

import javax.swing.*;
import java.awt.*;
import nodes.NetworkModel;

public class NetworkCanvas extends JPanel {
    
    private NetworkModel model;
    private NetworkController controller;

    public NetworkCanvas(NetworkController ctr) {
        this.controller = ctr;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    }

    //Contorller use this when we have a new network model
    public void setModel(NetworkModel model) {
        this.model = model;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

          if (model == null) {
            g2d.setColor(Color.GRAY);
            g2d.drawString("Create a New Model or Load one from File!", 20, 30);
            return;
        }

        // TODO: Itt fogunk később végigiterálni a model.getRooms() és getNodes() listákon,
        // hogy kirajzoljuk a csatlakozási vonalakat (g2d.drawLine) és az eszközöket (g2d.fillOval).
    }
}