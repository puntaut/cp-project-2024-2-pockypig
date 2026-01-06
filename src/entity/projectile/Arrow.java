package entity.projectile;

import java.util.List;

import entity.enemy.Monster;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import logic.ImageLoader;

public class Arrow {
    private double x, y;  // ตำแหน่งของลูกธนู
    private double targetX, targetY;  // ตำแหน่งของมอนสเตอร์
    private Image arrowImage;  // รูปภาพลูกธนู
    private double speed;  // ความเร็วของลูกธนู

    public Arrow(double startX, double startY, double targetX, double targetY) {
        this.x = startX;
        this.y = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.speed = 1000;
        this.arrowImage = ImageLoader.pathToImg("archer-towers/3 Units/Arrow/13.png");
    }

    // อัปเดตตำแหน่งของลูกธนู
    public boolean update(double deltaTime, List<Monster> monsters) {
        // คำนวณทิศทางระหว่างอาร์เชอร์และมอนสเตอร์
        double angle = Math.atan2(targetY - y, targetX - x);  // คำนวณมุม

        // ปรับตำแหน่งของลูกธนูให้ไปยังมอนสเตอร์
        x += Math.cos(angle) * speed * deltaTime;
        y += Math.sin(angle) * speed * deltaTime;

        // ตรวจจับการชนกับมอนสเตอร์
        for (Monster monster : monsters) {
            if (isCollidingWithMonster(monster)) {
                return true;  // ถ้าชนแล้วคืนค่า true
            }
        }
        
        return false;  // ถ้ายังไม่ชน
    }

    // ตรวจสอบการชนกับมอนสเตอร์
    private boolean isCollidingWithMonster(Monster monster) {
        double distance = Math.sqrt(Math.pow(monster.getX() - x, 2) + Math.pow(monster.getY() - y, 2));
        
        return (distance < 15 );  // ระยะที่ต้องการให้เกิดการชน
    }

    // หมุนลูกธนูตามทิศทางที่คำนวณ
    public void render(GraphicsContext gc) {
        gc.save();  // บันทึกสถานะก่อนการหมุน
        gc.translate(x, y);  // เลื่อนตำแหน่งไปยังตำแหน่งของลูกธนู
        double angle = Math.atan2(targetY - y, targetX - x);
        gc.rotate(Math.toDegrees(angle));  // หมุนลูกธนูตามมุมที่คำนวณได้
        gc.drawImage(arrowImage, -arrowImage.getWidth() / 2, -arrowImage.getHeight() / 2);  // วาดลูกธนู
        gc.restore();  // กู้คืนสถานะ
    }

    // Getter และ Setter สำหรับตำแหน่ง
    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    // Getter และ Setter สำหรับตำแหน่งของมอนสเตอร์ (target)
    public double getTargetX() {
        return targetX;
    }

    public void setTargetX(double targetX) {
        this.targetX = targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public void setTargetY(double targetY) {
        this.targetY = targetY;
    }

    // Getter และ Setter สำหรับรูปภาพลูกธนู
    public Image getArrowImage() {
        return arrowImage;
    }

    public void setArrowImage(Image arrowImage) {
        this.arrowImage = arrowImage;
    }

    // Getter และ Setter สำหรับความเร็วของลูกธนู
    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }
}
