import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class Nivel1 extends JPanel {
    private BufferedImage backgroundImage;
    private Player player;
    private ArrayList<Platform> platforms;
    private int levelWidth = 3000; // Anchura del nivel
    private Flag flag; // Añadir bandera

    public Nivel1() {
        setPreferredSize(new Dimension(1024, 576));
        initializeComponents();
        setupLevel();
    }

    private void initializeComponents() {
        player = new Player(200, 288); // Centro vertical del panel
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
        int gapHeight = 200;
        int extraHeight = 300;
        int lastPlatformX = 0;
        int[] upperHeights = {150, 180, 130, 160, 170, 120, 190, 140, 160, 150};
    
        for (int i = 0; i < upperHeights.length; i++) {
            lastPlatformX = 600 + i * platformSpacing;
    
            Platform upper = new Platform(lastPlatformX, -extraHeight, platformWidth, upperHeights[i] + extraHeight);
            Platform lower = new Platform(lastPlatformX, upperHeights[i] + gapHeight, platformWidth, 576 - (upperHeights[i] + gapHeight) + extraHeight);
    
            // Activar rotación en plataformas superiores
            upper.setRotateImage(true);
    
            // Ejemplo de movimiento opcional
            if (i == 2 || i == 5 || i == 7) {
                upper.enableVerticalMovement(50, 2, true);
                lower.enableVerticalMovement(50, 2, false);
                upper.setLinkedPlatform(lower);
            }
    
            platforms.add(upper);
            platforms.add(lower);
        }
    
        flag = new Flag(lastPlatformX + 300, 0);
    }
    
    
    // Añadir Getter para la bandera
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