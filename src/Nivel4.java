import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class Nivel4 extends JPanel {
    private BufferedImage backgroundImage;
    private Player player;
    private ArrayList<Platform> platforms;
    private ArrayList<Missile> missiles;
    private Portal portalInvertir1, portalRevertir1, portalInvertir2, portalRevertir2;
    private Flag flag;
    private int levelWidth = 5000;

    public Nivel4() {
        setPreferredSize(new Dimension(1024, 576));
        initializeComponents();
        setupLevel();
    }

    private void initializeComponents() {
        player = new Player(200, 288);
        platforms = new ArrayList<>();
        missiles = new ArrayList<>();

        try (InputStream is = getClass().getResourceAsStream("/imagenes/imagen3.jpeg")) {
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

        int spacing = 250;
        int width = 100;
        int gapHeight = 200;
        int extraHeight = 300;
        int lastX = 0;

        int[] heights = {150, 180, 120, 160, 140, 180, 130, 170, 110, 160,
                         150, 180, 140, 160, 130, 170, 120, 180, 140, 150};

        for (int i = 0; i < heights.length; i++) {
            lastX = 600 + i * spacing;

            Platform top = new Platform(lastX, -extraHeight, width, heights[i] + extraHeight);
            Platform bottom = new Platform(lastX, heights[i] + gapHeight, width, 576 - (heights[i] + gapHeight) + extraHeight);

            top.setRotateImage(true);

            if (i % 3 == 0) {
                top.enableVerticalMovement(60, 2, true);
                bottom.enableVerticalMovement(60, 2, false);
                top.setLinkedPlatform(bottom);
            }

            platforms.add(top);
            platforms.add(bottom);
        }

        // Crear portales con imagen y tamaño
        portalInvertir1 = new Portal(1800, 240, 80, 80, "imagenes/Portal_IN.png");
        portalRevertir1  = new Portal(2600, 180, 80, 80, "imagenes/Portal_RE.png");

        portalInvertir2 = new Portal(3200, 220, 80, 80, "imagenes/Portal_IN.png");
        portalRevertir2  = new Portal(3900, 220, 80, 80, "imagenes/Portal_RE.png");


        // Misiles
        missiles.add(new Missile(lastX - 1800, 200));
        missiles.add(new Missile(lastX - 1100, 300));
        missiles.add(new Missile(lastX - 500, 250));

        // Bandera final
        flag = new Flag(lastX + 400, 0);
    }

    public Player getPlayer() {
        return player;
    }

    public ArrayList<Platform> getPlatforms() {
        return platforms;
    }

    public ArrayList<Missile> getMissiles() {
        return missiles;
    }

    public Portal getPortalInvertir1() { return portalInvertir1; }
    public Portal getPortalRevertir1() { return portalRevertir1; }
    public Portal getPortalInvertir2() { return portalInvertir2; }
    public Portal getPortalRevertir2() { return portalRevertir2; }


    public Flag getFlag() {
        return flag;
    }

    public BufferedImage getBackgroundImage() {
        return backgroundImage;
    }

    public int getLevelWidth() {
        return levelWidth;
    }
}
