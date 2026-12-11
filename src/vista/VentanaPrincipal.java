package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import dao.FabricaDAO;
import modelo.Usuario;

/**
 * Panel principal: se abre después de iniciar sesión.
 * Tiene los dos botones grandes con iconos (Usuarios y Productos) y el botón CERRAR SESIÓN.
 * HERENCIA: hereda de VentanaBase, que le arma la barra de arriba y la firma.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class VentanaPrincipal extends VentanaBase {

    public VentanaPrincipal(Usuario usuarioSesion) {
        super("Panel principal - Sistema de Almacén", "Sistema de Almacén",
                "Gestión de usuarios y productos", usuarioSesion, true);

        // GridBagLayout deja el contenido siempre centrado, aunque la ventana crezca.
        JPanel medio = new JPanel(new GridBagLayout());
        medio.setOpaque(false);
        centro.add(medio, BorderLayout.CENTER);

        JPanel contenido = new JPanel(null); // dentro, cada componente va con setBounds
        contenido.setOpaque(false);
        contenido.setPreferredSize(new Dimension(780, 440));
        medio.add(contenido);

        JLabel saludo = Estilo.texto("Hola, " + usuarioSesion.getNombre(), Estilo.TITULO_GRANDE, Estilo.TEXTO);
        saludo.setBounds(14, 0, 700, 40);
        contenido.add(saludo);
        JLabel pregunta = Estilo.texto("¿Qué desea gestionar hoy?", Estilo.SUBTITULO, Estilo.GRIS);
        pregunta.setBounds(14, 42, 700, 22);
        contenido.add(pregunta);

        // Los dos botones grandes. Cada uno va dentro de una tarjeta con sombra.
        JButton btnUsuarios = botonGrande("Usuarios", "Ver, registrar, actualizar<br>y eliminar usuarios",
                Estilo.AZUL, 'u', contarUsuarios() + " registrados");
        btnUsuarios.setName("btnUsuarios");
        contenido.add(envolver(btnUsuarios, 0));

        JButton btnProductos = botonGrande("Productos", "Ver, agregar, editar<br>y eliminar productos",
                Estilo.VERDE, 'p', contarProductos() + " en el almacén");
        btnProductos.setName("btnProductos");
        contenido.add(envolver(btnProductos, 396));

        btnUsuarios.addActionListener(e -> Estilo.cambiarVentana(this, new VentanaUsuarios(usuarioSesion)));
        btnProductos.addActionListener(e -> Estilo.cambiarVentana(this, new VentanaProductos(usuarioSesion)));

        terminar();
    }

    /**
     * Botón grande y blanco con un icono arriba y el texto abajo.
     */
    private JButton botonGrande(String titulo, String detalle, Color color, char simbolo, String cantidad) {
        String texto = "<html><center><span style='font-size:18px'><b>" + titulo + "</b></span><br>"
                + "<span style='color:#6e6e73'>" + detalle + "</span><br><br>"
                + "<span style='color:#0071e3'><b>" + cantidad + "</b></span></center></html>";
        JButton boton = new BotonRedondeado(texto, Color.WHITE, Estilo.TEXTO, Estilo.RADIO_GRANDE);
        boton.setFont(Estilo.NORMAL);
        boton.setIcon(Estilo.iconoGrande(color, simbolo));
        boton.setVerticalTextPosition(SwingConstants.BOTTOM);   // el texto debajo del icono
        boton.setHorizontalTextPosition(SwingConstants.CENTER);
        boton.setIconTextGap(18);
        return boton;
    }

    /**
     * Pone el botón dentro de una tarjeta con sombra, en la posición x indicada.
     */
    private Tarjeta envolver(JButton boton, int x) {
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setLayout(new BorderLayout());
        tarjeta.setBorder(BorderFactory.createEmptyBorder(Tarjeta.SOMBRA, Tarjeta.SOMBRA,
                Tarjeta.SOMBRA, Tarjeta.SOMBRA));
        tarjeta.add(boton, BorderLayout.CENTER);
        tarjeta.setBounds(x, 84, 384, 340);
        return tarjeta;
    }

    /**
     * Cantidad de usuarios activos (se muestra en el botón). Si falla la base, muestra un guion.
     */
    private String contarUsuarios() {
        try {
            return String.valueOf(FabricaDAO.crearUsuarioDAO().listar().size());
        } catch (Exception e) {
            return "-";
        }
    }

    /**
     * Cantidad de productos activos (se muestra en el botón).
     */
    private String contarProductos() {
        try {
            return String.valueOf(FabricaDAO.crearProductoDAO().listar().size());
        } catch (Exception e) {
            return "-";
        }
    }
}
