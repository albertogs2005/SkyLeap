import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class Nivel5 extends JPanel {
    private BufferedImage backgroundImage;
    private Player player;
    private ArrayList<Platform> platforms;
    private int levelWidth = 5000;
    private Flag flag;

    // Cuatro portales: dos de invertir gravedad, dos de revertir
    private Portal portalInvertir1, portalRevertir1;
    private Portal portalInvertir2, portalRevertir2;

    public Nivel5() {
        setPreferredSize(new Dimension(1024, 576));
        initializeComponents();
        setupLevel();
    }

    private void initializeComponents() {
        player = new Player(200, 288);
        platforms = new ArrayList<>();

        try (InputStream is = getClass().getResourceAsStream("/imagenes/imagen4.jpeg")) {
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

        // ────────────────────────────────────────────────────
        // 1) Plataformas
        // ────────────────────────────────────────────────────
        int platformSpacing = 300;
        int platformWidth = 100;
        int gapHeight = 180;
        int extraHeight = 300;
        int lastPlatformX = 0;
        int[] upperHeights = {150, 170, 130, 160, 140, 120, 190, 150, 180, 130, 160, 150, 170, 140};

        for (int i = 0; i < upperHeights.length; i++) {
            lastPlatformX = 600 + i * platformSpacing;

            Platform upper = new Platform(
                lastPlatformX,
                -extraHeight,
                platformWidth,
                upperHeights[i] + extraHeight
            );
            Platform lower = new Platform(
                lastPlatformX,
                upperHeights[i] + gapHeight,
                platformWidth,
                576 - (upperHeights[i] + gapHeight) + extraHeight
            );

            upper.setRotateImage(true);

            if (i % 3 == 0) {
                upper.enableVerticalMovement(50, 2, true);
                lower.enableVerticalMovement(50, 2, false);
                upper.setLinkedPlatform(lower);
            }

            platforms.add(upper);
            platforms.add(lower);
        }

        // ────────────────────────────────────────────────────
        // 2) Portales
        // ────────────────────────────────────────────────────
        portalInvertir1  = new Portal(1600, 200, 80, 80, "imagenes/Portal_IN.png");
        portalRevertir1  = new Portal(3000, 200, 80, 80, "imagenes/Portal_RE.png");
        portalInvertir2  = new Portal(3800, 200, 80, 80, "imagenes/Portal_IN.png");
        portalRevertir2  = new Portal(4600, 200, 80, 80, "imagenes/Portal_RE.png");

        // ────────────────────────────────────────────────────
        // 3) Bandera al final
        // ────────────────────────────────────────────────────
        flag = new Flag(lastPlatformX + 300, 0);
    }

    // ────────────────────────────────────────────────────
    // Getters para GameLoop
    // ────────────────────────────────────────────────────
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

    public Flag getFlag() {
        return flag;
    }

    public Portal getPortalInvertir1() {
        return portalInvertir1;
    }

    public Portal getPortalRevertir1() {
        return portalRevertir1;
    }

    public Portal getPortalInvertir2() {
        return portalInvertir2;
    }

    public Portal getPortalRevertir2() {
        return portalRevertir2;
    }
}
