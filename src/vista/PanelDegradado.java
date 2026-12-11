package vista;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Panel azul de marca: un degradado de azul oscuro a azul
 * con círculos de luz que se mueven despacio.
 * Se usa en la pantalla de carga, en el panel izquierdo del login y en el encabezado del registro.
 *
 * HERENCIA: hereda de JPanel, así que se usa como cualquier panel de Swing.
 * POLIMORFISMO: sobrescribe (@Override) paintComponent, addNotify y removeNotify.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class PanelDegradado extends JPanel {

    private double tiempo = 0; // avanza con el Timer y mueve los círculos de luz
    private final Timer animacion = new Timer(40, e -> {
        tiempo += 0.04;
        repaint();
    });

    public PanelDegradado() {
        super(null); // los componentes se colocan con setBounds
    }

    /**
     * Cuando el panel aparece en pantalla, empieza la animación.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        animacion.start();
    }

    /**
     * Cuando la ventana se cierra, se detiene la animación.
     */
    @Override
    public void removeNotify() {
        animacion.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // 1. Degradado de tres azules, de arriba a la izquierda hacia abajo a la derecha (AWT).
        g2.setPaint(new LinearGradientPaint(0, 0, w, h, new float[] {0f, 0.55f, 1f},
                new Color[] {Estilo.AZUL_NOCHE, Estilo.AZUL_MEDIO, Estilo.AZUL}));
        g2.fillRect(0, 0, w, h);

        // 2. Brillo celeste en la esquina de arriba a la izquierda.
        circuloDeLuz(g2, 0, 0, Math.max(w, h), new Color(64, 156, 255, 110));

        // 3. Dos círculos de luz que flotan despacio (se mueven con seno y coseno).
        circuloDeLuz(g2, w - 40 + 18 * Math.sin(tiempo), 40 + 14 * Math.cos(tiempo * 0.8), 230,
                new Color(255, 255, 255, 70));
        circuloDeLuz(g2, 40 + 16 * Math.cos(tiempo * 0.7), h - 50 + 12 * Math.sin(tiempo), 170,
                new Color(90, 200, 250, 100));
        g2.dispose();
    }

    /**
     * Dibuja un círculo que va de un color en el centro a transparente en el borde.
     */
    private void circuloDeLuz(Graphics2D g2, double x, double y, float radio, Color color) {
        Color transparente = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
        g2.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), radio,
                new float[] {0f, 1f}, new Color[] {color, transparente}));
        g2.fillOval((int) (x - radio), (int) (y - radio), (int) (radio * 2), (int) (radio * 2));
    }
}
