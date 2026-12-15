package pe.com.calixtore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import pe.com.calixtore.dto.MovimientoInventarioDto;
import pe.com.calixtore.dto.form.MovimientoInventarioForm;
import pe.com.calixtore.service.FiguraService;
import pe.com.calixtore.service.MovimientoInventarioService;
import pe.com.calixtore.service.UsuarioService;

@Controller
@RequestMapping("/inventario")
public class InventarioController {

    private final MovimientoInventarioService movimientoService;
    private final FiguraService figuraService;
    private final UsuarioService usuarioService;

    public InventarioController(
        MovimientoInventarioService movimientoService,
        FiguraService figuraService,
        UsuarioService usuarioService) {
        this.movimientoService = movimientoService;
        this.figuraService = figuraService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("movimientos", movimientoService.findAll());
        model.addAttribute("activePage", "inventario");
        return "inventario/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(
        @RequestParam(required = false) Integer figuraId,
        Model model) {
        var form = new MovimientoInventarioForm();
        form.setIdFigura(figuraId);
        model.addAttribute("form", form);
        cargarCombos(model);
        model.addAttribute("activePage", "inventario");
        return "inventario/form";
    }

    @PostMapping
    public String registrar(
        @Valid @ModelAttribute("form") MovimientoInventarioForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> movimientoService.registrar(toRequest(form)))) {
            cargarCombos(model);
            model.addAttribute("activePage", "inventario");
            return "inventario/form";
        }
        return "redirect:/inventario/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("movimiento", movimientoService.findById(id));
        model.addAttribute("activePage", "inventario");
        return "inventario/detalle";
    }

    private MovimientoInventarioDto.Request toRequest(
        MovimientoInventarioForm form) {
        return new MovimientoInventarioDto.Request(
            form.getIdFigura(),
            form.getIdUsuario(),
            form.getTipoMovimiento(),
            form.getCantidad(),
            form.getObservacion());
    }

    private void cargarCombos(Model model) {
        model.addAttribute("figuras", figuraService.findAll());
        model.addAttribute("usuarios", usuarioService.findAll());
    }
}
