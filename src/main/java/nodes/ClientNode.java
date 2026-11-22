package nodes;

import java.util.List;

import exceptions.InvalidProtocol;
import exceptions.NetworkNodeNotExists;
import exceptions.UnAuthorizedNode;
import protocols.Protocol;
import support.Package;
import support.Position;

public class ClientNode extends NetworkNode {
    public String lastmessage;
    private List<Protocol> protocols;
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
    public String protocolpack(String m, String w, String s, Protocol pr){
        NetworkNode res = null;
        if(!protocols.contains(pr)){
            throw new InvalidProtocol("You have given invalid protocol which ip: " + ip + ", can't do!");
        }
        //Find the goal device
        if(!pr.isMQTT()){
            // First we have to find the connecting server(connser), as ClientNode 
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
        Package p = pr.pack(m,w,s);
        return "Packed the message ready for sending!\n" + send(p);
    }
    @Override 
    public String send(Package p){
        for(NetworkNode n : connections){
            if(n.getIp().equals(p.server)){
                String str = n.get(p);
                return "ClientNode(ip: " + ip + ") sent the message(" + p.message + ") to ServerNode(ip:" + p.server + "\n" + str;
            }
        }
        throw new NetworkNodeNotExists("The connecting server not connceted to this(ip: " + ip + ") device");
    }
    public String get(Package p) throws UnAuthorizedNode {
        //Decode the message
        if(!p.protocol.isMQTT()) lastmessage = cipher.decode(p.message, privatekey);
        else lastmessage = p.message;
        return "ClientNode(ip: " + ip + ") got the message(" + lastmessage + ") from ServerNode(ip: " + p.server + ")\n";
    }
    public List<Protocol> getProtocols(){
        return protocols;
    }

}
