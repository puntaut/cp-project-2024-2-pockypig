package entity.enemy;

import java.util.ArrayList;
import java.util.Comparator;

import entity.base.Boundary;
import entity.base.Item;
import entity.base.Removeable;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import logic.Direction;
import logic.GameLogic;
import logic.ImageLoader;
import map.TileMapData;
import map.TileType;

public abstract class Monster extends Item implements Comparable<Monster>, Removeable {
	protected ArrayList<WritableImage> walkLeftFrames;
    protected ArrayList<WritableImage> walkRightFrames;
    protected ArrayList<WritableImage> walkUpFrames;
    protected ArrayList<WritableImage> walkDownFrames;

    protected ArrayList<WritableImage> attackLeftFrames;
    protected ArrayList<WritableImage> attackRightFrames;
    protected ArrayList<WritableImage> attackUpFrames;
    protected ArrayList<WritableImage> attackDownFrames;

    protected ArrayList<WritableImage> dieLeftFrames;
    protected ArrayList<WritableImage> dieRightFrames;
    protected ArrayList<WritableImage> dieUpFrames;
    protected ArrayList<WritableImage> dieDownFrames;
    
    protected static final int FRAMES_COUNT = 6;
    protected static final int FRAME_WIDTH = 48;
    protected static final int FRAME_HEIGHT = 48;

    protected MonsterState currentState;

    protected ArrayList<WritableImage> currentFrames;
    protected Direction direction;
    protected int currentFrame;
    protected double elapsedTime;
    
    protected final int HEALTH_BAR_OFFSET_Y = -10;
    protected final int LR_OFFSET_Y = 6;
    protected final int LR_ATTACK_OFFSET_Y = 12;
    
    protected Boundary boundary;
    public double speed;
    protected double distanceWalked = 0.0;
    protected double x, y;
    
    protected int currentHealth;
    protected int maxHealth;
    protected int bounty;
    
    private boolean markedForRemoval = false;
    
    public Monster(String name, Boundary boundary, MonsterType type) {
        super(name);
        int[][] spawnPoints = TileMapData.SPAWN_POINTS.get(GameLogic.getInstance().getCurrentLevel());
        this.setX((spawnPoints[0][1] + 0.5) * GameLogic.getTileWidth()); // startX ที่ได้คูณกับ TILE_SIZE แล้วบวกค่า 0.5 เพื่อให้มอนสเตอร์เริ่มที่กลาง
        this.setY((spawnPoints[0][0] + 0.5) * GameLogic.getTileHeight()); // startY ที่ได้คูณกับ TILE_SIZE แล้วบวกค่า 0.5
        this.speed = type.getSpeed();
        this.currentHealth = type.getHealth();
        this.maxHealth = type.getHealth();
        this.boundary = boundary;
        this.setState(MonsterState.WALK);
        this.setDirection(Direction.DOWN);
        this.bounty = 10;

        //โหลดรูปมอนแต่ละชนิด
        loadAnimations(type);
    }

    // โหลด Animation Set
    private void loadAnimations(MonsterType type) {
        walkLeftFrames = ImageLoader.loadFrames(type.getAnimationPath("Side", "Walk"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        walkRightFrames = ImageLoader.loadFrames(type.getAnimationPath("Side", "Walk"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        walkUpFrames = ImageLoader.loadFrames(type.getAnimationPath("Up", "Walk"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        walkDownFrames = ImageLoader.loadFrames(type.getAnimationPath("Down", "Walk"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);

        attackLeftFrames = ImageLoader.loadFrames(type.getAnimationPath("Side", "Attack"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        attackRightFrames = ImageLoader.loadFrames(type.getAnimationPath("Side", "Attack"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        attackUpFrames = ImageLoader.loadFrames(type.getAnimationPath("Up", "Attack"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        attackDownFrames = ImageLoader.loadFrames(type.getAnimationPath("Down", "Attack"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);

        dieLeftFrames = ImageLoader.loadFrames(type.getAnimationPath("Side", "Death"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        dieRightFrames = ImageLoader.loadFrames(type.getAnimationPath("Side", "Death"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        dieUpFrames = ImageLoader.loadFrames(type.getAnimationPath("Up", "Death"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
        dieDownFrames = ImageLoader.loadFrames(type.getAnimationPath("Down", "Death"), FRAMES_COUNT, FRAME_WIDTH, FRAME_HEIGHT);
    }

    // อัพเดท Boundary
    public void updateBoundary() {
        boundary.setX((int) x);
        boundary.setY((int) y);
    }
    
    // อัพเดท Frame
    private void updateFrame(double deltaTime) {
        elapsedTime += deltaTime;

        if (elapsedTime >= GameLogic.getFrameDuration()) {
            elapsedTime = 0;

            if (currentState == MonsterState.ATTACK) {
                if (currentFrame < GameLogic.getTotalFrames() - 1) {
                    currentFrame++;
                } else {
                    // จบแอนิเมชัน ATTACK -> เปลี่ยนเป็น DEATH
                    this.takeDamage(this.getCurrentHealth());
                    currentFrame = 0;
                }
            } 
            else if (currentState == MonsterState.DEATH) {
                if (currentFrame < GameLogic.getTotalFrames() - 1) {
                    currentFrame++;
                } else {
                    // จบแอนิเมชัน DEATH -> ลบออกจากแมพ
                	markForRemoval();
                    currentFrame = 0;
                }
            } 
            else {
                // สำหรับสถานะอื่น ๆ (เช่น WALK)
                currentFrame = (currentFrame + 1) % GameLogic.getTotalFrames();
            }
        }
    }

    //อัพเดทมอน
    public void update(double deltaTime) {
        updateFrame(deltaTime);

        int gridX = (int) (x / GameLogic.getTileWidth()); // ช่อง
        int gridY = (int) (y / GameLogic.getTileHeight()); // ช่อง

        // ตรวจสอบช่องที่สามารถเดินได้
        boolean[] canMove = checkSurroundings(gridX, gridY);

        Direction newDirection = canMoveToDirection(canMove);

        // เมื่อมาถึงกึ่งกลางของช่องทางเลี้ยว ให้เปลี่ยนทิศทางเดิน
        if (isCenterOfTile()) {
            setDirection(newDirection);
        }
        // เดินตามทิศทางที่กำหนด
        if (!(currentState == MonsterState.DEATH || currentState == MonsterState.ATTACK)) {
            move(deltaTime);
            updateBoundary();
        }
    }
    
    private Direction canMoveToDirection(boolean[] canMove) {
        Direction newDirection = direction;
        // เช็คทิศทางที่สามารถเดินได้
        switch (direction) {
            case UP -> {
                if (canMove[0]) {
                    newDirection = Direction.UP;  // เดินไปข้างหน้า
                } else if (canMove[1]) {
                    newDirection = Direction.LEFT; // เดินไปซ้าย
                } else if (canMove[2]) {
                    newDirection = Direction.RIGHT; // เดินไปขวา
                }
            }
            case DOWN -> {
                if (canMove[0]) {
                    newDirection = Direction.DOWN;  // เดินไปข้างหน้า
                } else if (canMove[2]) {
                    newDirection = Direction.RIGHT; // เดินไปขวา
                } else if (canMove[1]) {
                    newDirection = Direction.LEFT; // เดินไปซ้าย
                }
            }
            case LEFT -> {
                if (canMove[0]) {
                    newDirection = Direction.LEFT;  // เดินไปซ้าย
                } else if (canMove[1]) {
                    newDirection = Direction.UP;  // เดินไปบน
                } else if (canMove[2]) {
                    newDirection = Direction.DOWN;  // เดินไปล่าง
                }
            }
            case RIGHT -> {
                if (canMove[0]) {
                    newDirection = Direction.RIGHT;  // เดินไปขวา
                } else if (canMove[2]) {
                    newDirection = Direction.DOWN;  // เดินไปล่าง
                } else if (canMove[1]) {
                    newDirection = Direction.UP;  // เดินไปบน
                }
            }
        }
        return newDirection;
    }

    // เช็คตำแหน่งกึ่งกลางมอน
    private boolean isCenterOfTile() {
        // คำนวณตำแหน่งกึ่งกลางของช่อง (ไม่ต้องเพิ่มขนาดของเฟรม)
        double centerX = x % GameLogic.getTileWidth();   // หาตำแหน่ง x ในช่อง
        double centerY = y % GameLogic.getTileHeight();  // หาตำแหน่ง y ในช่อง

        // ตรวจสอบว่าอยู่ใกล้กับกึ่งกลางของช่อง
        return Math.abs(centerX - GameLogic.getTileWidth() / 2) < 1.0 && 
               Math.abs(centerY - GameLogic.getTileHeight() / 2) < 1.0;
    } 

    private boolean[] checkSurroundings(int gridX, int gridY) {
        boolean[] canMove = new boolean[3];
        GameLogic logic = GameLogic.getInstance();

        switch (direction) {
            case UP -> {
                canMove[0] = isRoad(logic, gridX, gridY - 1); // เดินหน้า
                canMove[1] = isRoad(logic, gridX - 1, gridY); // ซ้าย
                canMove[2] = isRoad(logic, gridX + 1, gridY); // ขวา
            }
            case DOWN -> {
                canMove[0] = isRoad(logic, gridX, gridY + 1);
                canMove[1] = isRoad(logic, gridX - 1, gridY);
                canMove[2] = isRoad(logic, gridX + 1, gridY);
            }
            case LEFT -> {
                canMove[0] = isRoad(logic, gridX - 1, gridY);
                canMove[1] = isRoad(logic, gridX, gridY - 1);
                canMove[2] = isRoad(logic, gridX, gridY + 1);
            }
            case RIGHT -> {
                canMove[0] = isRoad(logic, gridX + 1, gridY);
                canMove[1] = isRoad(logic, gridX, gridY - 1);
                canMove[2] = isRoad(logic, gridX, gridY + 1);
            }
        }

        return canMove;
    }
    
    //เช็คว่าเป็นทางเดินไหม
    private boolean isRoad(GameLogic logic, int col, int row) {
        return logic.getTileAt(col, row) == TileType.ROAD;
    }
    
    //มอนเดิน
    private void move(double deltaTime) {
        double distance = speed * deltaTime;
        distanceWalked += distance;

        switch (direction) {
            case UP -> {
                y -= distance;
                alignToCenterX();
            }
            case DOWN -> {
                y += distance;
                alignToCenterX();
            }
            case LEFT -> {
                x -= distance;
                alignToCenterY();
            }
            case RIGHT -> {
                x += distance;
                alignToCenterY();
            }
        }

    }
    
    // ทำให้ x อยู่กลางของ Tile
    private void alignToCenterX() {
        double centerX = (Math.floor(x / GameLogic.getTileWidth()) + 0.5) * GameLogic.getTileWidth();
        x = centerX; 
    }
    
    // ทำให้ y อยู่กลางของ Tile
    private void alignToCenterY() {
        double centerY = (Math.floor(y / GameLogic.getTileHeight()) + 0.5) * GameLogic.getTileHeight();
        y = centerY; 
    }
    
    public ArrayList<WritableImage> monsterStateToFrames(MonsterState state) {
    	ArrayList<WritableImage> frames = new ArrayList<>();

        switch (state) {
	        case WALK -> {
	            frames = switch (direction) {
	                case LEFT -> walkLeftFrames;
	                case RIGHT -> walkRightFrames;
	                case UP -> walkUpFrames;
	                case DOWN -> walkDownFrames;
	            };
	        }
	        case ATTACK -> {
	            frames = switch (direction) {
	                case LEFT -> attackLeftFrames;
	                case RIGHT -> attackRightFrames;
	                case UP -> attackUpFrames;
	                case DOWN -> attackDownFrames;
	            };
	        }
	        case DEATH -> {
	            frames = switch (direction) {
	                case LEFT -> dieLeftFrames;
	                case RIGHT -> dieRightFrames;
	                case UP -> dieUpFrames;
	                case DOWN -> dieDownFrames;
	            };
	        }
        }

        return frames;
    }
    
    //RENDER
    public void render(GraphicsContext gc) {
        currentFrames = monsterStateToFrames(currentState);

        // สำหรับ X และ Y ที่ใช้ในการแสดงภาพ
        double centerX = x - FRAME_WIDTH / 2;  // คำนวณตำแหน่ง X ให้อยู่กลาง
        double centerY = y - FRAME_HEIGHT / 2; // คำนวณตำแหน่ง Y ให้อยู่กลาง

        // ปรับตำแหน่ง Y ถ้าทิศทางคือ LEFT หรือ RIGHT
        if (direction == Direction.LEFT || direction == Direction.RIGHT) {
        	if (currentState == MonsterState.ATTACK) {
        		centerY -= LR_ATTACK_OFFSET_Y;
        	}
        	else {
        		centerY -= LR_OFFSET_Y;
        	}
        }
        
        if (direction == Direction.RIGHT) {
            gc.save();
            gc.translate(centerX + FRAME_WIDTH, centerY); // แปลภาพในกรณีที่ทิศทางเป็น RIGHT
            gc.scale(-1, 1); // พลิกภาพในแกน X
            gc.drawImage(currentFrames.get(currentFrame), 0, 0); // วาดภาพ
            gc.restore();
        } else {
            gc.drawImage(currentFrames.get(currentFrame), centerX, centerY); // วาดภาพปกติ
        }

    }
    
    public void renderHealthBar(GraphicsContext gc) {
        
        double centerX = x - FRAME_WIDTH / 2;  // คำนวณตำแหน่ง X ให้อยู่กลาง
        double centerY = y - FRAME_HEIGHT / 2; // คำนวณตำแหน่ง Y ให้อยู่กลาง
        // Health bar properties
        double barWidth = (int)((FRAME_WIDTH / 3) * ((double) maxHealth/ 50.0));
        double barHeight = 2;              // Reduced to 2 pixels
        double barX = centerX + (FRAME_WIDTH - barWidth) / 2; // Centered horizontally
        double barY = centerY - HEALTH_BAR_OFFSET_Y;         // Position above the head (adjust if needed)

        double healthRatio = (double) currentHealth / maxHealth;
        double filledWidth = barWidth * healthRatio;

        // Draw background (empty health)
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(2);
        gc.strokeRect(barX, barY, barWidth, barHeight);

        // Draw filled portion (current health)
        gc.setFill(Color.GREEN);
        gc.fillRect(barX, barY, filledWidth, barHeight);
    }
    
    public void death() {
        currentHealth = 0;
        currentState = MonsterState.DEATH;
        elapsedTime = 0;
        currentFrame = 0;
        GameLogic.getInstance().addMoney(this.bounty);
    }
    public void takeDamage(int dps) {
	    currentHealth -= dps;
	    if (currentHealth <= 0 && currentState != MonsterState.DEATH) {
	        death();
	    }
	}
    @Override
    public int compareTo(Monster other) {
        return Double.compare(this.distanceWalked, other.distanceWalked);
    }
    
    public static Comparator<Monster> compareByHealth() {
        return Comparator.comparingInt(Monster::getCurrentHealth);
    }
    
    public static Comparator<Monster> compareBySpeed() {
        return Comparator.comparingDouble(m -> m.speed);
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public Direction getDirection() {
        return direction;
    }
    public void setState(MonsterState monsterState) {
    	this.currentState = monsterState;
    }
    public MonsterState getMonsterState() {
    	return currentState;
    }

    public Boundary getBoundary() {
        return boundary;
    }

    public void setBoundary(Boundary boundary) {
        this.boundary = boundary;
    }
    public void setSpeed(double speed) {
        this.speed = speed; // px / second
    }

	public double getX() {
		return x;
	}
	public double getY() {
		return y;
	}

	public void setX(double x) {
		this.x = x;
	}

	public void setY(double y) {
		this.y = y;
	}
	
	public int getCurrentHealth() {
		return this.currentHealth;
	}
	
	public int getMaxHealth() {
		return this.maxHealth;
	}
	
	public double getDistanceWalked() {
	    return distanceWalked;
	}
	
	
	public boolean isMarkedForRemoval() {
	    return markedForRemoval;
	}

	public void markForRemoval() {
	    this.markedForRemoval = true;
	}

}
