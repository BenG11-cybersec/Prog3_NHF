package nodes;
import support.*;
import support.Package;
import exceptions.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ServerNode extends NetworkNode{
    private int capacity;
    private Map<String, Set<NetworkNode>> broker;
    public ServerNode(String n, String i, Position p, int c){
        super(n,i,p);
        capacity = c;
        broker = new HashMap<>();
    }
    public ServerNode(String n, String i, Position p){
        super(n,i,p);
        capacity = 5;
        broker = new HashMap<>();
    }
    @Override 
    public boolean isServer(){
        return true;
    }
    public void connect(NetworkNode node){
        if (connections.contains(node)){
            return;
        }
        if (capacity <= connections.size()){
            throw new IllegalStateException("Server capacity reached");
        }
        addConnection(node);
    }

    public void disconnect(NetworkNode node){
        removeConnection(node);
    }

    @Override
    public void send(Package p){
        String goalip = p.where;
        //Checks whether the goal device is connected to this server
        //if its connected then it send the packet, but if its not 
        //connected it throws NetworkNodeNotExists exception
        if(p.protocol.isMQTT()){
            String topic = p.where;
            if(broker.containsKey(topic)){
                for(NetworkNode node : broker.get(topic)){
                    node.get(p);
                }
            }
            else{
                throw new TopicDoesNotExists("The given topic(" + topic + ") does not exists");
            }
            return;
        }
    
        for(NetworkNode n : connections){
            if(n.getIp().equals(goalip)){
                n.get(p);
                return;
            }
        }
        
        throw new NetworkNodeNotExists("This Device with ip address: " + goalip + " is not connected to this server with ip: " + ip);
    }
    @Override
    public void get(Package p){
        //Checks whether the right Server received it
        if(p.server.equals(ip)){

            send(p);
        }
        else{
            throw new NetworkNodeNotExists("IP conflict, MESSAGE STOPPED, this server: " + ip + ", routing/goal server: " + p.server);
        }
    }  
    public void suscribes(String topic, NetworkNode n){
        if(!connections.contains(n)) throw new NetworkNodeNotExists("The device(ip:" + n.getIp() + ") subscribing topic not connected to this server(ip: " + ip + ")");
        broker.computeIfAbsent(topic, key -> new HashSet<>()).add(n);
    }
}
