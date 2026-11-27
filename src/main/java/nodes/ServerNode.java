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
    private transient Map<String, Set<NetworkNode>> broker;
    private Map<String, Set<String>> savedBrokerIps = new HashMap<>();
    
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

    //The GSON cannot directly save the broker variable as of the circular reference, therefore we only save
    //ips for the NetworkNodes in savedBrokerIps
    @Override
    public void prepareForSave() {
        super.prepareForSave();
        savedBrokerIps.clear();
        for (Map.Entry<String, Set<NetworkNode>> entry : broker.entrySet()) {
            Set<String> ips = new HashSet<>();
            for (NetworkNode n : entry.getValue()) {
                ips.add(n.getIp());
            }
            savedBrokerIps.put(entry.getKey(), ips);
        }
    }

    //We initalize the broker variable after load from file and savedBrokerIps if that was empty when saving
    @Override
    public void initAfterLoad() {
        super.initAfterLoad();
        this.broker = new HashMap<>();
        if (this.savedBrokerIps == null) {
            this.savedBrokerIps = new HashMap<>();
        }
    }

    public Map<String, Set<String>> getSavedBrokerIps() {
        return savedBrokerIps;
    }

    @Override 
    public boolean isServer(){
        return true;
    }
    //This method will be called from Clever- or ClientNode connect method
    public void connect(NetworkNode node){
        if (connections.contains(node)){
            return;
        }
        if (capacity <= connections.size()){
            throw new IllegalStateException("Server capacity reached at server ip: " + ip);
        }
        addConnection(node);
    }

    //This method will be called from Clever- or ClientNode disconnect method
    public void disconnect(NetworkNode node){
        removeConnection(node);
    }

    //This frowards the packet to the goal ip or the goal topic or signs if it doesn't connected to those
    @Override
    public String send(Package p){
        //Checks whether the goal device is connected to this server
        //if its connected then it send the packet, but if its not 
        //connected it throws NetworkNodeNotExists exception
        if(p.protocol.isMQTT()){
            String topic = p.where;
            String str = "";
            if(broker.containsKey(topic)){
                for(NetworkNode node : broker.get(topic)){
                    str += node.get(p);
                }
            }
            else{
                throw new TopicDoesNotExists("The given topic(" + topic + ") does not exists");
            }
            return "ServerNode(ip: " + ip +") sent the message(" + p.message +") to topic: " + topic +"\n" + str;
        }
        String goalip = p.where;
        for(NetworkNode n : connections){
            if(n.getIp().equals(goalip)){
                String str = n.get(p);
                String s = "";
                if(n.isClever()){
                    s = "CleverNode";
                }else{s = "ClientNode";}
                return "ServerNode(ip: " + ip +") got then sent the message(" + p.message +") to "+ s +"(ip: "+ goalip + ")\n" + str;
            }
        }
        
        throw new NetworkNodeNotExists("This Device with ip address: " + goalip + " is not connected to this server with ip: " + ip);
    }

    //This method gets the packets from other Nodes ad forwards it to the send function
    @Override
    public String get(Package p){
        String str = "";
        //Checks whether the right Server received it
        if(p.server.equals(ip)){

            str = send(p);
        }
        else{
            throw new NetworkNodeNotExists("IP conflict, MESSAGE STOPPED, this server: " + ip + ", routing/goal server: " + p.server);
        }
        return str;
    }  
    //A ClientNode/CleverNode can suscribe to a topic
    public void suscribes(String topic, NetworkNode n){
        if(!connections.contains(n)) throw new NetworkNodeNotExists("The device(ip:" + n.getIp() + ") subscribing topic not connected to this server(ip: " + ip + ")");
        broker.computeIfAbsent(topic, key -> new HashSet<>()).add(n);
    }
    //Find a Node from the servers connection table
    public NetworkNode find(String ip){
       for(NetworkNode n : connections){
        if(n.getIp().equals(ip)) return n;
       }
       return null;
    }
    public Set<String> getTopics(){
        return broker.keySet();
    }
    public void unsuscribe(NetworkNode n){
        for(Map.Entry<String, Set<NetworkNode>> entry : broker.entrySet()){
            if(entry.getValue().contains(n)) entry.getValue().remove(n);
        }
        broker.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }
    public Map<String, Set<NetworkNode>> getBroker(){
        return broker;
    }
    public void removeFromBroker(NetworkNode nn){
        for(Map.Entry<String, Set<NetworkNode>> entry : broker.entrySet()){
            if(entry.getValue().contains(nn)){
                entry.getValue().remove(nn);
            }
        }
    }
    public int getCapacity(){
        return capacity;
    }
    public int getUsed(){
        return connections.size();
    }
}
