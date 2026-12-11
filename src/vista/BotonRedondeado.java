package vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

/**
 * Botón con esquinas redondeadas.
 * Al pasar el ratón se oscurece un poco y al pulsarlo un poco más.
 *
 * HERENCIA: hereda de JButton, así que funciona como cualquier botón de Swing.
 * POLIMORFISMO: sobrescribe (@Override) paintComponent para dibujarse redondeado.
 * ENCAPSULAMIENTO: el color y el estado del ratón son privados.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class BotonRedondeado extends JButton {

    private final Color fondo;
    private final int radio;
    private boolean ratonEncima = false;

    public BotonRedondeado(String texto, Color fondo, Color colorLetra) {
        this(texto, fondo, colorLetra, Estilo.RADIO);
    }

    /**
     * Igual que el de arriba, pero con otro redondeo de esquinas (los botones grandes del panel principal).
     */
    public BotonRedondeado(String texto, Color fondo, Color colorLetra, int radio) {
        super(texto);
        this.fondo = fondo;
        this.radio = radio;
        setForeground(colorLetra);
        setFont(Estilo.NEGRITA);
        setContentAreaFilled(false); // el fondo lo dibujamos nosotros en paintComponent
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                ratonEncima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                ratonEncima = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
        Color color = fondo;
        if (getModel().isPressed()) {
            color = Estilo.oscurecer(fondo, 0.85);
        } else if (ratonEncima) {
            color = Estilo.oscurecer(fondo, 0.93);
        }
        g2.setColor(color);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
        g2.dispose();
        super.paintComponent(g); // Swing dibuja el texto encima
    }
}
