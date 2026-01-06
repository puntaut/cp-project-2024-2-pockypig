package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.media.AudioClip;
import map.TileMap;
import map.TileMapData;
import javafx.scene.text.Text;
import logic.GameLogic;
import map.TileMap;
import sound.SoundBar;

public class GameLayer extends StackPane {
    private BackgroundLayer backgroundLayer;
    private EntityLayer entityLayer;
    private DynamicLayer dynamicLayer;
    private static VBox skipWavePanel;
    private static VBox gameOverPanel;
    private static VBox winPanel;
    private static Pane skipWaveContainer;
    // เพิ่มตัวแปรเพื่อเก็บ TileMap ที่เป็นปัจจุบัน
    private TileMap currentTileMap;

    public GameLayer(TileMap tileMap) {
        // กำหนดค่าของ map ครั้งแรก
        this.currentTileMap = tileMap;
        backgroundLayer = new BackgroundLayer(currentTileMap);
        entityLayer = new EntityLayer();
        dynamicLayer = new DynamicLayer();

    	// สร้าง Pane แยกสำหรับ skipWavePanel
    	skipWaveContainer = new Pane();
    	skipWaveContainer.setPickOnBounds(false); // ไม่ให้ Pane ตัวนี้รับอีเวนต์นอกขอบเขต
    	skipWavePanel = new VBox();
    	skipWavePanel.setSpacing(10);
    	skipWavePanel.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5); -fx-padding: 10; -fx-background-radius: 10px;");
    	skipWavePanel.setVisible(false);
    	skipWavePanel.setAlignment(Pos.CENTER);
    	skipWavePanel.setPrefWidth(150);
    	skipWavePanel.setPrefHeight(100);
    	skipWavePanel.setLayoutX(GameLogic.getWidthPx() - skipWavePanel.getPrefWidth() - 10);
    	skipWavePanel.setLayoutY((GameLogic.getHeightPx() - skipWavePanel.getPrefHeight()) / 2);

    	Button skipWaveButton = new Button("Skip Wave");
    	Button noSkipButton = new Button("Don't Skip");

    	skipWaveButton.setOnAction(e -> {
    	    GameLogic.getInstance().startNextWave();
    	    SoundBar.playClick();
    	    hideSkipWavePanel(); // ซ่อนปุ่ม
    	});

    	// เมื่อเลือก Don't Skip
    	noSkipButton.setOnAction(e -> {
    	    System.out.println("Waiting for next wave...");
    	    SoundBar.playClick();
    	    hideSkipWavePanel(); // ซ่อนปุ่ม
    	});

    	skipWavePanel.getChildren().addAll(skipWaveButton, noSkipButton);
    	skipWaveContainer.getChildren().add(skipWavePanel);

        // สร้าง VBox สำหรับ Game Over
        gameOverPanel = new VBox();
        gameOverPanel.setSpacing(10);
        gameOverPanel.setAlignment(Pos.CENTER);
        gameOverPanel.setStyle("-fx-background-color: rgba(255, 0, 0, 0.7); -fx-padding: 20; -fx-background-radius: 10px;");
        gameOverPanel.setVisible(false);

        Text gameOverText = new Text("Game Over");
        gameOverText.setFill(Color.WHITE);
        gameOverText.setFont(Font.font(24));

        Button retryButton = new Button("Retry");
        retryButton.setOnAction(e -> {
            GameLogic.getInstance().restartGame();
            hideGameOverPanel();
        });

        gameOverPanel.getChildren().addAll(gameOverText, retryButton);

        // สร้าง VBox สำหรับ Win
        winPanel = new VBox();
        winPanel.setSpacing(10);
        winPanel.setAlignment(Pos.CENTER);
        winPanel.setStyle("-fx-background-color: rgba(0, 255, 0, 0.7); -fx-padding: 20; -fx-background-radius: 10px;");
        winPanel.setVisible(false);

        Text winText = new Text("You Win!");
        winText.setFill(Color.WHITE);
        winText.setFont(Font.font(24));

        Button nextLevelButton = new Button("Next Level");
        nextLevelButton.setOnAction(e -> {
            int nextLevel = GameLogic.getInstance().getCurrentLevel() + 1;
            // เช็กว่ามี nextLevel ใน LEVEL_MAPS หรือไม่
            if (!TileMapData.LEVEL_MAPS.containsKey(nextLevel)) {
                nextLevel = 1; // ถ้าไม่เจอให้กลับไปที่เลเวล 1
            }
            GameLogic.getInstance().startLevel(nextLevel); // เริ่มเกมใหม่ด้วยเลเวลถัดไป
            
            loadNextLevel(nextLevel);
            hideWinPanel();  // ซ่อนแผง Win
        });

        winPanel.getChildren().addAll(winText, nextLevelButton);

        this.getChildren().addAll(backgroundLayer, entityLayer, dynamicLayer, skipWaveContainer, gameOverPanel, winPanel);
    }

    
    public void loadNextLevel(int nextLevel) {
        TileMap newTileMap = GameLogic.getInstance().getTileMap();  // ดึงแผนที่ใหม่จาก GameLogic
        // รีเฟรชแผนที่ใน backgroundLayer
        this.currentTileMap = newTileMap;
        backgroundLayer = new BackgroundLayer(currentTileMap); // สร้าง BackgroundLayer ใหม่ด้วย TileMap ใหม่
        // ตั้งค่าใหม่ให้กับ backgroundLayer ใน GameLayer
        this.getChildren().clear();  // ล้าง Children ที่มีอยู่ก่อนหน้านี้
        
        this.getChildren().addAll(backgroundLayer, entityLayer, dynamicLayer, skipWaveContainer, gameOverPanel, winPanel);  // เพิ่ม Layer ใหม่

    }
    public static void showSkipWavePanel() {
        skipWavePanel.setVisible(true);
    }

    public static void hideSkipWavePanel() {
        skipWavePanel.setVisible(false);
    }

    public static void showGameOverPanel() {
    	GameLogic.getInstance().resetGame();
        gameOverPanel.setVisible(true);
    }

    public static void hideGameOverPanel() {
        gameOverPanel.setVisible(false);
    }

    public static void showWinPanel() {
        winPanel.setVisible(true);
    }

    public static void hideWinPanel() {
        winPanel.setVisible(false);
    }

    // ฟังก์ชันสำหรับการตั้งค่า BackgroundLayer ใหม่
    public void setBackgroundLayer(BackgroundLayer backgroundLayer) {
        this.backgroundLayer = backgroundLayer;
    }

    // ฟังก์ชันอื่นๆ สำหรับการดึงข้อมูลจาก Layer ต่างๆ
    public BackgroundLayer getBackgroundLayer() {
        return backgroundLayer;
    }

    public EntityLayer getEntityLayer() {
        return entityLayer;
    }

    public DynamicLayer getDynamicLayer() {
        return dynamicLayer;
    }
}
