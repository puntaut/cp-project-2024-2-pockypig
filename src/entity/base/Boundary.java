package entity.base;

public class Boundary extends Point {
    private int delta_x;
    private int delta_y;

    // Constructor with int values (existing one)
    public Boundary(int x, int y, int delta_x, int delta_y) {
        super(x, y);
        setDelta_x(delta_x);
        setDelta_y(delta_y);
    }

    // Constructor with double values
    public Boundary(double x, double y, double delta_x, double delta_y) {
        super((int) x, (int) y); // Convert the double x and y to int for Point class
        setDelta_x((int) delta_x); // Convert the double delta_x to int
        setDelta_y((int) delta_y); // Convert the double delta_y to int
    }
    
    public boolean intersects(Boundary other) {
        return !(this.getX() + this.delta_x <= other.getX() ||
                 other.getX() + other.getDelta_x() <= this.getX() ||
                 this.getY() + this.delta_y <= other.getY() ||
                 other.getY() + other.getDelta_y() <= this.getY());
    }

    // Move method
    public void move(double dx, double dy) {
        setX(getX() + dx);
        setY(getY() + dy);
    }
    
    public int getDelta_x() {
        return delta_x;
    }

    public void setDelta_x(int delta_x) {
        this.delta_x = Math.max(delta_x, 0);
    }

    public int getDelta_y() {
        return delta_y;
    }

    public void setDelta_y(int delta_y) {
        this.delta_y = Math.max(delta_y, 0);
    }

    // Getter and Setter for width (delta_x)
    public int getWidth() {
        return delta_x;
    }

    public void setWidth(double width) {
        setDelta_x((int) width); // Convert the double width to int
    }

    // Getter and Setter for height (delta_y)
    public int getHeight() {
        return delta_y;
    }

    public void setHeight(double height) {
        setDelta_y((int) height); // Convert the double height to int
    }

    
}
