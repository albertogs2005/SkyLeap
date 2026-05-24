import java.awt.*;
import java.net.URL;

import javax.swing.ImageIcon;

public class Missile {
    private int x, y;
    private int width = 90, height = 30;
    private int speed = 8;
    private boolean active = true;
    private Image misilImage;

    public Missile(int startX, int playerY) {
        this.x = startX;
        this.y = playerY;
        try {
            URL url = getClass().getResource("/imagenes/Misil.png");
            if (url != null) {
                misilImage = new ImageIcon(url).getImage();
            } else {
                System.err.println("No se pudo cargar la imagen del misil: /imagenes/Misil.png no existe en el classpath");
                misilImage = null;
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen del misil.");
            e.printStackTrace();
        }
    }

    // Mover siempre el misil a la izquierda, sin delay.
    public void update() {
        x -= speed;
        if (x + width < 0) {
            active = false;
        }
    }

    // Dibujar el misil en su X “mundial” (tú ya desplazas TODA la escena restando 4 a cada objeto,
    // así que aquí simplemente dibujas en x
    public void draw(Graphics g) {
        if (!active) return;
        Graphics2D g2d = (Graphics2D) g;
        if (misilImage != null) {
            g2d.drawImage(misilImage, x, y, width, height, null);
        } else {
            g2d.setColor(Color.ORANGE);
            g2d.fillRect(x, y, width, height);
        }
    }

    // Solo colisiona una vez que ha nacido (no hace falta mirar “launched”)
    public boolean checkCollision(Player player) {
        // Definimos un rectángulo de colisión un poco más estrecho:
        int colX   = x + 10;          // arranca 10px desde la izquierda del sprite
        int colY   = y + 5;           // quizá subimos 5px si el dibujo de arriba es transparente
        int colW   = width - 20;      // recortamos 10px a ambos lados (5 px a la izquierda y derecha)
        int colH   = height - 10;     // recortamos algo en alto si también sobra espacio arriba/abajo

        Rectangle missileBounds = new Rectangle(colX, colY, colW, colH);
        return missileBounds.intersects(player.getBounds());
    }


    public boolean isActive() {
        return active;
    }

    public int getX() {
        return x;
    }

    // Si necesitas reajustar la X en GameLoop (para que avance con el mundo antes de disparar)
    public void setX(int x) {
        this.x = x;
    }
}
