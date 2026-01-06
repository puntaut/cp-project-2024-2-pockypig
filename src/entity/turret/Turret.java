package entity.turret;

import java.util.ArrayList;

import entity.base.Boundary;
import entity.base.Buyable;
import entity.base.Item;
import entity.base.Removeable;
import entity.base.Sellable;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import logic.GameLogic;
import logic.ImageLoader;

public abstract class Turret extends Item implements Removeable, Buyable, Sellable{
	protected static ArrayList<ArrayList<WritableImage>> idleFrames;
	protected static ArrayList<ArrayList<WritableImage>> upgradeFrames;
	
	protected double elapsedTime;
	protected int currentFrame;
	protected ArrayList<WritableImage> currentFrames;
	protected TurretState currentTurretState;
	
	protected static final int[] IDLE_FRAME = {1,4,4,6,6,6,6};
	protected static final int[] UPGRADE_FRAME = {4,4,4,4,4,4,4};
    protected static final int FRAME_WIDTH = 64;
    protected static final int FRAME_HEIGHT = 130;
    
    protected int price;
    protected double sellPrice;
    protected boolean buyAble;
    protected double SELL_FACTOR = 0.7;
	
    protected Boundary boundary;
    protected int maxLevel;
	protected int currentLevel;
	
	protected final int Y_OFFSET = FRAME_HEIGHT - (2 * GameLogic.getTileHeight());
	
    protected boolean markedForRemoval = false;
	
	public Turret(String name, Boundary boundary, TurretType type) {
		super(name);
		this.boundary = boundary;
		this.maxLevel = type.getMaxLevel();
		this.currentLevel = 0;
		this.currentTurretState = TurretState.CREATING;
		this.sellPrice = price * SELL_FACTOR;
		
		idleFrames = ImageLoader.loadFramesList(type.getAnimationPathList(TurretState.IDLE), IDLE_FRAME, FRAME_WIDTH, FRAME_HEIGHT);
		upgradeFrames = ImageLoader.loadFramesList(type.getAnimationPathList(TurretState.UPGRADE), UPGRADE_FRAME, FRAME_WIDTH, FRAME_HEIGHT);	
	}
	

    public void render(GraphicsContext gc) {
        switch (currentTurretState) {
            case IDLE -> {
                currentFrames = idleFrames.get(currentLevel);
            }
            case UPGRADE -> {
                currentFrames = upgradeFrames.get(currentLevel+1);
            }
            case CREATING -> {
                currentFrames = upgradeFrames.get(0);
            }
        }
        gc.drawImage(currentFrames.get(currentFrame), this.getBoundary().getX(), this.getBoundary().getY() - Y_OFFSET);
    }
	
    public void renderAt(GraphicsContext gc, int x, int y) {
    	currentFrames = idleFrames.get(currentLevel);
        gc.drawImage(currentFrames.get(currentFrame), x, y - Y_OFFSET);
    }
	
    public void updateFrame(double deltaTime) {
        elapsedTime += deltaTime;
        
        if (elapsedTime >= GameLogic.getFrameDuration()) {
            elapsedTime = 0;
            
            if (currentTurretState == TurretState.UPGRADE) {
                if (currentFrame < upgradeFrames.get(currentLevel + 1).size() - 1) {
                    currentFrame++;
                } else {
                    // จบแอนิเมชันอัปเกรด
                    currentLevel++;
                    currentTurretState = TurretState.IDLE;
                    currentFrame = 0;
                }
            } else if (currentTurretState == TurretState.CREATING) {
                if (currentFrame < upgradeFrames.get(0).size() - 1) {
                    currentFrame++;
                } else {
                    currentTurretState = TurretState.IDLE;
                    currentFrame = 0;
                }
            } else {
                // IDLE Animation
                currentFrame = (currentFrame + 1) % idleFrames.get(currentLevel).size();
            }
        }
    }
	
    public void update(double deltaTime) {
    	updateFrame(deltaTime);
    }
	
	public abstract Boundary getAttackBoundary();
	
    public int getPrice() {
        return price;
    }

    public void buy() {
        if (this.isBuyable()) {
            GameLogic.getInstance().subtractMoney(price);
            System.out.println("Purchased Archer Turret for " + price);
        } else {
            System.out.println("Not enough money to buy Archer Turret.");
        }
    }

    public double getSellPrice() {
        return sellPrice;
    }
    
    
    public void sell() {
    	GameLogic.getInstance().addMoney((int) sellPrice);
        System.out.println("Sold Turret for " + sellPrice);
    }

	public void removeTurret() {

	    // เคลียร์ Boundary และทำให้ Tile ที่ป้อมครอบคลุมสามารถวางใหม่ได้
	    int tileSize = GameLogic.getTileSize();
	    int snapTileX = (int) Math.floor(getBoundary().getX() / tileSize);
	    int snapTileY = (int) Math.floor(getBoundary().getY() / tileSize);
	    // รีเซ็ต 2x2 Tiles ให้สามารถวางป้อมได้
	    GameLogic.setTilePlaceable(true, snapTileX, snapTileY, boundary.getDelta_x()/tileSize, boundary.getDelta_y()/tileSize);
	    // ลบ Turret ออกจาก GameLogic
	    markForRemoval();
	    
	    System.out.println("Turret removed and space is now available for placing a new one.");
	}

	public int getCurrentLevel() {
		return currentLevel;
	}

	public void setCurrentLevel(int currentLevel) {
		this.currentLevel = currentLevel;
	}
	
	public int getMaxLevel() {
		return maxLevel;
	}
	
	public static int getFrameWidth() {
		return FRAME_WIDTH;
	}

	public static int getFrameHeight() {
		return FRAME_HEIGHT;
	}
	
	public boolean isMarkedForRemoval() {
	    return markedForRemoval;
	}

	public void markForRemoval() {
	    this.markedForRemoval = true;
	}
	public Boundary getBoundary() {
		return boundary;
	}

	public void setBoundary(Boundary boundary) {
		this.boundary = boundary;
	}
}
