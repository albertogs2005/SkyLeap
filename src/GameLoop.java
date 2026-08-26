import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

public class GameLoop extends JPanel implements ActionListener {
    private Timer timer;
    private Player player;
    private ArrayList<Platform> platforms;
    private BufferedImage backgroundImage;
    private boolean gameOver = false;
    private PlayerControls controls;
    private Nivel nivel;
    private Flag flag;
    private int NivelActual = 0;
    private static boolean gameStarted = false;
    private int intentos = 1;
    private int intentosX = 200; // posición horizontal en el "mundo"
    private int intentosY = 150;  // altura fija en pantalla
    private Font fuenteRetro;
    public static GameLoop instanciaActiva;
    private static boolean pausaActiva = false;
    private PauseOverlay overlay;
    private List<Portal> portales = new ArrayList<>();
    private List<Missile> misiles = new ArrayList<>();
    private int frameCounter = 0;
    

    public GameLoop(int i) { 
        setPreferredSize(new Dimension(1024, 576));
        setFocusable(true);
        
        cargarFuenteRetro();
        overlay = new PauseOverlay(this, fuenteRetro);

        cargarNivel(i);

        controls = new PlayerControls(player);
        addKeyListener(controls);
    
        instanciaActiva = this;

        timer = new Timer(16, this);
        timer.start();

        for (KeyListener kl : getKeyListeners()) {
            removeKeyListener(kl);
        }

        addKeyListener(controls);

        SwingUtilities.invokeLater(() -> {
            requestFocusInWindow();  // pide foco después de que el componente esté visible
            grabFocus();             // fuerza el foco aunque Swing no lo quiera dar aún
        });

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        gameStarted = false;
    }

    // Muestra el overlay con los botones que apliquen; cada botón dispara la
    // acción de juego correspondiente (el overlay en sí no conoce esta lógica).
    private void mostrarOverlay(String tituloTexto, boolean incluirContinuar, boolean incluirSiguienteNivel) {
        overlay.mostrar(tituloTexto, incluirContinuar, incluirSiguienteNivel,
            () -> { // Continuar
                pausaActiva = false;
                timer.start();
            },
            () -> { // Reiniciar
                pausaActiva = false;
                resetGame();
            },
            () -> { // Siguiente Nivel
                NivelActual++;
                resetGame();
            },
            () -> { // Menú Principal
                pausaActiva = false;
                Window window = SwingUtilities.getWindowAncestor(this);
                if (window instanceof JFrame) window.dispose();
                new MenuPrincipal().setVisible(true);
            });
    }

    private void cargarFuenteRetro() {
        try {
            InputStream is = getClass().getResourceAsStream("/fuentes/Pixel.otf");
            fuenteRetro = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(28f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(fuenteRetro);
        } catch (Exception e) {
            e.printStackTrace();
            fuenteRetro = new Font("Monospaced", Font.BOLD, 28); // fallback
        }
    }
    
    public static void startGame() {
        gameStarted = true;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (pausaActiva) return; // Si el juego está en pausa, no actualizamos nada

        updateGame();
        repaint();
    }

    private void updateGame() {
        if (!gameStarted || gameOver) return;

        // ——————————————————————————————————————————
        // 1) Incrementamos frameCounter (común a todos los niveles)
        // ——————————————————————————————————————————
        frameCounter++;

        // ——————————————————————————————————————————
        // 2) Misiles: cada nivel define en qué frame y a qué altura lanza cada uno
        // ——————————————————————————————————————————
        for (Nivel.DisparoMisil spawn : nivel.getMisilSpawns()) {
            if (frameCounter == spawn.frame()) {
                misiles.add(new Missile(getWidth() + 90, spawn.altura()));
            }
        }

        // ——————————————————————————————————————————
        // 3) Actualizamos al jugador y al resto del mundo
        // ——————————————————————————————————————————
        player.update();
        intentosX -= 3;

        for (Platform platform : platforms) {
            platform.setX(platform.getX() - 4);
            platform.updateVerticalMovement();
        }

        if (flag != null) {
            flag.setX(flag.getX() - 4);
            if (flag.checkCollision(player)) {
                showLevelCompleteDialog();
                return;
            }
        }

        // ——————————————————————————————————————————
        // 6) Colisión con plataformas
        // ——————————————————————————————————————————
        for (Platform platform : platforms) {
            if (playerCollision(player, platform)) {
                gameOver = true;
                showGameOverDialog();
                return;
            }
        }
        if (player.getY() > getHeight() || player.getY() < 0) {
            gameOver = true;
            showGameOverDialog();
            return;
        }

        // ——————————————————————————————————————————
        // 7) Portales (invertir/revertir gravedad)
        // ——————————————————————————————————————————
        for (Iterator<Portal> it = portales.iterator(); it.hasNext();) {
            Portal p = it.next();
            p.setX(p.getX() - 4);
            if (p.checkCollision(player)) {
                player.setGravedadInvertida(p.invierteGravedad());
                it.remove();
            }
        }

        // ——————————————————————————————————————————
        // 8) Misiles: actualizar, colisión y eliminar
        // ——————————————————————————————————————————
        for (Iterator<Missile> it = misiles.iterator(); it.hasNext();) {
            Missile m = it.next();
            m.update();

            if (m.checkCollision(player)) {
                gameOver = true;
                showGameOverDialog();
                return;
            }
            if (!m.isActive()) {
                it.remove();
            }
        }
    }

    // Método sencillo para detectar colisiones estilo Flappy Bird
    private boolean playerCollision(Player player, Platform platform) {
        Rectangle playerBounds = player.getBounds(); // usar exactamente el mismo bounds
        Rectangle platformBounds = new Rectangle(
            platform.getX(), platform.getY(),
            platform.getWidth(), platform.getHeight()
        );
        return playerBounds.intersects(platformBounds);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Dibujar fondo sin estirarlo
        if (backgroundImage != null) {
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            int bgWidth = backgroundImage.getWidth(null);
            int bgHeight = backgroundImage.getHeight(null);
            
            // Calculamos la escala manteniendo la relación de aspecto
            double scaleX = (double) panelWidth / bgWidth;
            double scaleY = (double) panelHeight / bgHeight;
            double scale = Math.max(scaleX, scaleY); // Escalar para cubrir toda la pantalla sin dejar espacios en blanco
            
            int newWidth = (int) (bgWidth * scale);
            int newHeight = (int) (bgHeight * scale);
            
            // Centrar la imagen para que no quede en la esquina superior izquierda
            int x = (panelWidth - newWidth) / 2;
            int y = (panelHeight - newHeight) / 2;
            
            g.drawImage(backgroundImage, x, y, newWidth, newHeight, null);
        }
        
        // Dibujar plataformas
        for (Platform platform : platforms) {
            platform.draw(g);
        }

        // Dibujar bandera
        if (flag != null) {
            flag.draw(g); 
        }

        // Dibujar jugador usando su imagen:
        player.draw(g);



        // Mensaje inicial si no ha empezado el juego
        if (!gameStarted) {
            g.setColor(new Color(0,0,0,170));
            g.fillRect(0, 0, getWidth(), getHeight());

            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(Color.WHITE);
            g2d.setFont(fuenteRetro); // 👈 fuente retro ya cargada

            String textoInicio = "Presiona SPACE para comenzar";
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(textoInicio);

            int x = (getWidth() - textWidth) / 2;
            int y = getHeight() / 2;

            g2d.drawString(textoInicio, x, y);
        }
  

        // Mostrar contador de intentos en la esquina superior izquierda
        if (intentosX > -200) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setFont(fuenteRetro);
            FontMetrics fm = g2d.getFontMetrics();
            String texto = "Intentos: " + intentos;
            int textWidth = fm.stringWidth(texto);

            g2d.setColor(Color.WHITE);
            g2d.drawString(texto, intentosX - textWidth / 2, intentosY);
        }

        // ——— Dibujo de portales ———
        for (Portal p : portales) p.draw(g);
        // ——— Dibujo de misiles ———
        for (Missile m : misiles) {
            m.draw(g);
        }

    }

    private void showGameOverDialog() {
        timer.stop();
        AudioManager.playDeathSound();
        mostrarOverlay("Game Over", false, false);

    }

    private void showLevelCompleteDialog() {
        timer.stop();
        AudioManager.playLevelCompleteSound();
        Progreso.registrarNivelCompletado(NivelActual, intentos);
        mostrarOverlay("¡Nivel Completado!", false, true);
        intentos = 0;
    }

         
    public static void pauseGame() {
        if (instanciaActiva == null || !gameStarted || instanciaActiva.gameOver || pausaActiva) return;
        if (!instanciaActiva.isDisplayable()) return;

        pausaActiva = true;
        instanciaActiva.timer.stop();

        instanciaActiva.mostrarOverlay("Juego en pausa", true, false);
    }

    private static final java.util.Map<Integer, java.util.function.Supplier<Nivel>> NIVELES = java.util.Map.of(
        1, Nivel1::new,
        2, Nivel2::new,
        3, Nivel3::new,
        4, Nivel4::new,
        5, Nivel5::new
    );

    private void cargarNivel(int i) {
        nivel = NIVELES.get(i).get();
        player = nivel.getPlayer();
        platforms = nivel.getPlatforms();
        backgroundImage = nivel.getBackgroundImage();
        flag = nivel.getFlag();
        portales = new ArrayList<>(nivel.getPortales());
        misiles.clear();
        frameCounter = 0;
        NivelActual = i;
    }

    private void resetGame() {
        cargarNivel(NivelActual);

        controls.setPlayer(player);
        gameStarted = false;
        intentosX = 200; // volver a mostrar el contador en su posición original
        requestFocusInWindow(); // asegurar foco para KeyListener

        intentos++;
        gameOver = false;
        timer.start();
    }

}
