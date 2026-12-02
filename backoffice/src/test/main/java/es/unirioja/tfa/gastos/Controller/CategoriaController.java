package es.unirioja.tfa.gastos.Controller;

import es.unirioja.tfa.gastos.DTO.CategoriaDTO;
import es.unirioja.tfa.gastos.Service.CategoriaService;
import es.unirioja.tfa.gastos.Service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Las categorías se gestionan desde la página de detalle de la gestión,
 * así que todas las acciones vuelven a ella con un mensaje.
 */
@Controller
@RequestMapping("/gestiones/{gestionId}/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public String crear(@PathVariable Long gestionId,
                        @Valid @ModelAttribute CategoriaDTO dto, BindingResult errores,
                        RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            redirect.addFlashAttribute("error", errores.getAllErrors().getFirst().getDefaultMessage());
        } else {
            try {
                categoriaService.crear(gestionId, dto);
                redirect.addFlashAttribute("ok", "Categoría añadida");
            } catch (ReglaNegocioException e) {
                redirect.addFlashAttribute("error", e.getMessage());
            }
        }
        return volver(gestionId);
    }

    @PostMapping("/{categoriaId}")
    public String renombrar(@PathVariable Long gestionId, @PathVariable Long categoriaId,
                            @Valid @ModelAttribute CategoriaDTO dto, BindingResult errores,
                            RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            redirect.addFlashAttribute("error", errores.getAllErrors().getFirst().getDefaultMessage());
        } else {
            try {
                categoriaService.renombrar(gestionId, categoriaId, dto);
                redirect.addFlashAttribute("ok", "Categoría renombrada");
            } catch (ReglaNegocioException e) {
                redirect.addFlashAttribute("error", e.getMessage());
            }
        }
        return volver(gestionId);
    }

    @PostMapping("/{categoriaId}/eliminar")
    public String eliminar(@PathVariable Long gestionId, @PathVariable Long categoriaId,
                           RedirectAttributes redirect) {
        categoriaService.eliminar(gestionId, categoriaId);
        redirect.addFlashAttribute("ok", "Categoría eliminada (sus gastos se han quedado sin categoría)");
        return volver(gestionId);
    }

    private String volver(Long gestionId) {
        return "redirect:/gestiones/" + gestionId + "#categorias";
    }
}


