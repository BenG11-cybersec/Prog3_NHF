package nodes;
import support.*;
import support.Package;
import exceptions.*;
import protocols.Protocol;

public class ClientNode extends NetworkNode {
    String last_message;
    Protocol protocol;
    public ClientNode(String n, String i, Position p, Protocol pr){
        super(n,i,p);
        last_message = "";
        protocol = pr;
    }
    @Override
    public boolean isClient(){
        return true;
    }
    public void protocol_pack(String m, String w, String s){
        NetworkNode res = null;
        //Find the goal device
        for(NetworkNode n : connections){
            if(n.getIp().equals(w)){
                res = n;
            }
        }
        if(res == null) throw new NetworkNodeNotExists("Wrong goal address");
        String encoded_message = res.cipher.encode(m);
        Package p = protocol.pack(encoded_message,w,s);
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
        String mess = cipher.decode(p.message,private_key);
        last_message = mess;

    }

}
