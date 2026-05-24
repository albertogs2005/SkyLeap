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
    private Nivel1 nivel1;
    private Nivel2 nivel2;
    private Nivel3 nivel3;
    private Nivel4 nivel4;
    private Nivel5 nivel5;
    private Flag flag;
    private int NivelActual = 0;
    private static boolean gameStarted = false;
    private int intentos = 1;
    private int intentosX = 200; // posición horizontal en el "mundo"
    private int intentosY = 150;  // altura fija en pantalla
    private Font fuenteRetro;
    public static GameLoop instanciaActiva;
    private static boolean pausaActiva = false;
    private JPanel overlayPanel;
    private JButton botonReiniciar, botonMenu, botonContinuar;
    private Portal portalInvertir;
    private Portal portalRevertir;
    private Portal portalInvertir2;
    private Portal portalRevertir2;
    private List<Missile> misiles = new ArrayList<>();
    private int frameCounter = 0;
    

    public GameLoop(int i) { 
        setPreferredSize(new Dimension(1024, 576));
        setFocusable(true);
        
        cargarFuenteRetro();

        if (i == 1) {
            nivel1 = new Nivel1();
            player = nivel1.getPlayer();
            platforms = nivel1.getPlatforms();
            backgroundImage = nivel1.getBackgroundImage();
            flag = nivel1.getFlag();
        }else if (i == 2) {
            nivel2 = new Nivel2();
            player = nivel2.getPlayer();
            platforms = nivel2.getPlatforms();
            backgroundImage = nivel2.getBackgroundImage();
            flag = nivel2.getFlag();
            this.portalInvertir = nivel2.getPortalInvertir();
            this.portalRevertir = nivel2.getPortalRevertir();
        }else if (i == 3) {
            nivel3 = new Nivel3();
            player = nivel3.getPlayer();
            platforms = nivel3.getPlatforms();
            backgroundImage = nivel3.getBackgroundImage();
            flag = nivel3.getFlag();
            this.portalInvertir = nivel3.getPortalInvertir1();
            this.portalRevertir = nivel3.getPortalRevertir1();
            misiles.clear();
            frameCounter = 0;
        }else if (i == 4) {
            nivel4 = new Nivel4();
            player = nivel4.getPlayer();
            platforms = nivel4.getPlatforms();
            backgroundImage = nivel4.getBackgroundImage();
            flag = nivel4.getFlag();
            this.portalInvertir = nivel4.getPortalInvertir1();
            this.portalRevertir = nivel4.getPortalRevertir1();
            this.portalInvertir2 = nivel4.getPortalInvertir2();
            this.portalRevertir2 = nivel4.getPortalRevertir2();
            misiles.clear();
            frameCounter = 0;
        }else if (i == 5) {
            nivel5 = new Nivel5();
            player = nivel5.getPlayer();
            platforms = nivel5.getPlatforms();
            backgroundImage = nivel5.getBackgroundImage();
            flag = nivel5.getFlag();
            this.portalInvertir = nivel5.getPortalInvertir1();
            this.portalRevertir = nivel5.getPortalRevertir1();
            this.portalInvertir2 = nivel5.getPortalInvertir2();
            this.portalRevertir2 = nivel5.getPortalRevertir2();
            misiles.clear();
            frameCounter = 0;
        }
    
        NivelActual = i;
    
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

    private void mostrarOverlay(String tituloTexto, boolean incluirContinuar, boolean incluirSiguienteNivel) {
        overlayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(0, 0, 0, 170));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlayPanel.setLayout(null);
        overlayPanel.setBounds(0, 0, getWidth(), getHeight());
        overlayPanel.setOpaque(false);

        JLabel titulo = new JLabel(tituloTexto);
        titulo.setFont(fuenteRetro.deriveFont(40f));
        titulo.setForeground(Color.WHITE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setBounds(0, 80, getWidth(), 60);
        overlayPanel.add(titulo);

        int y = 200;

        if (incluirContinuar) {
            botonContinuar = crearBoton("Continuar", y);
            botonContinuar.addActionListener(e -> {
                remove(overlayPanel);
                pausaActiva = false;
                timer.start();
                repaint();
            });
            overlayPanel.add(botonContinuar);
            y += 70;
        }

        if (incluirSiguienteNivel) {
            JButton botonSiguiente = crearBoton("Siguiente Nivel", y);
            botonSiguiente.addActionListener(e -> {
                NivelActual++;
                remove(overlayPanel);
                resetGame();
            });
            overlayPanel.add(botonSiguiente);
            y += 70;
        }

        botonReiniciar = crearBoton("Reiniciar", y);
        botonReiniciar.addActionListener(e -> {
            remove(overlayPanel);
            pausaActiva = false;
            resetGame();
        });
        overlayPanel.add(botonReiniciar);

        botonMenu = crearBoton("Menú Principal", y + 70);
        botonMenu.addActionListener(e -> {
            pausaActiva = false;
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof JFrame) window.dispose();
            new MenuPrincipal().setVisible(true);
        });
        overlayPanel.add(botonMenu);

        add(overlayPanel);
        repaint();
    }

    private JButton crearBoton(String texto, int y) {
        JButton boton = new JButton(texto);
        boton.setBounds((getWidth() - 300) / 2, y, 300, 50);
        boton.setFont(fuenteRetro.deriveFont(22f));
        boton.setFocusPainted(false);
        boton.setBackground(new Color(80, 80, 80));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2, true));
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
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
        // 2) Misiles en Nivel 5
        // ——————————————————————————————————————————
        if (NivelActual == 5) {
            int startX = getWidth() + 90; // sale justo fuera del borde derecho
            // Puedes ajustar estas alturas y tiempos según tu diseño
            int alturaMisil1 = 250;
            int alturaMisil2 = 300;
            int alturaMisil3 = 280;

            // Ejemplo: lanzar tres misiles en distintos momentos
            if (frameCounter == 100) {
                misiles.add(new Missile(startX, alturaMisil1));
            }
            if (frameCounter == 400) {
                misiles.add(new Missile(startX, alturaMisil2));
            }
            if (frameCounter == 800) {
                misiles.add(new Missile(startX, alturaMisil3));
            }
        }

        // ——————————————————————————————————————————
        // 3) Misiles en Nivel 4
        // ——————————————————————————————————————————
        if (NivelActual == 4) {
            int startX = getWidth() + 90;
            int altura4_1 = 270;
            int altura4_2 = 250;
            int altura4_3 = 300;

            if (frameCounter == 20) {
                misiles.add(new Missile(startX, altura4_1));
            }
            if (frameCounter == 390) {
                misiles.add(new Missile(startX, altura4_2));
            }
            if (frameCounter == 820) {
                misiles.add(new Missile(startX, altura4_3));
            }
        }

        // ——————————————————————————————————————————
        // 4) Misiles en Nivel 3
        // ——————————————————————————————————————————
        if (NivelActual == 3) {
            int startX = getWidth() + 90;
            int altura3_1 = 270;
            int altura3_2 = 300;

            if (frameCounter == 30) {
                misiles.add(new Missile(startX, altura3_1));
            }
            if (frameCounter == 800) {
                misiles.add(new Missile(startX, altura3_2));
            }
            if (frameCounter == 2000) {
                misiles.add(new Missile(startX, altura3_2));
            }
            if (frameCounter == 2500) {
                misiles.add(new Missile(startX, altura3_2));
            }
        }

        // ——————————————————————————————————————————
        // 5) Actualizamos al jugador y al resto del mundo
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
        // 7) Portales (invertir/gravedad)
        // ——————————————————————————————————————————
        if (portalInvertir != null) {
            portalInvertir.setX(portalInvertir.getX() - 4);
            if (portalInvertir.checkCollision(player)) {
                player.setGravedadInvertida(true);
                portalInvertir = null;
            }
        }
        if (portalRevertir != null) {
            portalRevertir.setX(portalRevertir.getX() - 4);
            if (portalRevertir.checkCollision(player)) {
                player.setGravedadInvertida(false);
                portalRevertir = null;
            }
        }
        if (portalInvertir2 != null) {
            portalInvertir2.setX(portalInvertir2.getX() - 4);
            if (portalInvertir2.checkCollision(player)) {
                player.setGravedadInvertida(true);
                portalInvertir2 = null;
            }
        }
        if (portalRevertir2 != null) {
            portalRevertir2.setX(portalRevertir2.getX() - 4);
            if (portalRevertir2.checkCollision(player)) {
                player.setGravedadInvertida(false);
                portalRevertir2 = null;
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
        if (portalInvertir != null) portalInvertir.draw(g);
        if (portalRevertir  != null) portalRevertir.draw(g);
        if (portalInvertir2 != null) portalInvertir2.draw(g);
        if (portalRevertir2  != null) portalRevertir2.draw(g);
        // ——— Dibujo de misiles ———
        for (Missile m : misiles) {
            m.draw(g);
        }

    }

    private void showGameOverDialog() {
        timer.stop();
        mostrarOverlay("Game Over", false, false);

    }
    
    private void showLevelCompleteDialog() {
        timer.stop();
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

    private void resetGame() {
        if (NivelActual == 1) {
            nivel1 = new Nivel1();
            player = nivel1.getPlayer();
            platforms = nivel1.getPlatforms();
            backgroundImage = nivel1.getBackgroundImage();
            flag = nivel1.getFlag(); 

            controls.setPlayer(player);
            gameStarted = false;
            intentosX = 200; // volver a mostrar el contador en su posición original
            requestFocusInWindow(); // asegurar foco para KeyListener
        }else if (NivelActual == 2) {
            nivel2 = new Nivel2();
            player = nivel2.getPlayer();
            platforms = nivel2.getPlatforms();
            backgroundImage = nivel2.getBackgroundImage();
            flag = nivel2.getFlag(); 
            this.portalInvertir = nivel2.getPortalInvertir();
            this.portalRevertir = nivel2.getPortalRevertir();

            controls.setPlayer(player);
            gameStarted = false;
            intentosX = 200; // volver a mostrar el contador en su posición original
            requestFocusInWindow(); // asegurar foco para KeyListener
        }else if (NivelActual == 3) {
            nivel3 = new Nivel3();
            player = nivel3.getPlayer();
            platforms = nivel3.getPlatforms();
            backgroundImage = nivel3.getBackgroundImage();
            flag = nivel3.getFlag(); 
            this.portalInvertir = nivel3.getPortalInvertir1();
            this.portalRevertir = nivel3.getPortalRevertir1();
            frameCounter = 0;
            misiles.clear();

            controls.setPlayer(player);
            gameStarted = false;
            intentosX = 200; // volver a mostrar el contador en su posición original
            requestFocusInWindow(); // asegurar foco para KeyListener
        }else if (NivelActual == 4) {
            nivel4 = new Nivel4();
            player = nivel4.getPlayer();
            platforms = nivel4.getPlatforms();
            backgroundImage = nivel4.getBackgroundImage();
            flag = nivel4.getFlag(); 
            this.portalInvertir = nivel4.getPortalInvertir1();
            this.portalRevertir = nivel4.getPortalRevertir1();
            this.portalInvertir2 = nivel4.getPortalInvertir2();
            this.portalRevertir2 = nivel4.getPortalRevertir2();
            frameCounter = 0;
            misiles.clear();

            controls.setPlayer(player);
            gameStarted = false;
            intentosX = 200; // volver a mostrar el contador en su posición original
            requestFocusInWindow(); // asegurar foco para KeyListener
        }else if (NivelActual == 5) {
            nivel5 = new Nivel5();
            player = nivel5.getPlayer();
            platforms = nivel5.getPlatforms();
            backgroundImage = nivel5.getBackgroundImage();
            flag = nivel5.getFlag(); 
            this.portalInvertir = nivel5.getPortalInvertir1();
            this.portalRevertir = nivel5.getPortalRevertir1();
            this.portalInvertir2 = nivel5.getPortalInvertir2();
            this.portalRevertir2 = nivel5.getPortalRevertir2();
            frameCounter = 0;
            misiles.clear();

            controls.setPlayer(player);
            gameStarted = false;
            intentosX = 200; // volver a mostrar el contador en su posición original
            requestFocusInWindow(); // asegurar foco para KeyListener
        }

        intentos++;
        gameOver = false;
        timer.start();
    }

}
