package es.unirioja.tfa.gastos.Service;

import es.unirioja.tfa.gastos.config.Formato;
import es.unirioja.tfa.gastos.DTO.GestionDTO;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Model.Usuario;
import es.unirioja.tfa.gastos.Repository.CategoriaRepository;
import es.unirioja.tfa.gastos.Repository.GastoRepository;
import es.unirioja.tfa.gastos.Repository.GestionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GestionService {

    private final GestionRepository gestionRepository;
    private final CategoriaRepository categoriaRepository;
    private final GastoRepository gastoRepository;
    private final UsuarioService usuarioService;
    private final ResumenService resumenService;

    public GestionService(GestionRepository gestionRepository,
                          CategoriaRepository categoriaRepository,
                          GastoRepository gastoRepository,
                          UsuarioService usuarioService,
                          ResumenService resumenService) {
        this.gestionRepository = gestionRepository;
        this.categoriaRepository = categoriaRepository;
        this.gastoRepository = gastoRepository;
        this.usuarioService = usuarioService;
        this.resumenService = resumenService;
    }

    public List<Gestion> listar() {
        return gestionRepository.findByUsuarioIdOrderByNombreAsc(usuarioService.usuarioActual().getId());
    }

    /** Devuelve la gestión solo si pertenece al usuario actual; si no, 404. */
    public Gestion obtener(Long id) {
        return gestionRepository.findByIdAndUsuarioId(id, usuarioService.usuarioActual().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La gestión no existe"));
    }

    @Transactional
    public Gestion crear(GestionDTO dto) {
        Usuario usuario = usuarioService.usuarioActual();
        String nombre = dto.getNombre().trim();

        if (gestionRepository.existsByUsuarioIdAndNombreIgnoreCase(usuario.getId(), nombre)) {
            throw new ReglaNegocioException("Ya tienes una gestión llamada \"" + nombre + "\"");
        }
        comprobarReparto(usuario, null, dto.getLimiteGasto());

        return gestionRepository.save(new Gestion(nombre, dto.getLimiteGasto(), dto.getAviso(), usuario));
    }

    @Transactional
    public Gestion actualizar(Long id, GestionDTO dto) {
        Gestion gestion = obtener(id);
        Usuario usuario = gestion.getUsuario();
        String nombre = dto.getNombre().trim();

        if (gestionRepository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(usuario.getId(), nombre, id)) {
            throw new ReglaNegocioException("Ya tienes una gestión llamada \"" + nombre + "\"");
        }
        comprobarReparto(usuario, id, dto.getLimiteGasto());

        gestion.setNombre(nombre);
        gestion.setLimiteGasto(dto.getLimiteGasto());
        gestion.setAviso(dto.getAviso());
        return gestion; // al estar dentro de la transacción, JPA guarda los cambios solo
    }

    /** Borra la gestión junto con sus gastos y categorías. */
    @Transactional
    public void eliminar(Long id) {
        Gestion gestion = obtener(id);
        gastoRepository.borrarPorGestion(gestion.getId());
        categoriaRepository.borrarPorGestion(gestion.getId());
        gestionRepository.delete(gestion);
    }

    /**
     * Regla de reparto: las gestiones se reparten el dinero total, así que lo que
     * una gestión deja reservado (límite - lo ya gastado en ella) no puede ser
     * mayor que el dinero que queda sin asignar.
     */
    private void comprobarReparto(Usuario usuario, Long gestionId, BigDecimal nuevoLimite) {
        BigDecimal yaGastado = gestionId == null ? BigDecimal.ZERO : gastoRepository.sumarPorGestion(gestionId);
        BigDecimal reserva = nuevoLimite.subtract(yaGastado).max(BigDecimal.ZERO);
        BigDecimal disponible = resumenService.dineroSinAsignar(usuario, gestionId);

        if (reserva.compareTo(disponible) > 0) {
            throw new ReglaNegocioException("No hay dinero suficiente sin asignar: esta gestión reservaría "
                    + Formato.formatearEuros(reserva) + " y solo quedan "
                    + Formato.formatearEuros(disponible.max(BigDecimal.ZERO)) + " libres. "
                    + "Añade un ingreso o reduce el límite.");
        }
    }
}
