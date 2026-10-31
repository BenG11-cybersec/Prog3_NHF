package nodes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import support.Package;
import support.*;
import exceptions.*;

public abstract class NetworkNode {
    private String name; // The name of the NetworkNode
    protected String ip; // IP address of the node
    public Position pos; // the position on the frame
    private boolean on_off; //Is the node Online or Offline
    protected Set<NetworkNode> connections; //This is where we store the nodes connected with it
    public Cipher cipher;
    protected String private_key;

    public NetworkNode(String n, String i, Position p){
        name = n;
        ip = i;
        pos = p;
        on_off = false;
        String str = UUID.randomUUID().toString();
        cipher = new Cipher(str);
        private_key = str;
        connections = new HashSet<>();
    }

    //this method is called when one Node gets connected with another
    //and it not only ads the calling Node but adds itself to that 
    //Node's connections
    public void connect(NetworkNode n){
        if(!connections.contains(n)){
            connections.add(n);
            n.connect(this);
        }
    }
    public void disconnect(NetworkNode n){
        if(!connections.contains(n)){
            connections.remove(n);
            n.disconnect(this);
        }
    }
    
    public abstract void send(Package p);
    public abstract void get(Package p);
    public void activate(){
        on_off = true;
    }
    public void deactivate(){
        on_off = false;
    }
    public boolean status(){
        return on_off;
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
