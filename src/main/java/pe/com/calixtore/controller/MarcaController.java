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
import pe.com.calixtore.dto.MarcaDto;
import pe.com.calixtore.dto.form.CatalogoMaestroForm;
import pe.com.calixtore.service.MarcaService;

@Controller
@RequestMapping("/marcas")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class MarcaController {

    private final MarcaService service;

    public MarcaController(MarcaService service) {
        this.service = service;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("marcas", service.findAll());
        model.addAttribute("activePage", "catalogos");
        return "marcas/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("marcas", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "catalogos");
        return "marcas/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new CatalogoMaestroForm());
        model.addAttribute("activePage", "catalogos");
        return "marcas/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") CatalogoMaestroForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            model.addAttribute("activePage", "catalogos");
            return "marcas/form";
        }
        return "redirect:/marcas/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("marca", service.findById(id));
        model.addAttribute("activePage", "catalogos");
        return "marcas/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idMarca", id);
        model.addAttribute("activePage", "catalogos");
        return "marcas/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") CatalogoMaestroForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idMarca", id);
            model.addAttribute("activePage", "catalogos");
            return "marcas/form";
        }
        return "redirect:/marcas/" + id;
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
            ? "redirect:/marcas/habilitar"
            : "redirect:/marcas/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/marcas";
    }

    private MarcaDto.Request toRequest(CatalogoMaestroForm form) {
        return new MarcaDto.Request(
            form.getNombre(), form.getDescripcion(), form.getEstado());
    }

    private CatalogoMaestroForm toForm(MarcaDto.Response response) {
        var form = new CatalogoMaestroForm();
        form.setNombre(response.nombre());
        form.setDescripcion(response.descripcion());
        form.setEstado(response.estado());
        return form;
    }
}
