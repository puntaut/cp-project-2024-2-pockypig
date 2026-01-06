package entity.base;

public class Point {
	private double x;
	private double y;
	public Point(double x, double y) {
		setX(x);
		setY(y);
	}

	public double getX() {
		return x;
	}

	public void setX(double x) {
		this.x = Math.max(x, 0);
	}

	public double getY() {
		return y;
	}

	public void setY(double y) {
		this.y = Math.max(y, 0);
	}
}
