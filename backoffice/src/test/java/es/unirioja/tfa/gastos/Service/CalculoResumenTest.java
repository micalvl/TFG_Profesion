package es.unirioja.tfa.gastos.Service;

import static org.assertj.core.api.Assertions.assertThat;

import es.unirioja.tfa.gastos.DTO.ResumenGestionDTO;
import es.unirioja.tfa.gastos.Model.EstadoGestion;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests unitarios (sin Spring ni BD) del cálculo de porcentaje, restante y aviso.
 * Es la lógica más crítica de la aplicación: decide cuándo avisar al usuario.
 */
class CalculoResumenTest {

    private static ResumenGestionDTO calcular(String limite, int aviso, String gastado) {
        return ResumenService.calcular(1L, "Prueba", new BigDecimal(limite), aviso, new BigDecimal(gastado));
    }

    @Test
    @DisplayName("Sin gastos: 0 %, todo el límite disponible y estado normal")
    void sinGastos() {
        ResumenGestionDTO r = calcular("200.00", 80, "0");

        assertThat(r.porcentaje()).isEqualByComparingTo("0");
        assertThat(r.restante()).isEqualByComparingTo("200.00");
        assertThat(r.estado()).isEqualTo(EstadoGestion.NORMAL);
        assertThat(r.getMensaje()).isNull();
    }

    @Test
    @DisplayName("Calcula bien porcentaje y restante")
    void porcentajeYRestante() {
        ResumenGestionDTO r = calcular("200.00", 80, "50.00");

        assertThat(r.porcentaje()).isEqualByComparingTo("25.0");
        assertThat(r.restante()).isEqualByComparingTo("150.00");
        assertThat(r.estado()).isEqualTo(EstadoGestion.NORMAL);
    }

    @Test
    @DisplayName("Justo al llegar al umbral de aviso salta el AVISO")
    void justoEnElUmbral() {
        ResumenGestionDTO r = calcular("100.00", 80, "80.00");

        assertThat(r.estado()).isEqualTo(EstadoGestion.AVISO);
        assertThat(r.getMensaje()).contains("80");
    }

    @Test
    @DisplayName("Un 79,96 % NO dispara el aviso del 80 % aunque al redondear salga 80,0")
    void elRedondeoNoAdelantaElAviso() {
        ResumenGestionDTO r = calcular("100.00", 80, "79.96");

        assertThat(r.porcentaje()).isEqualByComparingTo("80.0"); // lo que se muestra
        assertThat(r.estado()).isEqualTo(EstadoGestion.NORMAL);   // pero no avisa
    }

    @Test
    @DisplayName("Gastar exactamente el límite cuenta como SUPERADO")
    void limiteExacto() {
        ResumenGestionDTO r = calcular("100.00", 80, "100.00");

        assertThat(r.estado()).isEqualTo(EstadoGestion.SUPERADO);
        assertThat(r.restante()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Al pasarse del límite el restante es negativo y la barra no pasa del 100 %")
    void limiteSuperado() {
        ResumenGestionDTO r = calcular("100.00", 80, "130.00");

        assertThat(r.estado()).isEqualTo(EstadoGestion.SUPERADO);
        assertThat(r.restante()).isEqualByComparingTo("-30.00");
        assertThat(r.porcentaje()).isEqualByComparingTo("130.0");
        assertThat(r.getPorcentajeBarra()).isEqualTo(100);
    }
}
