package protocols;

public class MQTT extends Protocol {
    public MQTT (String n){
        super(n);
    }
    @Override
    public boolean isMQTT(){
        return true;
    }
}
