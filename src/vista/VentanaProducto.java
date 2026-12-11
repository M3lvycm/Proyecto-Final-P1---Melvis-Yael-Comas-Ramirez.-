package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Window;
import java.sql.SQLException;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import dao.FabricaDAO;
import dao.ProductoDAO;
import modelo.Producto;

/**
 * Formulario (ventana emergente) de un producto con sus 5 campos:
 * Nombre, Marca, Categoría, Precio y Cantidad Disponible.
 *   - Botón NUEVO: llega vacío y tiene los botones Cancelar y Guardar.
 *   - Clic en un producto de la lista: llega con sus datos y tiene los botones Eliminar y Guardar.
 * Al guardar o eliminar se cierra sola y la lista se actualiza.
 * HERENCIA: hereda de JDialog (ventana emergente de Swing).
 *
 * @author Melvis Yael Comas Ramírez
 */
public class VentanaProducto extends JDialog {

    // Nombres de los 5 campos, en el mismo orden en que aparecen en pantalla.
    private static final String[] NOMBRES = {"Nombre", "Marca", "Categoría", "Precio", "Cantidad Disponible"};

    // Posición de cada campo: {x, y, ancho}. El nombre ocupa las dos columnas.
    private static final int[][] POSICIONES = {{40, 140, 600}, {40, 220, 290}, {350, 220, 290},
        {40, 300, 290}, {350, 300, 290}};

    private final JTextField[] campos = {new JTextField(), new JTextField(), new JTextField(),
        new JTextField(), new JTextField()};

    private final Producto productoEditar; // null si es un producto nuevo
    private final ProductoDAO productoDAO = FabricaDAO.crearProductoDAO(); // FÁBRICA

    public VentanaProducto(Window anterior, Producto productoEditar) {
        super(anterior, ModalityType.APPLICATION_MODAL); // bloquea la ventana de atrás hasta cerrarse
        this.productoEditar = productoEditar;
        boolean esNuevo = (productoEditar == null);
        setTitle(esNuevo ? "Nuevo producto" : "Producto seleccionado");
        setResizable(false);

        JPanel fondo = new JPanel(null);
        fondo.setPreferredSize(new Dimension(680, 480));
        fondo.setBackground(Color.WHITE);

        // Encabezado azul de marca con el título.
        PanelDegradado encabezado = new PanelDegradado();
        encabezado.setBounds(0, 0, 680, 112);
        fondo.add(encabezado);
        JLabel titulo = Estilo.texto(esNuevo ? "NUEVO PRODUCTO" : "EDITAR PRODUCTO", Estilo.TITULO, Color.WHITE);
        titulo.setBounds(40, 26, 600, 36);
        encabezado.add(titulo);
        JLabel subtitulo = Estilo.texto(esNuevo ? "Escriba los datos del producto. Todos son obligatorios."
                : "Cambie los datos y pulse Guardar, o pulse Eliminar.", Estilo.SUBTITULO, Estilo.BLANCO_SUAVE);
        subtitulo.setBounds(40, 64, 600, 22);
        encabezado.add(subtitulo);

        // Coloca los 5 campos con su etiqueta, según POSICIONES.
        for (int i = 0; i < campos.length; i++) {
            JLabel etiqueta = Estilo.texto(NOMBRES[i], Estilo.ETIQUETA, Estilo.TEXTO);
            etiqueta.setBounds(POSICIONES[i][0], POSICIONES[i][1], POSICIONES[i][2], 18);
            fondo.add(etiqueta);
            Estilo.darFormato(campos[i]);
            campos[i].setBounds(POSICIONES[i][0], POSICIONES[i][1] + 22, POSICIONES[i][2], 44);
            fondo.add(campos[i]);
        }

        // Botones de abajo: si es nuevo, Cancelar y Guardar; si se editó uno, Eliminar y Guardar.
        JButton btnGuardar = Estilo.boton("Guardar", Estilo.AZUL);
        btnGuardar.setIcon(Estilo.iconoBoton('g', Color.WHITE));
        btnGuardar.setBounds(350, 396, 290, 48);
        fondo.add(btnGuardar);
        if (esNuevo) {
            JButton btnCancelar = Estilo.botonSuave("Cancelar", Estilo.SUAVE, Estilo.TEXTO);
            btnCancelar.setIcon(Estilo.iconoBoton('f', Estilo.TEXTO));
            btnCancelar.setBounds(40, 396, 290, 48);
            btnCancelar.addActionListener(e -> dispose()); // vuelve a la lista sin guardar
            fondo.add(btnCancelar);
        } else {
            JButton btnEliminar = Estilo.botonSuave("Eliminar", Estilo.ROJO_SUAVE, Estilo.ROJO_TEXTO);
            btnEliminar.setIcon(Estilo.iconoBoton('b', Estilo.ROJO_TEXTO));
            btnEliminar.setBounds(40, 396, 290, 48);
            btnEliminar.addActionListener(e -> eliminar());
            fondo.add(btnEliminar);

            // Llena las cajas con los datos actuales del producto.
            campos[0].setText(productoEditar.getNombre());
            campos[1].setText(productoEditar.getMarca());
            campos[2].setText(productoEditar.getCategoria());
            campos[3].setText(String.format(Locale.US, "%.2f", productoEditar.getPrecio()));
            campos[4].setText(String.valueOf(productoEditar.getStock()));
        }

        JLabel firma = Estilo.firma(Estilo.GRIS);
        firma.setBounds(0, 454, 680, 18);
        fondo.add(firma);

        btnGuardar.addActionListener(e -> guardar());
        getRootPane().setDefaultButton(btnGuardar); // Enter también guarda

        setContentPane(fondo);
        pack();
        setLocationRelativeTo(anterior);
    }

    /**
     * Lo escrito en la caja número i, sin espacios al principio ni al final.
     */
    private String texto(int i) {
        return campos[i].getText().trim();
    }

    /**
     * Muestra un error con su sonido y pone el cursor en la caja que hay que corregir.
     */
    private void error(String mensaje, int campo) {
        Sonido.error();
        JOptionPane.showMessageDialog(this, mensaje, "Dato no válido", JOptionPane.ERROR_MESSAGE);
        campos[campo].requestFocus();
    }

    /**
     * Se ejecuta al pulsar Guardar: valida, guarda en MySQL y cierra la ventana.
     */
    private void guardar() {
        // 1. Todos los campos son obligatorios: si falta uno, se dice cuál.
        for (int i = 0; i < campos.length; i++) {
            if (texto(i).isEmpty()) {
                Sonido.aviso();
                JOptionPane.showMessageDialog(this, "Falta el campo: " + NOMBRES[i],
                        "Campo obligatorio", JOptionPane.WARNING_MESSAGE);
                campos[i].requestFocus();
                return;
            }
        }

        // 2. El precio tiene que ser un número (se acepta coma o punto) y no puede ser negativo.
        double precio;
        try {
            precio = Double.parseDouble(texto(3).replace(",", "."));
        } catch (NumberFormatException ex) {
            error("El precio debe ser un número, por ejemplo 15.99", 3);
            return;
        }
        if (precio < 0) {
            error("El precio no puede ser negativo.", 3);
            return;
        }
        if (precio > 99999999.99) { // la columna es decimal(10,2)
            error("El precio es demasiado grande.", 3);
            return;
        }

        // 3. La cantidad tiene que ser un número entero y no puede ser negativa.
        int stock;
        try {
            stock = Integer.parseInt(texto(4));
        } catch (NumberFormatException ex) {
            error("La cantidad disponible debe ser un número entero, por ejemplo 25", 4);
            return;
        }
        if (stock < 0) {
            error("La cantidad disponible no puede ser negativa.", 4);
            return;
        }

        // 4. Se crea el objeto y se guarda: nuevo (INSERT) o existente (UPDATE).
        int id = (productoEditar == null) ? 0 : productoEditar.getIdProducto();
        Producto p = new Producto(id, texto(0), texto(1), texto(2), precio, stock);
        try {
            if (productoEditar == null) {
                productoDAO.insertar(p);
            } else {
                productoDAO.actualizar(p);
            }
            Sonido.exito();
            dispose(); // se cierra la ventana y la lista se actualiza sola
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Se ejecuta al pulsar Eliminar: pide confirmación, elimina el producto (soft delete) y cierra.
     */
    private void eliminar() {
        Sonido.aviso();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar el producto " + productoEditar.getDescripcion() + "?", "Eliminar producto",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            productoDAO.eliminar(productoEditar.getIdProducto());
            Sonido.eliminar(); // sonido de papelera
            dispose();         // se cierra la ventana y la lista se actualiza sola
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
