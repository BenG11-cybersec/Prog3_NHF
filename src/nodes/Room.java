package nodes;

import java.util.HashSet;
import java.util.Set;

public class Room {
    // We will keep the nodes in this Set
    private Set<NetworkNode> nodes;
    public Room(){
        nodes = new HashSet<>();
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
}
