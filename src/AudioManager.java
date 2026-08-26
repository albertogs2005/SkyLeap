import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AudioManager {
    private static Clip backgroundMusic;
    private static FloatControl volumeControl;
    private static String currentTrack = "";
    private static int currentVolumeValue = 60;
    private static Clip soundEffect;
    private static Clip jumpSound;
    private static boolean effectsEnabled = true;
    private static final List<Clip> efectosActivos = Collections.synchronizedList(new ArrayList<>());
    // Los efectos no tienen slider propio; se dejan a un volumen fijo por debajo
    // de la música por defecto (antes sonaban a máxima ganancia y tapaban todo).
    private static final int VOLUMEN_EFECTOS = 80;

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

    private static void ajustarVolumen(Clip clip, int valuePercent) {
        try {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float range = control.getMaximum() - control.getMinimum();
            float gain = (range * (valuePercent / 100.0f)) + control.getMinimum();
            control.setValue(gain);
        } catch (IllegalArgumentException e) {
            // Esta línea no soporta control de volumen; se deja al nivel por defecto.
        }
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
            ajustarVolumen(soundEffect, VOLUMEN_EFECTOS);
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

    // A diferencia de reproducirEfecto, el salto reutiliza un único clip y corta
    // el anterior: se dispara muy seguido (cada pulsación de espacio) y solapar
    // copias del mismo sonido de ~2s hacía que se amontonaran y sonara fortísimo.
    public static void playJumpSound() {
        if (!effectsEnabled) return;

        try {
            InputStream raw = AudioManager.class.getResourceAsStream("/sonidos/Saltos.wav");
            if (raw == null) {
                System.err.println("No se encontró /sonidos/Saltos.wav en el classpath");
                return;
            }
            BufferedInputStream bis = new BufferedInputStream(raw);
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(bis);

            if (jumpSound != null && jumpSound.isRunning()) {
                jumpSound.stop();
                jumpSound.close();
            }

            jumpSound = AudioSystem.getClip();
            jumpSound.open(audioInput);
            ajustarVolumen(jumpSound, VOLUMEN_EFECTOS);
            jumpSound.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void playDeathSound() {
        reproducirEfecto("/sonidos/Muerte.wav");
    }

    public static void playLevelCompleteSound() {
        reproducirEfecto("/sonidos/Victoria.wav");
    }

    // A diferencia de playButtonSound (un solo clip reutilizado), estos efectos
    // usan un clip nuevo por reproducción para que no se corten entre sí si se
    // solapan (p. ej. un salto justo antes de morir).
    private static void reproducirEfecto(String resourcePath) {
        if (!effectsEnabled) return;

        try {
            InputStream raw = AudioManager.class.getResourceAsStream(resourcePath);
            if (raw == null) {
                System.err.println("No se encontró " + resourcePath + " en el classpath");
                return;
            }
            BufferedInputStream bis = new BufferedInputStream(raw);
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(bis);

            Clip clip = AudioSystem.getClip();
            clip.open(audioInput);
            ajustarVolumen(clip, VOLUMEN_EFECTOS);
            clip.addLineListener(evento -> {
                if (evento.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    efectosActivos.remove(clip);
                }
            });
            efectosActivos.add(clip);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
