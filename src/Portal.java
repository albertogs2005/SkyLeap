import java.awt.*;
import java.net.URL;

import javax.swing.ImageIcon;

public class Portal {
    private int x, y, width, height;
    private Image portalImage;

    public Portal(int x, int y, int width, int height, String imagePath) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        new Rectangle(x, y, width, height);

        try {
            URL url = getClass().getResource("/" + imagePath);
            if (url != null) {
                this.portalImage = new ImageIcon(url).getImage();
            } else {
                System.err.println("No se pudo cargar la imagen del portal: " + imagePath);
                this.portalImage = null;
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen del portal: " + imagePath);
            e.printStackTrace();
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics g) {
        if (portalImage != null) {
            g.drawImage(portalImage, x, y, width, height, null);
        } else {
            g.setColor(Color.MAGENTA);
            g.fillOval(x, y, width, height);
        }
    }



    public boolean checkCollision(Player player) {
        return getBounds().intersects(player.getBounds());
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getX() {
        return x;
    }
}
