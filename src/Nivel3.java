import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class Nivel3 extends JPanel {
    private BufferedImage backgroundImage;
    private Player player;
    private ArrayList<Platform> platforms;
    private int levelWidth = 4000;
    private Flag flag;

    private Portal portalInvertir1;
    private Portal portalRevertir1;

    public Nivel3() {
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
        int gapHeight = 190;
        int extraHeight = 300;
        int lastPlatformX = 0;

        int[] upperHeights = {
            150, 180, 160, 140, 170, 130, 190,
            150, 160, 180, 120, 150, 160, 170,
            140, 190, 160, 180, 130, 170
        };

        for (int i = 0; i < upperHeights.length; i++) {
            lastPlatformX = 600 + i * platformSpacing;

            Platform upper = new Platform(lastPlatformX, -extraHeight, platformWidth, upperHeights[i] + extraHeight);
            Platform lower = new Platform(lastPlatformX, upperHeights[i] + gapHeight, platformWidth, 576 - (upperHeights[i] + gapHeight) + extraHeight);

            upper.setRotateImage(true);

            if (i % 4 == 2 || i == 5 || i == 13) {
                upper.enableVerticalMovement(50, 2, true);
                lower.enableVerticalMovement(50, 2, false);
                upper.setLinkedPlatform(lower);
            }

            platforms.add(upper);
            platforms.add(lower);
        }

        flag = new Flag(lastPlatformX + 300, 0);
        portalInvertir1 = new Portal(1300, 220, 80, 80, "imagenes/Portal_IN.png");
        portalRevertir1 = new Portal(2200, 220, 80, 80, "imagenes/Portal_RE.png");
    }

    public Player getPlayer() { return player; }
    public ArrayList<Platform> getPlatforms() { return platforms; }
    public BufferedImage getBackgroundImage() { return backgroundImage; }
    public Flag getFlag() { return flag; }
    public int getLevelWidth() { return levelWidth; }

    public Portal getPortalInvertir1() { return portalInvertir1; }
    public Portal getPortalRevertir1() { return portalRevertir1; }
}