package dao;

/**
 * PATRÓN DE DISEÑO: FÁBRICA (FACTORY)
 * Esta clase se encarga de CREAR los objetos DAO. Las ventanas no hacen "new UsuarioDAO()"
 * ni "new ProductoDAO()":
 * le piden el objeto a la fábrica.
 * Ventaja: si un día cambia la forma de crear el DAO (por ejemplo, otra base de datos),
 * solo se modifica esta clase y las ventanas no se tocan.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class FabricaDAO {

    /**
     * FÁBRICA: crea y entrega el objeto que maneja la tabla usuarios.
     */
    public static UsuarioDAO crearUsuarioDAO() {
        return new UsuarioDAO();
    }

    /**
     * FÁBRICA: crea y entrega el objeto que maneja la tabla productos.
     */
    public static ProductoDAO crearProductoDAO() {
        return new ProductoDAO();
    }
}
