package es.unirioja.tfa.gastos.controlador;

import es.unirioja.tfa.gastos.Model.Usuario;
import es.unirioja.tfa.gastos.Service.ResumenService;
import es.unirioja.tfa.gastos.Service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Página principal: balance general y estado de cada gestión. */
@Controller
public class InicioController {

    private final UsuarioService usuarioService;
    private final ResumenService resumenService;

    public InicioController(UsuarioService usuarioService, ResumenService resumenService) {
        this.usuarioService = usuarioService;
        this.resumenService = resumenService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        Usuario usuario = usuarioService.usuarioActual();
        model.addAttribute("usuario", usuario);
        model.addAttribute("resumen", resumenService.resumenUsuario(usuario));
        model.addAttribute("gestiones", resumenService.resumenesGestiones(usuario));
        return "index";
    }
}
