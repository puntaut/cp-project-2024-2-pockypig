package entity.archer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import entity.enemy.Monster;
import entity.projectile.Arrow;
import entity.projectile.ArrowDirection;
import entity.turret.ArcherTurret;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import logic.Direction;
import logic.GameLogic;

public class Archer {
    private WritableImage[] idleLeftFrames;
    private WritableImage[] idleRightFrames;
    private WritableImage[] idleUpFrames;
    private WritableImage[] idleDownFrames;

    private WritableImage[] attackLeftFrames;
    private WritableImage[] attackRightFrames;
    private WritableImage[] attackUpFrames;
    private WritableImage[] attackDownFrames;

    private WritableImage preAttackLeftFrame;
    private WritableImage preAttackRightFrame;
    private WritableImage preAttackUpFrame;
    private WritableImage preAttackDownFrame;

    private static final int FRAME_WIDTH = 48;
    private static final int FRAME_HEIGHT = 48;
    private static final int TOTAL_FRAMES = 4;
    private double frameDuration = 0.15;
    public static final double WIDTH = FRAME_WIDTH;
    public static final double HEIGHT = FRAME_HEIGHT;
    private double x;
    private double y;
    private double turretX;
    private double turretY;

    private int currentFrame;
    private double elapsedTime;
    private int positionOffset; // ตำแหน่ง offset ของ Archer
    private int currentLevel;
    private ArcherState currentState;
    private ArrowDirection arrowDirection;
    private List<Arrow> arrows = new ArrayList<>();
    
    public Archer(double turretX, double turretY, int turretLevel, int positionOffset) {
    	this.turretX = turretX;
        this.turretY = turretY;
        this.positionOffset = positionOffset;
        this.currentLevel = mapTurretLevelToArcherLevel(turretLevel);
        this.currentFrame = 0;
        this.elapsedTime = 0;
        this.currentState = ArcherState.IDLE;
        this.arrowDirection = ArrowDirection.RIGHT;
        calculatePosition(turretX, turretY, turretLevel);
        loadAnimations(); // โหลดอนิเมชัน
    }
    private int mapTurretLevelToArcherLevel(int turretLevel) {
        if (turretLevel <= 2) {
            return 1;
        } else if (turretLevel <= 4) {
            return 2;
        } else {
            return 3;
        }
    }

    /**
     * โหลด Animation Set
     */
    private void loadAnimations() {
        idleLeftFrames = loadFrames(getAnimationPath("Side", "Idle"));
        idleRightFrames = loadFrames(getAnimationPath("Side", "Idle"));
        idleUpFrames = loadFrames(getAnimationPath("Up", "Idle"));
        idleDownFrames = loadFrames(getAnimationPath("Down", "Idle"));

        attackLeftFrames = loadFrames(getAnimationPath("Side", "Attack"));
        attackRightFrames = loadFrames(getAnimationPath("Side", "Attack"));
        attackUpFrames = loadFrames(getAnimationPath("Up", "Attack"));
        attackDownFrames = loadFrames(getAnimationPath("Down", "Attack"));

        preAttackLeftFrame = loadPreAttackFrame(getAnimationPath("Side", "Preattack"));
        preAttackRightFrame = loadPreAttackFrame(getAnimationPath("Side", "Preattack"));
        preAttackUpFrame = loadPreAttackFrame(getAnimationPath("Up", "Preattack"));
        preAttackDownFrame = loadPreAttackFrame(getAnimationPath("Down", "Preattack"));
    }

    /**
     * สร้าง Animation Path ตามเลเวล
     */
    private String getAnimationPath(String direction, String action) {
        return "archer-towers/3 Units/" + currentLevel + "/" + action + "/" + direction.charAt(0) + "_" + action + ".png";
    }

    /**
     * โหลดเฟรมหลายเฟรม
     */
    private WritableImage[] loadFrames(String path) {
        WritableImage[] frames = new WritableImage[TOTAL_FRAMES];

        try {
            Image spriteSheet = new Image(ClassLoader.getSystemResource(path).toString());
            PixelReader reader = spriteSheet.getPixelReader();

            for (int i = 0; i < TOTAL_FRAMES; i++) {
                frames[i] = new WritableImage(reader, i * FRAME_WIDTH, 0, FRAME_WIDTH, FRAME_HEIGHT);
            }
        } catch (Exception e) {
            System.out.println("Error loading sprite: " + path);
        }

        return frames;
    }

    /**
     * โหลด Pre-Attack Frame (เฟรมเดียว)
     */
    private WritableImage loadPreAttackFrame(String path) {
        try {
            Image spriteSheet = new Image(ClassLoader.getSystemResource(path).toString());
            PixelReader reader = spriteSheet.getPixelReader();
            return new WritableImage(reader, 0, 0, FRAME_WIDTH, FRAME_HEIGHT);
        } catch (Exception e) {
            System.out.println("Error loading sprite: " + path);
            return null;
        }
    }

    /**
     * อัปเดตเฟรม
     */
    
    public void update(double deltaTime) {
        elapsedTime += deltaTime;
        Iterator<Arrow> iterator = arrows.iterator();
        while (iterator.hasNext()) {
            Arrow arrow = iterator.next();
            if (arrow.update(deltaTime, GameLogic.getInstance().getMonsters())) {
            	for (Monster m : GameLogic.getInstance().getMonsters()){
            		arrow.setSpeed(arrow.getSpeed()+m.speed);
            	}
                iterator.remove();  // ใช้ iterator.remove() แทนการลบด้วยวิธีปกติ
                System.out.println("Arrow removed after collision!");
            }
        }
        // อัปเดตเฟรม Animation
        if (elapsedTime >= frameDuration) {
            elapsedTime = 0;

            switch (currentState) {
                case IDLE -> {
                    currentFrame = (currentFrame + 1) % TOTAL_FRAMES;
                }

                case PRE_ATTACK -> {
                    if (currentFrame < TOTAL_FRAMES - 1) {
                        currentFrame++;
                    } else {
                        setState(ArcherState.ATTACK);
                        currentFrame = 0;
                    }
                }

                case ATTACK -> {
                    if (currentFrame < TOTAL_FRAMES - 1) {
                        currentFrame++;
                    } else {
                        setState(ArcherState.IDLE);
                        currentFrame = 0;
                    }
                }
            }
        }
    }





    /**
     * เรนเดอร์ Archer
     */
    public void render(GraphicsContext gc) {
        WritableImage frame = null;

        switch (currentState) {
            case IDLE -> {
                frame = switch (arrowDirection) {
                    case LEFT -> idleLeftFrames[currentFrame];
                    case RIGHT -> idleRightFrames[currentFrame];
                    case UP -> idleUpFrames[currentFrame];
                    case DOWN -> idleDownFrames[currentFrame];
                };
            }
            case ATTACK -> {
                frame = switch (arrowDirection) {
                    case LEFT -> attackLeftFrames[currentFrame];
                    case RIGHT -> attackRightFrames[currentFrame];
                    case UP -> attackUpFrames[currentFrame];
                    case DOWN -> attackDownFrames[currentFrame];
                };
            }
            case PRE_ATTACK -> {
                frame = switch (arrowDirection) {
                    case LEFT -> preAttackLeftFrame;
                    case RIGHT -> preAttackRightFrame;
                    case UP -> preAttackUpFrame;
                    case DOWN -> preAttackDownFrame;
                };
            }
        }

        if (frame != null) {
            double posX = this.getX();
            double posY = this.getY();

            gc.save();  // บันทึกสถานะการเปลี่ยนแปลงของกราฟิก

            if (arrowDirection == ArrowDirection.RIGHT) {
                // Flip ทางแกน X โดยใช้ scale(-1, 1)
                gc.translate(posX + frame.getWidth(), posY);
                gc.scale(-1, 1);
                gc.drawImage(frame, 0, 0);
            } else {
                // เรนเดอร์ปกติ
            	for (Arrow arrow : arrows) {
                    arrow.render(gc);  // เรนเดอร์ลูกธนูแต่ละตัว
                }
                gc.drawImage(frame, posX, posY);
            }

            gc.restore();  // คืนค่าการเปลี่ยนแปลง
        }
    
    }


    public void calculatePosition(double turretX, double turretY, int turretLevel) {
        // ตำแหน่งของ Archer ตามป้อม
        double turretWidth = ArcherTurret.getFrameWidth();
        double turretHeight = ArcherTurret.getFrameHeight();
        double centerX = turretX + turretWidth / 2 - WIDTH / 2;
        double centerY = turretY - turretHeight / 2 - HEIGHT / 2;

        // คำนวณตำแหน่งของ Archer ตามเลเวล
        int numArchers = switch (turretLevel) {
            case 1, 2 -> 1;
            case 3, 4 -> 2;
            default -> 4;
        };

        int yOffset = 64;

        // ตั้งค่า X, Y และทิศทางให้ Archer
        switch (turretLevel) {
	        case 1 -> {
	            this.setX(centerX);
	            this.setY(centerY + yOffset + 16);
	        }
            case 2 -> {
                this.setX(centerX);
                this.setY(centerY + yOffset + 8);
            }
            case 3 -> {
                double[] xOffsets = { centerX - (WIDTH / 2) + 16, centerX + (WIDTH / 2) - 16 };
                this.setX(xOffsets[positionOffset]);
                this.setY(centerY + yOffset + 8);
            }
            case 4 -> {
                double[] xOffsets = { centerX - (WIDTH / 2) + 16, centerX + (WIDTH / 2) - 16 };
                this.setX(xOffsets[positionOffset]);
                this.setY(centerY + yOffset + 4 );
            }
            case 5,6 -> {
                double[] xOffsets = {
                    centerX - (WIDTH / 2) + 16,
                    centerX + (WIDTH / 2) - 16,
                    centerX - (WIDTH / 2) + 16,
                    centerX + (WIDTH / 2) - 16
                };
                double[] yOffsets = {
                    centerY + yOffset,
                    centerY + yOffset,
                    centerY + yOffset + 8,
                    centerY + yOffset + 8
                };

                this.setX(xOffsets[positionOffset]);
                this.setY(yOffsets[positionOffset]);
            }
        }

        // ปรับทิศทาง Archer ให้หันไปทางมอนสเตอร์หรือเป้าหมาย
        if (currentState == ArcherState.ATTACK) {
            if (x < turretX) {
            	arrowDirection = ArrowDirection.LEFT;
            } else if (x > turretX) {
            	arrowDirection = ArrowDirection.RIGHT;
            }
            if (y < turretY) {
            	arrowDirection = ArrowDirection.UP;
            } else if (y > turretY) {
            	arrowDirection = ArrowDirection.DOWN;
            }
        }
    }

    public void shoot(double targetX, double targetY) {
        if (currentState == ArcherState.IDLE) {
            setState(ArcherState.PRE_ATTACK);
            
            // สร้างลูกธนูใหม่และเพิ่มเข้าในลิสต์
            arrows.add(new Arrow(this.getX()+25, this.getY()+10, targetX, targetY));
            
            // อัปเดตทิศทางการโจมตี
            double dx = targetX - this.getX();
            double dy = targetY - this.getY();

            if (Math.abs(dx) > Math.abs(dy)) {
                setDirection(dx < 0 ? ArrowDirection.LEFT : ArrowDirection.RIGHT);
            } else {
                setDirection(dy < 0 ? ArrowDirection.UP : ArrowDirection.DOWN);
            }

            // Debug: ดูว่าหันไปทางไหน
//            System.out.println("Archer Direction: " + getDirection());
        }
    }



    

    public int getPositionOffset() {
        return positionOffset;
    }
    public void updateDirection(ArrowDirection newDirection) {
        this.arrowDirection = newDirection;
    }

    public double getY() {
		return y;
	}
	public void setY(double y) {
		this.y = y;
	}
	public double getX() {
		return x;
	}
	public void setX(double x) {
		this.x = x;
	}
	/**
     * สลับ State
     */
    public void setState(ArcherState newState) {
        if (newState == ArcherState.PRE_ATTACK) {
            currentFrame = 0;
        }
        this.currentState = newState;
    }
    
    public ArcherState getState() {
        return currentState;
    }

    public void setDirection(ArrowDirection arrowDirection) {
        this.arrowDirection = arrowDirection;
    }

    public ArrowDirection getDirection() {
        return arrowDirection;
    }

    public void setPositionOffset(int offset) {
        this.positionOffset = offset;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int level) {
        this.currentLevel = level;
        loadAnimations();  // โหลดอนิเมชั่นใหม่
        calculatePosition(turretX, turretY, level);  // อัปเดตตำแหน่งใหม่ตามเลเวลของป้อม
    }
}