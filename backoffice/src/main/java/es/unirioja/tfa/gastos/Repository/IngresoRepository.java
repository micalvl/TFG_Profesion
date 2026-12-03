package es.unirioja.tfa.gastos.Repository;

import es.unirioja.tfa.gastos.Model.Ingreso;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IngresoRepository extends JpaRepository<Ingreso, Long> {

    List<Ingreso> findByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);

    Optional<Ingreso> findByIdAndUsuarioId(Long id, Long usuarioId);

    /**Calcula el dinero total ingresado por un usuario**/
    @Query("select coalesce(sum(i.cantidad), 0) from Ingreso i where i.usuario.id = :usuarioId")
    BigDecimal sumarPorUsuario(@Param("usuarioId") Long usuarioId);
}
