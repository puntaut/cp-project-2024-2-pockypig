package entity.spell;

public enum SpellType {
	THUNDER("3 Lightning", 4);
	
    private final String basePath;
    private final int animationCount;

    private SpellType(String basePath, int animationCount) {
        this.basePath = "magic-and-traps/" + basePath;
        this.animationCount = animationCount;
    }

//  ดึง path รูป
    public String[] getAnimationPathList() {
    	String[] pathList = new String[animationCount];
    	for (int i = 0; i < animationCount; i++) {
    		pathList[i] = basePath + "/" + (i + 1) + ".png";
    	}
        return pathList;
    }

}
