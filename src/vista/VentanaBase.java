package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import modelo.Usuario;

/**
 * Molde de las ventanas que se ven después de iniciar sesión: el panel principal,
 * la gestión de usuarios y la gestión de productos.
 * Arma lo que tienen en común: la barra blanca de arriba (título, usuario conectado y
 * el botón VOLVER o CERRAR SESIÓN), el fondo gris y la firma de abajo.
 *
 * ABSTRACCIÓN: es una clase abstracta; no se crea una "VentanaBase" sola, solo sirve de molde.
 * HERENCIA: hereda de JFrame, y VentanaPrincipal, VentanaUsuarios y VentanaProductos heredan de ella,
 * así no repiten el código de la barra.
 * ENCAPSULAMIENTO: lo que las hijas pueden usar es protected; lo demás es private.
 *
 * @author Melvis Yael Comas Ramírez
 */
public abstract class VentanaBase extends JFrame {

    protected final Usuario usuarioSesion; // el usuario que inició sesión
    protected final JPanel centro;         // aquí cada ventana hija pone su contenido

    /**
     * esPanelPrincipal = true: muestra CERRAR SESIÓN. false: muestra VOLVER (al panel principal).
     */
    protected VentanaBase(String tituloVentana, String titulo, String subtitulo,
                          Usuario usuarioSesion, boolean esPanelPrincipal) {
        this.usuarioSesion = usuarioSesion;
        setTitle(tituloVentana);
        setIconImage(Estilo.icono());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // BorderLayout: la barra arriba, el contenido en el centro (crece en pantalla completa) y la firma abajo.
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setPreferredSize(new Dimension(1040, 680));
        fondo.setBackground(Estilo.FONDO);
        setContentPane(fondo);

        // ----- Barra superior blanca -----
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA));
        fondo.add(barra, BorderLayout.NORTH);

        JPanel izquierda = new JPanel(null); // dentro, cada componente va con setBounds
        izquierda.setOpaque(false);
        izquierda.setPreferredSize(new Dimension(620, 76));
        barra.add(izquierda, BorderLayout.WEST);

        int xTitulo;
        if (esPanelPrincipal) {
            JLabel marca = Estilo.pastilla("", Estilo.AZUL, Color.WHITE);
            marca.setIcon(Estilo.imagen("/imagenes/logo.png", 26));
            marca.setBounds(28, 18, 40, 40);
            izquierda.add(marca);
            xTitulo = 82;
        } else {
            // VOLVER: regresa a la ventana anterior (el panel principal).
            JButton btnVolver = Estilo.botonSuave("VOLVER", Estilo.SUAVE, Estilo.TEXTO);
            btnVolver.setIcon(Estilo.iconoBoton('f', Estilo.TEXTO));
            btnVolver.setBounds(28, 18, 124, 40);
            btnVolver.addActionListener(e -> volver());
            izquierda.add(btnVolver);
            xTitulo = 170;
        }
        JLabel lblTitulo = Estilo.texto(titulo, Estilo.TITULO, Estilo.TEXTO);
        lblTitulo.setBounds(xTitulo, 12, 440, 32);
        izquierda.add(lblTitulo);
        JLabel lblSubtitulo = Estilo.texto(subtitulo, Estilo.PEQUENA, Estilo.GRIS);
        lblSubtitulo.setBounds(xTitulo, 44, 440, 18);
        izquierda.add(lblSubtitulo);

        JPanel derecha = new JPanel(null);
        derecha.setOpaque(false);
        derecha.setPreferredSize(new Dimension(esPanelPrincipal ? 436 : 240, 76));
        barra.add(derecha, BorderLayout.EAST);

        JLabel avatar = Estilo.avatar(usuarioSesion.getIniciales());
        avatar.setBounds(0, 19, 38, 38);
        derecha.add(avatar);
        JLabel lblNombre = Estilo.texto(usuarioSesion.getNombreCompleto(), Estilo.NEGRITA, Estilo.TEXTO);
        lblNombre.setBounds(48, 18, 170, 20);
        derecha.add(lblNombre);
        JLabel lblUsuario = Estilo.texto("@" + usuarioSesion.getUserName(), Estilo.PEQUENA, Estilo.GRIS);
        lblUsuario.setBounds(48, 38, 170, 18);
        derecha.add(lblUsuario);

        if (esPanelPrincipal) {
            JButton btnCerrarSesion = Estilo.botonSuave("CERRAR SESIÓN", Estilo.ROJO_SUAVE, Estilo.ROJO_TEXTO);
            btnCerrarSesion.setIcon(Estilo.iconoBoton('s', Estilo.ROJO_TEXTO));
            btnCerrarSesion.setBounds(214, 19, 194, 38);
            btnCerrarSesion.addActionListener(e -> cerrarSesion());
            derecha.add(btnCerrarSesion);
        }

        // ----- Centro: aquí pone su contenido cada ventana hija -----
        centro = new JPanel(new BorderLayout(0, 4));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        fondo.add(centro, BorderLayout.CENTER);

        // ----- Abajo: la firma, a la derecha -----
        JLabel firma = Estilo.firma(Estilo.GRIS);
        firma.setHorizontalAlignment(SwingConstants.RIGHT);
        firma.setBorder(BorderFactory.createEmptyBorder(4, 16, 10, 28));
        fondo.add(firma, BorderLayout.SOUTH);
    }

    /**
     * Cada ventana hija la llama al final de su constructor, cuando ya puso su contenido.
     */
    protected void terminar() {
        pack();
        setMinimumSize(getSize()); // se puede agrandar, pero no hacer más pequeña
        getRootPane().putClientProperty("apple.awt.fullscreenable", true); // botón verde de Mac: pantalla completa
        setLocationRelativeTo(null);
    }

    /**
     * Tarjeta de resumen: icono de color, un valor grande y una descripción.
     */
    protected Tarjeta tarjetaResumen(JLabel valor, String descripcion, Color color, char simbolo) {
        Tarjeta tarjeta = new Tarjeta();
        int s = Tarjeta.SOMBRA;
        JLabel icono = new JLabel(Estilo.icono(color, simbolo));
        icono.setBounds(s + 22, s + 20, 44, 44);
        tarjeta.add(icono);
        valor.setBounds(s + 82, s + 14, 240, 32);
        tarjeta.add(valor);
        JLabel lblDescripcion = Estilo.texto(descripcion, Estilo.PEQUENA, Estilo.GRIS);
        lblDescripcion.setBounds(s + 82, s + 46, 240, 18);
        tarjeta.add(lblDescripcion);
        return tarjeta;
    }

    /**
     * VOLVER: cierra esta ventana y abre el panel principal, del mismo tamaño que esta.
     */
    protected void volver() {
        Estilo.cambiarVentana(this, new VentanaPrincipal(usuarioSesion));
    }

    /**
     * CERRAR SESIÓN: suena la salida, se cierra esta ventana y aparece de nuevo el login.
     */
    private void cerrarSesion() {
        Sonido.salir();
        Estilo.cambiarVentana(this, new VentanaLogin());
    }
}
