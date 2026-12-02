package es.unirioja.tfa.gastos.Controller;

import es.unirioja.tfa.gastos.DTO.IngresoDTO;
import es.unirioja.tfa.gastos.Model.Ingreso;
import es.unirioja.tfa.gastos.Service.IngresoService;
import es.unirioja.tfa.gastos.Service.ReglaNegocioException;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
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
@RequestMapping("/ingresos")
public class IngresoController {

    private final IngresoService ingresoService;

    public IngresoController(IngresoService ingresoService) {
        this.ingresoService = ingresoService;
    }

    @GetMapping
    public String listar(Model model) {
        List<Ingreso> ingresos = ingresoService.listar();
        model.addAttribute("ingresos", ingresos);
        model.addAttribute("total", ingresos.stream()
                .map(Ingreso::getCantidad)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return "ingresos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("ingreso", new IngresoDTO());
        model.addAttribute("ingresoId", null);
        return "ingresos/form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("ingreso") IngresoDTO dto, BindingResult errores,
                        RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "ingresos/form";
        }
        try {
            ingresoService.crear(dto);
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return "ingresos/form";
        }
        redirect.addFlashAttribute("ok", "Ingreso añadido");
        return "redirect:/ingresos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("ingreso", IngresoDTO.desde(ingresoService.obtener(id)));
        model.addAttribute("ingresoId", id);
        return "ingresos/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("ingreso") IngresoDTO dto, BindingResult errores,
                             Model model, RedirectAttributes redirect) {
        model.addAttribute("ingresoId", id);
        if (errores.hasErrors()) {
            return "ingresos/form";
        }
        try {
            ingresoService.actualizar(id, dto);
        } catch (ReglaNegocioException e) {
            errores.reject("regla", e.getMessage());
            return "ingresos/form";
        }
        redirect.addFlashAttribute("ok", "Ingreso actualizado");
        return "redirect:/ingresos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            ingresoService.eliminar(id);
            redirect.addFlashAttribute("ok", "Ingreso eliminado");
        } catch (ReglaNegocioException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ingresos";
    }
}
