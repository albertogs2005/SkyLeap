import java.awt.Graphics;
import java.awt.Image;

public class Flag {
    private int x, y;
    private int width = 50;
    private int height = 576; // altura completa del panel
    private Image flagImage;

    public Flag(int x, int y) {
        this.x = x;
        this.y = y;
        this.flagImage = ImageCache.get("/imagenes/meta.jpeg");
    }

    public int getX() { return x; }
    public int getY() { return y; }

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
