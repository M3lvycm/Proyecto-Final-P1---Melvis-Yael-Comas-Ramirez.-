package principal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import vista.Estilo;
import vista.PantallaCarga;

/**
 * Punto de inicio del programa. Muestra la pantalla de carga y, al terminar, el login.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on"); // letras suaves en Windows y Linux
        try {
            // Usa el estilo estándar de Java para que los colores se vean igual en Windows y en Mac.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, se queda con el estilo por defecto.
        }
        Estilo.aplicarTema(); // mensajes con fondo blanco, botones azules e iconos de colores
        // Las ventanas de Swing se crean dentro de invokeLater (así lo recomienda Java).
        SwingUtilities.invokeLater(() -> new PantallaCarga().iniciar());
    }
}
