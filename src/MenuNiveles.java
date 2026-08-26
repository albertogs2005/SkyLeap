import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;

class MenuNiveles extends JFrame {
    private BufferedImage backgroundImage;

    public MenuNiveles() {
        setTitle("Selección de Niveles");
        setSize(1024, 576);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal con BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try (InputStream is = getClass().getResourceAsStream("/imagenes/imagen1.png")) {
                    if (is == null) {
                        System.err.println("ERROR: No se encontró /imagenes/imagen1.png en el classpath");
                    } else {
                        BufferedImage backgroundImage = ImageIO.read(is);
                        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };

        // Panel central para los niveles
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));

        // Título
        JLabel titulo = new JLabel("Selecciona un Nivel");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("Retro Gaming", Font.BOLD, 42));
        titulo.setForeground(Color.BLACK);
        centerPanel.add(titulo);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 50)));

        // Botones de nivel
        for (int i = 1; i <= 5; i++) {
            boolean desbloqueado = Progreso.estaDesbloqueado(i);
            Integer mejorIntentos = Progreso.getMejorIntentos(i);

            String texto = "Nivel " + i + (desbloqueado ? "" : " (bloqueado)");

            JButton botonNivel = new JButton(texto);
            botonNivel.setAlignmentX(Component.CENTER_ALIGNMENT);
            botonNivel.setMaximumSize(new Dimension(200, 50));
            botonNivel.setFont(new Font("Retro Gaming", Font.BOLD, 20));
            botonNivel.setBackground(desbloqueado ? new Color(34, 139, 34) : new Color(90, 90, 90));
            botonNivel.setForeground(Color.WHITE);
            botonNivel.setFocusPainted(false);
            botonNivel.setBorderPainted(false);
            botonNivel.setOpaque(true);
            botonNivel.setEnabled(desbloqueado);

            if (desbloqueado) {
                botonNivel.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mousePressed(java.awt.event.MouseEvent evt) {
                        AudioManager.playButtonSound();
                    }
                });
            }

            final int nivel = i;
            botonNivel.addActionListener(e -> {
                if (nivel == 1) {
                    dispose(); // cerrar menú

                    SwingUtilities.invokeLater(() -> {
                        GameLoop nivel1 = new GameLoop(nivel);

                        JFrame gameFrame = new JFrame("Nivel " + nivel);
                        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                        gameFrame.setContentPane(nivel1);
                        gameFrame.pack();
                        gameFrame.setLocationRelativeTo(null);
                        gameFrame.setResizable(false);
                        gameFrame.setVisible(true);

                        nivel1.requestFocusInWindow(); 
                        nivel1.grabFocus();
                    });

                }else if (nivel == 2) {
                    dispose(); // Cerrar el menú de niveles
                    // Crear y mostrar la ventana del juego
                    JFrame gameFrame = new JFrame("Nivel " + nivel);
                    GameLoop nivel2 = new GameLoop(nivel);
                    gameFrame.add(nivel2);
                    gameFrame.pack();
                    gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    gameFrame.setLocationRelativeTo(null);
                    gameFrame.setResizable(false);
                    gameFrame.setVisible(true);
                    nivel2.requestFocusInWindow(); 

                }else if (nivel == 3) {
                    dispose(); // Cerrar el menú de niveles
                    // Crear y mostrar la ventana del juego
                    JFrame gameFrame = new JFrame("Nivel " + nivel);
                    GameLoop nivel3 = new GameLoop(nivel);
                    gameFrame.add(nivel3);
                    gameFrame.pack();
                    gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    gameFrame.setLocationRelativeTo(null);
                    gameFrame.setResizable(false);
                    gameFrame.setVisible(true);
                    nivel3.requestFocusInWindow(); 

                }else if (nivel == 4) {
                    dispose(); // Cerrar el menú de niveles
                    // Crear y mostrar la ventana del juego
                    JFrame gameFrame = new JFrame("Nivel " + nivel);
                    GameLoop nivel4 = new GameLoop(nivel);
                    gameFrame.add(nivel4);
                    gameFrame.pack();
                    gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    gameFrame.setLocationRelativeTo(null);
                    gameFrame.setResizable(false);
                    gameFrame.setVisible(true);
                    nivel4.requestFocusInWindow(); 

                }else if (nivel == 5) {
                    dispose(); // Cerrar el menú de niveles
                    // Crear y mostrar la ventana del juego
                    JFrame gameFrame = new JFrame("Nivel " + nivel);
                    GameLoop nivel5 = new GameLoop(nivel);
                    gameFrame.add(nivel5);
                    gameFrame.pack();
                    gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    gameFrame.setLocationRelativeTo(null);
                    gameFrame.setResizable(false);
                    gameFrame.setVisible(true);
                    nivel5.requestFocusInWindow(); 

                }else{
                    JOptionPane.showMessageDialog(MenuNiveles.this, "Iniciando Nivel " + nivel + "...");
                }
            });

            centerPanel.add(botonNivel);

            if (desbloqueado && mejorIntentos != null) {
                JLabel recordLabel = new JLabel(
                        "Récord: " + mejorIntentos + (mejorIntentos == 1 ? " intento" : " intentos"));
                recordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                recordLabel.setFont(new Font("Retro Gaming", Font.PLAIN, 14));
                recordLabel.setForeground(Color.BLACK);
                centerPanel.add(Box.createRigidArea(new Dimension(0, 4)));
                centerPanel.add(recordLabel);
            }

            centerPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        }


        // Panel inferior para el botón volver
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomPanel.setOpaque(false);

        JButton botonVolver = new JButton("<--");
        botonVolver.setPreferredSize(new Dimension(100, 40));
        botonVolver.setFont(new Font("Retro Gaming", Font.BOLD, 16));
        botonVolver.setBackground(new Color(34, 139, 34));
        botonVolver.setForeground(Color.WHITE);
        botonVolver.setFocusPainted(false);
        botonVolver.setBorderPainted(false);
        botonVolver.setOpaque(true);

        botonVolver.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                AudioManager.playButtonSound();
            }
        });        

        botonVolver.addActionListener(e -> {
            dispose();
            new MenuPrincipal().setVisible(true);
        });

        bottomPanel.add(botonVolver);

        // Añadir los paneles al panel principal
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

}