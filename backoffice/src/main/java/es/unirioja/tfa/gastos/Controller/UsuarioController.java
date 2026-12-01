package es.unirioja.tfa.gastos.controlador;

import es.unirioja.tfa.gastos.DTO.UsuarioDTO;
import es.unirioja.tfa.gastos.Service.ReglaNegocioException;
import es.unirioja.tfa.gastos.Service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Datos de la cuenta: nombre, email y saldo inicial (el registro/login se añadirá más adelante). */
@Controller
@RequestMapping("/cuenta")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("usuario", UsuarioDTO.desde(usuarioService.usuarioActual()));
        return "cuenta";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("usuario") UsuarioDTO dto, BindingResult errores,
                          RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "cuenta";
        }
        try {
            usuarioService.actualizar(dto);
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return "cuenta";
        }
        redirect.addFlashAttribute("ok", "Datos de la cuenta guardados");
        return "redirect:/";
    }
}
