package support;

public class Position {
    private double x;
    private double y;
    public Position(int a, int b){
        x = a;
        y = b;
    }
    public void setX(double a){
        x = a;
    }
    public void setY(double b){
        y = b;
    }
    public double getX(){
        return x;
    }
    public double getY(){
        return y;
    }
    public double distance(Position p){
        return Math.sqrt(Math.pow(x-p.x,2) + Math.pow(y-p.y,2));
    }
}
