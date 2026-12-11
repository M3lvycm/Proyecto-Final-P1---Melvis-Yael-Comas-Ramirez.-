package modelo;

/**
 * Todo lo que se puede describir con un texto corto (un usuario o un producto).
 *
 * ABSTRACCIÓN: es una interfaz. Dice QUÉ deben saber hacer las clases (describirse),
 * pero no CÓMO: eso lo decide cada clase.
 * POLIMORFISMO: Usuario y Producto implementan getDescripcion() cada uno a su manera,
 * y el programa los puede tratar a los dos como "Describible".
 *
 * @author Melvis Yael Comas Ramírez
 */
public interface Describible {

    String getDescripcion();
}
