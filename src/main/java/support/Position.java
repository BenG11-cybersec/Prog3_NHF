package support;

public class Position {
    public int x;
    public int y;
    public Position(int a, int b){
        x = a;
        y = b;
    }
    public double distance(Position p){
        return Math.sqrt(Math.pow(x-p.x,2) + Math.pow(y-p.y,2));
    }
}
