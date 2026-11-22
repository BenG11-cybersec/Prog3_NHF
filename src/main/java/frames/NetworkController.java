package frames;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.tree.DefaultTreeModel;
import nodes.*;
import protocols.Protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NetworkController {
    private List<NetworkModel> models;
    private NetworkModel currentModel;
    private Room selectedRoom;
    private NetworkNode selectedNode;

    public NetworkController() {
        this.models = new ArrayList<>();
    }

    public void createNewModel(String modelName) {
        this.currentModel = new NetworkModel(modelName);
        models.add(currentModel);
        this.selectedRoom = null;
        this.selectedNode = null;
    }

    public void addRoom(String roomName) {
        if (currentModel == null) {
            throw new IllegalStateException("First create a new model!");
        }
        Room newRoom = new Room(roomName);
        currentModel.addRoom(newRoom);
        this.selectedRoom = newRoom;
        this.selectedNode = null;
    }

    public void addServer(ServerNode node) {
        if (selectedRoom == null) {
            throw new IllegalStateException("No room selected");
        }
        if (currentModel.Ipcheck(node.getIp())) {
            throw new IllegalArgumentException("This ip is already in use. Try a new one!");
        }
        selectedRoom.addServer(node);
        this.selectedNode = node;
    }

    public void addClientOrClever(NetworkNode node, List<ServerNode> server) {
        if (selectedRoom == null) {
            throw new IllegalStateException("No room selected");
        }
        if (currentModel.Ipcheck(node.getIp())) {
            throw new IllegalArgumentException("This ip is already in use. Try a new one!");
        }
        selectedRoom.addClientOrClever(node, server);
        this.selectedNode = node;
    }

    public void saveModels(String filename) throws IOException {
        NetworkModel.saveAll(this.models, filename);
    }

    public void loadModels(String filename) throws IOException {
        this.models = NetworkModel.loadAll(filename);
        this.currentModel = models.isEmpty() ? null : models.iterator().next();
        this.selectedRoom = null;
        this.selectedNode = null;
    }

    public String sendClient(String mess, String to, String ser, JFrame frame){
        CleverNode cl =  (CleverNode) this.selectedNode;
        NetworkNode nn = this.selectedRoom.findNode(to);
        if(nn != null && !nn.status()){
            JOptionPane.showMessageDialog(frame, "Can't send message to this ClientNode(ip: " + nn.getIp() + ") is Offline", "Offline Device", JOptionPane.WARNING_MESSAGE);
            return "Fault, this ClientNode(ip: " + nn.getIp() + ") is Offline";
        }
        NetworkNode nn2 = this.selectedRoom.findNode(ser);
        if(nn2 != null && !nn2.status()){
            JOptionPane.showMessageDialog(frame, "Can't send message to this server(ip: " + nn2.getIp() + ")is Offline", "Offline Device", JOptionPane.WARNING_MESSAGE);
            return "Fault, this ServerNode(ip: " + nn2.getIp() + ") is Offline";
        }
        if(nn == null){
            ServerNode sn = (ServerNode) nn2;
            Map<String, Set<NetworkNode>> broker = sn.getBroker();
            Set<NetworkNode> nodes = broker.get(to);
            String res = "Fault, this(these) ip(s) are offline: ";
            Boolean isFault = false;
            for(NetworkNode n : nodes){
                if(!n.status()){
                    isFault = true;
                    res += n.getIp() + ", ";
                }
            }
            if(isFault){
                JOptionPane.showMessageDialog(frame, res, "Offline Device", JOptionPane.WARNING_MESSAGE);
                return res;
            }

        }
        return cl.protocolpack(mess,to,ser);
    }

    public String sendClever(String mess, String to, String ser, Protocol pr, JFrame frame){
        ClientNode cl =  (ClientNode) this.selectedNode;
        NetworkNode nn = this.selectedRoom.findNode(to);
        if(nn != null && !nn.status()){
            JOptionPane.showMessageDialog(frame, "Can't send message to this CleverNode(ip: " + nn.getIp() + ") as this is Offline", "Offline Device", JOptionPane.WARNING_MESSAGE);
            return "Fault, this CleverNode(ip: " + nn.getIp() + ") is Offline";
        }
        NetworkNode nn2 = this.selectedRoom.findNode(ser);
        if(nn2 != null && !nn2.status()){
            JOptionPane.showMessageDialog(frame, "Can't send message to this server(ip: " + nn2.getIp() + ")is Offline", "Offline Device", JOptionPane.WARNING_MESSAGE);
            return "Fault, this ServerNode(ip: " + nn2.getIp() + ") is Offline";
        }
        if(nn == null){
            ServerNode sn = (ServerNode) nn2;
            Map<String, Set<NetworkNode>> broker = sn.getBroker();
            Set<NetworkNode> nodes = broker.get(to);
            String res = "Fault, this(these) ip(s) are offline: ";
            Boolean isFault = false;
            for(NetworkNode n : nodes){
                if(!n.status()){
                    isFault = true;
                    res += n.getIp() + ", ";
                }
            }
            if(isFault){
                JOptionPane.showMessageDialog(frame, res, "Offline Device", JOptionPane.WARNING_MESSAGE);
                return res;
            }

        }
        return cl.protocolpack(mess,to,ser, pr);
    }

    private String formatProtocols(NetworkNode device){
    if (device.isClever()) {
        CleverNode clever = (CleverNode) device;
        return clever.protocol != null ? clever.protocol.name : "None";
    }
    if (device.isClient()) {
        ClientNode client = (ClientNode) device;
        if (client.getProtocols() == null || client.getProtocols().isEmpty()) {
            return "None";
        }
        return client.getProtocols().stream()
                .map(p -> p.name)
                .toList()
                .toString();
    }
    return "";
}

    public DefaultTreeModel buildTreeModel() {
        ActionTreeNode root = new ActionTreeNode("Projects", null);
        if(models == null) return new DefaultTreeModel(root);
        for (NetworkModel model : models) {
            ActionTreeNode modelNode = new ActionTreeNode(model.getName(), () -> {
                this.currentModel = model;
                this.selectedRoom = null;
                this.selectedNode = null;
            });

            for (Room room : model.getRooms()) {
                ActionTreeNode roomNode = new ActionTreeNode(room.getName(), () -> {
                    this.currentModel = model;
                    this.selectedRoom = room;
                    this.selectedNode = null;
                });

                for (NetworkNode device : room.getNodes()) {
                    String protoInfo = formatProtocols(device);
                    String label = device.getName() + " (" + device.getIp() + ")"
                        + (protoInfo.isEmpty() ? "" : " [" + protoInfo.substring(1,protoInfo.length()-1) + "]");
                    
                    ActionTreeNode deviceNode = new ActionTreeNode(label, () ->{
                        this.currentModel = model;
                        this.selectedRoom = room;
                        this.selectedNode = device;
                    });
                    roomNode.add(deviceNode);
                }
                modelNode.add(roomNode);
            }
            root.add(modelNode);
        }
        return new DefaultTreeModel(root);
    }

    public NetworkModel getCurrentModel(){ 
        return currentModel; 
    }
    public Room getSelectedRoom(){ 
        return selectedRoom; 
    }
    public NetworkNode getSelectedNode(){ 
        return selectedNode; 
    }
    public void setSelectedNode(NetworkNode node){ 
        this.selectedNode = node;
        for(NetworkModel nd : models){
            for(Room room : nd.getRooms()){
                if(room.getNodes().contains(node)){
                    this.selectedRoom = room;
                    this.currentModel = nd;
                    return;
                }
            }
        } 
    }
    // Sets the new selcetedRoom and also the changes the current model where the room is
    public void setSelectedRoom(Room room){ 
        this.selectedRoom = room;
        this.selectedNode = null;
        for(NetworkModel nd : models){
            if(nd.getRooms().contains(room)){
                this.currentModel = nd;
                return;
            }
        } 
    }
    public void setCurrentModel(NetworkModel nd){ 
        this.currentModel = nd; 
        this.selectedRoom = null;
        this.selectedNode = null;
    }
    public Boolean removeModel(){
        if(currentModel == null) return false;
        models.remove(currentModel);
        currentModel = null;
        selectedRoom = null;
        selectedNode = null;
        return true;
    }
    public Boolean removeRoom(){
        if(selectedRoom == null) return false;
        for(NetworkModel nm : models){
            if(nm.getRooms().contains(selectedRoom)){
                selectedRoom.deleteNodes();
                nm.getRooms().remove(selectedRoom);
                selectedRoom = null;
                selectedNode = null;
                return true;
            }
        }
        return false;
    }
    public Boolean removeDevice(JFrame frame){
        if(selectedNode == null) return false;
        for(NetworkModel nm : models){
            for(Room room : nm.getRooms()){
                if(room.getNodes().contains(selectedNode)){
                    if(selectedNode.isServer()){
                        Boolean moreserver = false;
                        for(NetworkNode nn : room.getNodes()){
                            if(nn.isServer() && !nn.equals(selectedNode)) moreserver = true;
                        }
                        if(!moreserver){
                            JOptionPane.showMessageDialog(frame, "Cannot delete the last server of the room!", "No Server Would Left In Room", JOptionPane.WARNING_MESSAGE);
                            return false;
                        }
                    }
                    selectedNode.delete();
                    room.getNodes().remove(selectedNode);
                    selectedNode = null;
                    return true;
                }
            }
        }
        return false;
    }
    public List<NetworkModel> getModels(){
        return models;
    }
}