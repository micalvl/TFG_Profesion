package es.unirioja.tfa.gastos.Service;

import es.unirioja.tfa.gastos.DTO.CategoriaDTO;
import es.unirioja.tfa.gastos.Model.Categoria;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Repository.CategoriaRepository;
import es.unirioja.tfa.gastos.Repository.GastoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final GastoRepository gastoRepository;
    private final GestionService gestionService;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            GastoRepository gastoRepository,
                            GestionService gestionService) {
        this.categoriaRepository = categoriaRepository;
        this.gastoRepository = gastoRepository;
        this.gestionService = gestionService;
    }

    public List<Categoria> listar(Long gestionId) {
        Gestion gestion = gestionService.obtener(gestionId);
        return categoriaRepository.findByGestionIdOrderByNombreAsc(gestion.getId());
    }

    @Transactional
    public Categoria crear(Long gestionId, CategoriaDTO dto) {
        Gestion gestion = gestionService.obtener(gestionId);
        String nombre = dto.getNombre().trim();
        if (categoriaRepository.existsByGestionIdAndNombreIgnoreCase(gestion.getId(), nombre)) {
            throw new ReglaNegocioException("Ya existe la categoría \"" + nombre + "\" en esta gestión");
        }
        return categoriaRepository.save(new Categoria(nombre, gestion));
    }

    @Transactional
    public Categoria renombrar(Long gestionId, Long categoriaId, CategoriaDTO dto) {
        Categoria categoria = obtener(gestionId, categoriaId);
        String nombre = dto.getNombre().trim();
        if (categoriaRepository.existsByGestionIdAndNombreIgnoreCaseAndIdNot(gestionId, nombre, categoriaId)) {
            throw new ReglaNegocioException("Ya existe la categoría \"" + nombre + "\" en esta gestión");
        }
        categoria.setNombre(nombre);
        return categoria;
    }

    /** Borra la categoría; sus gastos se conservan, pero quedan sin categoría. */
    @Transactional
    public void eliminar(Long gestionId, Long categoriaId) {
        Categoria categoria = obtener(gestionId, categoriaId);
        gastoRepository.quitarCategoria(categoria.getId());
        categoriaRepository.delete(categoria);
    }

    private Categoria obtener(Long gestionId, Long categoriaId) {
        Gestion gestion = gestionService.obtener(gestionId);
        return categoriaRepository.findByIdAndGestionId(categoriaId, gestion.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría no existe"));
    }
}
