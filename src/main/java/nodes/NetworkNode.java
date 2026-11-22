package nodes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import support.Cipher;

import support.Package;
import support.Position;

public abstract class NetworkNode {
    private String name; // The name of the NetworkNode
    protected String ip; // IP address of the node
    public Position pos; // the position on the frame
    private boolean onoff; //Is the node Online or Offline
    protected transient Set<NetworkNode> connections; //This is where we store the nodes connected with it
    public Cipher cipher;
    protected String privatekey;
    protected String nodeType = this.getClass().getSimpleName();
    protected Set<String> connectedIps = new HashSet<>();

    protected NetworkNode(String n, String i, Position p){
        name = n;
        ip = i;
        pos = p;
        onoff = false;
        String str = UUID.randomUUID().toString();
        cipher = new Cipher(str);
        privatekey = str;
        connections = new HashSet<>();
    }

    // Before save we get all the connected srvers ip
    public void prepareForSave() {
        connectedIps.clear();
        for (NetworkNode n : connections) {
            connectedIps.add(n.getIp());
        }
    }

    // We need to inicialize this since Gson does not do that
    public void initAfterLoad() {
        this.connections = new HashSet<>();
        if (this.connectedIps == null) {
            this.connectedIps = new HashSet<>();
        }
    }
    
    public Set<String> getConnectedIps() {
        return connectedIps;
    }

    //this method is called when one Node gets connected with another
    //and it not only ads the calling Node but adds itself to that 
    //Node's connections
    protected final void addConnection(NetworkNode other){
        if (connections.add(other)) {
            other.connections.add(this);
        }
    }
    //This method removes the given Node from its connections
    protected final void removeConnection(NetworkNode other){
        if (connections.remove(other)) {
            other.connections.remove(this);
        }
    }
    //This method is called when a NetworkNode gets deleted, so first we have to delete 
    //all its connections
    public void delete(){
        for(NetworkNode n : new HashSet<>(connections)){
            if(n.isServer()){
                ServerNode sn = (ServerNode) n;
                sn.unsuscribe(this);
            }
            removeConnection(n);
        }
    }
    @Override
    public String toString(){
        return name + " (" + ip + ")";
    }
    public abstract String send(Package p);
    public abstract String get(Package p);
    public void activate(){
        onoff = true;
    }
    public void deactivate(){
        onoff = false;
    }
    public boolean status(){
        return onoff;
    }
    public String getIp(){
        return ip;
    }
    public String getName(){
        return name;
    }
    public Set<NetworkNode> getConnections(){
        return connections;
    }
    public boolean isServer(){
        return false;
    }
    public boolean isClient(){
        return false;
    }
    public boolean isClever(){
        return false;
    }

}
