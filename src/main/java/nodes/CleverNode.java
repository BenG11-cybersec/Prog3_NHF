package nodes;

import support.*;
import support.Package;
import exceptions.*;
import protocols.Protocol;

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
        if()
            for(NetworkNode n : connections){
                if(n.getIp().equals(w)){
                    res = n;
                }
            }
        if(res == null) throw new NetworkNodeNotExists("Wrong goal address");
        String encodedmessage = res.cipher.encode(m);
        Package p = protocol.pack(encodedmessage,w,s);
        send(p);
    }
    @Override
    public void send(Package p){
        for(NetworkNode n : connections){
            if(n.getIp().equals(p.server)){
                n.get(p);
            }
        }
        throw new NetworkNodeNotExists("The connecting server not connceted to this(ip: " + ip + ") device");
    }
    public void get(Package p){
        String mess = cipher.decode(p.message, privatekey);
        state = mess;
    }
}
