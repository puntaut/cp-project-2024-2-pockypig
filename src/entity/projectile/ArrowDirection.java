package entity.projectile;

public enum ArrowDirection {
    UP(0), RIGHT(90), DOWN(180), LEFT(270);

    private final int angle;

    private ArrowDirection(int angle) {
        this.angle = angle;
    }

    public static ArrowDirection fromAngle(int angle) {
        if (angle >= 0 && angle < 45) return UP;
        if (angle >= 45 && angle < 135) return RIGHT;
        if (angle >= 135 && angle < 225) return DOWN;
        return LEFT;
    }

    public int getAngle() {
        return angle;
    }
}
