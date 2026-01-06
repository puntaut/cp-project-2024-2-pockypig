package application;

import entity.base.Boundary;
import entity.base.Upgradeable;
import entity.spell.Thunder;
import entity.turret.ArcherTurret;
import entity.turret.Turret;
import gui.DynamicLayer;
import gui.GameLayer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import logic.CursorType;
import logic.GameLogic;
import map.TileMap;
import map.TileMapData;
import sound.SoundBar;

public class Main extends Application {
    private Turret currentSelectedTurret = null;
    private javafx.animation.AnimationTimer gameTimer = null; 

    @Override
    public void start(Stage primaryStage) {
    	primaryStage.setResizable(false);
    	primaryStage.setOnCloseRequest(e -> {
    	    SoundBar.endMenuMusic();
    	    Platform.exit();
    	    System.exit(0);
    	});

    	SoundBar.playMenuMusic();
        MainMenu mainMenu = new MainMenu();
        mainMenu.setOnPlay(() -> {

            startGameScene(primaryStage);
        });
        mainMenu.setOnContinue(()->{
        	int lastLevel = GameLogic.getInstance().getCurrentLevel();
        	if (lastLevel >= TileMapData.LEVEL_MAPS.size()) {
        		lastLevel = 1;
        	}
        	
            startGameSceneFromLevel(primaryStage, lastLevel);
        });
        mainMenu.setOnExit(() -> {
            javafx.application.Platform.exit();
        });
        mainMenu.setOnMute(()->{
        	if (mainMenu.isMuted()) {
        		SoundBar.toggleMute();
        	}else {
        		SoundBar.playMenuMusic();
        	}
        });

        Scene menuScene = new Scene(mainMenu, 1024, 768);
        primaryStage.setScene(menuScene);
        primaryStage.setTitle("Main Menu");
        primaryStage.show();
    }
    public void startGameScene(Stage stage) {
    	if (gameTimer != null) {
            gameTimer.stop();
        }
    	stage.setResizable(false);
    	stage.setOnCloseRequest(e -> {
    	    SoundBar.endMusic();
    	    Platform.exit();
    	    System.exit(0);
    	});
    	SoundBar.stopMenuMusic();
        SoundBar.playMusic();
        Label turretNameLabel = new Label("Select a turret to see details.");
        Label currentLevelLabel = new Label();
        Label maxLevelLabel = new Label();
        Label upgradePriceLabel = new Label("Upgrade Price: ");
        Label dataLabel = new Label("Money: " + GameLogic.getInstance().getMoney() + ", Current Wave : "+(GameLogic.getInstance().getCurrentWaveIndex()+1)+"/"+((TileMapData.WAVE_DATA.get(GameLogic.getInstance().getCurrentLevel())).size()+1));
        dataLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");

        Button menuBtn = new Button("Menu");
        menuBtn.setLayoutX(925);
        menuBtn.setLayoutY(10);
        menuBtn.setPrefSize(80, 40);
        menuBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 16;");

        AnchorPane menuOverlay = new AnchorPane();
        menuOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");
        menuOverlay.setPrefSize(1024, 768);
        menuOverlay.setVisible(false);
        menuOverlay.setMouseTransparent(false);

        VBox menuOptions = new VBox(20);
        menuOptions.setStyle(
            "-fx-background-image: url('Menu/SettingFrame.png');" +
            "-fx-background-size: 400px 300px;" +
            "-fx-background-repeat: no-repeat;" +  
            "-fx-background-position: center;" +   
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 15px;" +
            "-fx-padding: 50px 30px 30px 30px;"
        );
        menuOptions.setPrefSize(400, 300);
        menuOptions.setAlignment(Pos.CENTER);
        menuOptions.setSpacing(40);

        AnchorPane.setTopAnchor(menuOptions, (menuOverlay.getPrefHeight() - menuOptions.getPrefHeight()) / 2);
        AnchorPane.setLeftAnchor(menuOptions, (menuOverlay.getPrefWidth() - menuOptions.getPrefWidth()) / 2);

        Button settingsBtn = new Button();
        settingsBtn.setStyle(
            "-fx-background-image: url('Menu/Setting2.png');" +
            "-fx-background-size: 250px 60px;" +  
            "-fx-background-repeat: no-repeat;" +
            "-fx-background-position: center;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );
        settingsBtn.setPrefSize(250, 60);

        Button exitToMainBtn = new Button();
        exitToMainBtn.setStyle(
            "-fx-background-image: url('Menu/Exit2.png');" +
            "-fx-background-size: 250px 60px;" + 
            "-fx-background-repeat: no-repeat;" +
            "-fx-background-position: center;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );
        exitToMainBtn.setPrefSize(250, 60);

        Button closeBtn = new Button("X");
        closeBtn.setStyle(
            "-fx-background-color: red; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 15px;"
        );
        closeBtn.setPrefSize(30, 30);

        AnchorPane.setRightAnchor(closeBtn, (menuOverlay.getPrefWidth() - menuOptions.getPrefWidth()) / 2 - 15);
        AnchorPane.setTopAnchor(closeBtn, (menuOverlay.getPrefHeight() - menuOptions.getPrefHeight()) / 2 - 15);

        menuOptions.getChildren().addAll(settingsBtn, exitToMainBtn);

        menuOverlay.getChildren().addAll(menuOptions, closeBtn);

        menuBtn.setOnAction(e -> {
            menuOverlay.setVisible(true);
            menuOverlay.toFront();
            menuBtn.toFront();
        });

        closeBtn.setOnAction(e -> {
            menuOverlay.setVisible(false);
        });
        
        exitToMainBtn.setOnAction(e -> {
        	GameLogic.getInstance().resetGame();
        	SoundBar.stopMusic();
        	SoundBar.playMenuMusic();
        	
            Stage currentStage = (Stage) exitToMainBtn.getScene().getWindow();

            MainMenu mainMenu = new MainMenu();
            mainMenu.setOnPlay(() -> {

                currentStage.setIconified(false);
                startGameScene(currentStage);
            });
            mainMenu.setOnContinue(()->{
            	int lastLevel = GameLogic.getInstance().getCurrentLevel();
            	 if (!TileMapData.LEVEL_MAPS.containsKey(lastLevel)) {
            		 lastLevel = 1;
            	    }
            	
                startGameSceneFromLevel(stage, lastLevel);
            });
            mainMenu.setOnExit(() -> {
                Platform.exit();
            });
            mainMenu.setOnMute(()->{
            	if (mainMenu.isMuted()) {
            		SoundBar.toggleMute();
            	}else {
            		SoundBar.playMenuMusic();
            	}
            });

            Scene menuScene = new Scene(mainMenu, 1024, 768);
            currentStage.setScene(menuScene);
            currentStage.setTitle("Main Menu");
            currentStage.show();
        });
        Button muteBtn = new Button();
        muteBtn.setStyle(
                "-fx-background-image: url('Menu/Unmute.png');" +
                "-fx-background-size: 60px 60px;" +  
                "-fx-background-repeat: no-repeat;" +
                "-fx-background-position: center;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;"
            );
        boolean[] isMuted = {false};
        muteBtn.setOnAction(e -> {
            isMuted[0] = !isMuted[0];

            String imageUrl = isMuted[0] ? "Menu/UnmutePressed.png" : "Menu/Unmute.png";
            
            muteBtn.setStyle(
                "-fx-background-image: url('" + imageUrl + "');" +
                "-fx-background-size: 60px 60px;" +  
                "-fx-background-repeat: no-repeat;" +
                "-fx-background-position: center;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;"
            );

            if (isMuted[0]) {
                SoundBar.stopMusic();
            } else {
                SoundBar.playMusic();
            }
        });

        muteBtn.setPrefSize(60, 60);
        Button restartBtn = new Button();
        restartBtn.setOnAction(e -> {
            GameLogic.getInstance().restartGame();
            menuOptions.getChildren().clear();
        	menuOverlay.getChildren().clear();
        	AnchorPane.setRightAnchor(closeBtn, (menuOverlay.getPrefWidth() - menuOptions.getPrefWidth()) / 2 - 15);
            AnchorPane.setTopAnchor(closeBtn, (menuOverlay.getPrefHeight() - menuOptions.getPrefHeight()) / 2 - 15);
            menuOptions.getChildren().addAll(settingsBtn, exitToMainBtn);
            menuOverlay.getChildren().addAll(menuOptions, closeBtn);
            menuOverlay.setVisible(false);
        });
        restartBtn.setStyle(
                "-fx-background-image: url('Menu/RestartBtn.png');" +
                "-fx-background-size: 60px 60px;" +  
                "-fx-background-repeat: no-repeat;" +
                "-fx-background-position: center;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;"
            );
        restartBtn.setPrefSize(60, 60);
        Button closeBtn2 = new Button("X");
        closeBtn2.setStyle(
            "-fx-background-color: red; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 15px;"
        );
        closeBtn2.setPrefSize(30, 30);
        closeBtn2.setOnAction(e -> {
        	menuOptions.getChildren().clear();
        	menuOverlay.getChildren().clear();
        	AnchorPane.setRightAnchor(closeBtn, (menuOverlay.getPrefWidth() - menuOptions.getPrefWidth()) / 2 - 15);
            AnchorPane.setTopAnchor(closeBtn, (menuOverlay.getPrefHeight() - menuOptions.getPrefHeight()) / 2 - 15);
            menuOptions.getChildren().addAll(settingsBtn, exitToMainBtn);
            menuOverlay.getChildren().addAll(menuOptions, closeBtn);
            menuOverlay.setVisible(false);
        });
        settingsBtn.setOnAction(e ->{
        	menuOptions.getChildren().clear();
        	menuOverlay.getChildren().clear();

            AnchorPane.setRightAnchor(closeBtn2, (menuOverlay.getPrefWidth() - menuOptions.getPrefWidth()) / 2 - 15);
            AnchorPane.setTopAnchor(closeBtn2, (menuOverlay.getPrefHeight() - menuOptions.getPrefHeight()) / 2 - 15);

            menuOptions.getChildren().addAll(restartBtn, muteBtn);

            menuOverlay.getChildren().addAll(menuOptions, closeBtn2);
            
        });


        Button upgradeButton = new Button("Upgrade");
        upgradeButton.setDisable(true);

        Button sellTurretBtn = new Button("Sell Turret");
        sellTurretBtn.setDisable(true);
        
        VBox upgradePanel = new VBox(turretNameLabel, currentLevelLabel, maxLevelLabel, upgradePriceLabel, upgradeButton, sellTurretBtn);
        upgradePanel.setStyle("-fx-padding: 5; -fx-background-color: #ddd; -fx-border-color: #aaa;");
        upgradePanel.setVisible(false);

        GameLogic gameLogic = GameLogic.getInstance();
        gameLogic.startLevel(gameLogic.getCurrentLevel());
        
        TileMap tileMap = gameLogic.getTileMap();
        GameLayer gameLayer = new GameLayer(tileMap);

        Button buyTurretBtn = new Button("T");
        Button buyThunderBtn = new Button("⚡");
        Button trashOrSellBtn = new Button("X");

        buyTurretBtn.setPrefSize(50, 50);
        buyTurretBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 20;");
        buyThunderBtn.setPrefSize(50, 50);
        buyThunderBtn.setStyle("-fx-background-color: #ff9900; -fx-text-fill: white; -fx-font-size: 20;");
        trashOrSellBtn.setPrefSize(50, 50);
        trashOrSellBtn.setStyle("-fx-background-color: #ff2c2c; -fx-text-fill: white; -fx-font-size: 20;");

        buyTurretBtn.setLayoutX(487-75);
        buyTurretBtn.setLayoutY(700);
        buyThunderBtn.setLayoutX(562-75);
        buyThunderBtn.setLayoutY(700);
        trashOrSellBtn.setLayoutX(637-75);
        trashOrSellBtn.setLayoutY(700);

        buyTurretBtn.setOnAction(e -> {
            ArcherTurret newTurret = new ArcherTurret(new Boundary(0, 0, 64, 64));
            gameLayer.getDynamicLayer().turretPlacing(newTurret);
        });

        buyThunderBtn.setOnAction(e -> {
            Thunder newThunder = new Thunder("Thunder", new Boundary(0, 0, 64, 64));
            gameLayer.getDynamicLayer().thunderPlacing(newThunder);
        });
        
        trashOrSellBtn.setOnAction(e -> {
        	DynamicLayer dynamicLayer = gameLayer.getDynamicLayer();
            if (dynamicLayer.getCursorType() == CursorType.PLACING) {
            	if (dynamicLayer.getCurrentGrabbed() == Turret.class) {
            		SoundBar.playChim();
            		dynamicLayer.resetTurretPlacement();
            	} else if (dynamicLayer.getCurrentGrabbed() == Thunder.class) {
            		SoundBar.playChim();
            		dynamicLayer.resetThunderPlacement();
            	}
            } else if (dynamicLayer.getCursorType() == CursorType.SELECTING) {
                if (currentSelectedTurret != null) {

                	SoundBar.playChim();
                    currentSelectedTurret.removeTurret();
                    
                    gameLayer.getDynamicLayer().repaintSelecting();

                    upgradePanel.setVisible(false);

                    currentSelectedTurret = null;

                    // อัปเดตข้อมูลใน Upgrade 
                    updateInfoPanel(null, turretNameLabel, currentLevelLabel, maxLevelLabel, upgradePriceLabel, upgradeButton, sellTurretBtn);
                }
            }
        });

        // GameLayer Selection Logic
        gameLayer.getDynamicLayer().setTurretInfoPanel((turret) -> {
            currentSelectedTurret = turret;

            if (turret != null) {
                updateInfoPanel(turret, turretNameLabel, currentLevelLabel, maxLevelLabel, upgradePriceLabel, upgradeButton, sellTurretBtn);

                // Set upgrade panel to be next to the turret's boundary, with slight offset to the right
                Boundary turretBoundary = turret.getBoundary();
                upgradePanel.setLayoutX(turretBoundary.getX() + turretBoundary.getWidth() + 15); // +10 for offset
                upgradePanel.setLayoutY(turretBoundary.getY() + 15);
                upgradePanel.setVisible(true);
            } else {
                upgradePanel.setVisible(false);
            }
        });

        // Upgrade Button Action
        upgradeButton.setOnAction(e -> {
            if (currentSelectedTurret != null) {
            	if (currentSelectedTurret instanceof Upgradeable) {
            		Upgradeable upgradeableTurret = (Upgradeable) currentSelectedTurret;
            		upgradeableTurret.upgrade();
            	}
//                crumple.play();
                updateInfoPanel(currentSelectedTurret, turretNameLabel, currentLevelLabel, maxLevelLabel, upgradePriceLabel, upgradeButton, sellTurretBtn);
                gameLayer.getDynamicLayer().repaintSelecting();
            }
        });

        sellTurretBtn.setOnAction(e -> {
            if (currentSelectedTurret != null) {
                // ลบป้อมที่เลือก
                currentSelectedTurret.removeTurret();
                
                SoundBar.playChim();
                
                // รีเฟรชแผนที่ใน GameLayer
                gameLayer.getDynamicLayer().repaintSelecting();

                // ซ่อน Upgrade Panel
                upgradePanel.setVisible(false);

                // รีเซ็ตการเลือกป้อม
                currentSelectedTurret = null;

                // อัปเดตข้อมูลใน Upgrade Panel
                updateInfoPanel(null, turretNameLabel, currentLevelLabel, maxLevelLabel, upgradePriceLabel, upgradeButton, sellTurretBtn);
            }
        });

        // Create AnchorPane as the root container
        AnchorPane root = new AnchorPane();
        root.getChildren().addAll(gameLayer, buyTurretBtn, buyThunderBtn, trashOrSellBtn, upgradePanel, dataLabel);
        root.getChildren().addAll(menuBtn, menuOverlay);
        
//        // นำปุ่ม Menu และ Overlay ขึ้นด้านบนเสมอ
        Platform.runLater(() -> {
            menuBtn.toFront();
            menuOverlay.toFront();
        });
        

     // Adjust scene size to 1024x768
        Scene scene = new Scene(root, 1024, 768);
        stage.setScene(scene);
        stage.setTitle("Tower Defense");
        stage.show();

     // เพิ่มกราฟฟิก HP Bar ที่ตรงกลางด้านบน
        StackPane hpBarContainer = new StackPane(); // ใช้ StackPane แทน HBox หรือ AnchorPane
        hpBarContainer.setStyle("-fx-alignment: center; -fx-spacing: 10;");
        hpBarContainer.setPrefWidth(1024);  // กำหนดให้กินพื้นที่กว้างสุดของหน้าจอ
        hpBarContainer.setLayoutY(10);      // ตั้งค่า Y ให้อยู่ด้านบน
        
        // สร้าง Rectangle สำหรับ HP Bar
        Rectangle hpBar = new Rectangle();
        hpBar.setHeight(20);
        hpBar.setStyle("-fx-fill: green;");
        // วาง moneyLabel ใต้ HP Bar
        dataLabel.setLayoutX((1024 - dataLabel.getWidth()) / 2); // กึ่งกลางหน้าจอ
        dataLabel.setLayoutY(hpBarContainer.getLayoutY() + hpBar.getHeight() + 10); // ใต้ HP Bar

        // สร้าง Label เพื่อแสดงค่าของ HP ภายใน HP Bar
        Label hpValueLabel = new Label("100");
        hpValueLabel.setStyle("-fx-text-fill: black; -fx-font-size: 14px; -fx-font-weight: bold;");

        // ใส่ Rectangle และ Label ลงใน StackPane
        hpBarContainer.getChildren().add(hpBar);
        hpBarContainer.getChildren().add(hpValueLabel); // เพิ่ม Label ลงใน container
        
        // เพิ่ม StackPane ลงใน root
        root.getChildren().add(hpBarContainer);
        

        // คำนวณการตั้งค่า LayoutX ให้ตรงกลางหน้าจอ
        AnchorPane.setLeftAnchor(hpBarContainer, (1024.0 - hpBarContainer.getPrefWidth()) / 2);

        // Animation Timer (update HP Bar every frame)
        gameTimer =new javafx.animation.AnimationTimer() {
	            private long lastTime = 0;
	
	            @Override
	            public void handle(long now) {
	                if (lastTime == 0) {
	                    lastTime = now;
	                    return;
	                }
	                
	                
	                double deltaTime = (now - lastTime) / 1_000_000_000.0;
	                GameLogic.getInstance().update(deltaTime);
	                gameLayer.getEntityLayer().render();
	               
	                // Update money label
	                dataLabel.setText("Money: " + GameLogic.getInstance().getMoney() + ", Current Wave : "+(GameLogic.getInstance().getCurrentWaveIndex()+1)+"/"+(TileMapData.WAVE_DATA.get(GameLogic.getInstance().getCurrentLevel()).size()));
	                // อัปเดตตำแหน่ง moneyLabel ทุกเฟรม
	                dataLabel.setLayoutX((1024 - dataLabel.getWidth()) / 2);
	                dataLabel.setLayoutY(hpBarContainer.getLayoutY() + hpBar.getHeight() + 10);
	
	                // อัปเดต upgrade panel ทุกเฟรม
	                if (currentSelectedTurret != null) {
	                    updateInfoPanel(currentSelectedTurret, turretNameLabel, currentLevelLabel, maxLevelLabel, upgradePriceLabel, upgradeButton, sellTurretBtn);
	                    
	                    // อัปเดตตำแหน่ง upgrade panel ตาม boundary
	                    Boundary turretBoundary = currentSelectedTurret.getBoundary();
	                    upgradePanel.setLayoutX(turretBoundary.getX() + turretBoundary.getWidth() + 15);
	                    upgradePanel.setLayoutY(turretBoundary.getY() + 15);
	                }
	
	                // อัปเดตกราฟฟิก HP Bar ทุกเฟรม
	                double currentHP = GameLogic.getInstance().getPlayerHp();
	                double maxHP = 100;  // สมมติว่า Max HP เท่ากับ 100
	                double hpPercentage = currentHP / maxHP;
	
	                // เปลี่ยนสี HP Bar ตามเปอร์เซ็นต์
	                if (hpPercentage > 0.6) {
	                    hpBar.setStyle("-fx-fill: green;");
	                } else if (hpPercentage > 0.3) {
	                    hpBar.setStyle("-fx-fill: yellow;");
	                } else {
	                    hpBar.setStyle("-fx-fill: red;");
	                }
	
	                // อัปเดตความกว้างของ HP Bar
	                double newWidth = 250 * hpPercentage;
	                hpBar.setWidth(newWidth);  // ความกว้างของ HP Bar
	
	                // อัปเดตค่าที่แสดงใน Label ภายใน HP Bar
	                hpValueLabel.setText(String.format("%.0f", currentHP));
	
	                // คำนวณตำแหน่งใหม่ของ Label ให้แสดงอยู่ตรงกลางด้านล่างของ HP Bar
	                double hpBarWidth = hpBar.getWidth();
	                double hpValueLabelWidth = hpValueLabel.getWidth();
	
	                // จัดตำแหน่งของ Label ใหม่ให้มันตรงกลางล่าง
	                double newLayoutX = (hpBarWidth - hpValueLabelWidth) / 2; // คำนวณตำแหน่งใหม่
	                double newLayoutY = hpBar.getHeight() + 5; // ตำแหน่ง Y ใหม่ (ใต้ hpBar)
	                
	                hpValueLabel.setLayoutX(newLayoutX); // ตั้งค่าตำแหน่ง X ของ Label
	                hpValueLabel.setLayoutY(newLayoutY); // ตั้งค่าตำแหน่ง Y ของ Label
	
	                lastTime = now;
	            }
        };
        gameTimer.start();




    }

    public void startGameSceneFromLevel(Stage stage, int level) {
        // ใช้ level ที่เก็บไว้จาก GameLogic เพื่อเริ่มเกมที่เลเวลนั้น
        GameLogic gameLogic = GameLogic.getInstance();
        gameLogic.startLevel(level); // ฟังก์ชันที่ใช้โหลดข้อมูลเกมที่ระดับนั้นๆ
        
        // เริ่มเกมตามปกติ
        startGameScene(stage);  // ใช้ฟังก์ชันเดิมในการเริ่มเกม
    }

	/**
     * Updates the info panel with turret data.
     */
    private void updateInfoPanel(Turret turret, Label nameLabel, Label currentLevelLabel, Label maxLevelLabel, Label upgradePriceLabel, Button upgradeButton, Button sellTurretBtn) {
        if (turret == null) {
            nameLabel.setText("No turret selected.");
            currentLevelLabel.setText("");
            maxLevelLabel.setText("");
            upgradeButton.setDisable(true);
            sellTurretBtn.setDisable(true);
            return;
        }

        nameLabel.setText("Turret: " + turret.getName());
        currentLevelLabel.setText("Level: " + (turret.getCurrentLevel() + 1));
        maxLevelLabel.setText("Max Level: " + turret.getMaxLevel());
        if (turret instanceof Upgradeable) {
        	Upgradeable upgradeableTurret = (Upgradeable) turret;
        	upgradePriceLabel.setText("Upgrade Price: " + upgradeableTurret.getUpgradeCost() + "G");
        }

        upgradeButton.setDisable(false);
        sellTurretBtn.setDisable(false);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
