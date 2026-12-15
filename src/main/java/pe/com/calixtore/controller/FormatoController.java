package pe.com.calixtore.controller;

import org.springframework.security.access.prepost.PreAuthorize;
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

import jakarta.validation.Valid;
import pe.com.calixtore.dto.FormatoDto;
import pe.com.calixtore.dto.form.FormatoForm;
import pe.com.calixtore.service.FormatoService;

@Controller
@RequestMapping("/formatos")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class FormatoController {

    private final FormatoService service;

    public FormatoController(FormatoService service) {
        this.service = service;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("formatos", service.findAll());
        model.addAttribute("activePage", "catalogos");
        return "formatos/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("formatos", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "catalogos");
        return "formatos/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new FormatoForm());
        model.addAttribute("activePage", "catalogos");
        return "formatos/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") FormatoForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            model.addAttribute("activePage", "catalogos");
            return "formatos/form";
        }
        return "redirect:/formatos/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("formato", service.findById(id));
        model.addAttribute("activePage", "catalogos");
        return "formatos/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idFormato", id);
        model.addAttribute("activePage", "catalogos");
        return "formatos/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") FormatoForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idFormato", id);
            model.addAttribute("activePage", "catalogos");
            return "formatos/form";
        }
        return "redirect:/formatos/" + id;
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
        @PathVariable Integer id,
        @RequestParam boolean activo,
        @RequestParam(defaultValue = "false") boolean desdeHabilitar) {
        if (activo) {
            service.enable(id);
        } else {
            service.disable(id);
        }
        return desdeHabilitar
            ? "redirect:/formatos/habilitar"
            : "redirect:/formatos/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/formatos";
    }

    private FormatoDto.Request toRequest(FormatoForm form) {
        return new FormatoDto.Request(
            form.getNombre(), form.getDescripcion(), form.getEstado());
    }

    private FormatoForm toForm(FormatoDto.Response response) {
        var form = new FormatoForm();
        form.setNombre(response.nombre());
        form.setDescripcion(response.descripcion());
        form.setEstado(response.estado());
        return form;
    }
}
