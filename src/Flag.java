import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;

import javax.swing.ImageIcon;

public class Flag {
    private int x, y;
    private int width = 50;
    private int height = 576; // altura completa del panel
    private Image flagImage;

    public Flag(int x, int y) {
        this.x = x;
        this.y = y;
        URL url = getClass().getResource("/imagenes/meta.jpeg");
        if (url != null) {
            this.flagImage = new ImageIcon(url).getImage();
        } else {
            System.err.println("No se pudo cargar la imagen de la bandera: /imagenes/meta.jpeg no existe en el classpath");
            this.flagImage = null;
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public void setX(int x) {
        this.x = x;
    }

    public void draw(Graphics g) {
        g.drawImage(flagImage, x, y, width, height, null);
    }

    public boolean checkCollision(Player player) {
        return player.getX() < x + width &&
               player.getX() + player.getWidth() > x &&
               player.getY() < y + height &&
               player.getY() + player.getHeight() > y;
    }
}
