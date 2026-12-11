package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Pantalla de carga que aparece al abrir el programa, con una barra de progreso redondeada.
 * Cuando la barra llega a 100 suena el sonido de inicio, se cierra y se abre el login.
 * HERENCIA: hereda de JWindow (una ventana sin barra de título).
 *
 * @author Melvis Yael Comas Ramírez
 */
public class PantallaCarga extends JWindow {

    private int progreso = 0; // de 0 a 100
    private final JLabel lblEstado = Estilo.texto("Iniciando...", Estilo.PEQUENA, Estilo.BLANCO_SUAVE);
    private final JLabel lblPorcentaje = Estilo.texto("0 %", Estilo.PEQUENA_NEGRITA, Color.WHITE);

    // Barra de progreso dibujada a mano: un riel transparente y encima la parte llena en blanco.
    // POLIMORFISMO: clase anónima que sobrescribe paintComponent.
    private final JPanel barra = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 55));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() * progreso / 100, getHeight(), getHeight(), getHeight());
            g2.dispose();
        }
    };

    public PantallaCarga() {
        PanelDegradado fondo = new PanelDegradado();
        fondo.setPreferredSize(new Dimension(560, 340));

        JLabel logo = new JLabel(Estilo.imagen("/imagenes/logo.png", 88));
        logo.setBounds(0, 42, 560, 88);
        fondo.add(logo);

        JLabel titulo = Estilo.texto("Sistema de Almacén", Estilo.TITULO_GRANDE, Color.WHITE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setBounds(0, 146, 560, 40);
        fondo.add(titulo);

        JLabel subtitulo = Estilo.texto("Gestión de usuarios y productos", Estilo.SUBTITULO,
                Estilo.BLANCO_SUAVE);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        subtitulo.setBounds(0, 188, 560, 22);
        fondo.add(subtitulo);

        barra.setOpaque(false);
        barra.setBounds(100, 240, 360, 6);
        fondo.add(barra);

        lblEstado.setBounds(100, 254, 300, 18);
        fondo.add(lblEstado);
        lblPorcentaje.setHorizontalAlignment(SwingConstants.RIGHT);
        lblPorcentaje.setBounds(400, 254, 60, 18);
        fondo.add(lblPorcentaje);

        JLabel firma = Estilo.firma(Estilo.BLANCO_SUAVE);
        firma.setBounds(0, 306, 560, 18);
        fondo.add(firma);

        setContentPane(fondo);
        pack();
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 28, 28)); // esquinas redondeadas
        setLocationRelativeTo(null);
    }

    /**
     * Muestra la pantalla y llena la barra poco a poco (más o menos 3 segundos).
     */
    public void iniciar() {
        setVisible(true);
        // Timer de Swing: ejecuta el código cada 30 milisegundos sin congelar la ventana.
        Timer temporizador = new Timer(30, e -> {
            progreso++;
            barra.repaint();
            lblPorcentaje.setText(progreso + " %");
            if (progreso == 20) {
                lblEstado.setText("Cargando componentes...");
            } else if (progreso == 55) {
                lblEstado.setText("Conectando con MySQL (SSL)...");
            } else if (progreso == 85) {
                lblEstado.setText("Casi listo...");
            } else if (progreso >= 100) {
                ((Timer) e.getSource()).stop(); // detiene el temporizador
                Sonido.inicio();                // sonido de bienvenida
                dispose();                      // cierra la pantalla de carga
                new VentanaLogin().setVisible(true);
            }
        });
        temporizador.start();
    }
}
