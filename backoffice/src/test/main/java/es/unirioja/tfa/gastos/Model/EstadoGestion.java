package es.unirioja.tfa.gastos.Model;

public enum EstadoGestion {
    /** Por debajo del porcentaje de aviso. */
    NORMAL,
    /** Ha alcanzado el porcentaje de aviso, pero no el límite. */
    AVISO,
    /** Ha llegado o superado el 100 % del límite. */
    SUPERADO
}
