package nodes;

import java.util.HashSet;
import java.util.Set;
import java.util.List;

public class Room {
    //The name of the romm
    private String name;
    // We will keep the nodes in this Set
    private Set<NetworkNode> nodes;
    public Room(String n){
        nodes = new HashSet<>();
        this.name = n;
    }
    public void addServer(NetworkNode n){
        nodes.add(n);
    }
    public void addClientOrClever(NetworkNode n, List<ServerNode> servers){
        nodes.add(n);
        if(n.isClever()){
            CleverNode clever = (CleverNode) n;
            for(ServerNode s : servers)
                clever.connect(s);
        }
        else if(n.isClient()){
            ClientNode client = (ClientNode) n;
            for(ServerNode s : servers)
                client.connect(s);
        }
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
    public final Boolean containsServer(){
        for(NetworkNode n : nodes){
            if(n.isServer()) return true;
        }
        return false;
    }
    public NetworkNode findNode(String str){
        for(NetworkNode nn : nodes){
            if(nn.getIp().equals(str)) return nn;
        }
        return null;
    }
    public void deleteNodes(){
        for(NetworkNode nm : nodes) nm.delete();
    }
}
