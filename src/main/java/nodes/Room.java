package nodes;

import java.util.HashSet;
import java.util.Set;

public class Room {
    //The name of the romm
    private String name;
    // We will keep the nodes in this Set
    private Set<NetworkNode> nodes;
    public Room(String n){
        nodes = new HashSet<>();
        this.name = n;
    }
    public void addNode(NetworkNode n){
        nodes.add(n);
    }
    public void removeNode(NetworkNode n){
        nodes.remove(n);
    }
    // The room checks wheteher it has a node that has the given ip or not
    public boolean IPcheck(String ip){
        for(NetworkNode n : nodes){
            if(n.getIp().equals(ip)) return true;
        }
        return false;
    }
    public String getName(){
        return name;
    }
    public Set<NetworkNode> getNodes(){
        return nodes;
    }

    @Override
    public String toString() {
        return name;
    }
    public final int treeID(){
        return 1;
    }
}
