import java.awt.*;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import java.io.File;
import java.io.IOException;
import java.net.URL;

public class Platform {
    private int x, y;
    private int width, height;
    private Rectangle bounds;
    private Image platformImage;
    private boolean isMovingVertical = false;
    private int initialY, movementRange, verticalSpeed;
    private boolean movingDown = true;
    private Platform linkedPlatform;
    private boolean isLeader = false;
    private boolean rotateImage = false;

    // Método para activar la rotación
    public void setRotateImage(boolean rotate) {
        this.rotateImage = rotate;
    }

    // Habilita el movimiento vertical indicando claramente si es líder o no
    public void enableVerticalMovement(int range, int speed, boolean isLeader) {
        this.isMovingVertical = true;
        this.movementRange = range;
        this.verticalSpeed = speed;
        this.initialY = this.y;
        this.isLeader = isLeader;
    }

    // Vincula la plataforma seguidora
    public void setLinkedPlatform(Platform platform) {
        this.linkedPlatform = platform;
    }

    // Solo la plataforma líder controla el movimiento, la seguidora copia posición
    public void updateVerticalMovement() {
        if (!isMovingVertical) return;

        if (isLeader) {
            if (movingDown) {
                y += verticalSpeed;
                if (y >= initialY + movementRange) movingDown = false;
            } else {
                y -= verticalSpeed;
                if (y <= initialY - movementRange) movingDown = true;
            }

            bounds.setLocation(x, y);

            // La plataforma vinculada copia exactamente la posición (sin cálculo adicional)
            if (linkedPlatform != null) {
                int linkedY = y + height + 200; // mantiene siempre el mismo hueco (gapHeight) entre ambas
                linkedPlatform.setY(linkedY);
            }
        }
    }

    public Platform(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.bounds = new Rectangle(x, y, width, height);
        URL url = getClass().getResource("/imagenes/image.png");
        if (url != null) {
            this.platformImage = new ImageIcon(url).getImage();
        } else {
            System.err.println("ERROR: No se encontró /imagenes/image.png en el classpath");
            this.platformImage = null;
        }
    }

    // Método para cargar una imagen en la plataforma
    public void setImage(String imagePath) {
        try {
            this.platformImage = ImageIO.read(new File(imagePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        
        if (platformImage != null) {
            if (rotateImage) {
                // Rotar 180 grados alrededor del centro de la plataforma
                g2d.rotate(Math.toRadians(180), x + width / 2, y + height / 2);
            }
            g2d.drawImage(platformImage, x, y, width, height, null);
        } else {
            g2d.setColor(Color.GRAY);
            g2d.fillRect(x, y, width, height);
        }
    
        g2d.dispose();
    }
    
    
    // Método para obtener los límites de colisión
    public Rectangle getBounds() {
        int paddingX = rotateImage ? 10 : 6; // más tolerancia si está rotada
        int extraTop = rotateImage ? 0 : -12; // sólo extender hacia arriba si es una plataforma superior

        return new Rectangle(
            x + paddingX,
            y + extraTop,
            width - paddingX * 2,
            height - extraTop
        );
    }

    
    // Getters
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) {
        this.y = y;
        bounds.setLocation(x, y);
    }
}
