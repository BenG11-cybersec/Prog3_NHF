package nodes;

import exceptions.NetworkNodeNotExists;
import protocols.Protocol;
import support.Package;
import support.Position;

public class CleverNode extends NetworkNode{
    String state;
    Protocol protocol;
    public CleverNode(String n, String i, Position p, Protocol pr){
        super(n,i,p);
        state = "";
        protocol = pr;
    }
    public void connect(ServerNode server){
        server.connect(this);
    }

    public void disconnect(ServerNode server){
        server.disconnect(this);
    }
    @Override
    public boolean isClever(){
        return true;
    }
    public void protocolpack(String m, String w, String s){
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
        send(p);
    }
    @Override
    public void send(Package p){
        for(NetworkNode n : connections){
            if(n.getIp().equals(p.server)){
                n.get(p);
                return;
            }
        }
        throw new NetworkNodeNotExists("The connecting server not connceted to this(ip: " + ip + ") device");
    }
    public void get(Package p){
        if(!p.protocol.isMQTT()) state = cipher.decode(p.message, privatekey);
        else state = p.message;
    }
}
