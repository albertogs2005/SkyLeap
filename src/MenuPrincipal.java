import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;

public class MenuPrincipal extends JFrame {
    private BufferedImage backgroundImage;

    public MenuPrincipal() {

        // Configuración básica del frame
        setTitle("SkyLeap");
        setSize(1024, 576);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Cargar la imagen de fondo
        // Usa getResourceAsStream para cargar desde el classpath (dentro del JAR también)
        try (InputStream is = getClass().getResourceAsStream("/imagenes/imagen1.png")) {
            if (is == null) {
                throw new IOException("No se encontró /imagenes/imagen1.png en el classpath");
            }
            backgroundImage = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        }


        // Crear panel personalizado con imagen de fondo
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
                }
            }
        };

        // Configurar el panel de fondo
        backgroundPanel.setLayout(new BoxLayout(backgroundPanel, BoxLayout.Y_AXIS));
        backgroundPanel.setBorder(BorderFactory.createEmptyBorder(100, 0, 0, 0));

        // Crear y configurar el título
        JLabel titulo = new JLabel("SkyLeap");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("Retro Gaming", Font.BOLD, 42));
        titulo.setForeground(Color.BLACK);

        // Añadir componentes al panel
        backgroundPanel.add(titulo);
        backgroundPanel.add(Box.createRigidArea(new Dimension(0, 50)));

        // Iniciamos la música de fondo
        AudioManager.playBackgroundMusic("sonidos/MusicaMenu.wav");

        // Crear botones del menú
        String[] opciones = {"Jugar", "Opciones", "Salir"};
        for (String opcion : opciones) {
            JButton boton = new JButton(opcion);
            boton.setAlignmentX(Component.CENTER_ALIGNMENT);
            boton.setMaximumSize(new Dimension(200, 50));
            boton.setFont(new Font("Retro Gaming", Font.BOLD, 20));
            boton.setBackground(new Color(34, 139, 34));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setBorderPainted(false);
            boton.setOpaque(true);

            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mousePressed(java.awt.event.MouseEvent evt) {
                    AudioManager.playButtonSound();
                }
            });
            
            boton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    switch (opcion) {
                        case "Jugar":
                            MenuNiveles menuNiveles = new MenuNiveles();
                            menuNiveles.setVisible(true);
                            dispose();
                            break;
                        case "Opciones":
                            dispose();
                            MenuOpciones menuOpciones = new MenuOpciones();
                            menuOpciones.setVisible(true);
                            break;
                        case "Salir":
                            System.exit(0);
                            break;
                    }
                }
            });
            
            backgroundPanel.add(boton);
            backgroundPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        setContentPane(backgroundPanel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuPrincipal menu = new MenuPrincipal();
            menu.setVisible(true);
        });
    }
    
}



