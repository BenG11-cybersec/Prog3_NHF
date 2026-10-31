package support;

public class Position {
    private int x ,y;
    public Position(int a, int b){
        x = a;
        y = b;
    }
    public void setX(int a){
        x = a;
    }
    public void setY(int b){
        y = b;
    }
    public int getX(int a){
        return x;
    }
    public int getY(int b){
        return y;
    }
    public double distance(Position p){
        return Math.sqrt(Math.pow(x-p.x,2) + Math.pow(y-p.y,2));
    }
}
