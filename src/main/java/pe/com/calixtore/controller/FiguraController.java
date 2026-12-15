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
import pe.com.calixtore.dto.FiguraDto;
import pe.com.calixtore.dto.form.FiguraForm;
import pe.com.calixtore.service.FiguraService;
import pe.com.calixtore.service.FranquiciaService;
import pe.com.calixtore.service.LineaService;

@Controller
@RequestMapping("/figuras")
public class FiguraController {

    private final FiguraService figuraService;
    private final FranquiciaService franquiciaService;
    private final LineaService lineaService;

    public FiguraController(
        FiguraService figuraService,
        FranquiciaService franquiciaService,
        LineaService lineaService) {
        this.figuraService = figuraService;
        this.franquiciaService = franquiciaService;
        this.lineaService = lineaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("figuras", figuraService.findAll());
        model.addAttribute("activePage", "catalogo");
        return "figuras/listar";
    }

    @GetMapping("/habilitar")
    public String gestionarEstados(Model model) {
        model.addAttribute("figuras", figuraService.findAllIncludingInactive());
        model.addAttribute("gestionEstado", true);
        model.addAttribute("activePage", "catalogo");
        return "figuras/listar";
    }

    @GetMapping("/nuevo")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public String nuevo(Model model) {
        model.addAttribute("form", new FiguraForm());
        cargarCombos(model);
        model.addAttribute("activePage", "catalogo");
        return "figuras/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public String crear(
        @Valid @ModelAttribute("form") FiguraForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> figuraService.create(toRequest(form)))) {
            cargarCombos(model);
            model.addAttribute("activePage", "catalogo");
            return "figuras/form";
        }
        return "redirect:/figuras";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("figura", figuraService.findById(id));
        model.addAttribute("activePage", "catalogo");
        return "figuras/detalle";
    }

    @GetMapping("/{id}/editar")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public String editar(@PathVariable Integer id, Model model) {
        var figura = figuraService.findById(id);
        model.addAttribute("form", toForm(figura));
        model.addAttribute("idFigura", id);
        cargarCombos(model);
        model.addAttribute("activePage", "catalogo");
        return "figuras/form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public String actualizar(
        @PathVariable Integer id,
        @Valid @ModelAttribute("form") FiguraForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> figuraService.update(id, toRequest(form)))) {
            model.addAttribute("idFigura", id);
            cargarCombos(model);
            model.addAttribute("activePage", "catalogo");
            return "figuras/form";
        }
        return "redirect:/figuras/" + id;
    }

    @PostMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public String cambiarEstado(
        @PathVariable Integer id,
        @RequestParam boolean activo,
        @RequestParam(defaultValue = "false") boolean desdeHabilitar) {
        if (activo) {
            figuraService.enable(id);
        } else {
            figuraService.disable(id);
        }
        return desdeHabilitar
            ? "redirect:/figuras/habilitar"
            : "redirect:/figuras/" + id;
    }

    @PostMapping("/{id}/eliminar")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public String eliminar(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        figuraService.delete(id);
        redirectAttributes.addFlashAttribute(
            "mensaje", "Registro eliminado correctamente");
        return "redirect:/figuras";
    }

    private void cargarCombos(Model model) {
        model.addAttribute("franquicias", franquiciaService.findAll());
        model.addAttribute("lineas", lineaService.findAll());
    }

    private FiguraDto.Request toRequest(FiguraForm form) {
        return new FiguraDto.Request(
            form.getIdFranquicia(),
            form.getIdLinea(),
            form.getNombre(),
            form.getPersonaje(),
            form.getEscala(),
            form.getPrecio(),
            form.getStockActual(),
            form.getImagenUrl(),
            form.getEstado());
    }

    private FiguraForm toForm(FiguraDto.Response response) {
        var form = new FiguraForm();
        form.setIdFranquicia(response.idFranquicia());
        form.setIdLinea(response.idLinea());
        form.setNombre(response.nombre());
        form.setPersonaje(response.personaje());
        form.setEscala(response.escala());
        form.setPrecio(response.precio());
        form.setStockActual(response.stockActual());
        form.setImagenUrl(response.imagenUrl());
        form.setEstado(response.estado());
        return form;
    }
}
