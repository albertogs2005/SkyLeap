import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;

class MenuOpciones extends JFrame {
    private BufferedImage backgroundImage;

    public MenuOpciones() {
        setTitle("Opciones");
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

        // Panel central para las opciones
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));

        // Título
        JLabel titulo = new JLabel("Opciones");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("Retro Gaming", Font.BOLD, 42));
        titulo.setForeground(Color.BLACK);
        centerPanel.add(titulo);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 50)));

        // Control de volumen de música
        JPanel musicPanel = new JPanel();
        musicPanel.setLayout(new BoxLayout(musicPanel, BoxLayout.Y_AXIS));
        musicPanel.setOpaque(false);
        musicPanel.setMaximumSize(new Dimension(400, 50));
        JLabel musicLabel = new JLabel("Música");
        musicLabel.setFont(new Font("Retro Gaming", Font.BOLD, 20));
        musicLabel.setForeground(Color.BLACK);
        musicLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JSlider musicSlider = new JSlider(20, 100, AudioManager.getCurrentVolume());
        musicSlider.setOpaque(false);
        musicSlider.setPreferredSize(new Dimension(200, 30));
        musicSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                AudioManager.setVolume(musicSlider.getValue());
            }
        });
        musicPanel.add(musicLabel);
        musicPanel.add(musicSlider);

        // Control de efectos de sonido
        JPanel effectsPanel = new JPanel();
        effectsPanel.setLayout(new BoxLayout(effectsPanel, BoxLayout.Y_AXIS));
        effectsPanel.setOpaque(false);
        effectsPanel.setMaximumSize(new Dimension(400, 50));
        JLabel effectsLabel = new JLabel("Efectos");
        effectsLabel.setFont(new Font("Retro Gaming", Font.BOLD, 20));
        effectsLabel.setForeground(Color.BLACK);
        effectsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setOpaque(false);
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // Aumentar el tamaño de los botones
        JButton enableButton = new JButton("Activar");
        enableButton.setPreferredSize(new Dimension(180, 40)); // Ancho aumentado
        enableButton.setFont(new Font("Retro Gaming", Font.BOLD, 16));
        enableButton.setBackground(new Color(34, 139, 34));
        enableButton.setForeground(Color.WHITE);
        enableButton.setFocusPainted(false);
        enableButton.setBorderPainted(false);
        enableButton.setOpaque(true);

        JButton disableButton = new JButton("Desactivar");
        disableButton.setPreferredSize(new Dimension(180, 40)); // Ancho aumentado
        disableButton.setFont(new Font("Retro Gaming", Font.BOLD, 16));
        disableButton.setBackground(new Color(34, 139, 34));
        disableButton.setForeground(Color.WHITE);
        disableButton.setFocusPainted(false);
        disableButton.setBorderPainted(false);
        disableButton.setOpaque(true);

        // Ajustar el tamaño máximo del panel de efectos
        effectsPanel.setMaximumSize(new Dimension(400, 100)); // Altura aumentada

        // Añadir efectos de sonido a los botones
        enableButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                AudioManager.playButtonSound();
            }
        });

        disableButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                AudioManager.playButtonSound();
            }
        });

        enableButton.addActionListener(e -> AudioManager.toggleEffects(true));
        disableButton.addActionListener(e -> AudioManager.toggleEffects(false));

        buttonsPanel.add(enableButton);
        buttonsPanel.add(disableButton);

        effectsPanel.add(effectsLabel);
        effectsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        effectsPanel.add(buttonsPanel);

        // Añadir todos los paneles al panel central
        centerPanel.add(titulo);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        centerPanel.add(musicPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(effectsPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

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