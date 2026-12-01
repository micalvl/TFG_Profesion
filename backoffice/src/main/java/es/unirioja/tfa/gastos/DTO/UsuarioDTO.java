package es.unirioja.tfa.gastos.DTO;

import es.unirioja.tfa.gastos.Model.Usuario;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Datos editables de la cuenta del usuario. */
public class UsuarioDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email no válido")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String email;

    @NotNull(message = "Indica el saldo inicial")
    @DecimalMin(value = "0.00", message = "El saldo inicial no puede ser negativo")
    @Digits(integer = 10, fraction = 2, message = "Como máximo 2 decimales")
    private BigDecimal saldoInicial;

    public static UsuarioDTO desde(Usuario u) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNombre(u.getNombre());
        dto.setEmail(u.getEmail());
        dto.setSaldoInicial(u.getSaldoInicial());
        return dto;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public BigDecimal getSaldoInicial() { return saldoInicial; }
    public void setSaldoInicial(BigDecimal saldoInicial) { this.saldoInicial = saldoInicial; }
}
