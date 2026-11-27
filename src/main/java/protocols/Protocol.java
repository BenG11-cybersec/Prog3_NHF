package protocols;

import java.util.Objects;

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
    public String getName(){
        return name;
    }

    //This sets the the .equals() method will be based on the protocols names
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Protocol other)) return false;
        return Objects.equals(this.name, other.name);
    } 
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

}
