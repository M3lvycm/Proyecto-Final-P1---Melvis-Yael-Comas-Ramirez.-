package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/**
 * Casilla de verificación (checkbox) de la primera columna de la tabla de usuarios.
 * Cuando una fila está seleccionada, su casilla se dibuja marcada: azul con una marca blanca.
 * Las demás filas muestran la casilla vacía, solo con el borde gris.
 *
 * HERENCIA: hereda de JPanel.
 * POLIMORFISMO: implementa getTableCellRendererComponent de la interfaz TableCellRenderer
 * y sobrescribe (@Override) paintComponent para dibujar la casilla a su manera.
 * ENCAPSULAMIENTO: el estado "marcada" es privado.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class CasillaSeleccion extends JPanel implements TableCellRenderer {

    private static final int LADO = 18;          // tamaño de la casilla en píxeles
    private static final Color BORDE = new Color(199, 199, 204);
    private boolean marcada = false;

    public CasillaSeleccion() {
        setOpaque(true);
    }

    /**
     * La tabla llama a este método para cada celda de la primera columna.
     * "seleccionada" dice si la fila está seleccionada: si lo está, la casilla sale marcada.
     */
    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        marcada = seleccionada;
        if (seleccionada) {
            setBackground(tabla.getSelectionBackground());
        } else {
            setBackground(fila % 2 == 0 ? Color.WHITE : new Color(250, 250, 252)); // filas de dos colores
        }
        return this;
    }

    /**
     * Dibuja la casilla centrada en la celda.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
        int x = (getWidth() - LADO) / 2;
        int y = (getHeight() - LADO) / 2;
        if (marcada) {
            // Casilla marcada: cuadro azul con una marca blanca.
            g2.setColor(Estilo.AZUL);
            g2.fillRoundRect(x, y, LADO, LADO, 6, 6);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawPolyline(new int[] {x + 4, x + 8, x + 14}, new int[] {y + 9, y + 13, y + 5}, 3);
        } else {
            // Casilla vacía: cuadro blanco con borde gris.
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, LADO, LADO, 6, 6);
            g2.setColor(BORDE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, LADO - 1, LADO - 1, 6, 6);
        }
        g2.dispose();
    }
}
