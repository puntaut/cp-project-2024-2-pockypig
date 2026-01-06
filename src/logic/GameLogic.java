package logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import entity.base.Boundary;
import entity.enemy.Bee;
import entity.enemy.Goblin;
import entity.enemy.Monster;
import entity.enemy.MonsterState;
import entity.enemy.Slime;
import entity.enemy.Wolf;
import entity.projectile.Arrow;
import entity.spell.Thunder;
import entity.turret.Turret;
import gui.GameLayer;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import map.Tile;
import map.TileMap;
import map.TileMapData;
import map.TileType;

public class GameLogic {
    private static GameLogic instance = null;
    private boolean isGameEnd;
    private boolean isGameWin;
    public static ArrayList<ArrayList<Tile>> allTilesMatrix;
    private CursorType cursorType = CursorType.NORMAL;
    private ArrayList<Monster> monsters;
    private ArrayList<Turret> turrets;
    private ArrayList<Thunder> thunders;
    private TileMap tileMap;
    private int currentLevel;
    private ArrayList<Arrow> projectiles = new ArrayList<>();

    private static final int WIDTH = 32;
    private static final int HEIGHT = 24;
    private static final int TILE_WIDTH = 32;
    private static final int TILE_HEIGHT = 32;
    private static final int IMG_WIDTH = 48;
    private static final int IMG_HEIGHT = 48;
    private static final int WIDTH_PX = TILE_WIDTH * WIDTH;
    private static final int HEIGHT_PX = TILE_HEIGHT * HEIGHT;
    
    private static final int FRAME_WIDTH = 48;
    private static final int FRAME_HEIGHT = 48;
    private static final double FRAME_DURATION = 0.15;
    private static final int TOTAL_FRAMES = 6;
    private static final int TILE_SIZE = 32;
    
    
    
    private int money;
    private int playerHp;
    private int currentWaveIndex = 0;
    // เพิ่มตัวแปรใน GameLogic
    private long lastWaveTime = 0;  // เวลาที่เริ่มต้นเวฟ
    public long timePassed = 0;    // เวลาที่ผ่านไป

    private final long WAVE_INTERVAL = 30 * 1000; // เวลาระหว่างแต่ละเวฟ (30 วินาที)
    private final long SKIP_THRESHOLD = 5 * 1000; // เวลาหลังจากผ่านไป 15 วินาที

    private boolean skipWaveSelected = false; // ตัวแปรเก็บการเลือก "skip" หรือ "ไม่ skip"
    private boolean skipWaveDisplayed = false;
    private Thread spawnThread = null;  // เพิ่มตัวแปรที่เก็บการ spawn thread
    

	private GameLogic() {
	    this.monsters = new ArrayList<>();
	    this.turrets = new ArrayList<>();
	    this.thunders = new ArrayList<>();
	    allTilesMatrix = new ArrayList<>();
	    this.currentLevel = 1;  // เริ่มต้นที่เลเวล 1
	    this.setMoney(100);
	    this.setPlayerHp(300);
	    this.startLevel(currentLevel);
	}
	public void startLevel(int level) {
	    System.out.println("StartLevel@" + level);
	    this.currentLevel = level;
	    this.isGameEnd = false;
	    this.isGameWin = false;
	    this.currentWaveIndex = 0;
	    this.setMoney(100);  // เงินเริ่มต้นสำหรับเกมใหม่
	    this.setPlayerHp(300);  // เลือดเริ่มต้นสำหรับเกมใหม่
	    this.lastWaveTime = System.currentTimeMillis();
	    this.timePassed = 0;
	    this.skipWaveSelected = false;
	    this.skipWaveDisplayed = false;

	    // ล้างมอนสเตอร์และป้อมที่มีอยู่แล้ว
	    this.monsters.clear();
	    this.turrets.clear();
	    this.projectiles.clear();
	    this.thunders.clear();

	    // เรียกใช้งานฟังก์ชัน loadLevel() เพื่อโหลดข้อมูลของเลเวลใหม่
	    loadLevel(level);  // เปลี่ยนการเรียกฟังก์ชัน loadLevel ตามระดับที่เลือก
	}

	
	

	 public void update(double deltaTime) {
		 	if(isGameEnd) {
		 		GameLayer.hideSkipWavePanel();
		 		return;
		 	}
		    if (!isGameEnd) {
		        long currentTime = System.currentTimeMillis();
		        timePassed = currentTime - lastWaveTime;
		        if (timePassed >= SKIP_THRESHOLD && timePassed < WAVE_INTERVAL && currentWaveIndex < TileMapData.WAVE_DATA.get(currentLevel).size() - 1) {
	                if (!skipWaveDisplayed) {
	                    GameLayer.showSkipWavePanel();
	                    skipWaveDisplayed = true;
	                }
	            }
		        if (timePassed >= WAVE_INTERVAL && !skipWaveSelected && monsters.isEmpty()) {
		            if (currentWaveIndex >= TileMapData.WAVE_DATA.get(currentLevel).size() - 1) {
		                // เวฟสุดท้าย
		                GameLayer.hideSkipWavePanel();
		                isGameEnd = true;
		                isGameWin = true;  // กำหนดเป็นชนะเกม
		                System.out.println("Game End - All waves completed");
		                showEndGameWindow();  // เรียกแสดงหน้าต่างผลลัพธ์
		            } else {
		            	GameLayer.hideSkipWavePanel();
	                    startNextWave();
		            }
		        }

		        if (playerHp <= 0) {
		            isGameEnd = true;
		            isGameWin = false;  
		            System.out.println("Game Over - Player died");
		            showEndGameWindow();
		        }

		        // อัพเดทมอนสเตอร์และป้อม
		        synchronized (monsters) {
		            Iterator<Monster> iterator = monsters.iterator();
		            
		            while (iterator.hasNext()) {
		                Monster monster = iterator.next();
		                int gridX = (int) (monster.getX() / TILE_SIZE);
		                int gridY = (int) (monster.getY() / TILE_SIZE);

		                if (isAtEndPoint(gridX, gridY)) {
		                    if (monster.getMonsterState() == MonsterState.WALK) {
		                        this.setPlayerHp(this.getPlayerHp() - monster.getCurrentHealth());

		                        monster.setState(MonsterState.ATTACK);
		                        monster.setSpeed(0.0);
		                    }
		                }

		                monster.update(deltaTime);

		                if (monster.isMarkedForRemoval()) {
		                    iterator.remove();
		                }
		            }
		        }

		        // อัพเดทป้อมและฟ้าผ่า
		        synchronized (turrets) {
		        	Iterator<Turret> iterator = turrets.iterator();
		        	
		        	while (iterator.hasNext()) {
		        		Turret turret = iterator.next();
		        		turret.update(deltaTime);
		        		if (turret.isMarkedForRemoval()) {
		        			iterator.remove();
		        		}
		        	}
		        }
		        
		        synchronized (thunders) {
		        	Iterator<Thunder> iterator = thunders.iterator();
		        	
		        	while (iterator.hasNext()) {
		        		Thunder thunder = iterator.next();
		        		thunder.update(deltaTime);
		        		if (thunder.isMarkedForRemoval()) {
		        			iterator.remove();
		        		}
		        	}
		        }
		    }
		}



    public void startNextWave() {
        // ถ้าไม่มีเวฟถัดไป
        if (currentWaveIndex >= TileMapData.WAVE_DATA.get(currentLevel).size()) {
            if (monsters.isEmpty()) {
            	currentWaveIndex++;
                isGameEnd = true;
                GameLayer.hideSkipWavePanel();
                System.out.println("Game End - All waves completed");
            }
            return;
        }

        // ให้เงินรางวัลหลังจากเวฟเสร็จ
        addMoney(50); // ปรับได้ตามต้องการ
        System.out.println("Wave completed! +50 money. Total: " + money);

        System.out.println("Starting wave " + (currentWaveIndex + 1));
        spawnWave(currentWaveIndex);

        currentWaveIndex++;
        lastWaveTime = System.currentTimeMillis(); // รีเซ็ตเวลาเริ่มเวฟ

        // รีเซ็ตตัวแปรสำหรับรอบถัดไป
        timePassed = 0;
        skipWaveSelected = false;
        skipWaveDisplayed = false;
    }

    public void loadLevel(int level) {
    	System.out.println("LoadLevel@"+level);
        // โหลดข้อมูลสำหรับระดับปัจจุบัน
    	// ตรวจสอบว่า TileMapData.LEVEL_MAPS มีข้อมูลสำหรับเลเวล 2 หรือไม่
        int[][] mapData = TileMapData.LEVEL_MAPS.get(level);  // ดึงข้อมูลแผนที่จาก TileMapData สำหรับระดับที่เลือก

        int[][] mapDecorData = TileMapData.LEVEL_MAPS_DECORATOR.get(level);
        int[][] mapHouseData = TileMapData.LEVEL_MAPS_HOUSE.get(level);
        int[][] spawnPoints = TileMapData.SPAWN_POINTS.get(level);
        int[][] endPoints = TileMapData.END_POINTS.get(level);

        if (mapData != null && spawnPoints != null && endPoints != null) {
            this.tileMap = new TileMap(mapData, mapDecorData, mapHouseData, spawnPoints, endPoints);
        }else {
        	this.tileMap = new TileMap(TileMapData.LEVEL_MAPS.get(1),TileMapData.LEVEL_MAPS_DECORATOR.get(1),TileMapData.LEVEL_MAPS_HOUSE.get(1),TileMapData.SPAWN_POINTS.get(1),TileMapData.END_POINTS.get(1));
        }

        // สร้างตารางข้อมูล Tile ใหม่
        for (int row = 0; row < HEIGHT; row++) {
            ArrayList<Tile> tileList = new ArrayList<>();
            for (int col = 0; col < WIDTH; col++) {
                Tile tile = new Tile(TileType.FIELDS, col, row, 5, 4);
                tileList.add(tile);
            }
            allTilesMatrix.add(tileList);
        }

        // รีเซ็ตข้อมูลเวฟสำหรับระดับปัจจุบัน
        List<int[]> waves = TileMapData.WAVE_DATA.get(level);
        if (waves == null) {
            System.out.println("No wave data for level: " + level);
        } 
    }

    private boolean isAtEndPoint(int gridX, int gridY) {
        List<int[]> endPoints = tileMap.getEndPoints();
        if (endPoints == null || endPoints.isEmpty()) return false;

        for (int[] endPoint : endPoints) {
            if (endPoint.length >= 2 && endPoint[0] == gridY && endPoint[1] == gridX) {
                return true;
            }
        }
        return false;
    }

    public void resetGame() {
    	if (spawnThread != null && spawnThread.isAlive()) {
            spawnThread.interrupt(); // หยุด thread
        }
        this.isGameEnd = true;
        this.isGameWin = false;
        this.currentWaveIndex = 0;
        this.money = 100;
        this.playerHp = 300;
        this.lastWaveTime = System.currentTimeMillis();
        this.timePassed = 0;
        this.skipWaveSelected = false;
        this.skipWaveDisplayed = false;

        // ลบมอนสเตอร์, ป้อม, โปรเจกไทล์ และฟ้าผ่า
        this.resetMonsters();
        this.turrets.clear();
        this.projectiles.clear();
        this.thunders.clear();

    }
    public void restartGame() {
    	if (spawnThread != null && spawnThread.isAlive()) {
            spawnThread.interrupt(); // หยุด thread
        }
        this.isGameEnd = false;
        this.isGameWin = false;
        this.currentWaveIndex = 0;
        this.money = 100;
        this.playerHp = 300;
        this.lastWaveTime = System.currentTimeMillis();
        this.timePassed = 0;
        this.skipWaveSelected = false;
        this.skipWaveDisplayed = false;

        // ลบมอนสเตอร์, ป้อม, โปรเจกไทล์ และฟ้าผ่า
        this.resetMonsters();
        this.turrets.clear();
        this.projectiles.clear();
        this.thunders.clear();
        
        startLevel(currentLevel);
    }

    

	public void spawnWave(int waveIndex) {
        // ดึงข้อมูล Wave ตามเลเวลปัจจุบัน
    	if(isGameEnd) {
	 		GameLayer.hideSkipWavePanel();
	 		spawnThread.interrupt(); 
	 		return;
	 	}
    	
        List<int[]> waves = TileMapData.WAVE_DATA.get(currentLevel);

        if (waves == null) {
            System.out.println("No waves found for level " + currentLevel);
            return;
        }

        if (waveIndex >= waves.size()) {
            System.out.println("All waves completed for level " + currentLevel);
            return;
        }

        int[] waveData = waves.get(waveIndex);
        List<int[]> spawnPoints = tileMap.getSpawnPoints();

        System.out.println("Spawning wave " + (waveIndex+1) + " for level " + currentLevel);
        System.out.println("Wave data: " + java.util.Arrays.toString(waveData));

        // สร้าง Thread ใหม่เพื่อให้ดีเลย์ในการ spawn มอนสเตอร์แต่ละตัว
        spawnThread = new Thread(() -> {
            try {
                for (int i = 0; i < waveData.length; i++) {
                    int spawnAmount = waveData[i];

                    for (int j = 0; j < spawnAmount; j++) {
                        int[] spawn = spawnPoints.get(0);
                        int col = spawn[1];
                        int row = spawn[0];
                        Boundary boundary = new Boundary(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                        if (i < 4) {
                            Monster monster = switch (i) {
                                case 0 -> new Slime(boundary);
                                case 1 -> new Goblin(boundary);
                                case 2 -> new Bee(boundary);
                                case 3 -> new Wolf(boundary);
                                default -> null;
                            };

                            if (monster != null) {
                                Monster finalMonster = monster;
                                Platform.runLater(() -> {
                                    synchronized (monsters) {
                                        monsters.add(finalMonster);
                                    }
                                    System.out.println("Spawned monster " + finalMonster.getClass().getSimpleName());
                                });
                            }
                        }

                        Thread.sleep(1000);
                    }

                }
            } catch (InterruptedException e) {
            	Thread.currentThread().interrupt();
            }
        });spawnThread.start();
    }
    
    public static void setTilePlaceable(boolean bool,int tile_x, int tile_y, int width, int height) {
    	for (int c = tile_x; c < tile_x + width; c++) {
    		for (int r = tile_y; r < tile_y + height; r++) {
    			if (c < WIDTH && r < HEIGHT) {
    				allTilesMatrix.get(r).get(c).setPlaceable(bool);
    			}
    		}
    	}
    }
    public void showEndGameWindow() {
	    // สร้างหน้าต่างแสดงผลลัพธ์เมื่อเกมจบ
	    Platform.runLater(() -> {
	        if (isGameWin) {
	            GameLayer.showWinPanel();
	        } else {
	            GameLayer.showGameOverPanel();
	        }
	    });
	}
    
    public static boolean isPlaceable(int tile_x, int tile_y, int width, int height) {
    	boolean isPlaceable = true;
    	for (int c = tile_x; c < tile_x + width; c++) {
    		for (int r = tile_y; r < tile_y + height; r++) {
    			if (c < WIDTH && r < HEIGHT) {
    				isPlaceable &= allTilesMatrix.get(r).get(c).isPlaceable();
    			}
    		}
    	}
    	return isPlaceable;
    }
    
    public void resetMonsters() {
        this.monsters.clear();
    }

    public boolean isGameEnd() {
        return isGameEnd;
    }

    public void setGameEnd(boolean gameEnd) {
        this.isGameEnd = gameEnd;
    }

    public boolean isGameWin() {
        return isGameWin;
    }

    public void setGameWin(boolean gameWin) {
        this.isGameWin = gameWin;
    }
    
    public ArrayList<Monster> getMonsters() {
        return monsters;
    }
    
    public ArrayList<Turret> getTurrets() {
        return turrets;
    }
    
    public ArrayList<Thunder> getThunders() {
        return thunders;
    }

	public static int getImgWidth() {
		return IMG_WIDTH;
	}

	public static int getImgHeight() {
		return IMG_HEIGHT;
	}

	public static int getFrameWidth() {
		return FRAME_WIDTH;
	}

	public static int getFrameHeight() {
		return FRAME_HEIGHT;
	}

	public static double getFrameDuration() {
		return FRAME_DURATION;
	}

	public static int getTotalFrames() {
		return TOTAL_FRAMES;
	}

	public static int getTileSize() {
		return TILE_SIZE;
	}
	public TileType getTileAt(int col, int row) {
        return tileMap.getTileType(col, row);
    }

    public TileMap getTileMap() {
        return tileMap;
    }

	public void setMonsters(ArrayList<Monster> monsters) {
		this.monsters = monsters;
	}
	
	public void setTurrets(ArrayList<Turret> turrets) {
		this.turrets = turrets;
	}
	
	public void setThunders(ArrayList<Thunder> thunders) {
		this.thunders = thunders;
	}
	
	public ArrayList<ArrayList<Tile>> getAllTilesMatrix() {
		return allTilesMatrix;
	}

	public void setAllTilesMatrix(ArrayList<ArrayList<Tile>> allTilesMatrixx) {
		allTilesMatrix = allTilesMatrixx;
	}

	public CursorType getCursorType() {
		return cursorType;
	}

	public void setCursorType(CursorType cursorType) {
		this.cursorType = cursorType;
	}

	public static int getWidth() {
		return WIDTH;
	}

	public static int getHeight() {
		return HEIGHT;
	}

	public static int getTileWidth() {
		return TILE_WIDTH;
	}

	public static int getTileHeight() {
		return TILE_HEIGHT;
	}
	
	public static int getWidthPx() {
		return WIDTH_PX;
	}

	public static int getHeightPx() {
		return HEIGHT_PX;
	}

	public void setCurrentLevel(int level) {
	    System.out.println("กำลังเปลี่ยนไปที่เลเวล " + level);
	    this.currentLevel = level;
	    loadLevel(level);  // โหลดแผนที่สำหรับเลเวลใหม่
	}



	public int getCurrentLevel() {
	    return currentLevel;
	}

    public void setMoney(int money) {
		this.money = money;
	}
	public int getMoney() {
	    return money;
	}

	public void addMoney(int amount) {
	    this.money += amount;
	    System.out.println("Money: " + money);
	}

	public void subtractMoney(int amount) {
	    this.money -= amount;
	}
	public void addProjectile(Arrow arrow) {
	    projectiles.add(arrow);
	}

	public ArrayList<Arrow> getProjectiles() {
	    return projectiles;
	}
	
	

	public int getPlayerHp() {
		return playerHp;
	}

	public void setPlayerHp(int playerHp) {
	    if (playerHp <= 0) {
	        this.playerHp = 0; // กำหนดให้เลือดไม่ต่ำกว่า 0
	    } else {
	        this.playerHp = playerHp;
	    }
	}	
	public int getCurrentWaveIndex() {
		return currentWaveIndex;
	}

	public void setCurrentWaveIndex(int currentWaveIndex) {
		this.currentWaveIndex = currentWaveIndex;
	}
	public static void setInstance(GameLogic instance) {
		GameLogic.instance = instance;
	}
	public static GameLogic getInstance() {
        if (instance == null) {
            instance = new GameLogic();
        }
        return instance;
    }


}