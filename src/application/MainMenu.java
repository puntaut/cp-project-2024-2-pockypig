package application;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import logic.ImageLoader;

public class MainMenu extends StackPane {

    private Runnable onPlay;
    private Runnable onContinue;
    private Runnable onExit;
    private Runnable onMute;

    private Canvas canvas;

    private Image playIcon, playHoverIcon, playPressedIcon;
    private Image continueIcon, continueHoverIcon, continuePressedIcon;
    private Image exitIcon, exitHoverIcon, exitPressedIcon;
    private Image muteIcon, unmuteIcon, unmuteHoverIcon;


    private boolean isMuted = false;

    private Image background;
    private double bgX = 0;
    private double bgSpeed = 0.5;
    private boolean movingRight = true;
    private Image title;


    // ตัวแปร zoomFactor สำหรับการขยายหรือย่อขนาดของ background
    private double zoomFactor = 0.6; // ค่าเริ่มต้น 1 (ขนาดปกติ)
    
    public MainMenu() {
        this.canvas = new Canvas(1024, 768);
        this.getChildren().add(canvas);

        // โหลดรูปภาพ
        this.playIcon = ImageLoader.pathToImg("Menu/Play.png");
        this.playHoverIcon = ImageLoader.pathToImg("Menu/PlayPressed.png");
        this.playPressedIcon = playIcon;

        this.continueIcon = ImageLoader.pathToImg("Menu/Continue.png");
        this.continueHoverIcon = ImageLoader.pathToImg("Menu/ContinuePressed.png");
        this.continuePressedIcon = continueIcon;

        this.exitIcon = ImageLoader.pathToImg("Menu/Exit.png");
        this.exitHoverIcon = ImageLoader.pathToImg("Menu/ExitPressed.png");
        this.exitPressedIcon = exitIcon;

        this.unmuteIcon = ImageLoader.pathToImg("Menu/Unmute1.png");
        this.unmuteHoverIcon = ImageLoader.pathToImg("Menu/Mute1.png");
        this.muteIcon = unmuteHoverIcon;

        

        this.background = ImageLoader.pathToImg("Menu/Background.jpg");
        this.title = ImageLoader.pathToImg("Menu/GameTitle.png");
        setupClickHandlers();
        startBackgroundAnimation();
    }

    

    private void drawMenu() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // วาด Background พร้อม zoom
        if (background != null) {
            double width = background.getWidth() * zoomFactor; // ปรับขนาดภาพ background ตาม zoom
            double height = background.getHeight() * zoomFactor;
            double canvasWidth = canvas.getWidth();
            double canvasHeight = canvas.getHeight();

            // คำนวณว่าภาพ background จะถูกวาดที่ตำแหน่งไหน
            double bgXPos = bgX % width;
            double bgYPos = 0;

            // วาด Background ให้เต็มจอและเลื่อนแบบวนลูป
            gc.drawImage(background, bgXPos, bgYPos, width, height);

            // ตรวจสอบตำแหน่ง X ของภาพพื้นหลัง
            if (bgXPos < 0) {
                // เมื่อภาพเคลื่อนที่ถึงขอบซ้าย
                gc.drawImage(background, bgXPos + width, bgYPos, width, height); // วาดภาพที่ขวาของพื้นที่ที่ว่าง
            } else if (bgXPos > width) {
                // เมื่อภาพเคลื่อนที่ถึงขอบขวา
                gc.drawImage(background, bgXPos - width, bgYPos, width, height); // วาดภาพที่ซ้ายของพื้นที่ที่ว่าง
            } else {
                // วาดภาพพื้นหลังปกติ
                gc.drawImage(background, bgXPos, bgYPos, width, height);
            }

        }

        // วาด Title แบบไม่ซูม
        gc.drawImage(title, 0, 0, canvas.getWidth(), canvas.getHeight());

        // วาดปุ่ม Play
        if (playIcon != null) {
            gc.drawImage(playIcon, 412, 250, 200, 100);
        }

        // วาดปุ่ม Continue
        if (continueIcon != null) {
            gc.drawImage(continueIcon, 412, 370, 200, 100);
        }

        // วาดปุ่ม Exit
        if (exitIcon != null) {
            gc.drawImage(exitIcon, 412, 490, 200, 100);
        }

        // วาดปุ่ม Mute/Unmute
        Image currentMuteIcon = isMuted ? muteIcon : unmuteIcon;
        if (currentMuteIcon != null) {
            gc.drawImage(currentMuteIcon, 950, 720, 40, 40);
        }

        
    }

    private void startBackgroundAnimation() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double width = background.getWidth();

                // อัปเดตตำแหน่ง bgX
                bgX += movingRight ? bgSpeed : -bgSpeed;

                // ตรวจสอบและวนลูปภาพ Background
                if (bgX <= -width) {
                    bgX = 0;
                } else if (bgX >= 0) {
                    bgX = -width;
                }

                drawMenu();
            }
        }.start();
    }

    private void setupClickHandlers() {
        this.setOnMouseMoved(e -> {
            double x = e.getX();
            double y = e.getY();

            // Hover Play
            if (x >= 412 && x <= 612 && y >= 250 && y <= 350) {
                playIcon = playHoverIcon;
            } else {
                playIcon = ImageLoader.pathToImg("Menu/Play.png");
            }

            // Hover Continue
            if (x >= 412 && x <= 612 && y >= 370 && y <= 470) {
                continueIcon = continueHoverIcon;
            } else {
                continueIcon = ImageLoader.pathToImg("Menu/Continue.png");
            }

            // Hover Exit
            if (x >= 412 && x <= 612 && y >= 490 && y <= 590) {
                exitIcon = exitHoverIcon;
            } else {
                exitIcon = ImageLoader.pathToImg("Menu/Exit.png");
            }

            // Hover Mute/Unmute
            if (x >= 950 && x <= 1000 && y >= 720 && y <= 770) {
                unmuteIcon = unmuteHoverIcon;
            } else {
                unmuteIcon = ImageLoader.pathToImg("Menu/Unmute1.png");
            }

            drawMenu();
        });

        this.setOnMouseReleased(e -> {
            double x = e.getX();
            double y = e.getY();

            if (x >= 412 && x <= 612 && y >= 250 && y <= 350 && onPlay != null) {
                onPlay.run();
            } else if (x >= 412 && x <= 612 && y >= 370 && y <= 470 && onContinue != null) {
                onContinue.run();
            } else if (x >= 412 && x <= 612 && y >= 490 && y <= 590 && onExit != null) {
                onExit.run();
            } else if (x >= 950 && x <= 1000 && y >= 720 && y <= 770) {
                isMuted = !isMuted;
                if (onMute != null) onMute.run();
            }

            drawMenu();
        });
    }

    public boolean isMuted() {
		return isMuted;
	}

	public void setMuted(boolean isMuted) {
		this.isMuted = isMuted;
	}

	// เพิ่มการเปลี่ยนค่า zoomFactor สำหรับแค่ background
    public void setZoomFactor(double zoomFactor) {
        this.zoomFactor = zoomFactor;
        drawMenu();
    }

    public void setOnPlay(Runnable onPlay) {
        this.onPlay = onPlay;
    }

    public void setOnContinue(Runnable onContinue) {
        this.onContinue = onContinue;
    }

    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    public void setOnMute(Runnable onMute) {
        this.onMute = onMute;
    }

    
}
