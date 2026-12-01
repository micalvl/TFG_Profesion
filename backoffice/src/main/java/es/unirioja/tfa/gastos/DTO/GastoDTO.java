package es.unirioja.tfa.gastos.DTO;

import es.unirioja.tfa.gastos.Model.Gasto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Datos del formulario de un gasto. La gestión no va aquí porque viene en la URL
 * (/gestiones/{id}/gastos), así no se puede "colar" un gasto en otra gestión.
 */
public class GastoDTO {

    /** Opcional: null = sin categoría. */
    private Long categoriaId;

    @NotNull(message = "La fecha es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();

    @NotBlank(message = "El concepto es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String concepto;

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor que 0")
    @Digits(integer = 10, fraction = 2, message = "Como máximo 2 decimales")
    private BigDecimal cantidad;

    public static GastoDTO desde(Gasto g) {
        GastoDTO dto = new GastoDTO();
        dto.setCategoriaId(g.getCategoria() != null ? g.getCategoria().getId() : null);
        dto.setFecha(g.getFecha());
        dto.setConcepto(g.getConcepto());
        dto.setCantidad(g.getCantidad());
        return dto;
    }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
}
