package exceptions;

public class UnAuthorizedNode extends RuntimeException{
    public UnAuthorizedNode(String str){
        super(str);
    }
}
