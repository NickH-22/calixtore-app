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
import pe.com.calixtore.dto.FranquiciaDto;
import pe.com.calixtore.dto.form.FranquiciaForm;
import pe.com.calixtore.service.FormatoService;
import pe.com.calixtore.service.FranquiciaService;

@Controller
@RequestMapping("/franquicias")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class FranquiciaController {

    private final FranquiciaService service;
    private final FormatoService formatoService;

    public FranquiciaController(
        FranquiciaService service,
        FormatoService formatoService) {
        this.service = service;
        this.formatoService = formatoService;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("franquicias", service.findAll());
        model.addAttribute("activePage", "catalogos");
        return "franquicias/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("franquicias", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "catalogos");
        return "franquicias/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new FranquiciaForm());
        cargarFormatos(model);
        model.addAttribute("activePage", "catalogos");
        return "franquicias/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") FranquiciaForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            cargarFormatos(model);
            model.addAttribute("activePage", "catalogos");
            return "franquicias/form";
        }
        return "redirect:/franquicias/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("franquicia", service.findById(id));
        model.addAttribute("activePage", "catalogos");
        return "franquicias/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idFranquicia", id);
        cargarFormatos(model);
        model.addAttribute("activePage", "catalogos");
        return "franquicias/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") FranquiciaForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idFranquicia", id);
            cargarFormatos(model);
            model.addAttribute("activePage", "catalogos");
            return "franquicias/form";
        }
        return "redirect:/franquicias/" + id;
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
            ? "redirect:/franquicias/habilitar"
            : "redirect:/franquicias/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/franquicias";
    }

    private void cargarFormatos(Model model) {
        model.addAttribute("formatos", formatoService.findAll());
    }

    private FranquiciaDto.Request toRequest(FranquiciaForm form) {
        return new FranquiciaDto.Request(
            form.getIdFormato(),
            form.getNombre(),
            form.getDescripcion(),
            form.getEstado());
    }

    private FranquiciaForm toForm(FranquiciaDto.Response response) {
        var form = new FranquiciaForm();
        form.setIdFormato(response.idFormato());
        form.setNombre(response.nombre());
        form.setDescripcion(response.descripcion());
        form.setEstado(response.estado());
        return form;
    }
}
