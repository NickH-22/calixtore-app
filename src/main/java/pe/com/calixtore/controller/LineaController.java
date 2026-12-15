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
import pe.com.calixtore.dto.LineaDto;
import pe.com.calixtore.dto.form.LineaForm;
import pe.com.calixtore.service.LineaService;
import pe.com.calixtore.service.MarcaService;

@Controller
@RequestMapping("/lineas")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class LineaController {

    private final LineaService service;
    private final MarcaService marcaService;

    public LineaController(
        LineaService service,
        MarcaService marcaService) {
        this.service = service;
        this.marcaService = marcaService;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("lineas", service.findAll());
        model.addAttribute("activePage", "catalogos");
        return "lineas/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("lineas", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "catalogos");
        return "lineas/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new LineaForm());
        cargarMarcas(model);
        model.addAttribute("activePage", "catalogos");
        return "lineas/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") LineaForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            cargarMarcas(model);
            model.addAttribute("activePage", "catalogos");
            return "lineas/form";
        }
        return "redirect:/lineas/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("linea", service.findById(id));
        model.addAttribute("activePage", "catalogos");
        return "lineas/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idLinea", id);
        cargarMarcas(model);
        model.addAttribute("activePage", "catalogos");
        return "lineas/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") LineaForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idLinea", id);
            cargarMarcas(model);
            model.addAttribute("activePage", "catalogos");
            return "lineas/form";
        }
        return "redirect:/lineas/" + id;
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
            ? "redirect:/lineas/habilitar"
            : "redirect:/lineas/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/lineas";
    }

    private void cargarMarcas(Model model) {
        model.addAttribute("marcas", marcaService.findAll());
    }

    private LineaDto.Request toRequest(LineaForm form) {
        return new LineaDto.Request(
            form.getIdMarca(),
            form.getNombre(),
            form.getDescripcion(),
            form.getEstado());
    }

    private LineaForm toForm(LineaDto.Response response) {
        var form = new LineaForm();
        form.setIdMarca(response.idMarca());
        form.setNombre(response.nombre());
        form.setDescripcion(response.descripcion());
        form.setEstado(response.estado());
        return form;
    }
}
