package es.unirioja.tfa.gastos.DTO;

import es.unirioja.tfa.gastos.Model.Gestion;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Datos del formulario de alta/edición de una gestión. */
public class GestionDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "Máximo 50 caracteres")
    private String nombre;

    @NotNull(message = "Indica un límite de gasto")
    @DecimalMin(value = "0.01", message = "El límite debe ser mayor que 0")
    @Digits(integer = 10, fraction = 2, message = "Como máximo 2 decimales")
    private BigDecimal limiteGasto;

    @NotNull(message = "Indica el porcentaje de aviso")
    @Min(value = 1, message = "Entre 1 y 100")
    @Max(value = 100, message = "Entre 1 y 100")
    private Integer aviso = 80;

    public static GestionDTO desde(Gestion g) {
        GestionDTO dto = new GestionDTO();
        dto.setNombre(g.getNombre());
        dto.setLimiteGasto(g.getLimiteGasto());
        dto.setAviso(g.getAviso());
        return dto;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getLimiteGasto() { return limiteGasto; }
    public void setLimiteGasto(BigDecimal limiteGasto) { this.limiteGasto = limiteGasto; }

    public Integer getAviso() { return aviso; }
    public void setAviso(Integer aviso) { this.aviso = aviso; }
}
