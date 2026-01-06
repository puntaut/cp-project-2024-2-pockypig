package map;

import java.util.ArrayList;
import java.util.List;

public class TileMap {
    private int[][] mapData;
    private int[][] mapDecorData;
    private int[][] mapHouseData;
    private List<int[]> spawnPoints;
    private List<int[]> endPoints;
    
    //Initialize Constructor
    public TileMap(int[][] mapData, int[][] mapDecorData, int[][] mapHouseData, int[][] spawnPoints, int[][] endPoints) {
        this.mapData = mapData;
        this.mapDecorData = mapDecorData;
        this.mapHouseData = mapHouseData;
        this.spawnPoints = new ArrayList<>();
        this.endPoints = new ArrayList<>();
        for (int[] point : spawnPoints) {
            this.spawnPoints.add(point);
        }
        for (int[] point : endPoints) {
            this.endPoints.add(point);
        }
    }
    
    //Get Tile Type
    public TileType getTileType(int col, int row) {
        if (row < 0 || row >= mapData.length || col < 0 || col >= mapData[0].length) {
            return TileType.FIELDS;
        }
        int value = mapData[row][col];
        return switch (value) {
            case 1 -> TileType.ROAD;
            default -> TileType.FIELDS; // 0
        };
    }
    
    public int getDecorTileInt(int col, int row) {
        if (row < 0 || row >= mapData.length || col < 0 || col >= mapData[0].length) {
            return 0;
        }
        return mapDecorData[row][col];
    }
    
    public int getHouseTileInt(int col, int row) {
        if (row < 0 || row >= mapData.length || col < 0 || col >= mapData[0].length) {
            return 0;
        }
        return mapHouseData[row][col];
    }
    
    public List<int[]> getSpawnPoints() {
        return spawnPoints;
    }
    
    public List<int[]> getEndPoints() {
        return endPoints;
    }
    
    public int getWidth() {
        return mapData[0].length;
    }
    
    public int getHeight() {
        return mapData.length;
    }
}
