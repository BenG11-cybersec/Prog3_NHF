package protocols;

public class MQTT extends Protocol {
    public MQTT (String name){
        super("MQTT");
    }
    @Override
    public boolean isMQTT(){
        return true;
    }
}
