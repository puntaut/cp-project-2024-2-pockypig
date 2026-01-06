package map;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import logic.ImageLoader;

public class Tile {
    private int x_tile;
    private int y_tile;
    private int x_img;
    private int y_img;
    private final int FRAME_WIDTH = 32;
    private final int FRAME_HEIGHT = 32;
    private TileType tileType;
    private ImageView imageView;
    private static Image imageTileset;
    private static final String FIELDS_TILESET =  "fields-tileset/1 Tiles/FieldsTileset.png";
    private boolean isPlaceable;

    public Tile(TileType tileType, int x_tile, int y_tile, int x_img, int y_img, boolean isPlaceable) {
        this.x_tile = x_tile;
        this.y_tile = y_tile;
        this.x_img = x_img;
        this.y_img = y_img;
        this.setPlaceable(isPlaceable);

        if (tileType == TileType.FIELDS ||tileType == TileType.ROAD ) {
            this.tileType = tileType;
            Image image = ImageLoader.pathToImg(FIELDS_TILESET);
            if (imageTileset == null) {
                imageTileset = image;
            }
            this.imageView = new ImageView(imageTileset);
            this.imageView.setViewport(new Rectangle2D(x_img * FRAME_WIDTH, y_img * FRAME_HEIGHT, FRAME_WIDTH, FRAME_HEIGHT));
        }
    }
    
    public Tile(TileType tileType, int x_tile, int y_tile, int x_img, int y_img) {
        this.x_tile = x_tile;
        this.y_tile = y_tile;
        this.x_img = x_img;
        this.y_img = y_img;
        this.setPlaceable(true);

        if (tileType == TileType.FIELDS ||tileType == TileType.ROAD) {
            this.tileType = tileType;
            Image image = ImageLoader.pathToImg(FIELDS_TILESET);
            if (imageTileset == null) {
                imageTileset = image;
            }
            this.imageView = new ImageView(imageTileset);
            this.imageView.setViewport(new Rectangle2D(x_img * FRAME_WIDTH, y_img * FRAME_HEIGHT, FRAME_WIDTH, FRAME_HEIGHT));
        } 
    }
    


    public int getX_tile() {
        return x_tile;
    }

    public void setX_tile(int x_tile) {
        this.x_tile = x_tile;
    }

    public int getY_tile() {
        return y_tile;
    }

    public void setY_tile(int y_tile) {
        this.y_tile = y_tile;
    }

    public int getX_img() {
        return x_img;
    }

    public void setX_img(int x_img) {
        this.x_img = x_img;
    }

    public int getY_img() {
        return y_img;
    }

    public void setY_img(int y_img) {
        this.y_img = y_img;
    }

    public TileType getTileType() {
        return tileType;
    }

    public void setTileType(TileType tileType) {
        this.tileType = tileType;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public void setImageView(ImageView imageView) {
        this.imageView = imageView;
    }

    public static Image getImageTileset() {
        return imageTileset;
    }

    public static void setImageTileset(Image imageTileset) {
        Tile.imageTileset = imageTileset;
    }

    public int getFRAME_WIDTH() {
        return FRAME_WIDTH;
    }

    public int getFRAME_HEIGHT() {
        return FRAME_HEIGHT;
    }


    public boolean isPlaceable() {
        return isPlaceable;
    }

    public void setPlaceable(boolean placeable) {
        this.isPlaceable = placeable;
    }
}
