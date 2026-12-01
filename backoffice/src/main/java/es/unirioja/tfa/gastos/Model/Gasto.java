package es.unirioja.tfa.gastos.Model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "gastos")
public class Gasto extends Movimiento {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "gestion_id", nullable = false)
    private Gestion gestion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public Gasto() {
        super();
    }

    public Gasto(Gestion gestion, Categoria categoria, LocalDate fecha, String concepto, BigDecimal cantidad) {
        super(fecha, concepto, cantidad);
        this.gestion = gestion;
        this.categoria = categoria;
    }

    public Gestion getGestion() {
        return gestion;
    }

    public void setGestion(Gestion gestion) {
        this.gestion = gestion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}