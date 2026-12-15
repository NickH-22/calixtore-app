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
import pe.com.calixtore.dto.MetodoPagoDto;
import pe.com.calixtore.dto.form.MetodoPagoForm;
import pe.com.calixtore.service.MetodoPagoService;

@Controller
@RequestMapping("/metodos-pago")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
public class MetodoPagoController {

    private final MetodoPagoService service;

    public MetodoPagoController(MetodoPagoService service) {
        this.service = service;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("metodosPago", service.findAll());
        model.addAttribute("activePage", "catalogos");
        return "metodos-pago/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("metodosPago", service.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "catalogos");
        return "metodos-pago/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new MetodoPagoForm());
        model.addAttribute("activePage", "catalogos");
        return "metodos-pago/form";
    }

    @PostMapping
    public String crear(
        @Valid @ModelAttribute("form") MetodoPagoForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.create(toRequest(form)))) {
            model.addAttribute("activePage", "catalogos");
            return "metodos-pago/form";
        }
        return "redirect:/metodos-pago/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("metodoPago", service.findById(id));
        model.addAttribute("activePage", "catalogos");
        return "metodos-pago/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("form", toForm(service.findById(id)));
        model.addAttribute("idMetodoPago", id);
        model.addAttribute("activePage", "catalogos");
        return "metodos-pago/form";
    }

    @PostMapping("/{id}")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") MetodoPagoForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> service.update(id, toRequest(form)))) {
            model.addAttribute("idMetodoPago", id);
            model.addAttribute("activePage", "catalogos");
            return "metodos-pago/form";
        }
        return "redirect:/metodos-pago/" + id;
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
            ? "redirect:/metodos-pago/habilitar"
            : "redirect:/metodos-pago/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/metodos-pago";
    }

    private MetodoPagoDto.Request toRequest(MetodoPagoForm form) {
        return new MetodoPagoDto.Request(
            form.getNombre(), form.getDescripcion(), form.getEstado());
    }

    private MetodoPagoForm toForm(MetodoPagoDto.Response response) {
        var form = new MetodoPagoForm();
        form.setNombre(response.nombre());
        form.setDescripcion(response.descripcion());
        form.setEstado(response.estado());
        return form;
    }
}
