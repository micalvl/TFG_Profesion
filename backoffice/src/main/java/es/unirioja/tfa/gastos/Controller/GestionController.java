package es.unirioja.tfa.gastos.controlador;

import es.unirioja.tfa.gastos.DTO.CategoriaDTO;
import es.unirioja.tfa.gastos.DTO.GestionDTO;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Service.CategoriaService;
import es.unirioja.tfa.gastos.Service.GastoService;
import es.unirioja.tfa.gastos.Service.GestionService;
import es.unirioja.tfa.gastos.Service.ReglaNegocioException;
import es.unirioja.tfa.gastos.Service.ResumenService;
import es.unirioja.tfa.gastos.Service.UsuarioService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/gestiones")
public class GestionController {

    private final GestionService gestionService;
    private final CategoriaService categoriaService;
    private final GastoService gastoService;
    private final ResumenService resumenService;
    private final UsuarioService usuarioService;

    public GestionController(GestionService gestionService, CategoriaService categoriaService,
                             GastoService gastoService, ResumenService resumenService,
                             UsuarioService usuarioService) {
        this.gestionService = gestionService;
        this.categoriaService = categoriaService;
        this.gastoService = gastoService;
        this.resumenService = resumenService;
        this.usuarioService = usuarioService;
    }

    // ---------- Alta ----------

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("gestion", new GestionDTO());
        return formulario(null, model);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("gestion") GestionDTO dto, BindingResult errores,
                        Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return formulario(null, model);
        }
        try {
            Gestion gestion = gestionService.crear(dto);
            redirect.addFlashAttribute("ok", "Gestión \"" + gestion.getNombre() + "\" creada");
            return "redirect:/gestiones/" + gestion.getId();
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return formulario(null, model);
        }
    }

    // ---------- Detalle (resumen + gastos + categorías) ----------

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id,
                          @RequestParam(name = "categoria", required = false) Long categoriaFiltro,
                          Model model) {
        Gestion gestion = gestionService.obtener(id);
        model.addAttribute("gestion", gestion);
        model.addAttribute("resumen", resumenService.resumenGestion(gestion));
        model.addAttribute("categorias", categoriaService.listar(id));
        model.addAttribute("gastos", gastoService.listar(id, categoriaFiltro));
        model.addAttribute("categoriaFiltro", categoriaFiltro);
        model.addAttribute("nuevaCategoria", new CategoriaDTO());
        return "gestiones/detalle";
    }

    // ---------- Edición ----------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("gestion", GestionDTO.desde(gestionService.obtener(id)));
        return formulario(id, model);
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("gestion") GestionDTO dto, BindingResult errores,
                             Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return formulario(id, model);
        }
        try {
            gestionService.actualizar(id, dto);
            redirect.addFlashAttribute("ok", "Gestión actualizada");
            return "redirect:/gestiones/" + id;
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return formulario(id, model);
        }
    }

    // ---------- Borrado (con página de confirmación, sin JavaScript) ----------

    @GetMapping("/{id}/eliminar")
    public String confirmarEliminar(@PathVariable Long id, Model model) {
        Gestion gestion = gestionService.obtener(id);
        model.addAttribute("gestion", gestion);
        model.addAttribute("resumen", resumenService.resumenGestion(gestion));
        model.addAttribute("numGastos", gastoService.listar(id, null).size());
        return "gestiones/eliminar";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        gestionService.eliminar(id);
        redirect.addFlashAttribute("ok", "Gestión eliminada");
        return "redirect:/";
    }

    /** Datos comunes del formulario de alta/edición. */
    private String formulario(Long gestionId, Model model) {
        model.addAttribute("gestionId", gestionId);
        model.addAttribute("disponible",
                resumenService.dineroSinAsignar(usuarioService.usuarioActual(), gestionId).max(BigDecimal.ZERO));
        return "gestiones/form";
    }
}
