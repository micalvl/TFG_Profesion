package es.unirioja.tfa.gastos.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ingreso")
public class Ingreso extends Movimiento {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    public Ingreso() {
        super();
    }

    public Ingreso(Usuario usuario,LocalDate fecha, String concepto, BigDecimal cantidad) {
        super(fecha, concepto, cantidad);
        this.usuario = usuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}