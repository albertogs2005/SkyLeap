import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import java.awt.Rectangle;
import java.net.URL;

public class Player {
    private int x, y;
    private double velocityY = 0;
    private final double GRAVITY = 0.8;
    private boolean gravedadInvertida = false;
    private int width = 70;
    private int height = 70;
    private Image playerImage;

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        URL url = getClass().getResource("/imagenes/player.png");
        if (url != null) {
            playerImage = new ImageIcon(url).getImage();
        } else {
            System.err.println("ERROR: No se encontró /imagenes/player.png en el classpath");
            playerImage = null;
        }
    }

    public void update() {
        velocityY += gravedadInvertida ? -GRAVITY : GRAVITY;
        y += velocityY;

        // limitar velocidad
        if (velocityY > 10) velocityY = 10;
        if (velocityY < -10) velocityY = -10;
    }

    public void jump() {
        velocityY = gravedadInvertida ? 10 : -10;
    }

    public void setGravedadInvertida(boolean estado) {
        gravedadInvertida = estado;
    }

    public boolean isGravedadInvertida() {
        return gravedadInvertida;
    }

    public void draw(Graphics g) {
        g.drawImage(playerImage, (int)x, (int)y, width, height, null);
    }

    public Rectangle getBounds() {
        int paddingX = 18; // prueba con 18, 20, o incluso 22
        int paddingY = 14; // y aquí igual hasta que encaje justo
        return new Rectangle(
            (int)x + paddingX,
            (int)y + paddingY,
            width - paddingX * 2,
            height - paddingY * 2
        );
    }
    
    // Getters y Setters necesarios:
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
