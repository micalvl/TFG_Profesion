package es.unirioja.tfa.gastos.controlador;

import es.unirioja.tfa.gastos.DTO.GastoDTO;
import es.unirioja.tfa.gastos.DTO.ResumenGestionDTO;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Service.CategoriaService;
import es.unirioja.tfa.gastos.Service.GastoService;
import es.unirioja.tfa.gastos.Service.GestionService;
import es.unirioja.tfa.gastos.Service.ReglaNegocioException;
import es.unirioja.tfa.gastos.Service.ResumenService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/gestiones/{gestionId}/gastos")
public class GastoController {

    private final GastoService gastoService;
    private final GestionService gestionService;
    private final CategoriaService categoriaService;
    private final ResumenService resumenService;

    public GastoController(GastoService gastoService, GestionService gestionService,
                           CategoriaService categoriaService, ResumenService resumenService) {
        this.gastoService = gastoService;
        this.gestionService = gestionService;
        this.categoriaService = categoriaService;
        this.resumenService = resumenService;
    }

    @GetMapping("/nuevo")
    public String nuevo(@PathVariable Long gestionId, Model model) {
        model.addAttribute("gasto", new GastoDTO());
        return formulario(gestionId, null, model);
    }

    @PostMapping
    public String crear(@PathVariable Long gestionId,
                        @Valid @ModelAttribute("gasto") GastoDTO dto, BindingResult errores,
                        Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return formulario(gestionId, null, model);
        }
        try {
            gastoService.crear(gestionId, dto);
            redirect.addFlashAttribute("ok", "Gasto añadido");
            avisarSiProcede(gestionId, redirect);
            return "redirect:/gestiones/" + gestionId;
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return formulario(gestionId, null, model);
        }
    }

    @GetMapping("/{gastoId}/editar")
    public String editar(@PathVariable Long gestionId, @PathVariable Long gastoId, Model model) {
        model.addAttribute("gasto", GastoDTO.desde(gastoService.obtener(gestionId, gastoId)));
        return formulario(gestionId, gastoId, model);
    }

    @PostMapping("/{gastoId}")
    public String actualizar(@PathVariable Long gestionId, @PathVariable Long gastoId,
                             @Valid @ModelAttribute("gasto") GastoDTO dto, BindingResult errores,
                             Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return formulario(gestionId, gastoId, model);
        }
        try {
            gastoService.actualizar(gestionId, gastoId, dto);
            redirect.addFlashAttribute("ok", "Gasto actualizado");
            avisarSiProcede(gestionId, redirect);
            return "redirect:/gestiones/" + gestionId;
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return formulario(gestionId, gastoId, model);
        }
    }

    @PostMapping("/{gastoId}/eliminar")
    public String eliminar(@PathVariable Long gestionId, @PathVariable Long gastoId,
                           RedirectAttributes redirect) {
        gastoService.eliminar(gestionId, gastoId);
        redirect.addFlashAttribute("ok", "Gasto eliminado");
        return "redirect:/gestiones/" + gestionId;
    }

    /** Tras guardar un gasto, si la gestión ha llegado al umbral de aviso o al límite, se avisa. */
    private void avisarSiProcede(Long gestionId, RedirectAttributes redirect) {
        ResumenGestionDTO resumen = resumenService.resumenGestion(gestionService.obtener(gestionId));
        if (resumen.getMensaje() != null) {
            redirect.addFlashAttribute("aviso", resumen.getMensaje());
        }
    }

    private String formulario(Long gestionId, Long gastoId, Model model) {
        Gestion gestion = gestionService.obtener(gestionId);
        model.addAttribute("gestion", gestion);
        model.addAttribute("gastoId", gastoId);
        model.addAttribute("categorias", categoriaService.listar(gestionId));
        return "gastos/form";
    }
}
