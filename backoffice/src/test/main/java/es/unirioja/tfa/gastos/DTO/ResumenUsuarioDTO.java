package es.unirioja.tfa.gastos.DTO;

import java.math.BigDecimal;

/**
 * Balance general del usuario (no se guarda en BD).
 *
 * @param saldoActual saldoInicial + totalIngresos - totalGastos
 * @param asignado    dinero que las gestiones tienen reservado y aún no han gastado
 * @param sinAsignar  saldoActual - asignado: lo que queda libre para repartir
 */
public record ResumenUsuarioDTO(
        BigDecimal saldoInicial,
        BigDecimal totalIngresos,
        BigDecimal totalGastos,
        BigDecimal saldoActual,
        BigDecimal asignado,
        BigDecimal sinAsignar) {
}
