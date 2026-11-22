package support;

import protocols.Protocol;

public class Package {
    public String message;
    public String where;
    public String server;
    public Protocol protocol;
    public Package(String m, String w, String s, Protocol p){
        message = m;
        where = w;
        server = s;
        protocol = p;
    }
}
