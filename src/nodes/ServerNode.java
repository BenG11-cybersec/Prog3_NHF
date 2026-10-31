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
    @Override
    public void connect(NetworkNode n){
        if(capacity <= connections.size()){
            throw new IllegalStateException("Server capacity reached");
        }
        if(!connections.contains(n)){
            connections.add(n);
            n.connect(this);
        }
    }
    @Override
    public void send(Package p){
        String goal_ip = p.where;
        //Checks whether the gola device is connected to this server
        //if its connected then it send the packet, but if its not 
        //connected it throws NetworkNodeNotExists exception
        boolean subscribed = false;
        for(NetworkNode n : connections){
            if(n.getIp().equals(goal_ip)){
                //also check that is it subscribed to
                if(p.protocol.isMQTT()){
                    for(HashMap.Entry<String, Set<NetworkNode>> entry : broker.entrySet()){
                        if(entry.getKey().equals(p.where) && entry.getValue().contains(n)){
                            subscribed = true;
                            break;
                        }
                    }
                    if(subscribed){
                        n.get(p);
                        break;
                    }
                }
                else{
                    n.get(p);
                    break;
                }
            }
        }
        throw new NetworkNodeNotExists("This Device with ip address: " + goal_ip + " is not connected to this server with ip: " + ip);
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
