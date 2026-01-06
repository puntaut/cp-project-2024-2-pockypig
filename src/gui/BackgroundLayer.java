package gui;

import java.util.ArrayList;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import logic.GameLogic;
import logic.ImageLoader;
import map.Tile;
import map.TileMap;
import map.TileType;

public class BackgroundLayer extends Canvas {
    public static final int TILE_SIZE = GameLogic.getTileSize();
    public static final int WIDTH = GameLogic.getWidth();
    public static final int HEIGHT = GameLogic.getHeight();
    private TileMap tileMap;

    public BackgroundLayer(TileMap tileMap) {

        super(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        this.tileMap = tileMap;
        
        render(); // Render ครั้งแรก
    }

    /**
     * Render พื้นหลัง
     */
    private void render() {
        GraphicsContext gc = this.getGraphicsContext2D();

        gc.clearRect(0, 0, getWidth(), getHeight());  // เคลียร์ Canvas ก่อนการเรนเด

    	renderTile(gc);
    	renderDecorator(gc);
    	renderHouse(gc);
    }
    
    private void renderTile(GraphicsContext gc) {
        ArrayList<ArrayList<Tile>> tileMatrix = new ArrayList<ArrayList<Tile>>();
        for (int row = 0; row < HEIGHT; row++) {
        	ArrayList<Tile> tileList = new ArrayList<>();
            for (int col = 0; col < WIDTH; col++) {

            	Tile tile = tileMapToTile(tileMap, col, row);
                tileList.add(tile); //added

                WritableImage snapshotImage = tile.getImageView().snapshot(null, null);
                // วาด Tile ลงบนกริด
                gc.drawImage(snapshotImage, col * TILE_SIZE, row * TILE_SIZE);
            }
            tileMatrix.add(tileList);
        }
        GameLogic.getInstance().setAllTilesMatrix(tileMatrix);
    }
    
    private void renderDecorator(GraphicsContext gc) {
        for (int row = 0; row < HEIGHT; row++) {
            for (int col = 0; col < WIDTH; col++) {

                int decorNumber = tileMap.getDecorTileInt(col, row); // Decorate Added
                if (decorNumber != 0) {
	                Image image = decorNumberToImg(decorNumber);
	
	                if (decorNumber == 721) {
	                	ArrayList<ArrayList<Tile>> tileMatrix = GameLogic.getInstance().getAllTilesMatrix();
	                	int treeWidth = 2;
	                	int treeHeight = 3;
	                	GameLogic.setTilePlaceable(false, col, row, treeWidth, treeHeight);
	                	GameLogic.getInstance().setAllTilesMatrix(tileMatrix);
	                } else if (901 <= decorNumber && decorNumber <= 905) {
	                	ArrayList<ArrayList<Tile>> tileMatrix = GameLogic.getInstance().getAllTilesMatrix();
	                	int bushWidth = 1;
	                	int bushHeight = 1;
	                	GameLogic.setTilePlaceable(false, col, row, bushWidth, bushHeight);
	                	GameLogic.getInstance().setAllTilesMatrix(tileMatrix);
	                }
	                gc.drawImage(image, col * TILE_SIZE, row * TILE_SIZE);
                }
            }
        }
    }
    
    private void renderHouse(GraphicsContext gc) {
//        gc.clearRect(0, 0, getWidth(), getHeight());  // เคลียร์ Canvas ก่อนการเรนเดอร์
        for (int row = 0; row < HEIGHT; row++) {
            for (int col = 0; col < WIDTH; col++) {
                int houseNumber = tileMap.getHouseTileInt(col, row); // Decorate Added

                if (houseNumber != 0) {
                	Image image = houseNumberToImg(houseNumber);

	                if (houseNumber >= 701 && houseNumber <= 704) {
	//                	ArrayList<ArrayList<Tile>> tileMatrix = GameLogic.getInstance().getAllTilesMatrix();
	                	int notPlaceableWidth = 0;
	                	int notPlaceableHeight = 0;
	                	switch (houseNumber) {
		                	case (701) -> {
		                		notPlaceableWidth = 4;
		                		notPlaceableHeight = 4;
		                	}
		                	case (702) -> {
		                		notPlaceableWidth = 5;
		                		notPlaceableHeight = 4;
		                	}
		                	case (703) -> {
		                		notPlaceableWidth = 5;
		                		notPlaceableHeight = 5;
		                	}
		                	case (704) -> {
		                		notPlaceableWidth = 5;
		                		notPlaceableHeight = 5;
		                	}
	                	}
	                	GameLogic.setTilePlaceable(false, col, row, notPlaceableWidth, notPlaceableHeight);
	                }
	                gc.drawImage(image, col * TILE_SIZE, row * TILE_SIZE);
                }
            }
        }
    }
    
    private Tile tileMapToTile(TileMap tileMap, int col, int row) {
        TileType type = tileMap.getTileType(col, row);
//      String path0 = "fields-tileset/2 Objects";
		
		  // กำหนดตำแหน่งภาพตาม TileType
		int x_img = 4;  // Default เป็น FIELDS
		int y_img = 5;
		  
		boolean isPlaceable = true;
		
		switch (type) {
			case ROAD -> {
		        x_img = 4;
		        y_img = 5;
		        isPlaceable = false;
		    }
		    case FIELDS -> {
		        x_img = 5;
		        y_img = 4;
		    }
		}
  
  // สร้าง Tile และใช้ข้อมูลจาก x_img, y_img
//      System.out.println(isPlaceable);
		return new Tile(type, col, row, x_img, y_img, isPlaceable);
    }

    private Image decorNumberToImg(int decorNumber) {
        String path0 = "fields-tileset/2 Objects";
        String decorStr = String.valueOf(decorNumber);
        String path1 = "/";
        String path2 = "";
        if (decorStr.charAt(0) != '0') {
            switch (decorStr.charAt(0)) {
            	case '1' -> {
            		path1 += "1 Shadow";
            	}
            	case '2' -> {   
            		path1 += "2 Fence";
            	}
            	case '3' -> { 
            		path1 += "3 Pointer";
            	}
            	case '4' -> {  
            		path1 += "4 Stone";
            	}
            	case '5' -> {  
            		path1 += "5 Grass";
            	}
            	case '6' -> {   
            		path1 += "6 Flower";
            	}
            	case '7' -> {   		
            		path1 += "7 Decor";
            	}
            	case '8' -> {   	
            		path1 += "8 Camp";
            	}
            	case '9' -> {   	
            		path1 += "9 Bush";
            	}
            }
            path2 += "/" + String.valueOf(Integer.parseInt(Character.toString(decorStr.charAt(1))+Character.toString(decorStr.charAt(2))));
            path2 += ".png";
//            System.out.println(path0+path1+path2);
//            image = GameLogic.pathToImg(path0+path1+path2);
//            gc.drawImage(image, col * TILE_SIZE, row * TILE_SIZE);
        }

        return ImageLoader.pathToImg(path0+path1+path2);
    }
    
    private Image houseNumberToImg(int houseNumber) {
    	String path0 = "village-pixel-tileset/2 Objects";
        String houseStr = String.valueOf(houseNumber);
        String path1 = "/";
        String path2 = "";
        if (houseStr.charAt(0) != '0') {
            switch (houseStr.charAt(0)) {
            	case '1' -> {
            		path1 += "1 Shadow";
            	}
            	case '2' -> {   
            		path1 += "2 Stone";
            	}
            	case '3' -> { 
            		path1 += "3 Decor";
            	}
            	case '4' -> {  
            		path1 += "4 Box";
            	}
            	case '5' -> {  
            		path1 += "5 Grass";
            	}
            	case '6' -> {   
            		path1 += "6 Tent";
            	}
            	case '7' -> {   		
            		path1 += "7 House";
            	}
            }
            path2 += "/" + String.valueOf(Integer.parseInt(Character.toString(houseStr.charAt(1))+Character.toString(houseStr.charAt(2))));
            path2 += ".png";
        }

        return ImageLoader.pathToImg(path0+path1+path2);
    }
    /**
     * อัปเดต TileMap และ Render ใหม่
     */
    public void updateTileMap(TileMap newTileMap) {
        this.tileMap = newTileMap;
        
        render();  // Render ใหม่หลังจากอัปเดต TileMap
    }

    
}
