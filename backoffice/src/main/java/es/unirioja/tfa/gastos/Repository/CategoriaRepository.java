package es.unirioja.tfa.gastos.Repository;

import es.unirioja.tfa.gastos.Model.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByGestionIdOrderByNombreAsc(Long gestionId);

    Optional<Categoria> findByIdAndGestionId(Long id, Long gestionId);

    /** Para detectar nombres repetidos dentro de la misma gestión. */
    boolean existsByGestionIdAndNombreIgnoreCase(Long gestionId, String nombre);

    boolean existsByGestionIdAndNombreIgnoreCaseAndIdNot(Long gestionId, String nombre, Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Categoria c where c.gestion.id = :gestionId")
    void borrarPorGestion(@Param("gestionId") Long gestionId);
}
