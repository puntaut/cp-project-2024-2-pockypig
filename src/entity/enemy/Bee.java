package entity.enemy;

import entity.base.Boundary;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import logic.Direction;

public class Bee extends Monster {
	public Bee(Boundary boundary) {
		super("Bee", boundary, MonsterType.BEE);
		this.setDirection(Direction.DOWN);
	}
	
	@Override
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
        
        //Polymorphism
        gc.setFill(Color.MAROON);
        gc.fillRect(barX, barY, filledWidth, barHeight);
    }
    
}
