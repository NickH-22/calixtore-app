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
import pe.com.calixtore.dto.UsuarioDto;
import pe.com.calixtore.dto.form.UsuarioForm;
import pe.com.calixtore.service.RolService;
import pe.com.calixtore.service.UsuarioService;

@Controller
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService service;
    private final RolService rolService;

    public UsuarioController(UsuarioService service, RolService rolService) {
        this.service = service;
        this.rolService = rolService;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("usuarios", service.findAll());
        model.addAttribute("activePage", "usuarios");
        return "usuarios/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("usuarios", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "usuarios");
        return "usuarios/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new UsuarioForm());
        cargarRoles(model);
        model.addAttribute("activePage", "usuarios");
        return "usuarios/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") UsuarioForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            cargarRoles(model);
            model.addAttribute("activePage", "usuarios");
            return "usuarios/form";
        }
        return "redirect:/usuarios/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("usuario", service.findById(id));
        model.addAttribute("activePage", "usuarios");
        return "usuarios/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idUsuario", id);
        cargarRoles(model);
        model.addAttribute("activePage", "usuarios");
        return "usuarios/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") UsuarioForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idUsuario", id);
            cargarRoles(model);
            model.addAttribute("activePage", "usuarios");
            return "usuarios/form";
        }
        return "redirect:/usuarios/" + id;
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
            ? "redirect:/usuarios/habilitar"
            : "redirect:/usuarios/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/usuarios";
    }

    private void cargarRoles(Model model) {
        model.addAttribute("roles", rolService.findAll());
    }

    private UsuarioDto.Request toRequest(UsuarioForm form) {
        return new UsuarioDto.Request(
            form.getIdRol(),
            form.getNombreUsuario(),
            form.getClave(),
            form.getNombreCompleto(),
            form.getCorreo(),
            form.getEstado());
    }

    private UsuarioForm toForm(UsuarioDto.Response response) {
        var form = new UsuarioForm();
        form.setIdRol(response.idRol());
        form.setNombreUsuario(response.nombreUsuario());
        form.setNombreCompleto(response.nombreCompleto());
        form.setCorreo(response.correo());
        form.setEstado(response.estado());
        return form;
    }
}
