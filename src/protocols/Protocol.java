package protocols;

import support.Package;

public abstract class Protocol {
    public String name;
    public Protocol(String n) {
        name = n;
    }
    public Package pack(String mess, String wh,String se){
        return new Package(mess, wh, se, this);
    }
    public boolean isMQTT(){
        return false;
    }

}
