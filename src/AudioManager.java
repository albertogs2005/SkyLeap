import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class AudioManager {
    private static Clip backgroundMusic;
    private static FloatControl volumeControl;
    private static String currentTrack = "";
    private static int currentVolumeValue = 60;
    private static Clip soundEffect;
    private static boolean effectsEnabled = true;

    public static void playBackgroundMusic(String resourcePath) {
        try {
            // Abre el recurso desde dentro del JAR
            InputStream raw = AudioManager.class.getResourceAsStream(resourcePath);
            if (raw == null) {
                System.err.println("No se encontró recurso: " + resourcePath);
                return;
            }
            // Envuélvelo en BufferedInputStream para que Java Sound pueda hacer mark/reset
            BufferedInputStream bis = new BufferedInputStream(raw);
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(bis);

            // Si ya suena esa misma pista, no hagas nada
            if (currentTrack.equals(resourcePath) && backgroundMusic != null && backgroundMusic.isRunning()) {
                return;
            }
            // Si hay otra pista sonando, detenla
            if (backgroundMusic != null && backgroundMusic.isRunning()) {
                backgroundMusic.stop();
                backgroundMusic.close();
            }

            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioInput);

            // Ajusta el control de volumen
            volumeControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
            setVolume(currentVolumeValue); // ponle el volumen que hayas guardado

            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            currentTrack = resourcePath;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setVolume(int value) {
        currentVolumeValue = value;
        if (volumeControl != null) {
            float range = volumeControl.getMaximum() - volumeControl.getMinimum();
            float gain = (range * (value / 100.0f)) + volumeControl.getMinimum();
            volumeControl.setValue(gain);
        }
    }

    public static int getCurrentVolume() {
        return currentVolumeValue;
    }

    public static void playButtonSound() {
        if (!effectsEnabled) return;

        try {
            InputStream raw = AudioManager.class.getResourceAsStream("/sonidos/efecto.wav");
            if (raw == null) {
                System.err.println("No se encontró /sonidos/efecto.wav en el classpath");
                return;
            }
            BufferedInputStream bis = new BufferedInputStream(raw);
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(bis);

            // Si ya hay un clip cargado, detén y cierra
            if (soundEffect != null && soundEffect.isRunning()) {
                soundEffect.stop();
                soundEffect.close();
            }

            soundEffect = AudioSystem.getClip();
            soundEffect.open(audioInput);
            soundEffect.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void toggleEffects(boolean enabled) {
        effectsEnabled = enabled;
    }

    public static boolean areEffectsEnabled() {
        return effectsEnabled;
    }
}
