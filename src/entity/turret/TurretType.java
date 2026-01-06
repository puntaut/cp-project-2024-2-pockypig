package entity.turret;

public enum TurretType {
    ARCHER("archer-towers", 7);

    private final String basePath;
    private final int maxLevel;

    private TurretType(String basePath, int maxLevel) {
        this.basePath = "" + basePath;
        this.maxLevel = maxLevel;
    }

//  ดึง path รูป
    public String[] getAnimationPathList(TurretState state) {
    	String animationState = switch (state) {
    		case IDLE -> "2 Idle";
    		case UPGRADE -> "1 Upgrade";
    		default -> "2 Idle";
    	};
    	String[] pathList = new String[maxLevel]; 
    	for (int i = 0; i < maxLevel; i++) {
    		pathList[i] = basePath + "/" + animationState + "/" + (i + 1) + ".png";
    	}
        return  pathList;
    }
    
    public int getMaxLevel() {
        return maxLevel;
    }

}
