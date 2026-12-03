package es.unirioja.tfa.gastos.Service;

import es.unirioja.tfa.gastos.config.Formato;
import es.unirioja.tfa.gastos.DTO.ResumenGestionDTO;
import es.unirioja.tfa.gastos.DTO.ResumenUsuarioDTO;
import es.unirioja.tfa.gastos.Model.EstadoGestion;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Model.Usuario;
import es.unirioja.tfa.gastos.Repository.GastoRepository;
import es.unirioja.tfa.gastos.Repository.GestionRepository;
import es.unirioja.tfa.gastos.Repository.IngresoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cálculos de balances. Nada de esto se guarda en la BD: se calcula
 * siempre a partir de los movimientos, así nunca hay datos desincronizados.
 *
 * Modelo de dinero:
 *   saldo actual = saldo inicial + ingresos - gastos
 *   cada gestión "reserva" lo que le queda por gastar: max(0, límite - gastado)
 *   sin asignar  = saldo actual - suma de lo reservado por las gestiones
 */
@Service
@Transactional(readOnly = true)
public class ResumenService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final GestionRepository gestionRepository;
    private final GastoRepository gastoRepository;
    private final IngresoRepository ingresoRepository;

    public ResumenService(GestionRepository gestionRepository,
                          GastoRepository gastoRepository,
                          IngresoRepository ingresoRepository) {
        this.gestionRepository = gestionRepository;
        this.gastoRepository = gastoRepository;
        this.ingresoRepository = ingresoRepository;
    }

    /**
     * Cálculo puro (sin BD) del resumen de una gestión.
     */
    public static ResumenGestionDTO calcular(Long gestionId, String nombre, BigDecimal limite, int aviso, BigDecimal gastado) {
        BigDecimal restante = limite.subtract(gastado);
        BigDecimal porcentaje = gastado.multiply(CIEN).divide(limite, 1, RoundingMode.HALF_UP);

        EstadoGestion estado;
        if (gastado.compareTo(limite) >= 0) {
            estado = EstadoGestion.SUPERADO;
        } else if (gastado.multiply(CIEN).compareTo(limite.multiply(BigDecimal.valueOf(aviso))) >= 0) {
            estado = EstadoGestion.AVISO;
        } else {
            estado = EstadoGestion.NORMAL;
        }
        return new ResumenGestionDTO(gestionId, nombre, limite, gastado, restante, porcentaje, aviso, estado);
    }

    public ResumenGestionDTO resumenGestion(Gestion gestion) {
        BigDecimal gastado = gastoRepository.sumarPorGestion(gestion.getId());
        return calcular(gestion.getId(), gestion.getNombre(), gestion.getLimiteGasto(), gestion.getAviso(), gastado);
    }

    public List<ResumenGestionDTO> resumenesGestiones(Usuario usuario) {
        return gestionRepository.findByUsuarioIdOrderByNombreAsc(usuario.getId()).stream().map(this::resumenGestion).toList();
    }

    public ResumenUsuarioDTO resumenUsuario(Usuario usuario) {
        BigDecimal ingresos = ingresoRepository.sumarPorUsuario(usuario.getId());
        BigDecimal gastos = gastoRepository.sumarPorUsuario(usuario.getId());
        BigDecimal saldoActual = usuario.getSaldoInicial().add(ingresos).subtract(gastos);
        BigDecimal asignado = dineroReservado(usuario, null);
        return new ResumenUsuarioDTO(usuario.getSaldoInicial(), ingresos, gastos, saldoActual, asignado, saldoActual.subtract(asignado));
    }

    /**
     * Dinero libre para asignar a una gestión.
     */
    public BigDecimal dineroSinAsignar(Usuario usuario, Long excluirGestionId) {
        BigDecimal ingresos = ingresoRepository.sumarPorUsuario(usuario.getId());
        BigDecimal gastos = gastoRepository.sumarPorUsuario(usuario.getId());
        BigDecimal saldoActual = usuario.getSaldoInicial().add(ingresos).subtract(gastos);
        return saldoActual.subtract(dineroReservado(usuario, excluirGestionId));
    }

    /** Suma de lo que cada gestión tiene pendiente de gastar (nunca negativo). */
    public void comprobarRetirada(Usuario usuario, BigDecimal cantidad) {
        if (cantidad.signum() <= 0) {
            return;
        }
        BigDecimal libre = dineroSinAsignar(usuario, null).max(BigDecimal.ZERO);
        if (cantidad.compareTo(libre) > 0) {
            throw new ReglaNegocioException("No se puede: quitarías " + Formato.formatearEuros(cantidad)
                    + ", pero solo hay " + Formato.formatearEuros(libre) + " sin asignar; el resto ya está "
                    + "repartido en gestiones. Reduce antes el límite de alguna gestión.");
        }
    }

    /**Cuanto dinero que queda por gastar y esta reservado en las gestiones gestion**/
    private BigDecimal dineroReservado(Usuario usuario, Long excluirGestionId) {
        return resumenesGestiones(usuario).stream().filter(r -> !r.gestionId().equals(excluirGestionId)).map(r -> r.restante().max(BigDecimal.ZERO)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
