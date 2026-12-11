package modelo;

import java.sql.Timestamp;

/**
 * Producto del almacén. Corresponde a la tabla "productos" de la base de datos.
 *
 * ENCAPSULAMIENTO: todos los atributos son private; solo se leen o cambian con get y set.
 * POLIMORFISMO: implementa la interfaz Describible y sobrescribe (@Override) getDescripcion().
 *
 * @author Melvis Yael Comas Ramírez
 */
public class Producto implements Describible {

    // ENCAPSULAMIENTO: atributos privados (los nombres coinciden con las columnas de la tabla).
    private int idProducto;
    private String nombre;     // NombreProducto
    private String marca;      // MarcaProducto
    private String categoria;  // CategoriaProducto
    private double precio;     // PrecioProducto (decimal con 2 decimales)
    private int stock;         // StockProducto (cantidad disponible)
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp deletedAt; // SOFT DELETE: null = activo, con fecha = eliminado

    public Producto() {
    }

    public Producto(int idProducto, String nombre, String marca, String categoria, double precio, int stock) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.marca = marca;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
    }

    /**
     * POLIMORFISMO: Producto se describe a su manera, por ejemplo "Mouse M170 (Logitech)".
     */
    @Override
    public String getDescripcion() {
        return nombre + " (" + marca + ")";
    }

    /**
     * ENCAPSULAMIENTO: métodos get y set.
     */
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Timestamp getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Timestamp deletedAt) {
        this.deletedAt = deletedAt;
    }
}
