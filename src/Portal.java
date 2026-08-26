import java.awt.*;

public class Portal {
    private int x, y, width, height;
    private Image portalImage;
    private boolean invierteGravedad;

    public Portal(int x, int y, int width, int height, String imagePath, boolean invierteGravedad) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.invierteGravedad = invierteGravedad;
        this.portalImage = ImageCache.get("/" + imagePath);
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

    public boolean invierteGravedad() {
        return invierteGravedad;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getX() {
        return x;
    }
}
