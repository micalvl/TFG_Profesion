package es.unirioja.tfa.gastos.Service;

import es.unirioja.tfa.gastos.DTO.GastoDTO;
import es.unirioja.tfa.gastos.Model.Categoria;
import es.unirioja.tfa.gastos.Model.Gasto;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Repository.CategoriaRepository;
import es.unirioja.tfa.gastos.Repository.GastoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GastoService {

    private final GastoRepository gastoRepository;
    private final CategoriaRepository categoriaRepository;
    private final GestionService gestionService;

    public GastoService(GastoRepository gastoRepository,
                        CategoriaRepository categoriaRepository,
                        GestionService gestionService) {
        this.gastoRepository = gastoRepository;
        this.categoriaRepository = categoriaRepository;
        this.gestionService = gestionService;
    }

    /** Gastos de una gestión, más recientes primero. Si categoriaId no es null, filtra por ella. */
    public List<Gasto> listar(Long gestionId, Long categoriaId) {
        Gestion gestion = gestionService.obtener(gestionId);
        if (categoriaId == null) {
            return gastoRepository.findByGestionIdOrderByFechaDescIdDesc(gestion.getId());
        }
        return gastoRepository.findByGestionIdAndCategoriaIdOrderByFechaDescIdDesc(gestion.getId(), categoriaId);
    }

    public Gasto obtener(Long gestionId, Long gastoId) {
        Gestion gestion = gestionService.obtener(gestionId);
        return gastoRepository.findById(gastoId)
                .filter(g -> g.getGestion().getId().equals(gestion.getId()))
                .orElseThrow(() -> new RecursoNoEncontradoException("El gasto no existe"));
    }

    @Transactional
    public Gasto crear(Long gestionId, GastoDTO dto) {
        Gestion gestion = gestionService.obtener(gestionId);
        Gasto gasto = new Gasto(gestion,
                resolverCategoria(gestion, dto.getCategoriaId()),
                dto.getFecha(),
                dto.getConcepto().trim(),
                validarCantidad(dto.getCantidad()));
        return gastoRepository.save(gasto);
    }

    @Transactional
    public Gasto actualizar(Long gestionId, Long gastoId, GastoDTO dto) {
        Gasto gasto = obtener(gestionId, gastoId);
        gasto.setCategoria(resolverCategoria(gasto.getGestion(), dto.getCategoriaId()));
        gasto.setFecha(dto.getFecha());
        gasto.setConcepto(dto.getConcepto().trim());
        gasto.setCantidad(validarCantidad(dto.getCantidad()));
        return gasto;
    }

    @Transactional
    public void eliminar(Long gestionId, Long gastoId) {
        gastoRepository.delete(obtener(gestionId, gastoId));
    }

    /** La categoría es opcional, pero si se indica tiene que ser de la MISMA gestión que el gasto. */
    private Categoria resolverCategoria(Gestion gestion, Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categoriaRepository.findByIdAndGestionId(categoriaId, gestion.getId())
                .orElseThrow(() -> new ReglaNegocioException("La categoría elegida no pertenece a esta gestión"));
    }

    /** Doble comprobación (además de la del formulario): la cantidad debe ser positiva. */
    private BigDecimal validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que 0");
        }
        return cantidad;
    }
}
