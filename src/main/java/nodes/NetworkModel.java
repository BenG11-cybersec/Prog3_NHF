package nodes;

import java.util.ArrayList;
import java.util.List;

public class NetworkModel {
    //This will be the name of the model
    private final String name;
    private List<Room> rooms;
    public NetworkModel(String n){
        this.name = n;
        rooms = new ArrayList<>();
    }
    public void addRoom(Room room){
        rooms.add(room);
    }
    public void removeRoom(Room room){
        rooms.remove(room);    
    }
    public String getName(){
        return name;
    }
    public void modelSave(String filename){
        
    }
}
