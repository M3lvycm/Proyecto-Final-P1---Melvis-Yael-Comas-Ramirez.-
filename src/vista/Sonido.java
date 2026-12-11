package vista;

import java.io.BufferedInputStream;
import java.io.InputStream;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

/**
 * Efectos de sonido del programa (crear, eliminar, error, aviso, entrar y salir).
 * Los sonidos son archivos .wav de la carpeta src/sonidos y se reproducen con
 * javax.sound, que viene incluido en Java: no hace falta ninguna librería extra.
 *
 * ENCAPSULAMIENTO: el método que reproduce es privado; las ventanas solo llaman
 * a exito(), error(), aviso(), eliminar(), inicio() o salir().
 *
 * @author Melvis Yael Comas Ramírez
 */
public class Sonido {

    /**
     * Constructor privado: esta clase solo tiene métodos estáticos, no se crean objetos.
     */
    private Sonido() {
    }

    public static void exito()    { reproducir("exito.wav"); }    // registrar o actualizar
    public static void error()    { reproducir("error.wav"); }    // un error
    public static void aviso()    { reproducir("aviso.wav"); }    // falta un campo o una pregunta
    public static void eliminar() { reproducir("eliminar.wav"); } // usuario eliminado
    public static void inicio()   { reproducir("inicio.wav"); }   // fin de la carga y entrar al sistema
    public static void salir()    { reproducir("salir.wav"); }    // cerrar sesión

    /**
     * Reproduce un archivo de la carpeta sonidos. El Clip suena en segundo plano,
     * así la ventana no se congela mientras suena.
     */
    private static void reproducir(String archivo) {
        try {
            InputStream recurso = Sonido.class.getResourceAsStream("/sonidos/" + archivo);
            if (recurso == null) {
                return; // si el archivo no está, el programa sigue sin sonido
            }
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(recurso));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            // Cuando termina de sonar, se cierra para liberar memoria.
            clip.addLineListener(evento -> {
                if (evento.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            // Si la computadora no tiene salida de sonido, el programa sigue funcionando igual.
        }
    }
}
