package es.unirioja.tfa.gastos.Service;

import es.unirioja.tfa.gastos.DTO.IngresoDTO;
import es.unirioja.tfa.gastos.Model.Ingreso;
import es.unirioja.tfa.gastos.Model.Usuario;
import es.unirioja.tfa.gastos.Repository.IngresoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class IngresoService {

    private final IngresoRepository ingresoRepository;
    private final UsuarioService usuarioService;
    private final ResumenService resumenService;

    public IngresoService(IngresoRepository ingresoRepository, UsuarioService usuarioService,
                          ResumenService resumenService) {
        this.ingresoRepository = ingresoRepository;
        this.usuarioService = usuarioService;
        this.resumenService = resumenService;
    }

    public List<Ingreso> listar() {
        return ingresoRepository.findByUsuarioIdOrderByFechaDescIdDesc(usuarioService.usuarioActual().getId());
    }

    public Ingreso obtener(Long id) {
        return ingresoRepository.findByIdAndUsuarioId(id, usuarioService.usuarioActual().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("El ingreso no existe"));
    }

    @Transactional
    public Ingreso crear(IngresoDTO dto) {
        Usuario usuario = usuarioService.usuarioActual();
        return ingresoRepository.save(new Ingreso(usuario, dto.getFecha(),
                dto.getConcepto().trim(), validarCantidad(dto.getCantidad())));
    }

    @Transactional
    public Ingreso actualizar(Long id, IngresoDTO dto) {
        Ingreso ingreso = obtener(id);
        BigDecimal nuevaCantidad = validarCantidad(dto.getCantidad());
        // Si se reduce el ingreso, lo que se quita no puede estar ya repartido en gestiones
        resumenService.comprobarRetirada(ingreso.getUsuario(), ingreso.getCantidad().subtract(nuevaCantidad));

        ingreso.setFecha(dto.getFecha());
        ingreso.setConcepto(dto.getConcepto().trim());
        ingreso.setCantidad(nuevaCantidad);
        return ingreso;
    }

    @Transactional
    public void eliminar(Long id) {
        Ingreso ingreso = obtener(id);
        // Borrar un ingreso quita su dinero del total: no puede estar ya repartido en gestiones
        resumenService.comprobarRetirada(ingreso.getUsuario(), ingreso.getCantidad());
        ingresoRepository.delete(ingreso);
    }

    private BigDecimal validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que 0");
        }
        return cantidad;
    }
}
