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

    public IngresoService(IngresoRepository ingresoRepository, UsuarioService usuarioService) {
        this.ingresoRepository = ingresoRepository;
        this.usuarioService = usuarioService;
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
        ingreso.setFecha(dto.getFecha());
        ingreso.setConcepto(dto.getConcepto().trim());
        ingreso.setCantidad(validarCantidad(dto.getCantidad()));
        return ingreso;
    }

    @Transactional
    public void eliminar(Long id) {
        ingresoRepository.delete(obtener(id));
    }

    private BigDecimal validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que 0");
        }
        return cantidad;
    }
}
