package es.unirioja.tfa.gastos.Service;

/**
 * Se lanza cuando una operación incumple una regla de la aplicación
 * (nombre repetido, categoría de otra gestión, límite mayor que el dinero libre...).
 * El mensaje está pensado para mostrárselo directamente al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
