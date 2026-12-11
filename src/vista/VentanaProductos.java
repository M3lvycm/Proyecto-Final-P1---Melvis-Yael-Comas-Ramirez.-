package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import dao.FabricaDAO;
import dao.ProductoDAO;
import modelo.Producto;
import modelo.Usuario;

/**
 * Gestión de productos: listado de todos los productos del almacén ("Productos de Almacén")
 * con los botones NUEVO y VOLVER. Al hacer clic en un producto se abre su formulario
 * con los botones Guardar y Eliminar.
 * HERENCIA: hereda de VentanaBase, que le arma la barra de arriba con el botón VOLVER.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class VentanaProductos extends VentanaBase {

    private final ProductoDAO productoDAO = FabricaDAO.crearProductoDAO(); // FÁBRICA
    private final List<Producto> productos = new ArrayList<>(); // los productos que se ven en la tabla
    private final JLabel lblTotal = Estilo.texto("0", Estilo.TITULO, Estilo.TEXTO);
    private final JLabel lblUnidades = Estilo.texto("0", Estilo.TITULO, Estilo.TEXTO);

    // POLIMORFISMO: se sobrescribe isCellEditable para que las celdas no se puedan editar a mano.
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"Nombre", "Marca", "Categoría", "Precio", "Cantidad Disponible"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public VentanaProductos(Usuario usuarioSesion) {
        super("Gestión de Productos - Sistema de Almacén", "Productos de Almacén",
                "Todos los productos registrados en el almacén", usuarioSesion, false);

        // Dos tarjetas de resumen: cuántos productos hay y cuántas unidades suman.
        JPanel resumenes = new JPanel(new GridLayout(1, 2));
        resumenes.setOpaque(false);
        resumenes.setPreferredSize(new Dimension(0, 108));
        resumenes.add(tarjetaResumen(lblTotal, "Productos registrados", Estilo.VERDE, 'p'));
        resumenes.add(tarjetaResumen(lblUnidades, "Unidades disponibles en el almacén", Estilo.NARANJA, 'd'));
        centro.add(resumenes, BorderLayout.NORTH);

        // Tarjeta con la tabla: ocupa todo el espacio que sobra.
        int s = Tarjeta.SOMBRA;
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setLayout(new BorderLayout());
        tarjeta.setBorder(BorderFactory.createEmptyBorder(s, s + 1, s + 16, s + 1));
        centro.add(tarjeta, BorderLayout.CENTER);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.setPreferredSize(new Dimension(0, 76));
        tarjeta.add(cabecera, BorderLayout.NORTH);

        JPanel textos = new JPanel(null);
        textos.setOpaque(false);
        textos.setPreferredSize(new Dimension(460, 76));
        cabecera.add(textos, BorderLayout.WEST);
        JLabel lblLista = Estilo.texto("Productos", Estilo.TITULO.deriveFont(19f), Estilo.TEXTO);
        lblLista.setBounds(24, 16, 300, 26);
        textos.add(lblLista);
        JLabel lblAyuda = Estilo.texto("Haga clic en un producto para editarlo o eliminarlo",
                Estilo.PEQUENA, Estilo.GRIS);
        lblAyuda.setBounds(24, 42, 420, 18);
        textos.add(lblAyuda);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        cabecera.add(botones, BorderLayout.EAST);
        JButton btnNuevo = Estilo.boton("NUEVO", Estilo.AZUL);
        btnNuevo.setIcon(Estilo.iconoBoton('+', Color.WHITE));
        btnNuevo.setPreferredSize(new Dimension(130, 40));
        botones.add(btnNuevo);

        Estilo.darFormato(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setCursor(new Cursor(Cursor.HAND_CURSOR)); // la mano indica que se puede hacer clic
        int[] anchos = {300, 160, 170, 120, 170};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.LINEA));
        scroll.getViewport().setBackground(Color.WHITE);
        tarjeta.add(scroll, BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> nuevo());
        // Al hacer clic en una fila se abre el formulario de ese producto.
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila >= 0) {
                    abrir(productos.get(fila));
                }
            }
        });

        terminar();
        cargarProductos(); // llena la tabla al abrir la ventana
    }

    /**
     * Lee los productos de la base de datos y los pone en la tabla.
     * Se llama después de crear, guardar o eliminar: por eso los cambios se ven automáticamente.
     */
    private void cargarProductos() {
        try {
            productos.clear();
            productos.addAll(productoDAO.listar());
            modelo.setRowCount(0);
            int unidades = 0;
            for (Producto p : productos) {
                modelo.addRow(new Object[] {p.getNombre(), p.getMarca(), p.getCategoria(),
                    String.format(Locale.US, "$ %,.2f", p.getPrecio()), p.getStock()});
                unidades += p.getStock();
            }
            lblTotal.setText(String.valueOf(productos.size()));
            lblUnidades.setText(String.format(Locale.US, "%,d", unidades));
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * NUEVO: abre el formulario vacío y, al cerrarlo, recarga la tabla.
     */
    private void nuevo() {
        new VentanaProducto(this, null).setVisible(true);
        cargarProductos();
    }

    /**
     * Clic en un producto: abre su formulario (Guardar y Eliminar) y, al cerrarlo, recarga la tabla.
     */
    private void abrir(Producto p) {
        new VentanaProducto(this, p).setVisible(true);
        cargarProductos();
    }
}
