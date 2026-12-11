package dao;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import conexion.ConexionBD;

/**
 * Consulta qué columnas tiene una tabla de la base de datos.
 *
 * La base de datos remota es compartida y su estructura puede variar: por ejemplo, la tabla
 * productos puede tener "idProducto" y "NombreProducto" o "id" y "nombre". Los DAO usan esta
 * clase para leer las columnas que existen en ese momento y armar sus consultas con esos nombres,
 * de modo que la aplicación funcione con cualquiera de las dos estructuras.
 *
 * @author Melvis Yael Comas Ramírez
 */
public final class EsquemaBD {

    /**
     * Clase de utilidades: solo tiene métodos estáticos, no se crean objetos.
     */
    private EsquemaBD() {
    }

    /**
     * Devuelve los nombres de las columnas de la tabla, en minúsculas.
     * La consulta usa LIMIT 0, así que no trae filas: solo la descripción de las columnas.
     */
    public static Set<String> columnas(String tabla) throws SQLException {
        Set<String> nombres = new HashSet<>();
        try (Statement st = ConexionBD.getInstancia().getConexion().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + tabla + " LIMIT 0")) {
            ResultSetMetaData datos = rs.getMetaData();
            for (int i = 1; i <= datos.getColumnCount(); i++) {
                nombres.add(datos.getColumnName(i).toLowerCase());
            }
        }
        return nombres;
    }

    /**
     * Devuelve el primero de los nombres posibles que exista en la tabla.
     * Si ninguno existe, devuelve el primero (y MySQL avisará qué columna falta).
     */
    public static String elegir(Set<String> columnas, String... posibles) {
        for (String nombre : posibles) {
            if (columnas.contains(nombre.toLowerCase())) {
                return nombre;
            }
        }
        return posibles[0];
    }
}
