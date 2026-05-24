import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class Nivel2 extends JPanel {
    private BufferedImage backgroundImage;
    private Player player;
    private ArrayList<Platform> platforms;
    private int levelWidth = 3000;
    private Flag flag;
    private Portal portalInvertir;
    private Portal portalRevertir;

    public Nivel2() {
        setPreferredSize(new Dimension(1024, 576));
        initializeComponents();
        setupLevel();
    }

    private void initializeComponents() {
        player = new Player(200, 288);
        platforms = new ArrayList<>();

        try (InputStream is = getClass().getResourceAsStream("/imagenes/imagen2.jpeg")) {
            if (is == null) {
                System.err.println("ERROR: No se encontró /imagenes/imagen2.jpeg en el classpath");
            } else {
                backgroundImage = ImageIO.read(is);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupLevel() {
        platforms.clear();

        int platformSpacing = 300;
        int platformWidth = 100;
        int gapHeight = 180;
        int extraHeight = 300;
        int lastPlatformX = 0;

        int[] upperHeights = {
            140, 170, 160, 150, 180, 130, 200,
            120, 170, 160, 150, 160, 130, 180, 170, 150
        };

        portalInvertir = new Portal(1070, 200, 100, 100, "imagenes/Portal_IN.png"); 
        portalRevertir = new Portal(2250, 180, 100, 100, "imagenes/Portal_RE.png");

        for (int i = 0; i < upperHeights.length; i++) {
            lastPlatformX = 600 + i * platformSpacing;

            Platform upper = new Platform(lastPlatformX, -extraHeight, platformWidth, upperHeights[i] + extraHeight);
            Platform lower = new Platform(lastPlatformX, upperHeights[i] + gapHeight, platformWidth, 576 - (upperHeights[i] + gapHeight) + extraHeight);

            upper.setRotateImage(true);

            // Añadir movimiento a más plataformas
            if (i % 3 == 1 || i % 4 == 0 || i == 13) {
                upper.enableVerticalMovement(60, 2, true);
                lower.enableVerticalMovement(60, 2, false);
                upper.setLinkedPlatform(lower);
            }

            platforms.add(upper);
            platforms.add(lower);
        }

        flag = new Flag(lastPlatformX + 300, 0);
    }

    public Portal getPortalInvertir() {
        return portalInvertir;
    }

    public Portal getPortalRevertir() {
        return portalRevertir;
    }

    public Flag getFlag() {
        return flag;
    }

    public Player getPlayer() {
        return player;
    }

    public ArrayList<Platform> getPlatforms() {
        return platforms;
    }

    public BufferedImage getBackgroundImage() {
        return backgroundImage;
    }

    public int getLevelWidth() {
        return levelWidth;
    }
}