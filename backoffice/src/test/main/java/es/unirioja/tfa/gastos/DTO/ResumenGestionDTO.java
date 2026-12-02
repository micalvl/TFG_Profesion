package es.unirioja.tfa.gastos.DTO;

import es.unirioja.tfa.gastos.config.Formato;
import es.unirioja.tfa.gastos.Model.EstadoGestion;
import java.math.BigDecimal;

/**
 * Resumen calculado de una gestión (no se guarda en BD).
 *
 * @param restante   límite - gastado (negativo si se ha superado el límite)
 * @param porcentaje gastado / límite * 100, con 1 decimal
 */
public record ResumenGestionDTO(
        Long gestionId,
        String nombre,
        BigDecimal limite,
        BigDecimal gastado,
        BigDecimal restante,
        BigDecimal porcentaje,
        int aviso,
        EstadoGestion estado) {

    /** Ancho de la barra de progreso (0-100) para la vista. */
    public int getPorcentajeBarra() {
        return Math.min(100, porcentaje.intValue());
    }

    /** Texto del aviso que ve el usuario, o null si todo va bien. */
    public String getMensaje() {
        return switch (estado) {
            case NORMAL -> null;
            case AVISO -> "Atención: has gastado el " + Formato.formatearPorcentaje(porcentaje)
                    + " del límite (aviso al " + aviso + " %).";
            case SUPERADO -> "Has superado el límite de esta gestión.";
        };
    }
}
