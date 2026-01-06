package entity.turret;

import java.util.ArrayList;
import java.util.Collections;

import entity.archer.Archer;
import entity.archer.ArcherState;
import entity.base.Attackable;
import entity.base.Boundary;
import entity.base.Buyable;
import entity.base.Sellable;
import entity.base.Upgradeable;
import entity.enemy.Monster;
import entity.projectile.Arrow;
import javafx.scene.canvas.GraphicsContext;
import logic.GameLogic;
import sound.SoundBar;
 
public class ArcherTurret extends Turret implements Attackable, Buyable , Sellable , Upgradeable {

	private static final int[] TURRET_UPGRADE_COST = {10,20,30,40,50,80,100}; 
	private final double UPGRADE_FACTOR = 0.5;
	
	private ArrayList<Archer> archers;
	private TurretTargetMode turretTargetMode;
	private ArrayList<Monster> monstersInRange = new ArrayList<>();
	private boolean hasMonsterInRange;
	private int dps;

	private Boundary attackBoundary;
	private int upgradeCost;

	
	public ArcherTurret(Boundary boundary) {
        super("Archer Turret", boundary, TurretType.ARCHER);
        this.price = TURRET_UPGRADE_COST[0];
		this.upgradeCost = TURRET_UPGRADE_COST[1];
        this.sellPrice = price * SELL_FACTOR;
        
        this.setDps(5);
        this.archers = new ArrayList<>();
        this.attackBoundary = new Boundary(boundary.getX(), boundary.getY(), boundary.getWidth(), boundary.getHeight());
		this.buyAble = true;

		this.setTurretTargetMode(TurretTargetMode.WALKED_DISTANCE);
		
	}
    
	@Override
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
                    spawnArchers();
                      // สร้าง Archer หลังจากการอัปเกรด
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

    public void updateAttackBoundary() {
        double rangeOffset = 50 + (currentLevel * 10); // เพิ่มระยะการโจมตีเมื่ออัพเกรด
        attackBoundary.setX(getBoundary().getX() - rangeOffset);
        attackBoundary.setY(getBoundary().getY() - rangeOffset);
        attackBoundary.setWidth(getBoundary().getWidth() + (rangeOffset * 2));
        attackBoundary.setHeight(getBoundary().getHeight() + (rangeOffset * 2));
    }
    
    @Override
    public void update(double deltaTime) {
        updateFrame(deltaTime);

        // อัปเดต attackBoundary
        updateAttackBoundary();

        for (Archer archer : archers) {
            archer.update(deltaTime);  // อัปเดตการเคลื่อนไหวหรือการโจมตีของ Archer
        }

        hasMonsterInRange = hasMonsterInRange();
        monstersInRange = monstersInRange();
        
        if (hasMonsterInRange) {
        	for (Archer archer : archers) {
        		if (archer.getState() == ArcherState.IDLE) {  
        			Monster targetMonster = Collections.max(monstersInRange);
					archer.shoot(targetMonster.getX(), targetMonster.getY());
					targetMonster.takeDamage(this.getDps());
					  
					System.out.println("Archer is attacking Monster at x=" + targetMonster.getX() + ", y=" + targetMonster.getY());
					break;
        		}
        	}
        } else {
        	for (Archer archer : archers) {
	            if (archer.getState() == ArcherState.ATTACK) {
	                archer.setState(ArcherState.IDLE);
	            }
        	}
        }
    }
    
    public ArrayList<Monster> monstersInRange(){
    	ArrayList<Monster> monstersInRange = new ArrayList<>();
    	for (Monster monster : GameLogic.getInstance().getMonsters()) {
    		if (monster.getBoundary().intersects(attackBoundary)) {
    			monstersInRange.add(monster);
    		}
    	}
    	return monstersInRange;
    }
    
    public boolean hasMonsterInRange(){
    	for (Monster monster : GameLogic.getInstance().getMonsters()) {
    		if (monster.getBoundary().intersects(attackBoundary)) {
    			return true;
    		}
    	}
    	return false;
    }

    @Override
    public void render(GraphicsContext gc) {
        super.render(gc);
        
        for (Archer archer : archers) {
            archer.render(gc);
        }
    }

    public void upgrade() {
        if (currentLevel < maxLevel - 1 && currentTurretState != TurretState.UPGRADE) {
            int nextLevel = currentLevel + 1;
            int cost = TURRET_UPGRADE_COST[nextLevel];
            
            if (GameLogic.getInstance().getMoney() >= cost) {
                GameLogic.getInstance().subtractMoney(cost);
                System.out.println("Upgrading turret to level " + nextLevel + " for " + cost + " coins.");
                
                SoundBar.playCrumple();
                
//                System.out.println("OldSellPrice: " + sellPrice);
                sellPrice += UPGRADE_FACTOR*cost;
//                System.out.println("NewSellPrice: " + sellPrice);
                
                currentTurretState = TurretState.UPGRADE;
                currentFrame = 0;
                elapsedTime = 0;
//                spawnArchers();
                this.setDps(this.getDps() + (5 * (nextLevel + 1)));
//                System.out.println(nextLevel < LEVEL - 1);
                
                upgradeCost = nextLevel < maxLevel - 1 ? TURRET_UPGRADE_COST[nextLevel + 1] : 0;
//                System.out.println(TURRET_UPGRADE_COST[nextLevel + 1]);
            } else {
                System.out.println("Not enough money to upgrade turret.");
            }
        }
    }

    private void spawnArchers() {
        int numArchers = switch (currentLevel) {
            case 0, 1, 2 -> 1;
            case 3, 4 -> 2;
            default -> 4;
        };
        // ล้าง Archer เก่าและสร้างใหม่
        archers.clear();

        for (int i = 0; i < numArchers; i++) {
            Archer archer = new Archer(this.getBoundary().getX(), this.getBoundary().getY(), currentLevel, i);
            archer.calculatePosition(this.getBoundary().getX(), this.getBoundary().getY(), currentLevel);
            archers.add(archer);

            // Debug ตำแหน่ง Archer
            System.out.println("Archer " + i + " spawned at x=" + archer.getX() + ", y=" + archer.getY());
        }
    }

    public void attack(Monster monster) {
        for (Archer archer : archers) {
            if (archer.getState() == ArcherState.IDLE) {
                archer.shoot(monster.getX(), monster.getY());
                // สร้างลูกธนูและเพิ่มเข้าไปในรายการ
                Arrow arrow = new Arrow(archer.getX(), archer.getY(), monster.getX(), monster.getY());
                GameLogic.getInstance().addProjectile(arrow);  // เพิ่มลูกธนูไปยังการคำนวณโปรเจ็กไทล์
                monster.takeDamage(this.getDps());
                
                System.out.println("Archer is attacking Monster at x=" + monster.getX() + ", y=" + monster.getY());
                break; // ยิงมอนสเตอร์ตัวเดียวต่อ 1 Archer
            }
        }
    }

    @Override
    public int getPrice() {
        return price;
    }

    @Override
    public void buy() {
        if (this.isBuyable()) {
            GameLogic.getInstance().subtractMoney(price);
            System.out.println("Purchased Archer Turret for " + price);
        } else {
            System.out.println("Not enough money to buy Archer Turret.");
        }
    }


    @Override
    public double getSellPrice() {
        return sellPrice;
    }

    @Override
    public void sell() {
        GameLogic.getInstance().addMoney((int) sellPrice);
        System.out.println("Sold Archer Turret for " + sellPrice);
    }

	public TurretState getCurrentTurretState() {
		return currentTurretState;
	}

	public void setCurrentTurretState(TurretState currentTurretState) {
		this.currentTurretState = currentTurretState;
	}

	public Boundary getAttackBoundary() {
	    return attackBoundary;
	}
	
	public void setTurretTargetMode(TurretTargetMode targetMode) {
		this.turretTargetMode = targetMode;
	}
	
	public TurretTargetMode getTurretTargetMode() {
		return turretTargetMode;
	}
	
	 public int getDps() {
			return dps;
	}

	public void setDps(int dps) {
			this.dps = dps;
	}
	public int getUpgradeCost() {
	    return upgradeCost;
	}
	
	@Override
	public void removeTurret() {
	    // เพิ่มเงินจากการขาย
	    sell();
	    // เคลียร์ Archer ทั้งหมด
	    archers.clear(); 
	    // เคลียร์ Boundary และทำให้ Tile ที่ป้อมครอบคลุมสามารถวางใหม่ได้
	    int tileSize = GameLogic.getTileSize();
	    int snapTileX = (int) Math.floor(getBoundary().getX() / tileSize);
	    int snapTileY = (int) Math.floor(getBoundary().getY() / tileSize);
	    // รีเซ็ต 2x2 Tiles ให้สามารถวางป้อมได้
	    GameLogic.setTilePlaceable(true, snapTileX, snapTileY, boundary.getDelta_x()/tileSize, boundary.getDelta_y()/tileSize);
	    // ลบ Turret ออกจาก GameLogic
	    markForRemoval();
	    // เคลียร์ Attack Boundary
	    attackBoundary.setX(-1);
	    attackBoundary.setY(-1);
	    attackBoundary.setWidth(0);
	    attackBoundary.setHeight(0);
	    
	    System.out.println("Turret removed and space is now available for placing a new one.");
	}
	
	public boolean isBuyable() {
		if(GameLogic.getInstance().getMoney() >= price) {
			return this.buyAble = true;
		}
		else {
			return this.buyAble = false;
		}
	}

	public void setPrice(int price) {
		this.price = price;
	}	
}