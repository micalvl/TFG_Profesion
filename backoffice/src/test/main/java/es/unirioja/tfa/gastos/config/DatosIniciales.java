package es.unirioja.tfa.gastos.config;

import es.unirioja.tfa.gastos.Service.UsuarioService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Al arrancar, garantiza que exista un usuario (no hay login todavía). */
@Component
public class DatosIniciales implements ApplicationRunner {

    private final UsuarioService usuarioService;

    public DatosIniciales(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(ApplicationArguments args) {
        usuarioService.crearPorDefectoSiNoExiste();
    }
}
