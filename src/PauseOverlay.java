import javax.swing.*;
import java.awt.*;

// Overlay semitransparente con título y botones (pausa, game over, nivel completado).
// No conoce la lógica del juego: cada botón simplemente ejecuta el Runnable que le pasen.
public class PauseOverlay {
    private final JPanel contenedor;
    private final Font fuente;
    private JPanel panel;

    public PauseOverlay(JPanel contenedor, Font fuente) {
        this.contenedor = contenedor;
        this.fuente = fuente;
    }

    public void mostrar(String titulo, boolean incluirContinuar, boolean incluirSiguienteNivel,
                         Runnable alContinuar, Runnable alReiniciar,
                         Runnable alSiguienteNivel, Runnable alMenuPrincipal) {
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(0, 0, 0, 170));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);
        panel.setBounds(0, 0, contenedor.getWidth(), contenedor.getHeight());
        panel.setOpaque(false);

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(fuente.deriveFont(40f));
        tituloLabel.setForeground(Color.WHITE);
        tituloLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tituloLabel.setBounds(0, 80, contenedor.getWidth(), 60);
        panel.add(tituloLabel);

        int y = 200;

        if (incluirContinuar) {
            panel.add(crearBoton("Continuar", y, alContinuar));
            y += 70;
        }

        if (incluirSiguienteNivel) {
            panel.add(crearBoton("Siguiente Nivel", y, alSiguienteNivel));
            y += 70;
        }

        panel.add(crearBoton("Reiniciar", y, alReiniciar));
        panel.add(crearBoton("Menú Principal", y + 70, alMenuPrincipal));

        contenedor.add(panel);
        contenedor.repaint();
    }

    public void ocultar() {
        if (panel == null) return;
        contenedor.remove(panel);
        panel = null;
        contenedor.repaint();
    }

    private JButton crearBoton(String texto, int y, Runnable alPulsar) {
        JButton boton = new JButton(texto);
        boton.setBounds((contenedor.getWidth() - 300) / 2, y, 300, 50);
        boton.setFont(fuente.deriveFont(22f));
        boton.setFocusPainted(false);
        boton.setBackground(new Color(80, 80, 80));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2, true));
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addActionListener(e -> {
            ocultar();
            alPulsar.run();
        });
        return boton;
    }
}
