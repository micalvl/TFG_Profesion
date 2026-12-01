package es.unirioja.tfa.gastos.Repository;

import es.unirioja.tfa.gastos.Model.Gestion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GestionRepository extends JpaRepository<Gestion, Long> {

    List<Gestion> findByUsuarioIdOrderByNombreAsc(Long usuarioId);

    /** Busca la gestión solo si es del usuario indicado (evita acceder a gestiones ajenas). */
    Optional<Gestion> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);

    boolean existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(Long usuarioId, String nombre, Long id);
}
