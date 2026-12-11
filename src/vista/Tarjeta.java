package vista;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/**
 * Tarjeta blanca con esquinas redondeadas y una sombra suave.
 * Se usa para el formulario del login y para la tabla de la pantalla principal.
 * Deja un margen de SOMBRA píxeles alrededor para que se vea la sombra.
 *
 * HERENCIA: hereda de JPanel.
 * POLIMORFISMO: sobrescribe (@Override) paintComponent para dibujarse a su manera.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class Tarjeta extends JPanel {

    public static final int SOMBRA = 12; // espacio alrededor de la tarjeta para la sombra

    public Tarjeta() {
        super(null); // los componentes se colocan con setBounds
        setOpaque(false);
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth() - SOMBRA * 2;
        int alto = getHeight() - SOMBRA * 2;
        // Sombra: varios rectángulos redondeados casi transparentes, cada uno un poco más grande.
        for (int i = SOMBRA; i > 0; i--) {
            g2.setColor(new Color(15, 23, 42, 1 + (SOMBRA - i) / 4));
            g2.fillRoundRect(SOMBRA - i, SOMBRA - i + 4, ancho + i * 2, alto + i * 2,
                    Estilo.RADIO_GRANDE + i * 2, Estilo.RADIO_GRANDE + i * 2);
        }
        // Tarjeta blanca con un borde muy fino.
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(SOMBRA, SOMBRA, ancho, alto, Estilo.RADIO_GRANDE, Estilo.RADIO_GRANDE);
        g2.setColor(Estilo.LINEA);
        g2.drawRoundRect(SOMBRA, SOMBRA, ancho - 1, alto - 1, Estilo.RADIO_GRANDE, Estilo.RADIO_GRANDE);
        g2.dispose();
    }
}
