package modelo;

import java.sql.Timestamp;

/**
 * Usuario del sistema. Corresponde a la tabla "usuarios" de la base de datos.
 *
 * HERENCIA: Usuario "extends" Persona. Hereda nombre, apellido, teléfono y correo
 * (con sus get y set) y agrega lo propio: id, nombre de usuario, contraseña y las fechas.
 *
 * @author Melvis Yael Comas Ramírez
 */
public class Usuario extends Persona {

    // ENCAPSULAMIENTO: atributos privados.
    private int idUser;
    private String userName;
    private String password;
    private Timestamp createdAt; // cuándo se registró
    private Timestamp updatedAt; // última modificación
    private Timestamp deletedAt; // SOFT DELETE: null = activo, con fecha = eliminado

    public Usuario() {
    }

    public Usuario(int idUser, String userName, String nombre, String apellido,
                   String telefono, String email, String password) {
        super(nombre, apellido, telefono, email); // HERENCIA: llama al constructor de Persona
        this.idUser = idUser;
        this.userName = userName;
        this.password = password;
    }

    /**
     * POLIMORFISMO: Usuario sobrescribe (@Override) el método abstracto de Persona
     * y le da su propia forma de describirse.
     */
    @Override
    public String getDescripcion() {
        return getNombreCompleto() + " (" + userName + ")";
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    /**
     * Dice si el usuario fue eliminado con soft delete.
     */
    public boolean estaEliminado() {
        return deletedAt != null;
    }
}
