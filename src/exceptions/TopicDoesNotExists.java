package exceptions;

public class TopicDoesNotExists extends RuntimeException {
     public TopicDoesNotExists(String message){
        super(message);
    }
}
