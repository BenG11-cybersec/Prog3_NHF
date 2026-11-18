package frames;

import javax.swing.tree.DefaultTreeModel;
import nodes.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    public void addDeviceToSelectedRoom(NetworkNode node) {
        if (selectedRoom == null) {
            throw new IllegalStateException("No room selected");
        }
        if (selectedRoom.IPcheck(node.getIp())) {
            throw new IllegalArgumentException("This ip is already in use. Try a new one!");
        }
        selectedRoom.addNode(node);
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
                    ActionTreeNode deviceNode = new ActionTreeNode(device.getName() + " (" + device.getIp() + ")", () -> {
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
}