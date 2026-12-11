package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Colores, letras y componentes que usan todas las ventanas:
 * fondo gris muy claro, tarjetas blancas redondeadas y azul #0071e3.
 * Todo el diseño está en esta clase para que las pantallas se vean iguales.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class Estilo {

    // ----- Colores de la aplicación -----
    public static final Color AZUL = new Color(0, 113, 227);         // #0071e3, color principal
    public static final Color AZUL_MEDIO = new Color(11, 79, 196);   // #0b4fc4
    public static final Color AZUL_NOCHE = new Color(10, 42, 107);   // #0a2a6b
    public static final Color AZUL_SUAVE = new Color(230, 241, 252); // azul muy claro (selección)
    public static final Color VERDE = new Color(52, 199, 89);        // #34c759
    public static final Color NARANJA = new Color(255, 149, 0);      // #ff9500
    public static final Color ROJO = new Color(255, 59, 48);         // #ff3b30
    public static final Color ROJO_TEXTO = new Color(215, 0, 21);    // #d70015
    public static final Color ROJO_SUAVE = new Color(255, 235, 234); // rojo muy claro
    public static final Color FONDO = new Color(245, 245, 247);      // #f5f5f7, fondo de las pantallas
    public static final Color SUAVE = new Color(242, 242, 247);      // #f2f2f7, botón secundario
    public static final Color CAMPO = new Color(246, 247, 249);      // fondo de las cajas de texto
    public static final Color LINEA = new Color(229, 229, 234);      // líneas finas
    public static final Color LINEA_CAMPO = new Color(217, 221, 228);
    public static final Color TEXTO = new Color(29, 29, 31);         // #1d1d1f
    public static final Color GRIS = new Color(110, 110, 115);       // #6e6e73
    public static final Color BLANCO_SUAVE = new Color(255, 255, 255, 215); // texto sobre azul

    // Redondeo de las esquinas (diámetro del arco).
    public static final int RADIO = 20;
    public static final int RADIO_GRANDE = 36;

    // ----- Letras -----
    private static final String FUENTE = elegirFuente();
    public static final Font TITULO = new Font(FUENTE, Font.BOLD, 26);
    public static final Font TITULO_GRANDE = new Font(FUENTE, Font.BOLD, 30);
    public static final Font SUBTITULO = new Font(FUENTE, Font.PLAIN, 15);
    public static final Font NORMAL = new Font(FUENTE, Font.PLAIN, 14);
    public static final Font NEGRITA = new Font(FUENTE, Font.BOLD, 14);
    public static final Font ETIQUETA = new Font(FUENTE, Font.BOLD, 13);
    public static final Font PEQUENA = new Font(FUENTE, Font.PLAIN, 12);
    public static final Font PEQUENA_NEGRITA = new Font(FUENTE, Font.BOLD, 12);

    public static final String FIRMA = "Powered by Melvis Yael Comas";

    /**
     * Usa SF Pro si está instalada; si no, la fuente más parecida disponible.
     */
    private static String elegirFuente() {
        String[] preferidas = {"SF Pro Text", "Segoe UI", "Inter", "Helvetica Neue", "Arial"};
        List<String> instaladas = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String fuente : preferidas) {
            if (instaladas.contains(fuente)) {
                return fuente;
            }
        }
        return Font.SANS_SERIF;
    }

    /**
     * Da el mismo estilo a los mensajes (JOptionPane): fondo blanco, letras y botones azules
     * e iconos redondos de colores. Se llama una sola vez desde Main.
     */
    public static void aplicarTema() {
        UIManager.put("OptionPane.background", new ColorUIResource(Color.WHITE));
        UIManager.put("Panel.background", new ColorUIResource(Color.WHITE));
        UIManager.put("OptionPane.messageFont", new FontUIResource(NORMAL));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(NEGRITA));
        UIManager.put("OptionPane.border", new BorderUIResource(BorderFactory.createEmptyBorder(18, 20, 14, 20)));
        UIManager.put("Button.background", new ColorUIResource(AZUL));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.select", new ColorUIResource(oscurecer(AZUL, 0.85)));
        UIManager.put("Button.focus", new ColorUIResource(AZUL));
        UIManager.put("Button.font", new FontUIResource(NEGRITA));
        UIManager.put("Button.gradient", Arrays.asList(0f, 0f, AZUL, AZUL, AZUL)); // azul plano, sin brillo
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        UIManager.put("OptionPane.informationIcon", new Icono(VERDE, 'v', 44, Icono.CIRCULO));
        UIManager.put("OptionPane.errorIcon", new Icono(ROJO, 'x', 44, Icono.CIRCULO));
        UIManager.put("OptionPane.warningIcon", new Icono(NARANJA, '!', 44, Icono.CIRCULO));
        UIManager.put("OptionPane.questionIcon", new Icono(AZUL, '?', 44, Icono.CIRCULO));
    }

    /**
     * Devuelve el mismo color un poco más oscuro (factor 0.9 = 10 % más oscuro).
     */
    public static Color oscurecer(Color color, double factor) {
        return new Color((int) (color.getRed() * factor), (int) (color.getGreen() * factor),
                (int) (color.getBlue() * factor), color.getAlpha());
    }

    /**
     * Botón redondeado de color con letras blancas (NUEVO, Iniciar sesión, Registrar...).
     */
    public static JButton boton(String texto, Color color) {
        return new BotonRedondeado(texto, color, Color.WHITE);
    }

    /**
     * Botón redondeado de fondo claro (Cancelar, ACTUALIZAR, ELIMINAR, CERRAR SESIÓN).
     */
    public static JButton botonSuave(String texto, Color fondo, Color colorLetra) {
        return new BotonRedondeado(texto, fondo, colorLetra);
    }

    /**
     * Botón que parece un enlace: texto azul que se oscurece al pasar el ratón.
     */
    public static JButton enlace(String texto) {
        JButton enlace = new JButton(texto);
        enlace.setForeground(AZUL);
        enlace.setFont(NEGRITA);
        enlace.setContentAreaFilled(false);
        enlace.setBorderPainted(false);
        enlace.setFocusPainted(false);
        enlace.setBorder(BorderFactory.createEmptyBorder());
        enlace.setCursor(new Cursor(Cursor.HAND_CURSOR));
        enlace.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                enlace.setForeground(AZUL_MEDIO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                enlace.setForeground(AZUL);
            }
        });
        return enlace;
    }

    /**
     * Crea un texto con la letra y el color indicados.
     */
    public static JLabel texto(String texto, Font letra, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(letra);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    /**
     * Crea el texto "Powered by Melvis Yael Comas".
     */
    public static JLabel firma(Color color) {
        JLabel firma = texto(FIRMA, PEQUENA, color);
        firma.setHorizontalAlignment(SwingConstants.CENTER);
        return firma;
    }

    /**
     * Etiqueta pequeña con fondo redondeado, por ejemplo "LOGIN".
     */
    public static JLabel pastilla(String texto, Color fondo, Color colorLetra) {
        JLabel pastilla = new JLabel(texto, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pastilla.setFont(PEQUENA_NEGRITA);
        pastilla.setForeground(colorLetra);
        return pastilla;
    }

    /**
     * Círculo azul con las iniciales del usuario que inició sesión.
     */
    public static JLabel avatar(String iniciales) {
        JLabel avatar = pastilla(iniciales, AZUL, Color.WHITE);
        avatar.setFont(NEGRITA);
        return avatar;
    }

    /**
     * Texto con un icono a la izquierda (los puntos del panel azul del login).
     */
    public static JLabel punto(String texto) {
        JLabel punto = texto(texto, SUBTITULO, Color.WHITE);
        punto.setIcon(new Icono(new Color(255, 255, 255, 60), 'v', 34, Icono.CUADRADO));
        punto.setIconTextGap(14);
        return punto;
    }

    /**
     * Icono cuadrado de color con un símbolo blanco (tarjetas de resumen de la pantalla principal).
     */
    public static Icon icono(Color color, char simbolo) {
        return new Icono(color, simbolo, 44, Icono.CUADRADO);
    }

    /**
     * Icono grande para los dos botones del panel principal (Usuarios y Productos).
     */
    public static Icon iconoGrande(Color color, char simbolo) {
        return new Icono(color, simbolo, 84, Icono.CUADRADO);
    }

    /**
     * Icono pequeño, solo el dibujo sin fondo, para poner dentro de un botón (flecha, disquete, papelera...).
     */
    public static Icon iconoBoton(char simbolo, Color color) {
        return new Icono(color, simbolo, 20, Icono.SOLO);
    }

    /**
     * Cambia de ventana: la nueva aparece en el mismo lugar y del mismo tamaño que la actual,
     * y la actual se cierra. Así, si estaba en pantalla completa o maximizada, sigue igual.
     */
    public static void cambiarVentana(JFrame actual, JFrame nueva) {
        nueva.setBounds(actual.getBounds());
        nueva.setExtendedState(actual.getExtendedState());
        actual.dispose();
        nueva.setVisible(true);
    }

    /**
     * Da a una caja de texto esquinas redondeadas y fondo gris claro.
     * Al hacer clic en ella el fondo se pone blanco y el borde azul.
     */
    public static void darFormato(JTextField campo) {
        BordeRedondeado normal = new BordeRedondeado(LINEA_CAMPO, 1);
        BordeRedondeado activo = new BordeRedondeado(AZUL, 2);
        campo.setFont(NORMAL);
        campo.setForeground(TEXTO);
        campo.setCaretColor(AZUL);
        campo.setBackground(CAMPO);
        campo.setBorder(normal);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(activo);
                campo.setBackground(Color.WHITE);
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(normal);
                campo.setBackground(CAMPO);
            }
        });
    }

    /**
     * Da a la tabla filas altas, líneas finas, encabezado claro y selección azul suave.
     */
    public static void darFormato(JTable tabla) {
        tabla.setFont(NORMAL);
        tabla.setForeground(TEXTO);
        tabla.setRowHeight(44);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(LINEA);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(AZUL_SUAVE);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Color.WHITE);
        tabla.setDefaultRenderer(Object.class, new FilasAlternas());
        tabla.getTableHeader().setDefaultRenderer(new Encabezado());
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setResizingAllowed(false);
    }

    /**
     * Carga una imagen de la carpeta src/imagenes. Si no la encuentra, devuelve una imagen vacía
     * para que el programa no se caiga.
     */
    public static ImageIcon imagen(String ruta) {
        java.net.URL url = Estilo.class.getResource(ruta);
        return (url != null) ? new ImageIcon(url) : new ImageIcon();
    }

    /**
     * La misma imagen, pero con otro tamaño.
     */
    public static ImageIcon imagen(String ruta, int tamano) {
        return new ImageIcon(imagen(ruta).getImage().getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH));
    }

    /**
     * Icono de la ventana (el que se ve en la barra de tareas).
     */
    public static Image icono() {
        return imagen("/imagenes/icono.png").getImage();
    }

    /**
     * Borde con esquinas redondeadas para las cajas de texto.
     * HERENCIA: hereda de AbstractBorder (clase de Swing).
     * POLIMORFISMO: sobrescribe paintBorder y getBorderInsets.
     */
    private static class BordeRedondeado extends AbstractBorder {
        private final Color color;
        private final int grosor;

        BordeRedondeado(Color color, int grosor) {
            this.color = color;
            this.grosor = grosor;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int ancho, int alto) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D forma = new RoundRectangle2D.Float(x + grosor / 2f, y + grosor / 2f,
                    ancho - grosor, alto - grosor, RADIO, RADIO);
            // Las esquinas de afuera se pintan del color del fondo de atrás, así la caja se ve redonda.
            Area esquinas = new Area(new Rectangle(x, y, ancho, alto));
            esquinas.subtract(new Area(forma));
            g2.setColor(c.getParent() != null ? c.getParent().getBackground() : Color.WHITE);
            g2.fill(esquinas);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(grosor));
            g2.draw(forma);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 14, 8, 14); // espacio entre el borde y el texto
        }
    }

    /**
     * Icono dibujado a mano con un símbolo: visto (v), equis (x), exclamación (!), pregunta (?),
     * persona (u), caja de producto (p), flecha de volver (f), disquete de guardar (g),
     * papelera (b), más (+) y salir (s). Se usa en los mensajes, en los botones y en las tarjetas.
     * POLIMORFISMO: implementa la interfaz Icon de Swing y sobrescribe sus tres métodos.
     */
    private static class Icono implements Icon {
        static final int CIRCULO = 0;  // círculo de color suave con el símbolo de color (mensajes)
        static final int CUADRADO = 1; // cuadrado redondeado de color con el símbolo blanco (tarjetas)
        static final int SOLO = 2;     // solo el símbolo, sin fondo (dentro de los botones)

        private final Color color;
        private final char simbolo;
        private final int tamano;
        private final int estilo;

        Icono(Color color, char simbolo, int tamano, int estilo) {
            this.color = color;
            this.simbolo = simbolo;
            this.tamano = tamano;
            this.estilo = estilo;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            int t = tamano;
            // Fondo según el estilo: círculo suave, cuadrado de color o nada.
            Color trazo = Color.WHITE;
            if (estilo == CIRCULO) {
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 36));
                g2.fillOval(0, 0, t, t);
                trazo = color;
            } else if (estilo == CUADRADO) {
                g2.setColor(color);
                g2.fillRoundRect(0, 0, t, t, t / 2, t / 2);
            } else {
                trazo = color;
            }
            g2.setColor(trazo);
            float grosor = (estilo == SOLO) ? 2f : t / 11f;
            g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (simbolo) {
                case 'v': // visto
                    g2.drawPolyline(new int[] {t * 30 / 100, t * 44 / 100, t * 70 / 100},
                            new int[] {t * 52 / 100, t * 66 / 100, t * 36 / 100}, 3);
                    break;
                case 'x': // equis
                    g2.drawLine(t * 35 / 100, t * 35 / 100, t * 65 / 100, t * 65 / 100);
                    g2.drawLine(t * 65 / 100, t * 35 / 100, t * 35 / 100, t * 65 / 100);
                    break;
                case '!': // exclamación
                    g2.drawLine(t / 2, t * 28 / 100, t / 2, t * 56 / 100);
                    g2.fillOval(t / 2 - t / 18, t * 68 / 100, t / 9, t / 9);
                    break;
                case 'u': // persona: cabeza y hombros
                    g2.drawOval(t * 38 / 100, t * 24 / 100, t * 24 / 100, t * 24 / 100);
                    g2.drawArc(t * 26 / 100, t * 54 / 100, t * 48 / 100, t * 36 / 100, 0, 180);
                    break;
                case 'd': // base de datos: un cilindro
                    g2.drawOval(t * 30 / 100, t * 24 / 100, t * 40 / 100, t * 14 / 100);
                    g2.drawLine(t * 30 / 100, t * 31 / 100, t * 30 / 100, t * 69 / 100);
                    g2.drawLine(t * 70 / 100, t * 31 / 100, t * 70 / 100, t * 69 / 100);
                    g2.drawArc(t * 30 / 100, t * 62 / 100, t * 40 / 100, t * 14 / 100, 180, 180);
                    g2.drawArc(t * 30 / 100, t * 43 / 100, t * 40 / 100, t * 14 / 100, 180, 180);
                    break;
                case 'p': // producto: una caja vista de frente con su tapa
                    g2.drawRect(t * 28 / 100, t * 40 / 100, t * 44 / 100, t * 34 / 100);
                    g2.drawPolyline(new int[] {t * 24 / 100, t * 28 / 100, t * 72 / 100, t * 76 / 100},
                            new int[] {t * 40 / 100, t * 28 / 100, t * 28 / 100, t * 40 / 100}, 4);
                    g2.drawLine(t * 24 / 100, t * 40 / 100, t * 76 / 100, t * 40 / 100);
                    g2.drawLine(t * 44 / 100, t * 52 / 100, t * 56 / 100, t * 52 / 100);
                    break;
                case 'f': // flecha hacia la izquierda (volver)
                    g2.drawLine(t * 22 / 100, t / 2, t * 78 / 100, t / 2);
                    g2.drawPolyline(new int[] {t * 44 / 100, t * 22 / 100, t * 44 / 100},
                            new int[] {t * 28 / 100, t / 2, t * 72 / 100}, 3);
                    break;
                case 'g': // guardar: un disquete
                    g2.drawRoundRect(t * 22 / 100, t * 22 / 100, t * 56 / 100, t * 56 / 100, t / 8, t / 8);
                    g2.drawRect(t * 34 / 100, t * 22 / 100, t * 30 / 100, t * 18 / 100);
                    g2.drawRect(t * 32 / 100, t * 54 / 100, t * 36 / 100, t * 24 / 100);
                    break;
                case 'b': // papelera
                    g2.drawLine(t * 24 / 100, t * 30 / 100, t * 76 / 100, t * 30 / 100);
                    g2.drawLine(t * 42 / 100, t * 22 / 100, t * 58 / 100, t * 22 / 100);
                    g2.drawPolyline(new int[] {t * 30 / 100, t * 34 / 100, t * 66 / 100, t * 70 / 100},
                            new int[] {t * 30 / 100, t * 78 / 100, t * 78 / 100, t * 30 / 100}, 4);
                    g2.drawLine(t * 44 / 100, t * 42 / 100, t * 44 / 100, t * 66 / 100);
                    g2.drawLine(t * 56 / 100, t * 42 / 100, t * 56 / 100, t * 66 / 100);
                    break;
                case '+': // más (nuevo)
                    g2.drawLine(t / 2, t * 24 / 100, t / 2, t * 76 / 100);
                    g2.drawLine(t * 24 / 100, t / 2, t * 76 / 100, t / 2);
                    break;
                case 's': // salir: una puerta con una flecha hacia afuera
                    g2.drawPolyline(new int[] {t * 46 / 100, t * 24 / 100, t * 24 / 100, t * 46 / 100},
                            new int[] {t * 24 / 100, t * 24 / 100, t * 76 / 100, t * 76 / 100}, 4);
                    g2.drawLine(t * 40 / 100, t / 2, t * 78 / 100, t / 2);
                    g2.drawPolyline(new int[] {t * 64 / 100, t * 78 / 100, t * 64 / 100},
                            new int[] {t * 36 / 100, t / 2, t * 64 / 100}, 3);
                    break;
                default: // pregunta
                    g2.setFont(new Font(FUENTE, Font.BOLD, t * 55 / 100));
                    int ancho = g2.getFontMetrics().stringWidth("?");
                    g2.drawString("?", (t - ancho) / 2, t * 70 / 100);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return tamano;
        }

        @Override
        public int getIconHeight() {
            return tamano;
        }
    }

    /**
     * Pinta las filas de la tabla: blancas y, una sí y otra no, casi blancas.
     * HERENCIA: hereda de DefaultTableCellRenderer (clase de Swing).
     * POLIMORFISMO: sobrescribe (@Override) el método que dibuja cada celda.
     */
    private static class FilasAlternas extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            if (!seleccionada) {
                setBackground(fila % 2 == 0 ? Color.WHITE : new Color(250, 250, 252));
            }
            setForeground(columna == tabla.getColumnCount() - 1 ? AZUL : TEXTO); // la última columna (Usuario) va en azul
            setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
            return this;
        }
    }

    /**
     * Pinta el encabezado de la tabla: fondo gris claro, letras grises en mayúsculas.
     * HERENCIA y POLIMORFISMO, igual que la clase de arriba.
     */
    private static class Encabezado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            setText(String.valueOf(valor).toUpperCase());
            setBackground(new Color(250, 250, 252));
            setForeground(GRIS);
            setFont(PEQUENA_NEGRITA);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINEA),
                    BorderFactory.createEmptyBorder(0, 18, 0, 18)));
            return this;
        }
    }
}
