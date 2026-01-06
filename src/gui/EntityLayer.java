package gui;

import java.util.ArrayList;
import java.util.Comparator;

import entity.enemy.Monster;
import entity.spell.Thunder;
import entity.turret.Turret;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import logic.GameLogic;

public class EntityLayer extends Canvas {

    public EntityLayer() {
        super(GameLogic.getWidthPx(), GameLogic.getHeightPx());
    }

    /**
     * Render Monsters
     */
    public void render() {
    	new Thread(() -> {
    		Platform.runLater(() -> {
		        GraphicsContext gc = this.getGraphicsContext2D();
		
		        // Clear the canvas before rendering
		        gc.clearRect(0, 0, getWidth(), getHeight());
		
		        // Render all monsters
		        ArrayList<Monster> monsters = GameLogic.getInstance().getMonsters();
		        monsters.sort(Comparator.comparingDouble(t -> t.getBoundary().getY()));
		        for (Monster monster : monsters) {
		            monster.render(gc);
		        }
		        for (Monster monster : monsters) {
		            monster.renderHealthBar(gc);
		        }
		        
		        ArrayList<Turret> turrets = GameLogic.getInstance().getTurrets();
		        turrets.sort(Comparator.comparingDouble(t -> t.getBoundary().getY()));
		        for (Turret turret : turrets) {
		            turret.render(gc);
		        }
		        
		        ArrayList<Thunder> thunders = GameLogic.getInstance().getThunders();
		        thunders.sort(Comparator.comparingDouble(t -> t.getBoundary().getY()));
		        for (Thunder thunder : thunders) {
		            thunder.render(gc);
		        }
    		});
    	}).start();
    }

    /**
     * Add Monster to the EntityLayer
     */
    public void addMonster(Monster monster) {
        GameLogic.getInstance().getMonsters().add(monster);
        render(); // Render ใหม่เมื่อมีมอนสเตอร์เพิ่มเข้ามา
    }

    /**
     * Reset EntityLayer (Clear all monsters)
     */
    public void reset() {
        GameLogic.getInstance().getMonsters().clear();
        render(); // Render ใหม่เพื่อลบมอนสเตอร์ทั้งหมด
    }
}
