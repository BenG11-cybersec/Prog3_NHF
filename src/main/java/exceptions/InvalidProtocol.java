package exceptions;

public class InvalidProtocol extends RuntimeException {
    public InvalidProtocol(String message){
        super(message);
    }
}
