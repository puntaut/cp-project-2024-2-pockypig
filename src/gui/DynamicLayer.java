package gui;

import java.util.ArrayList;
import java.util.function.Consumer;

import entity.base.Boundary;
import entity.spell.Thunder;
import entity.turret.Turret;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import logic.CursorType;
import logic.GameLogic;
import map.Tile;
import sound.SoundBar;

public class DynamicLayer extends Canvas{
	private CursorType cursorType = CursorType.NORMAL;
	private double mouseX;
	private double mouseY;
	
	private boolean isPlaceable;
	private Turret turretBeingPlaced;
	private Turret selectedTurret;
	private Thunder thunderBeingPlaced;
	private Class currentGrabbed;
	private Consumer<Turret> turretInfoPanelUpdater;
	
	public DynamicLayer() {
		super(GameLogic.getWidthPx(), GameLogic.getHeightPx());
		setupDefaultClickHandler();
	}
	
	public void turretPlacing(Turret turret) {
		
		this.turretBeingPlaced = turret;
		this.cursorType = CursorType.PLACING;
		this.currentGrabbed = Turret.class;
		
		if (!canAffordTurret()) {
			System.out.println("Not enough money to place this turret.");
			SoundBar.playChim();
		} else {
			SoundBar.playClick();
		}
		
		this.setOnMouseDragged(e -> {
			DynamicLayer.this.mouseX = e.getX();
			DynamicLayer.this.mouseY = e.getY();
			turretCheckRender();
		});
		
		this.setOnMouseMoved(e -> {
			DynamicLayer.this.mouseX = e.getX();
			DynamicLayer.this.mouseY = e.getY();
			turretCheckRender();
		});
		
        // Handle click to place turret
		this.setOnMouseClicked(e -> {
		    if (isPlaceable) {
		        placeTurret();
		        SoundBar.playClick();
		        resetTurretPlacement();
		    } else if (!canAffordTurret()) {
		        System.out.println("Not enough money to place this turret.");
		        SoundBar.playChim();
		        resetTurretPlacement();
		    } else {
		    	SoundBar.playChim();
		    	resetTurretPlacement();
		    }
		});
	}
	
	public void thunderPlacing(Thunder thunder) {
		
		this.thunderBeingPlaced = thunder;
		this.cursorType = CursorType.PLACING;
		this.currentGrabbed = Thunder.class;
		
		if (!canAffordThunder()) {
			System.out.println("Not enough money to cast thunder.");
			SoundBar.playChim();
		} else {
			SoundBar.playClick();
		}
		
		this.setOnMouseDragged(e -> {
			DynamicLayer.this.mouseX = e.getX();
			DynamicLayer.this.mouseY = e.getY();
			thunderCheckRender();
		});
		
		this.setOnMouseMoved(e -> {
			DynamicLayer.this.mouseX = e.getX();
			DynamicLayer.this.mouseY = e.getY();
			thunderCheckRender();
		});
		
        // Handle click to place turret
		this.setOnMouseClicked(e -> {
		    if (isPlaceable) {
		        placeThunder();
		        SoundBar.playThunder();
//		        click.play();
		        resetThunderPlacement();
		    } else if (!canAffordThunder()) {
		        System.out.println("Not enough money to cast thunder.");
		        SoundBar.playChim();
		        resetThunderPlacement();
		    } else {
		    	SoundBar.playChim();
		    	resetTurretPlacement();
		    }
		});

        
	}
	
    private void turretCheckRender() {
    	// This tileSize should be related to TurretTileSize!
        int tileSize = GameLogic.getTileSize();  // Assuming each tile is 32x32 px
        int mouseTileX = (int) Math.floor(( Math.max(this.mouseX - tileSize/2, 0) )/(double) tileSize);
        int mouseTileY = (int) Math.floor(( Math.max(this.mouseY - tileSize/2, 0) )/(double) tileSize);
//        boolean hasMoney = GameLogic.getInstance().getMoney() >= turretBeingPlaced.getPrice();
        
        int width = turretBeingPlaced.getBoundary().getDelta_x()/tileSize;
        int height = turretBeingPlaced.getBoundary().getDelta_y()/tileSize;

        try {
            isPlaceable = GameLogic.isPlaceable(mouseTileX, mouseTileY, width, height) && canAffordTurret();
        } catch (IndexOutOfBoundsException e) {
            isPlaceable = false;
        }

        repaintTurret();
    }
    
    private void thunderCheckRender() {

        try {
            isPlaceable = true;
            isPlaceable = isPlaceable && canAffordThunder();
        } catch (IndexOutOfBoundsException e) {
            isPlaceable = false;
        }

        repaintThunder();
    }
    
    public void resetAllPaint() {
        GraphicsContext gc = this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
    }
    
    public void repaintTurret() {
        GraphicsContext gc = this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        renderTurret(gc);
    }

    public void repaintSelecting() {
        GraphicsContext gc = this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        renderSelecting(gc);
    }
    
    public void repaintThunder() {
        GraphicsContext gc = this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        renderThunder(gc);
    }
    
    public void renderTurret(GraphicsContext gc) {
//        if (cursorType != CursorType.PLACING || turretBeingPlaced == null) return;

        final int tileSize = GameLogic.getTileSize();
        final double width = getWidth();
        final double height = getHeight();

        // Draw transparent grid
        gc.setStroke(Color.color(0.5, 0.5, 0.5, 0.3));
        gc.setLineWidth(1);

        int numCols = (int) (width / tileSize);
        int numRows = (int) (height / tileSize);

        for (int col = 0; col <= numCols; col++) {
            double x = col * tileSize;
            gc.strokeLine(x, 0, x, height);
        }

        for (int row = 0; row <= numRows; row++) {
            double y = row * tileSize;
            gc.strokeLine(0, y, width, y);
        }

        int drawX, drawY;
        if (isPlaceable) {
            int snapTileX = (int) (Math.max((mouseX - tileSize / 2), 0) / (double)tileSize);
            int snapTileY = (int) (Math.max((mouseY - tileSize / 2), 0) / (double)tileSize);
            drawX = snapTileX * tileSize;
            drawY = snapTileY * tileSize;
        } else {
            drawX = (int) mouseX - tileSize;
            drawY = (int) mouseY - tileSize;
        }

        // Draw 2x2 placement highlight box
        gc.setStroke(isPlaceable ? Color.GREEN : Color.RED);
        gc.setLineWidth(2);
        gc.strokeRect(drawX, drawY, tileSize * 2, tileSize * 2);

        // Draw turret preview
        gc.setGlobalAlpha(isPlaceable ? 0.8 : 0.4);
        turretBeingPlaced.getBoundary().setX(drawX);
        turretBeingPlaced.getBoundary().setY(drawY);
        turretBeingPlaced.renderAt(gc, drawX, drawY);
        gc.setGlobalAlpha(1.0);
    }

    
    public void renderSelecting(GraphicsContext gc) {
    	// Highlight selected turret
    	if (cursorType == CursorType.SELECTING && selectedTurret != null) {
//    		System.out.println("good");
    	    Boundary boundary = selectedTurret.getBoundary();
    	    double turretX = boundary.getX();
    	    double turretY = boundary.getY();
    	    double width = boundary.getDelta_x();
    	    double height = boundary.getDelta_y();
    	    
			Boundary attackBoundary = selectedTurret.getAttackBoundary();
//			double turretAttackX = attackBoundary.getX();
//			double turretAttackY = attackBoundary.getY();
			double attackWidth = Math.round(attackBoundary.getDelta_x());
			double attackHeight = Math.round(attackBoundary.getDelta_y());
			double turretAttackX = turretX-((attackWidth-width)/2);
			double turretAttackY = turretY-((attackHeight-height)/2);
			    	    
    	    gc.setStroke(Color.GREEN);
    	    gc.setLineWidth(2);
    	    gc.strokeRect(turretX, turretY, width, height);
    	    gc.setStroke(Color.GRAY);
    	    gc.setLineWidth(1);
    	    gc.strokeRect(turretAttackX, turretAttackY, attackWidth, attackHeight);
    	}
    }
    
    public void renderThunder(GraphicsContext gc) {
//        if (cursorType != CursorType.PLACING || thunderBeingPlaced == null) return;

        final int tileSize = GameLogic.getTileSize();
        final double width = getWidth();
        final double height = getHeight();

        // Draw transparent grid
        gc.setStroke(Color.color(0.5, 0.5, 0.5, 0.3));
        gc.setLineWidth(1);

        int numCols = (int) (width / tileSize);
        int numRows = (int) (height / tileSize);

        for (int col = 0; col <= numCols; col++) {
            double x = col * tileSize;
            gc.strokeLine(x, 0, x, height);
        }

        for (int row = 0; row <= numRows; row++) {
            double y = row * tileSize;
            gc.strokeLine(0, y, width, y);
        }

        int drawX, drawY;
        if (isPlaceable) {
            int snapTileX = (int) (Math.max((mouseX - tileSize / 2), 0) / (double)tileSize);
            int snapTileY = (int) (Math.max((mouseY - tileSize / 2), 0) / (double)tileSize);
            drawX = snapTileX * tileSize;
            drawY = snapTileY * tileSize;
        } else {
            drawX = (int) mouseX - tileSize;
            drawY = (int) mouseY - tileSize;
        }

        // Draw 2x2 placement highlight box
        gc.setStroke(isPlaceable ? Color.GREEN : Color.RED);
        gc.setLineWidth(2);
        gc.strokeRect(drawX, drawY, tileSize * 2, tileSize * 2);

        // Draw turret preview
        gc.setGlobalAlpha(isPlaceable ? 0.8 : 0.4);
        thunderBeingPlaced.getBoundary().setX(drawX);
        thunderBeingPlaced.getBoundary().setY(drawY);
        thunderBeingPlaced.renderAt(gc, drawX, drawY);
        gc.setGlobalAlpha(1.0);
    }
    
    private void placeTurret() {
        int tileSize = GameLogic.getTileSize();
        int snapTileX = (int) Math.floor((Math.max(this.mouseX - tileSize / 2, 0)) / (double) tileSize);
        int snapTileY = (int) Math.floor((Math.max(this.mouseY - tileSize / 2, 0)) / (double) tileSize);
        double placeX = snapTileX * tileSize;
        double placeY = snapTileY * tileSize;

        // Set final position of the turret and add it to the game
        turretBeingPlaced.getBoundary().setX(placeX);
        turretBeingPlaced.getBoundary().setY(placeY);

        // หักเงิน
        GameLogic.getInstance().subtractMoney(turretBeingPlaced.getPrice());
//        System.out.println(turretBeingPlaced.getPrice());

        GameLogic.getInstance().getTurrets().add(turretBeingPlaced);

        // Mark tiles as not placeable
        ArrayList<ArrayList<Tile>> allTilesMatrix = GameLogic.getInstance().getAllTilesMatrix();
        int width = turretBeingPlaced.getBoundary().getDelta_x()/tileSize;
        int height = turretBeingPlaced.getBoundary().getDelta_y()/tileSize;

        GameLogic.setTilePlaceable(false, snapTileX, snapTileY, width, height);
    }
    
    private void placeThunder() {
        int tileSize = GameLogic.getTileSize();
        int snapTileX = (int) Math.floor((Math.max(this.mouseX - tileSize / 2, 0)) / (double) tileSize);
        int snapTileY = (int) Math.floor((Math.max(this.mouseY - tileSize / 2, 0)) / (double) tileSize);
        double placeX = snapTileX * tileSize;
        double placeY = snapTileY * tileSize;

        // Set final position of the turret and add it to the game
        thunderBeingPlaced.getBoundary().setX(placeX);
        thunderBeingPlaced.getBoundary().setY(placeY);

        // หักเงิน
        GameLogic.getInstance().subtractMoney(thunderBeingPlaced.getPrice());

        GameLogic.getInstance().getThunders().add(thunderBeingPlaced);

    }

    public void resetTurretPlacement() {
        this.cursorType = CursorType.NORMAL;
        this.turretBeingPlaced = null;
        this.isPlaceable = false;
        
        this.currentGrabbed = null;

        // Clear all mouse handlers
        this.setOnMouseMoved(null);
        this.setOnMouseDragged(null);
        setupDefaultClickHandler();

//        repaintTurret();  // Clear the ghost
        resetAllPaint();
    }

    public void resetThunderPlacement() {
        this.cursorType = CursorType.NORMAL;
        this.thunderBeingPlaced = null;
        this.isPlaceable = false;
        
        this.currentGrabbed = null;

        // Clear all mouse handlers
        this.setOnMouseMoved(null);
        this.setOnMouseDragged(null);
        setupDefaultClickHandler();

//        repaintThunder();  // Clear the ghost
        resetAllPaint();
    }
    
    private void setupDefaultClickHandler() {
        this.setOnMouseClicked(e -> {
            double clickX = e.getX();
            double clickY = e.getY();
            
            boolean hitTurret = false;

            for (Turret turret : GameLogic.getInstance().getTurrets()) {
                Boundary boundary = turret.getBoundary();
                double turretX = boundary.getX();
                double turretY = boundary.getY();
                double width = boundary.getDelta_x();  // ความกว้างของป้อม
                double height = boundary.getDelta_y();  // ความสูงของป้อม

                // ตรวจสอบว่าคลิกที่ป้อม
                if (clickX >= turretX && clickX <= turretX + width &&
                    clickY >= turretY && clickY <= turretY + height) {
                    selectedTurret = turret;  // เลือกป้อม
                    SoundBar.playClick();
                    cursorType = CursorType.SELECTING;
                    hitTurret = true;
                    
                    // แสดงข้อมูลป้อม
                    showTurretInfoPanel(turret);

                    break;  // หยุดวนลูปเมื่อเจอป้อม
                }
            }
            
            if (!hitTurret) {
                selectedTurret = null;  // ถ้าไม่ได้คลิกที่ป้อม
                cursorType = CursorType.NORMAL;
                showTurretInfoPanel(null);
            }

            repaintSelecting();  // รีเฟรชการแสดงผล
        });
    }


    private void showTurretInfoPanel(Turret turret) {
        if (turretInfoPanelUpdater != null) {
            turretInfoPanelUpdater.accept(turret);
        }
    }
    
    public void setTurretInfoPanel(Consumer<Turret> updater) {
        this.turretInfoPanelUpdater = updater;
    }

    public Turret getSelectedTurret() {
        return this.selectedTurret;
    }

	public Consumer<Turret> getTurretInfoPanelUpdater() {
		return turretInfoPanelUpdater;
	}

	public void setTurretInfoPanelUpdater(Consumer<Turret> turretInfoPanelUpdater) {
		this.turretInfoPanelUpdater = turretInfoPanelUpdater;
	}
	
	private boolean canAffordTurret() {
	    if (turretBeingPlaced == null) return false;
	    return GameLogic.getInstance().getMoney() >= turretBeingPlaced.getPrice();
	}
	
	private boolean canAffordThunder() {
	    if (thunderBeingPlaced == null) return false;
	    return GameLogic.getInstance().getMoney() >= thunderBeingPlaced.getPrice();
	}

	public CursorType getCursorType() {
		return cursorType;
	}

	public void setCursorType(CursorType cursorType) {
		this.cursorType = cursorType;
	}

	public double getMouseX() {
		return mouseX;
	}

	public void setMouseX(double mouseX) {
		this.mouseX = mouseX;
	}

	public double getMouseY() {
		return mouseY;
	}

	public void setMouseY(double mouseY) {
		this.mouseY = mouseY;
	}

	public boolean isPlaceable() {
		return isPlaceable;
	}

	public boolean getPlaceable() {
		return isPlaceable;
	}
	
	public void setPlaceable(boolean isPlaceable) {
		this.isPlaceable = isPlaceable;
	}

	public Turret getTurretBeingPlaced() {
		return turretBeingPlaced;
	}

	public void setTurretBeingPlaced(Turret turretBeingPlaced) {
		this.turretBeingPlaced = turretBeingPlaced;
	}

	public Thunder getThunderBeingPlaced() {
		return thunderBeingPlaced;
	}

	public void setThunderBeingPlaced(Thunder thunderBeingPlaced) {
		this.thunderBeingPlaced = thunderBeingPlaced;
	}

	public void setSelectedTurret(Turret selectedTurret) {
		this.selectedTurret = selectedTurret;
	}

	public Class getCurrentGrabbed() {
		return currentGrabbed;
	}

	public void setCurrentGrabbed(Class currentGrabbed) {
		this.currentGrabbed = currentGrabbed;
	}

}