package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Operaciones básicas con la base de datos (CRUD: crear, leer, actualizar y eliminar).
 *
 * ABSTRACCIÓN: es una interfaz. Dice QUÉ se puede hacer, pero no CÓMO se hace.
 * El "cómo" lo escriben las clases UsuarioDAO y ProductoDAO.
 *
 * La letra T significa "cualquier tipo". En este proyecto T es Usuario o Producto:
 * la misma interfaz sirve para las dos tablas.
 *
 * @author Melvis Yael Comas Ramírez
 */
public interface IDAO<T> {

    List<T> listar() throws SQLException;

    void insertar(T objeto) throws SQLException;

    void actualizar(T objeto) throws SQLException;

    void eliminar(int id) throws SQLException;
}
