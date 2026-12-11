package conexion;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase que se conecta a la base de datos MySQL usando JDBC.
 *
 * PATRÓN DE DISEÑO: SINGLETON
 * Esta clase solo puede tener UN objeto en todo el programa. Así todas las ventanas
 * comparten la misma conexión a MySQL en lugar de abrir una conexión nueva cada vez.
 * Cómo se logra:
 *   1. El constructor es privado: nadie puede hacer "new ConexionBD()" desde afuera.
 *   2. La variable estática "instancia" guarda el único objeto.
 *   3. El método getInstancia() crea el objeto la primera vez y después siempre devuelve el mismo.
 *
 * VARIABLES DE ENTORNO: los datos de la conexión NO están escritos en el código.
 * Se leen de las variables de entorno DB_URL, DB_USER y DB_PASSWORD.
 * Si no están definidas en el sistema, se leen del archivo .env de la carpeta del proyecto,
 * que no se sube a GitHub (está en .gitignore). El archivo .env.example muestra qué poner.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class ConexionBD {

    // Archivo con las variables de entorno del proyecto.
    private static final String ARCHIVO = ".env";

    // SINGLETON: aquí se guarda el único objeto de esta clase.
    private static ConexionBD instancia;

    // ENCAPSULAMIENTO: datos privados; nadie de afuera los puede leer ni cambiar.
    private final String url;
    private final String usuario;
    private final String clave;

    // La conexión JDBC con MySQL.
    private Connection conexion;

    /**
     * SINGLETON: constructor privado, nadie puede crear otro objeto desde afuera.
     * Aquí se leen las variables de entorno una sola vez.
     */
    private ConexionBD() {
        Properties archivoEnv = leerArchivoEnv();
        url = variable("DB_URL", archivoEnv);
        usuario = variable("DB_USER", archivoEnv);
        clave = variable("DB_PASSWORD", archivoEnv);
    }

    /**
     * Lee el archivo .env (líneas de la forma NOMBRE=valor). Si no existe, queda vacío.
     */
    private static Properties leerArchivoEnv() {
        Properties datos = new Properties();
        try (FileInputStream archivo = new FileInputStream(ARCHIVO)) {
            datos.load(archivo);
        } catch (IOException e) {
            // No hay .env: solo se usan las variables de entorno del sistema.
        }
        return datos;
    }

    /**
     * Busca primero la variable de entorno del sistema (System.getenv);
     * si no está definida, la busca en el archivo .env.
     */
    private static String variable(String nombre, Properties archivoEnv) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            valor = archivoEnv.getProperty(nombre);
        }
        // Una variable vacía (por ejemplo "DB_URL=" sin completar) cuenta como no definida.
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    /**
     * SINGLETON: devuelve siempre el mismo objeto; solo lo crea la primera vez.
     */
    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Devuelve la conexión abierta. Si todavía no existe o se perdió, la abre de nuevo.
     */
    public Connection getConexion() throws SQLException {
        if (url == null || usuario == null || clave == null) {
            throw new SQLException("Faltan las variables de entorno DB_URL, DB_USER y DB_PASSWORD.\n"
                    + "Defínalas en el sistema o copie .env.example con el nombre .env y complete los datos.");
        }
        if (conexion == null || conexion.isClosed() || !conexion.isValid(3)) {
            try {
                // Carga el conector de MySQL (el archivo mysql-connector-j-9.0.0.jar).
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("No se encontró el conector de MySQL. "
                        + "Agregue lib/mysql-connector-j-9.0.0.jar al Build Path del proyecto.");
            }
            DriverManager.setLoginTimeout(10); // espera como máximo 10 segundos
            conexion = DriverManager.getConnection(url, usuario, clave);
        }
        return conexion;
    }
}
