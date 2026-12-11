package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import dao.FabricaDAO;
import dao.UsuarioDAO;
import modelo.Usuario;

/**
 * Gestión de usuarios: listado de todos los usuarios registrados ("Clientes Registrados")
 * con los botones NUEVO, ACTUALIZAR, ELIMINAR y VOLVER (al panel principal).
 * HERENCIA: hereda de VentanaBase, que le arma la barra de arriba con el botón VOLVER.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class VentanaUsuarios extends VentanaBase {

    private final UsuarioDAO usuarioDAO = FabricaDAO.crearUsuarioDAO(); // FÁBRICA
    private final List<Usuario> usuarios = new ArrayList<>(); // los usuarios que se ven en la tabla
    private final JLabel lblTotal = Estilo.texto("0", Estilo.TITULO, Estilo.TEXTO);

    // Modelo de la tabla: guarda las columnas y las filas.
    // La primera columna (sin título) es la casilla que se marca al seleccionar la fila.
    // POLIMORFISMO: se sobrescribe isCellEditable para que las celdas no se puedan editar a mano.
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"", "Nombre", "Apellido", "Teléfono", "Correo electrónico", "Usuario"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public VentanaUsuarios(Usuario usuarioSesion) {
        super("Gestión de Usuarios - Sistema de Almacén", "Clientes Registrados",
                "Listado de todos los usuarios del sistema", usuarioSesion, false);

        // GridLayout(1, 2): dos tarjetas de resumen del mismo ancho que se estiran con la ventana.
        JPanel resumenes = new JPanel(new GridLayout(1, 2));
        resumenes.setOpaque(false);
        resumenes.setPreferredSize(new Dimension(0, 108));
        resumenes.add(tarjetaResumen(lblTotal, "Usuarios registrados", Estilo.AZUL, 'u'));
        resumenes.add(tarjetaResumen(Estilo.texto(usuarioSesion.getUserName(), Estilo.TITULO, Estilo.TEXTO),
                "Sesión iniciada", Estilo.VERDE, 'v'));
        centro.add(resumenes, BorderLayout.NORTH);

        // Tarjeta con la tabla: ocupa todo el espacio que sobra, así la tabla crece en pantalla completa.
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
        textos.setPreferredSize(new Dimension(420, 76));
        cabecera.add(textos, BorderLayout.WEST);
        JLabel lblLista = Estilo.texto("Usuarios", Estilo.TITULO.deriveFont(19f), Estilo.TEXTO);
        lblLista.setBounds(24, 16, 300, 26);
        textos.add(lblLista);
        JLabel lblAyuda = Estilo.texto("Seleccione una fila para actualizar o eliminar", Estilo.PEQUENA, Estilo.GRIS);
        lblAyuda.setBounds(24, 42, 380, 18);
        textos.add(lblAyuda);

        // FlowLayout a la derecha: los botones quedan pegados al borde derecho de la tarjeta.
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        cabecera.add(botones, BorderLayout.EAST);
        JButton btnNuevo = Estilo.boton("NUEVO", Estilo.AZUL);
        btnNuevo.setIcon(Estilo.iconoBoton('+', Color.WHITE));
        btnNuevo.setPreferredSize(new Dimension(130, 40));
        botones.add(btnNuevo);
        JButton btnActualizar = Estilo.botonSuave("ACTUALIZAR", Estilo.AZUL_SUAVE, Estilo.AZUL);
        btnActualizar.setPreferredSize(new Dimension(150, 40));
        botones.add(btnActualizar);
        JButton btnEliminar = Estilo.botonSuave("ELIMINAR", Estilo.ROJO_SUAVE, Estilo.ROJO_TEXTO);
        btnEliminar.setIcon(Estilo.iconoBoton('b', Estilo.ROJO_TEXTO));
        btnEliminar.setPreferredSize(new Dimension(140, 40));
        botones.add(btnEliminar);

        Estilo.darFormato(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // solo una fila a la vez
        int[] anchos = {52, 130, 130, 150, 300, 180}; // ancho de cada columna; el correo es la más ancha
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        // Columna de la casilla: ancho fijo y dibujada por CasillaSeleccion.
        TableColumn columnaCasilla = tabla.getColumnModel().getColumn(0);
        columnaCasilla.setMinWidth(52);
        columnaCasilla.setMaxWidth(52);
        columnaCasilla.setCellRenderer(new CasillaSeleccion());
        JScrollPane scroll = new JScrollPane(tabla); // permite bajar si hay muchos usuarios
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.LINEA));
        scroll.getViewport().setBackground(Color.WHITE);
        tarjeta.add(scroll, BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> nuevo());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());

        terminar();
        cargarUsuarios(); // llena la tabla al abrir la ventana
    }

    /**
     * Lee los usuarios de la base de datos y los pone en la tabla.
     * Se llama después de NUEVO, ACTUALIZAR y ELIMINAR: por eso los cambios se ven automáticamente.
     */
    private void cargarUsuarios() {
        try {
            usuarios.clear();
            usuarios.addAll(usuarioDAO.listar());
            modelo.setRowCount(0); // borra las filas viejas
            for (Usuario u : usuarios) {
                modelo.addRow(new Object[] {"", u.getNombre(), u.getApellido(), u.getTelefono(),
                    u.getEmail(), u.getUserName()});
            }
            lblTotal.setText(String.valueOf(usuarios.size()));
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Devuelve el usuario de la fila seleccionada, o null si no hay ninguna seleccionada.
     */
    private Usuario usuarioSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            Sonido.aviso();
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return usuarios.get(fila);
    }

    /**
     * NUEVO: abre el formulario vacío y, al cerrarlo, recarga la tabla.
     */
    private void nuevo() {
        new VentanaRegistro(this, null).setVisible(true);
        cargarUsuarios();
    }

    /**
     * ACTUALIZAR: abre el formulario con los datos del usuario seleccionado y luego recarga la tabla.
     */
    private void actualizar() {
        Usuario u = usuarioSeleccionado();
        if (u != null) {
            new VentanaRegistro(this, u).setVisible(true);
            cargarUsuarios();
        }
    }

    /**
     * ELIMINAR: pide confirmación, elimina el usuario seleccionado (soft delete) y recarga la tabla.
     */
    private void eliminar() {
        Usuario u = usuarioSeleccionado();
        if (u == null) {
            return;
        }
        if (u.getIdUser() == usuarioSesion.getIdUser()) {
            Sonido.aviso();
            JOptionPane.showMessageDialog(this, "No puede eliminar el usuario con el que inició sesión.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Sonido.aviso();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar a " + u.getDescripcion() + "?", "Eliminar usuario",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                usuarioDAO.eliminar(u.getIdUser());
                Sonido.eliminar(); // sonido de papelera
                cargarUsuarios();
            } catch (SQLException ex) {
                Sonido.error();
                JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
