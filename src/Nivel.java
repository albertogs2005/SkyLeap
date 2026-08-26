import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import javax.imageio.ImageIO;

public abstract class Nivel {
    protected BufferedImage backgroundImage;
    protected Player player;
    protected ArrayList<Platform> platforms = new ArrayList<>();
    protected Flag flag;
    protected List<Portal> portales = new ArrayList<>();
    protected List<DisparoMisil> misilSpawns = new ArrayList<>();

    public record DisparoMisil(int frame, int altura) {}

    public Nivel() {
        player = new Player(200, 288);
        cargarFondo(getRutaFondo());
        setupLevel();
    }

    protected abstract String getRutaFondo();
    protected abstract void setupLevel();

    private void cargarFondo(String ruta) {
        try (InputStream is = getClass().getResourceAsStream(ruta)) {
            if (is == null) {
                System.err.println("ERROR: No se encontró " + ruta + " en el classpath");
            } else {
                backgroundImage = ImageIO.read(is);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Construye las plataformas superior/inferior a partir de un array de huecos y
    // devuelve la X de la última plataforma creada (usada para colocar la bandera).
    protected int construirPlataformas(int[] upperHeights, int spacing, int gapHeight,
                                        int width, int movRange, int movSpeed, IntPredicate esMovil) {
        int extraHeight = 300;
        int lastX = 0;

        for (int i = 0; i < upperHeights.length; i++) {
            lastX = 600 + i * spacing;

            Platform upper = new Platform(lastX, -extraHeight, width, upperHeights[i] + extraHeight);
            Platform lower = new Platform(lastX, upperHeights[i] + gapHeight, width,
                    576 - (upperHeights[i] + gapHeight) + extraHeight);

            upper.setRotateImage(true);

            if (esMovil.test(i)) {
                upper.enableVerticalMovement(movRange, movSpeed, true);
                lower.enableVerticalMovement(movRange, movSpeed, false);
                upper.setLinkedPlatform(lower);
            }

            platforms.add(upper);
            platforms.add(lower);
        }

        return lastX;
    }

    public Player getPlayer() { return player; }
    public ArrayList<Platform> getPlatforms() { return platforms; }
    public BufferedImage getBackgroundImage() { return backgroundImage; }
    public Flag getFlag() { return flag; }
    public List<Portal> getPortales() { return portales; }
    public List<DisparoMisil> getMisilSpawns() { return misilSpawns; }
}
