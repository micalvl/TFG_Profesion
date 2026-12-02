package es.unirioja.tfa.gastos.config;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Formateo de importes al estilo español (1.234,50 €).
 * En las plantillas se usa como ${@fmt.euros(cantidad)}.
 */
@Component("fmt")
public class Formato {

    private static final DecimalFormatSymbols SIMBOLOS = DecimalFormatSymbols.getInstance(Locale.of("es", "ES"));

    public static String formatearEuros(BigDecimal cantidad) {
        if (cantidad == null) {
            return "";
        }
        // DecimalFormat no es thread-safe: se crea uno por llamada
        return new DecimalFormat("#,##0.00", SIMBOLOS).format(cantidad) + " €";
    }

    /** 85.60 -> "85,6 %", 12.0 -> "12 %". */
    public static String formatearPorcentaje(BigDecimal porcentaje) {
        if (porcentaje == null) {
            return "";
        }
        return new DecimalFormat("#,##0.#", SIMBOLOS).format(porcentaje) + " %";
    }

    public String euros(BigDecimal cantidad) {
        return formatearEuros(cantidad);
    }

    public String porcentaje(BigDecimal porcentaje) {
        return formatearPorcentaje(porcentaje);
    }
}
