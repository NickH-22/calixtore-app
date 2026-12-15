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
import pe.com.calixtore.dto.RolDto;
import pe.com.calixtore.dto.form.RolForm;
import pe.com.calixtore.service.RolService;

@Controller
@RequestMapping("/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RolController {

    private final RolService service;

    public RolController(RolService service) {
        this.service = service;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("roles", service.findAll());
        model.addAttribute("activePage", "roles");
        return "roles/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("roles", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "roles");
        return "roles/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new RolForm());
        model.addAttribute("activePage", "roles");
        return "roles/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") RolForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            model.addAttribute("activePage", "roles");
            return "roles/form";
        }
        return "redirect:/roles/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("rol", service.findById(id));
        model.addAttribute("activePage", "roles");
        return "roles/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idRol", id);
        model.addAttribute("activePage", "roles");
        return "roles/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") RolForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idRol", id);
            model.addAttribute("activePage", "roles");
            return "roles/form";
        }
        return "redirect:/roles/" + id;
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
            ? "redirect:/roles/habilitar"
            : "redirect:/roles/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/roles";
    }

    private RolDto.Request toRequest(RolForm form) {
        return new RolDto.Request(
            form.getNombre(),
            form.getDescripcion(),
            form.getEstado());
    }

    private RolForm toForm(RolDto.Response response) {
        var form = new RolForm();
        form.setNombre(response.nombre());
        form.setDescripcion(response.descripcion());
        form.setEstado(response.estado());
        return form;
    }
}
