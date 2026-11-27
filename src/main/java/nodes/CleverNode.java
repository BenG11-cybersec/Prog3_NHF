package nodes;

import exceptions.NetworkNodeNotExists;
import protocols.Protocol;
import support.Package;
import support.Position;

public class CleverNode extends NetworkNode{
    public String state;
    public Protocol protocol;
    public CleverNode(String n, String i, Position p, Protocol pr){
        super(n,i,p);
        state = "";
        protocol = pr;
    }
    //The connectings to a server will be initiate through this method
    public void connect(ServerNode server){
        server.connect(this);
    }

    //The disconnections will initiate from here
    public void disconnect(ServerNode server){
        server.disconnect(this);
    }
    //With this we can check that even we have a NetworkModel object that in reality we have a CleverNode
    @Override
    public boolean isClever(){
        return true;
    }
    //This method packs the messages started from this node in the desired way
    public String protocolpack(String m, String w, String s){
        NetworkNode res = null;
        //Find the goal device
        if(!protocol.isMQTT()){
            // First we have to find the connecting server(connser), as CleverNode 
            // only contains servers in connecions variable
            NetworkNode connser = null;
            for(NetworkNode n : connections){
                if(n.getIp().equals(s)){
                    connser = n;
                }
            }
            if(connser == null) throw new NetworkNodeNotExists("Wrong server address");
            //Then we try to find the goal Node in servers connections
            res = ((ServerNode) connser).find(w);
            if(res == null) throw new NetworkNodeNotExists("Wrong goal address");
            m = res.cipher.encode(m);
        }
        
        Package p = protocol.pack(m,w,s);
        return "Packed the message ready for sending!\n" + send(p);
    }
    //This method will send the packet made by the prevoius method to the choosen ServerNode
    @Override
    public String send(Package p){
        for(NetworkNode n : connections){
            if(n.getIp().equals(p.server)){
                String str = n.get(p);
                return "CleverNode(ip: " + ip + ") sent the message(" + p.message + " to ServerNode\n" + str;
            }
        }
        throw new NetworkNodeNotExists("The connecting server not connceted to this(ip: " + ip + ") device");
    }
    
    //This method receives the packets
    public String get(Package p){
        if(!p.protocol.isMQTT()) state = cipher.decode(p.message, privatekey);
        else state = p.message;
        return "CleverNode(ip: " + ip + ") got the message(" + state + ") from ServerNode(ip: " + p.server + ")\n";
    }
}
