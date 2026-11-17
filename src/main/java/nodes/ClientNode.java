package nodes;
import support.*;
import support.Package;

import java.util.List;

import exceptions.*;
import protocols.Protocol;

public class ClientNode extends NetworkNode {
    String lastmessage;
    List<Protocol> protocols;
    public ClientNode(String n, String i, Position p, List<Protocol> pr){
        super(n,i,p);
        lastmessage = "";
        protocols = pr;
    }
    public void connect(ServerNode server){
        server.connect(this);
    }

    public void disconnect(ServerNode server){
        server.disconnect(this);
    }
    @Override
    public boolean isClient(){
        return true;
    }
    public void protocolpack(String m, String w, String s, Protocol pr){
        NetworkNode res = null;
        if(!protocols.contains(pr)){
            throw new InvalidProtocol("You have given invalid protocol which ip: " + ip + ", can't do!");
        }
        //Find the goal device
        if(!pr.isMQTT()){
            for(NetworkNode n : connections){
                if(n.getIp().equals(w)){
                    res = n;
                }
            }
            if(res == null) throw new NetworkNodeNotExists("Wrong goal address");
        }
        String encodedmessage = res.cipher.encode(m);
        Package p = pr.pack(encodedmessage,w,s);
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
    public void get(Package p) throws UnAuthorizedNode {
        //Decode the message
        String mess = cipher.decode(p.message,privatekey);
        lastmessage = mess;

    }

}
