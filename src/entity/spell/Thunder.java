package entity.spell;

import java.util.ArrayList;

import entity.base.Attackable;
import entity.base.Boundary;
import entity.base.Buyable;
import entity.base.Removeable;
import entity.enemy.Monster;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import logic.GameLogic;
import logic.ImageLoader;

public class Thunder extends Spell implements Buyable, Attackable, Removeable{
	private static ArrayList<ArrayList<WritableImage>> lightningFrames;
	private static final int[] FRAME = { 10, 10, 10, 10 };
	
	private static final int FRAME_WIDTH = 64;
	private static final int FRAME_HEIGHT = 160;
	private static final int OFFSET_Y = 128;
	
	private ThunderState currentThunderState;
	
	private ArrayList<WritableImage> currentFrames;
	private double elapsedTime;
	private int currentFrame;

	private Boundary boundary;
	private Boundary attackBoundary;
	
	private int damage;
	private int price;
	private boolean buyAble;
	
	private boolean markedForRemoval;

	public Thunder(String name, Boundary boundary) {
		super(name);
		this.boundary = boundary;
		this.attackBoundary = boundary;
//		this.attackBoundary = new Boundary(boundary.getX(), boundary.getY(), 4*GameLogic.getTileSize(), 4*GameLogic.getTileSize());
		this.price = 50;
		this.buyAble = true;
		this.damage = 50;
		this.markedForRemoval = false;
		this.currentThunderState = ThunderState.CREATING;
		if (lightningFrames == null) {
		    lightningFrames = ImageLoader.loadFramesList(SpellType.THUNDER.getAnimationPathList(), FRAME, FRAME_WIDTH, FRAME_HEIGHT);
		}
		currentFrames = lightningFrames.get(0); // Using 1 as Default
		
	}
    
    private void updateFrame(double deltaTime) {
        elapsedTime += deltaTime;
        
        if (elapsedTime >= GameLogic.getFrameDuration()) {
            elapsedTime = 0;
            
            if (currentThunderState == ThunderState.CREATING) {
                if (currentFrame < currentFrames.size() - 1) {
                    currentFrame++;
                    if (currentFrame == 1) {
                        attackAOE();
                    }
                } else {
                    // จบแอนิเมชันอัปเกรด
                    currentThunderState = ThunderState.DEATH;
                    markForRemoval();
                    currentFrame = 0;
                }
            } 
        }
    }
    
    public void update(double deltaTime) {
        updateFrame(deltaTime);
    }
    
    public void render(GraphicsContext gc) {
        gc.drawImage(currentFrames.get(currentFrame), this.getBoundary().getX(), this.getBoundary().getY() - OFFSET_Y);
    }
    
    public void renderAt(GraphicsContext gc, int x, int y) {
        gc.drawImage(currentFrames.get(currentFrame), x, y - OFFSET_Y);
    }
	
	@Override
	public int getPrice() {
		return price;
	};
	
	@Override
    public void buy() {
        if (this.isBuyable()) {
            GameLogic.getInstance().subtractMoney(price);
            System.out.println("Purchased Thunder for " + price);
        } else {
            System.out.println("Not enough money to buy Thunder.");
        }
    }
	
	@Override
	public boolean isBuyable() {
		if(GameLogic.getInstance().getMoney() >= price) {
			return this.buyAble = true;
		}
		else {
			return this.buyAble = false;
		}
	}

	@Override
	public void attack(Monster monster) {
		monster.takeDamage(damage);
	}
	
	public void attackAOE() {
		for (Monster monster : monstersInRange()) {
			attack(monster);
		}
	}
	public ArrayList<Monster> monstersInRange(){
    	ArrayList<Monster> monstersInRange = new ArrayList();
    	for (Monster monster : GameLogic.getInstance().getMonsters()) {
    		if (monster.getBoundary().intersects(attackBoundary)) {
    			monstersInRange.add(monster);
    		}
    	}
    	return monstersInRange;
    }

	public ThunderState getCurrentThunderState() {
		return currentThunderState;
	}

	public void setCurrentThunderState(ThunderState currentThunderState) {
		this.currentThunderState = currentThunderState;
	}

	public Boundary getBoundary() {
		return boundary;
	}

	public void setBoundary(Boundary boundary) {
		this.boundary = boundary;
	}

	public Boundary getAttackBoundary() {
		return attackBoundary;
	}

	public void setAttackBoundary(Boundary attackBoundary) {
		this.attackBoundary = attackBoundary;
	}

	public boolean isBuyAble() {
		return buyAble;
	}

	public void setBuyAble(boolean buyAble) {
		this.buyAble = buyAble;
	}

	public int getDamage() {
		return damage;
	}

	public static int[] getFrame() {
		return FRAME;
	}

	public static int getFrameWidth() {
		return FRAME_WIDTH;
	}

	public static int getFrameHeight() {
		return FRAME_HEIGHT;
	}

	public void setPrice(int price) {
		this.price = price;
	}
	
	public boolean isMarkedForRemoval() {
	    return markedForRemoval;
	}

	public void markForRemoval() {
	    this.markedForRemoval = true;
	}
	
}
