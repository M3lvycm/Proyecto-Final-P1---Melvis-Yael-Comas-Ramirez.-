package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import dao.FabricaDAO;
import dao.UsuarioDAO;
import modelo.Usuario;

/**
 * Formulario de usuario con los 7 campos requeridos.
 * Se usa para tres cosas:
 *   - Registrarse desde el login.
 *   - Agregar un usuario con el botón NUEVO.
 *   - Actualizar un usuario con el botón ACTUALIZAR (llega con sus datos cargados).
 * HERENCIA: hereda de JDialog (ventana emergente de Swing).
 *
 * @author Melvis Yael Comas Ramírez
 */
public class VentanaRegistro extends JDialog {

    // Nombres de los 7 campos, en el mismo orden en que aparecen en pantalla.
    private static final String[] NOMBRES = {"Nombre", "Apellido", "Nombre de Usuario",
        "Número de Teléfono", "Correo Electrónico", "Contraseña", "Confirmar Contraseña"};

    // Posición de cada campo: {x, y, ancho}. Van en dos columnas; el correo ocupa las dos.
    private static final int[][] POSICIONES = {{40, 140, 290}, {350, 140, 290}, {40, 220, 290},
        {350, 220, 290}, {40, 300, 600}, {40, 380, 290}, {350, 380, 290}};

    // Las dos últimas cajas son JPasswordField para que la contraseña se vea oculta.
    // JPasswordField hereda de JTextField, por eso caben todas en el mismo arreglo.
    private final JTextField[] campos = {new JTextField(), new JTextField(), new JTextField(),
        new JTextField(), new JTextField(), new JPasswordField(), new JPasswordField()};

    private final Usuario usuarioEditar; // null si es un usuario nuevo
    private final UsuarioDAO usuarioDAO = FabricaDAO.crearUsuarioDAO(); // FÁBRICA

    public VentanaRegistro(Window anterior, Usuario usuarioEditar) {
        super(anterior, ModalityType.APPLICATION_MODAL); // bloquea la ventana de atrás hasta cerrarse
        this.usuarioEditar = usuarioEditar;
        boolean esNuevo = (usuarioEditar == null);
        setTitle(esNuevo ? "Registro de usuario" : "Actualizar usuario");
        setResizable(false);

        JPanel fondo = new JPanel(null);
        fondo.setPreferredSize(new Dimension(680, 560));
        fondo.setBackground(Color.WHITE);

        // Encabezado azul de marca con el título.
        PanelDegradado encabezado = new PanelDegradado();
        encabezado.setBounds(0, 0, 680, 112);
        fondo.add(encabezado);

        JLabel titulo = Estilo.texto(esNuevo ? "REGISTRO" : "ACTUALIZAR USUARIO", Estilo.TITULO, Color.WHITE);
        titulo.setBounds(40, 26, 600, 36);
        encabezado.add(titulo);

        JLabel subtitulo = Estilo.texto(esNuevo ? "Cree su cuenta. Todos los campos son obligatorios."
                : "Cambie los datos y pulse Guardar cambios.", Estilo.SUBTITULO, Estilo.BLANCO_SUAVE);
        subtitulo.setBounds(40, 64, 600, 22);
        encabezado.add(subtitulo);

        // Coloca los 7 campos con su etiqueta, según POSICIONES.
        for (int i = 0; i < campos.length; i++) {
            int x = POSICIONES[i][0];
            int y = POSICIONES[i][1];
            int ancho = POSICIONES[i][2];
            JLabel etiqueta = Estilo.texto(NOMBRES[i], Estilo.ETIQUETA, Estilo.TEXTO);
            etiqueta.setBounds(x, y, ancho, 18);
            fondo.add(etiqueta);
            Estilo.darFormato(campos[i]);
            campos[i].setBounds(x, y + 22, ancho, 44);
            fondo.add(campos[i]);
        }

        // VOLVER: cierra el formulario y regresa a la ventana anterior sin guardar.
        JButton btnCancelar = Estilo.botonSuave("Volver", Estilo.SUAVE, Estilo.TEXTO);
        btnCancelar.setIcon(Estilo.iconoBoton('f', Estilo.TEXTO));
        btnCancelar.setBounds(40, 476, 290, 48);
        fondo.add(btnCancelar);

        JButton btnGuardar = Estilo.boton(esNuevo ? "Registrar" : "Guardar cambios", Estilo.AZUL);
        btnGuardar.setBounds(350, 476, 290, 48);
        fondo.add(btnGuardar);

        JLabel firma = Estilo.firma(Estilo.GRIS);
        firma.setBounds(0, 534, 680, 18);
        fondo.add(firma);

        // Si se va a actualizar, se llenan las cajas con los datos actuales del usuario.
        if (!esNuevo) {
            campos[0].setText(usuarioEditar.getNombre());
            campos[1].setText(usuarioEditar.getApellido());
            campos[2].setText(usuarioEditar.getUserName());
            campos[3].setText(usuarioEditar.getTelefono());
            campos[4].setText(usuarioEditar.getEmail());
            campos[5].setText(usuarioEditar.getPassword());
            campos[6].setText(usuarioEditar.getPassword());
        }

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose()); // cierra y vuelve a la ventana anterior
        getRootPane().setDefaultButton(btnGuardar);    // Enter también guarda

        setContentPane(fondo);
        pack();
        setLocationRelativeTo(anterior);
    }

    /**
     * Devuelve lo escrito en la caja número i (para las contraseñas usa getPassword, que es lo correcto).
     */
    private String texto(int i) {
        if (campos[i] instanceof JPasswordField) {
            return new String(((JPasswordField) campos[i]).getPassword());
        }
        return campos[i].getText().trim();
    }

    /**
     * Se ejecuta al pulsar "Registrar" o "Guardar cambios".
     */
    private void guardar() {
        // 1. Todos los campos son obligatorios: si falta uno, se dice cuál.
        for (int i = 0; i < campos.length; i++) {
            if (texto(i).isEmpty()) {
                Sonido.aviso();
                JOptionPane.showMessageDialog(this, "Falta el campo: " + NOMBRES[i],
                        "Campo obligatorio", JOptionPane.WARNING_MESSAGE);
                campos[i].requestFocus(); // pone el cursor en el campo que falta
                return;
            }
        }

        // 2. La contraseña y la confirmación tienen que ser iguales.
        if (!texto(5).equals(texto(6))) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "La contraseña y la confirmación no coinciden.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            campos[5].setText("");
            campos[6].setText("");
            campos[5].requestFocus();
            return;
        }

        try {
            // 3. El nombre de usuario y el correo no pueden estar repetidos.
            int idActual = (usuarioEditar == null) ? 0 : usuarioEditar.getIdUser();
            if (usuarioDAO.existeUserName(texto(2), idActual)) {
                Sonido.error();
                JOptionPane.showMessageDialog(this, "El nombre de usuario \"" + texto(2) + "\" ya existe.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (usuarioDAO.existeEmail(texto(4), idActual)) {
                Sonido.error();
                JOptionPane.showMessageDialog(this, "El correo \"" + texto(4) + "\" ya está registrado.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Se crea el objeto Usuario con lo escrito en el formulario.
            Usuario u = new Usuario(idActual, texto(2), texto(0), texto(1), texto(3), texto(4), texto(5));

            // 5. Se guarda en la base de datos: nuevo (INSERT) o existente (UPDATE).
            if (usuarioEditar == null) {
                usuarioDAO.insertar(u);
                Sonido.exito();
                JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.",
                        "Listo", JOptionPane.INFORMATION_MESSAGE);
            } else {
                usuarioDAO.actualizar(u);
                Sonido.exito();
                JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente.",
                        "Listo", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose(); // cierra el formulario
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
