package sound;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SoundBar {
	private static final String MENUMUSICPATH = "SoundFX/Title Screen.wav";
	private static final String MUSICPATH = "SoundFX/Overworld Day.wav";
	private static final String CLICKSOUNDPATH = "SoundFX/tap-dull-betacut-1-00-00.wav";
	private static final String CHIMSOUNDPATH = "SoundFX/glass-ringing-tomas-herudek-3-00-00.wav";
	private static final String CRUMPLESOUNDPATH = "SoundFX/crumple-03-40747.wav";
	private static final String THUNDERSOUNDPATH = "SoundFX/thunder-big-30291.wav";

	
    private static final MediaPlayer MENU;
    private static final MediaPlayer MUSIC;
    private static final AudioClip CLICK;
    private static final AudioClip CHIM;
    private static final AudioClip CRUMPLE;
    private static final AudioClip THUNDER;

    
	private static final double DEFAULTMENUVOLUME = 0.5;
	private static final double DEFAULTMUSICVOLUME = 0.4;
	private static final double DEFAULTCLICKVOLUME = 0.9;
	private static final double DEFAULTCHIMVOLUME = 0.8;
	private static final double DEFAULTCRUMPLEVOLUME = 0.8;
	private static final double DEFAULTTHUNDERVOLUME = 1.0;
	private static boolean isMuted = false;
    
    static {
		Media menuMusicSound = new Media(ClassLoader.getSystemResource(MENUMUSICPATH).toString());
		MENU = new MediaPlayer(menuMusicSound);
		MENU.setVolume(DEFAULTMENUVOLUME);
    	
		Media musicSound = new Media(ClassLoader.getSystemResource(MUSICPATH).toString());
		MUSIC = new MediaPlayer(musicSound);
		MUSIC.setVolume(DEFAULTMUSICVOLUME);

		CLICK = new AudioClip(ClassLoader.getSystemResource(CLICKSOUNDPATH).toString());
		CLICK.setVolume(DEFAULTCLICKVOLUME);

		CHIM = new AudioClip(ClassLoader.getSystemResource(CHIMSOUNDPATH).toString());
		CHIM.setVolume(DEFAULTCHIMVOLUME);

		CRUMPLE = new AudioClip(ClassLoader.getSystemResource(CRUMPLESOUNDPATH).toString());
		CRUMPLE.setVolume(DEFAULTCRUMPLEVOLUME);

		THUNDER = new AudioClip(ClassLoader.getSystemResource(THUNDERSOUNDPATH).toString());
		THUNDER.setVolume(DEFAULTTHUNDERVOLUME);

    }
    
    public static void playMusic() {
    	MUSIC.setVolume(DEFAULTMUSICVOLUME);
    	MUSIC.setCycleCount(MediaPlayer.INDEFINITE);
    	MUSIC.play();
    }

    public static void stopMusic() {
    	MUSIC.stop();
    }

    
    public static void endMusic() {
    	MUSIC.setVolume(0.0);
    	MUSIC.stop();
    	MUSIC.dispose();
    }
    
    public static void playMenuMusic() {
    	MENU.setVolume(DEFAULTMENUVOLUME);
    	MENU.setCycleCount(MediaPlayer.INDEFINITE);
    	MENU.play();
    }

    public static void stopMenuMusic() {
    	MENU.stop();
    }
    
    
    
    public static void endMenuMusic() {
    	MENU.setVolume(0.0);
    	MENU.stop();
    	MENU.dispose();
    }

    public static void playClick() {
    	CLICK.play();
    }

    public static void playChim() {
    	CHIM.play();
    }

    public static void playCrumple() {
    	CRUMPLE.play();
    }
    
    public static void playThunder() {
    	THUNDER.play();
    }
    
	public static void toggleMute() {
		if (isMuted) {
			// Unmute — restore default volumes
			MUSIC.setVolume(DEFAULTMUSICVOLUME);
			CLICK.setVolume(DEFAULTCLICKVOLUME);
			CHIM.setVolume(DEFAULTCHIMVOLUME);
			CRUMPLE.setVolume(DEFAULTCRUMPLEVOLUME);
			THUNDER.setVolume(DEFAULTTHUNDERVOLUME);
			MENU.setVolume(DEFAULTMENUVOLUME);
			isMuted = false;
		} else {
			// Mute — set all volumes to 0
			MUSIC.setVolume(0);
			CLICK.setVolume(0);
			CHIM.setVolume(0);
			CRUMPLE.setVolume(0);
			THUNDER.setVolume(0);
			MENU.setVolume(0);
			isMuted = true;
		}
	}
	
	public static boolean isMuted() {
		return isMuted;
	}
}
