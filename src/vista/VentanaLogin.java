package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import dao.FabricaDAO;
import dao.UsuarioDAO;
import modelo.Usuario;

/**
 * Pantalla de inicio de sesión (LOGIN):
 * a la izquierda el panel azul de marca y a la derecha el formulario en una tarjeta blanca.
 * HERENCIA: hereda de JFrame, la clase de Swing para crear ventanas.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class VentanaLogin extends JFrame {

    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtClave = new JPasswordField(); // oculta la contraseña con puntos
    private final UsuarioDAO usuarioDAO = FabricaDAO.crearUsuarioDAO(); // FÁBRICA

    public VentanaLogin() {
        setTitle("Login - Sistema de Almacén");
        setIconImage(Estilo.icono());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // La ventana se puede agrandar y poner en pantalla completa.
        // GridLayout(1, 2) la divide en dos mitades iguales que crecen con la ventana.
        JPanel fondo = new JPanel(new GridLayout(1, 2));
        fondo.setPreferredSize(new Dimension(960, 600));

        // ----- Lado izquierdo: panel azul de marca -----
        // GridBagLayout deja el contenido centrado aunque el panel crezca.
        PanelDegradado marca = new PanelDegradado();
        marca.setLayout(new GridBagLayout());
        fondo.add(marca);
        // "null" significa que cada componente se coloca con setBounds(x, y, ancho, alto).
        JPanel contenidoMarca = new JPanel(null);
        contenidoMarca.setOpaque(false);
        contenidoMarca.setPreferredSize(new Dimension(440, 600));
        marca.add(contenidoMarca);

        JLabel logo = new JLabel(Estilo.imagen("/imagenes/logo.png", 38));
        logo.setBounds(48, 40, 38, 38);
        contenidoMarca.add(logo);
        JLabel nombreSistema = Estilo.texto("Sistema de Almacén", Estilo.NEGRITA, Color.WHITE);
        nombreSistema.setBounds(98, 40, 300, 38);
        contenidoMarca.add(nombreSistema);

        JLabel lema = Estilo.texto("<html>Administra tu almacén en un solo lugar.</html>",
                Estilo.TITULO_GRANDE, Color.WHITE);
        lema.setBounds(48, 220, 350, 124);
        contenidoMarca.add(lema);

        JLabel firma = Estilo.texto(Estilo.FIRMA, Estilo.PEQUENA, Estilo.BLANCO_SUAVE);
        firma.setBounds(48, 548, 340, 20);
        contenidoMarca.add(firma);

        // ----- Lado derecho: formulario dentro de una tarjeta blanca, siempre centrada -----
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setBackground(new Color(242, 244, 248));
        fondo.add(derecha);
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setPreferredSize(new Dimension(424, 444));
        derecha.add(tarjeta);
        int x = Tarjeta.SOMBRA + 34; // margen izquierdo dentro de la tarjeta
        int ancho = 332;

        JLabel pastilla = Estilo.pastilla("LOGIN", Estilo.AZUL_SUAVE, Estilo.AZUL);
        pastilla.setBounds(x, 46, 70, 26);
        tarjeta.add(pastilla);

        JLabel titulo = Estilo.texto("Bienvenido de nuevo", Estilo.TITULO, Estilo.TEXTO);
        titulo.setBounds(x, 82, ancho, 36);
        tarjeta.add(titulo);

        JLabel subtitulo = Estilo.texto("Ingrese su usuario y contraseña", Estilo.SUBTITULO, Estilo.GRIS);
        subtitulo.setBounds(x, 118, ancho, 22);
        tarjeta.add(subtitulo);

        JLabel lblUsuario = Estilo.texto("Nombre de Usuario", Estilo.ETIQUETA, Estilo.TEXTO);
        lblUsuario.setBounds(x, 162, ancho, 18);
        tarjeta.add(lblUsuario);
        Estilo.darFormato(txtUsuario);
        txtUsuario.setBounds(x, 184, ancho, 46);
        tarjeta.add(txtUsuario);

        JLabel lblClave = Estilo.texto("Contraseña", Estilo.ETIQUETA, Estilo.TEXTO);
        lblClave.setBounds(x, 244, ancho, 18);
        tarjeta.add(lblClave);
        Estilo.darFormato(txtClave);
        txtClave.setBounds(x, 266, ancho, 46);
        tarjeta.add(txtClave);

        JButton btnEntrar = Estilo.boton("Iniciar sesión", Estilo.AZUL);
        btnEntrar.setBounds(x, 334, ancho, 48);
        tarjeta.add(btnEntrar);

        // Fila "¿No está registrado? Registrarse", centrada.
        JPanel filaRegistro = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        filaRegistro.setOpaque(false);
        filaRegistro.setBounds(x, 396, ancho, 24);
        filaRegistro.add(Estilo.texto("¿No está registrado?", Estilo.NORMAL, Estilo.GRIS));
        JButton btnRegistrarse = Estilo.enlace("Registrarse");
        filaRegistro.add(btnRegistrarse);
        tarjeta.add(filaRegistro);

        // Qué hace cada botón al hacer clic.
        btnEntrar.addActionListener(e -> iniciarSesion());
        btnRegistrarse.addActionListener(e -> abrirRegistro());
        getRootPane().setDefaultButton(btnEntrar); // la tecla Enter también inicia sesión

        setContentPane(fondo);
        pack();
        setMinimumSize(getSize());   // se puede agrandar, pero no hacer más pequeña
        getRootPane().putClientProperty("apple.awt.fullscreenable", true); // botón verde de Mac: pantalla completa
        setLocationRelativeTo(null); // centra la ventana en la pantalla
    }

    /**
     * Se ejecuta al pulsar "Iniciar sesión".
     */
    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());

        // 1. Si algún campo está vacío, se muestra el mensaje de error requerido.
        if (usuario.isEmpty() || clave.isEmpty()) {
            Sonido.error();
            JOptionPane.showMessageDialog(this,
                    "debe ingresar su usuario y contraseña, si no está registrado debe registrarse",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 2. Se buscan el usuario y la contraseña en la base de datos.
            Usuario encontrado = usuarioDAO.login(usuario, clave);
            if (encontrado == null) {
                Sonido.error();
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                txtClave.setText("");
                return;
            }
            // 3. Datos correctos: se cierra el login y se abre el panel principal (maximizado).
            Sonido.exito();
            VentanaPrincipal principal = new VentanaPrincipal(encontrado);
            principal.setExtendedState(JFrame.MAXIMIZED_BOTH);
            dispose();
            principal.setVisible(true);
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Se ejecuta al pulsar "Registrarse": abre el formulario de registro vacío.
     */
    private void abrirRegistro() {
        new VentanaRegistro(this, null).setVisible(true);
    }
}
