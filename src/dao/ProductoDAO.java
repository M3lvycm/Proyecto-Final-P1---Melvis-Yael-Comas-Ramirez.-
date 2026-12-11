package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import conexion.ConexionBD;
import modelo.Producto;

/**
 * PATRÓN DAO (Data Access Object): esta es la única clase que escribe SQL para la tabla "productos".
 * Las ventanas no saben nada de SQL; solo llaman a estos métodos.
 *
 * POLIMORFISMO: implementa la misma interfaz IDAO que UsuarioDAO, pero cada método
 * hace su trabajo con la tabla productos.
 *
 * Los nombres de las columnas se leen de la base de datos (ver EsquemaBD), así la clase funciona
 * tanto con idProducto, NombreProducto, ... StockProducto como con id, nombre, ... cantidad.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class ProductoDAO implements IDAO<Producto> {

    // ENCAPSULAMIENTO: nombres de las columnas que usa esta tabla (se completan en prepararColumnas).
    private String colId;
    private String colNombre;
    private String colMarca;
    private String colCategoria;
    private String colPrecio;
    private String colStock;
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
     */
    private void prepararColumnas() throws SQLException {
        if (colId != null) {
            return;
        }
        Set<String> columnas = EsquemaBD.columnas("productos");
        colId = EsquemaBD.elegir(columnas, "idProducto", "id");
        colNombre = EsquemaBD.elegir(columnas, "NombreProducto", "nombre");
        colMarca = EsquemaBD.elegir(columnas, "MarcaProducto", "marca");
        colCategoria = EsquemaBD.elegir(columnas, "CategoriaProducto", "categoria");
        colPrecio = EsquemaBD.elegir(columnas, "PrecioProducto", "precio");
        colStock = EsquemaBD.elegir(columnas, "StockProducto", "cantidad", "stock");
        tieneSoftDelete = columnas.contains("deleted_at");
        tieneFechas = columnas.contains("created_at") && columnas.contains("updated_at");
    }

    /**
     * Devuelve todos los productos activos, ordenados por nombre.
     * SOFT DELETE: si la tabla tiene deleted_at, los eliminados tienen fecha ahí y no se muestran.
     */
    @Override
    public List<Producto> listar() throws SQLException {
        prepararColumnas();
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos" + (tieneSoftDelete ? " WHERE deleted_at IS NULL" : "")
                + " ORDER BY " + colNombre;
        try (PreparedStatement ps = conexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leerProducto(rs));
            }
        }
        return lista;
    }

    /**
     * Guarda un producto nuevo. Los "?" evitan la inyección SQL.
     */
    @Override
    public void insertar(Producto p) throws SQLException {
        prepararColumnas();
        String sql = "INSERT INTO productos (" + colNombre + ", " + colMarca + ", " + colCategoria + ", "
                + colPrecio + ", " + colStock + ") VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getMarca());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.executeUpdate();
        }
    }

    /**
     * Cambia los datos de un producto que ya existe; se busca por su id.
     */
    @Override
    public void actualizar(Producto p) throws SQLException {
        prepararColumnas();
        String sql = "UPDATE productos SET " + colNombre + " = ?, " + colMarca + " = ?, " + colCategoria + " = ?, "
                + colPrecio + " = ?, " + colStock + " = ? WHERE " + colId + " = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getMarca());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setInt(6, p.getIdProducto());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un producto. Si la tabla tiene deleted_at se hace SOFT DELETE: la fila no se borra,
     * se le pone la fecha actual y deja de mostrarse. Si no la tiene, la fila se borra.
     */
    @Override
    public void eliminar(int id) throws SQLException {
        prepararColumnas();
        String sql = tieneSoftDelete
                ? "UPDATE productos SET deleted_at = CURRENT_TIMESTAMP WHERE " + colId + " = ?"
                : "DELETE FROM productos WHERE " + colId + " = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Convierte una fila de la tabla en un objeto Producto.
     */
    private Producto leerProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto(
                rs.getInt(colId),
                rs.getString(colNombre),
                rs.getString(colMarca),
                rs.getString(colCategoria),
                rs.getDouble(colPrecio),
                rs.getInt(colStock));
        if (tieneFechas) {
            p.setCreatedAt(rs.getTimestamp("created_at"));
            p.setUpdatedAt(rs.getTimestamp("updated_at"));
        }
        if (tieneSoftDelete) {
            p.setDeletedAt(rs.getTimestamp("deleted_at"));
        }
        return p;
    }
}
