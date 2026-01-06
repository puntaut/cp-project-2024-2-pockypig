package entity.enemy;

public enum MonsterType {
    SLIME("Slime", 20.0, 50),
    WOLF("Wolf", 50.0, 80),
    GOBLIN("Goblin", 30.0, 60),
    BEE("Bee", 40.0, 40);

    private final String basePath;
    private final double speed;
    private final int health;

    private MonsterType(String basePath, double speed, int health) {
        this.basePath = "fields-enemies/" + basePath;
        this.speed = speed;
        this.health = health;
	}
    //  ดึง path รูป
    public String getAnimationPath(String direction, String action) {
        return basePath + "/" + direction + "/" + direction.charAt(0) + "_" + action + ".png";
    }

    public double getSpeed() {
        return speed;
    }

    public int getHealth() {
        return health;
    }
}
