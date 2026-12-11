package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import conexion.ConexionBD;
import modelo.Usuario;

/**
 * PATRÓN DAO (Data Access Object): esta es la única clase que escribe SQL para la tabla "usuarios".
 * Las ventanas no saben nada de SQL; solo llaman a estos métodos.
 *
 * POLIMORFISMO: implementa la interfaz IDAO y sobrescribe (@Override) sus métodos
 * listar, insertar, actualizar y eliminar con el código para la tabla usuarios.
 *
 * Los nombres de las columnas se leen de la base de datos (ver EsquemaBD), así la clase funciona
 * tanto con idUser, UserName y Email como con id, usuario y correo.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class UsuarioDAO implements IDAO<Usuario> {

    // ENCAPSULAMIENTO: nombres de las columnas que usa esta tabla (se completan en prepararColumnas).
    private String colId;
    private String colUsuario;
    private String colEmail;
    private boolean tieneSoftDelete; // true si la tabla tiene la columna deleted_at
    private boolean tieneFechas;     // true si la tabla tiene created_at y updated_at

    /**
     * Pide la conexión al Singleton.
     */
    private Connection conexion() throws SQLException {
        return ConexionBD.getInstancia().getConexion();
    }

    /**
     * Lee una sola vez qué columnas tiene la tabla y guarda sus nombres.
     * Nombre, Apellido, Telefono y Password se llaman igual en las dos estructuras
     * (MySQL no distingue mayúsculas en los nombres de columna).
     */
    private void prepararColumnas() throws SQLException {
        if (colId != null) {
            return;
        }
        Set<String> columnas = EsquemaBD.columnas("usuarios");
        colId = EsquemaBD.elegir(columnas, "idUser", "id");
        colUsuario = EsquemaBD.elegir(columnas, "UserName", "usuario");
        colEmail = EsquemaBD.elegir(columnas, "Email", "correo");
        tieneSoftDelete = columnas.contains("deleted_at");
        tieneFechas = columnas.contains("created_at") && columnas.contains("updated_at");
    }

    /**
     * Condición para traer solo los usuarios activos. Si la tabla usa SOFT DELETE,
     * los eliminados tienen fecha en deleted_at y no se muestran.
     */
    private String soloActivos() {
        return tieneSoftDelete ? " AND deleted_at IS NULL" : "";
    }

    /**
     * Devuelve todos los usuarios activos de la tabla.
     */
    @Override
    public List<Usuario> listar() throws SQLException {
        prepararColumnas();
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE 1 = 1" + soloActivos() + " ORDER BY " + colId;
        try (PreparedStatement ps = conexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {           // recorre fila por fila
                lista.add(leerUsuario(rs));
            }
        }
        return lista;
    }

    /**
     * Guarda un usuario nuevo. Los "?" se reemplazan con los datos (así se evita la inyección SQL).
     */
    @Override
    public void insertar(Usuario u) throws SQLException {
        prepararColumnas();
        String sql = "INSERT INTO usuarios (" + colUsuario + ", Nombre, Apellido, Telefono, " + colEmail
                + ", Password) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.executeUpdate();
        }
    }

    /**
     * Cambia los datos de un usuario que ya existe; se busca por su id.
     */
    @Override
    public void actualizar(Usuario u) throws SQLException {
        prepararColumnas();
        String sql = "UPDATE usuarios SET " + colUsuario + " = ?, Nombre = ?, Apellido = ?, Telefono = ?, "
                + colEmail + " = ?, Password = ? WHERE " + colId + " = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.setInt(7, u.getIdUser());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un usuario. Si la tabla tiene deleted_at se hace SOFT DELETE: la fila no se borra,
     * se le pone la fecha actual y deja de mostrarse. Si no la tiene, la fila se borra.
     */
    @Override
    public void eliminar(int id) throws SQLException {
        prepararColumnas();
        String sql = tieneSoftDelete
                ? "UPDATE usuarios SET deleted_at = CURRENT_TIMESTAMP WHERE " + colId + " = ?"
                : "DELETE FROM usuarios WHERE " + colId + " = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Inicio de sesión: busca el usuario por su nombre y compara la contraseña.
     * Devuelve el usuario si los datos son correctos, o null si no lo son.
     * Un usuario eliminado ya no puede iniciar sesión.
     */
    public Usuario login(String userName, String password) throws SQLException {
        prepararColumnas();
        String sql = "SELECT * FROM usuarios WHERE " + colUsuario + " = ?" + soloActivos();
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, userName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = leerUsuario(rs);
                    // La contraseña se compara en Java para que distinga mayúsculas y minúsculas.
                    if (password.equals(u.getPassword())) {
                        return u;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Dice si ya existe otro usuario con ese nombre de usuario.
     * idExcluir sirve al actualizar: no se cuenta el propio usuario que se está editando.
     */
    public boolean existeUserName(String userName, int idExcluir) throws SQLException {
        prepararColumnas();
        return existe(colUsuario, userName, idExcluir);
    }

    /**
     * Dice si ya existe otro usuario con ese correo.
     */
    public boolean existeEmail(String email, int idExcluir) throws SQLException {
        prepararColumnas();
        return existe(colEmail, email, idExcluir);
    }

    /**
     * Cuenta cuántos usuarios, sin contar el de idExcluir, tienen ese valor en la columna.
     */
    private boolean existe(String columna, String valor, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE " + columna + " = ? AND " + colId + " <> ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, valor);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Convierte una fila de la tabla en un objeto Usuario (con las fechas, si la tabla las tiene).
     */
    private Usuario leerUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario(
                rs.getInt(colId),
                rs.getString(colUsuario),
                rs.getString("Nombre"),
                rs.getString("Apellido"),
                rs.getString("Telefono"),
                rs.getString(colEmail),
                rs.getString("Password"));
        if (tieneFechas) {
            u.setCreatedAt(rs.getTimestamp("created_at"));
            u.setUpdatedAt(rs.getTimestamp("updated_at"));
        }
        if (tieneSoftDelete) {
            u.setDeletedAt(rs.getTimestamp("deleted_at"));
        }
        return u;
    }
}
