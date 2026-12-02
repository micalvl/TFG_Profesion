package es.unirioja.tfa.gastos.Repository;

import es.unirioja.tfa.gastos.Model.Gasto;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GastoRepository extends JpaRepository<Gasto, Long> {

    @EntityGraph(attributePaths = "categoria")
    List<Gasto> findByGestionIdOrderByFechaDescIdDesc(Long gestionId);

    @EntityGraph(attributePaths = "categoria")
    List<Gasto> findByGestionIdAndCategoriaIdOrderByFechaDescIdDesc(Long gestionId, Long categoriaId);

    /** Total gastado en una gestión (0 si no hay gastos). */
    @Query("select coalesce(sum(g.cantidad), 0) from Gasto g where g.gestion.id = :gestionId")
    BigDecimal sumarPorGestion(@Param("gestionId") Long gestionId);

    /** Total gastado por un usuario en todas sus gestiones. */
    @Query("select coalesce(sum(g.cantidad), 0) from Gasto g where g.gestion.usuario.id = :usuarioId")
    BigDecimal sumarPorUsuario(@Param("usuarioId") Long usuarioId);

    /** Al borrar una categoría, sus gastos se quedan sin categoría (no se pierden). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Gasto g set g.categoria = null where g.categoria.id = :categoriaId")
    void quitarCategoria(@Param("categoriaId") Long categoriaId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Gasto g where g.gestion.id = :gestionId")
    void borrarPorGestion(@Param("gestionId") Long gestionId);
}
