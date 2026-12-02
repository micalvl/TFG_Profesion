package es.unirioja.tfa.gastos.Service;

import es.unirioja.tfa.gastos.DTO.UsuarioDTO;
import es.unirioja.tfa.gastos.Model.Usuario;
import es.unirioja.tfa.gastos.Repository.UsuarioRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ResumenService resumenService;

    public UsuarioService(UsuarioRepository usuarioRepository, ResumenService resumenService) {
        this.usuarioRepository = usuarioRepository;
        this.resumenService = resumenService;
    }

    /**
     * Usuario con el que se trabaja.
     * Mientras no haya login es siempre el primero de la BD. Cuando se añada
     * Spring Security, solo habrá que cambiar este método para que devuelva
     * el usuario autenticado; el resto de la aplicación no cambia.
     */
    public Usuario usuarioActual() {
        return usuarioRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("No hay ningún usuario en la base de datos"));
    }

    /** Crea un usuario por defecto la primera vez que arranca la aplicación. */
    @Transactional
    public void crearPorDefectoSiNoExiste() {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Usuario", "usuario@ejemplo.com", BigDecimal.ZERO));
        }
    }

    @Transactional
    public void actualizar(UsuarioDTO dto) {
        Usuario usuario = usuarioActual();
        String email = dto.getEmail().trim().toLowerCase();

        usuarioRepository.findByEmail(email)
                .filter(otro -> !otro.getId().equals(usuario.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe otro usuario con ese email");
                });

        // Bajar el saldo inicial quita dinero del total: no puede estar ya repartido en gestiones
        resumenService.comprobarRetirada(usuario, usuario.getSaldoInicial().subtract(dto.getSaldoInicial()));

        usuario.setNombre(dto.getNombre().trim());
        usuario.setEmail(email);
        usuario.setSaldoInicial(dto.getSaldoInicial());
    }
}
