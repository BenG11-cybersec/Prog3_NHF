package exceptions;

public class NetworkNodeNotExists extends RuntimeException {
    public NetworkNodeNotExists(String message){
        super(message);
    }
}
