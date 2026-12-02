package es.unirioja.tfa.gastos.Repository;

import es.unirioja.tfa.gastos.Model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    /** Mientras no haya login, el "usuario actual" es el primero de la tabla. */
    Optional<Usuario> findFirstByOrderByIdAsc();
}
