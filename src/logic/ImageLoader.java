package logic;

import java.util.ArrayList;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

public class ImageLoader {

	public static Image pathToImg(String path) {
//		return new Image(ClassLoader.getSystemResource(path).toString());
        try {
        	return new Image(ClassLoader.getSystemResource(path).toString());
        } catch (NullPointerException e) {
            System.out.println("Error loading sprite: " + path);
            return null;
        } 
//        catch (FileFoundException e) {
//        	return null;
//        }
	}
	
	public static ArrayList<Image> pathListToImgList(String[] stringList) {
		ArrayList<Image> imageList = new ArrayList<>();
		for (String path: stringList) {
			imageList.add(pathToImg(path));
		}
		return imageList;
	}
	
    public static WritableImage loadFrame(String path, int frameWidth, int frameHeight) {
        try {
            Image spriteSheet = new Image(ClassLoader.getSystemResource(path).toString());
            PixelReader reader = spriteSheet.getPixelReader();
            return new WritableImage(reader, 0, 0, frameWidth, frameHeight);
        } catch (Exception e) {
            System.out.println("Error loading sprite: " + path);
            return null;
        }
    }

    public static ArrayList<WritableImage> loadFrames(String path, int framesCount, int frameWidth, int frameHeight) {
        ArrayList<WritableImage> frames = new ArrayList<>();

        try {
            Image spriteSheet = pathToImg(path);
            PixelReader reader = spriteSheet.getPixelReader();
            int preCroppedWidth = ((int) spriteSheet.getWidth() / framesCount);
            int offset = (preCroppedWidth-frameWidth)/2;
            
            for (int i = 0; i < framesCount; i++) {
                frames.add(new WritableImage(reader, (i * preCroppedWidth) + offset, 0, frameWidth, frameHeight));
            }
        } catch (Exception e) {
            System.out.println("Error loading sprite: " + path);
        }

        return frames;
    }
    
    public static ArrayList<ArrayList<WritableImage>> loadFramesList(String[] pathList, int[] framesCountList, int frameWidth, int frameHeight) {
    	ArrayList<ArrayList<WritableImage>> framesList = new ArrayList<ArrayList<WritableImage>>();
    	for (int i = 0; i < pathList.length; i++) {
    		 framesList.add(loadFrames(pathList[i], framesCountList[i], frameWidth, frameHeight));
    	}
    	return framesList;
    }
}

