package pe.com.calixtore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import pe.com.calixtore.dto.VentaDto;
import pe.com.calixtore.dto.form.VentaForm;
import pe.com.calixtore.dto.form.VentaItemForm;
import pe.com.calixtore.service.ClienteService;
import pe.com.calixtore.service.FiguraService;
import pe.com.calixtore.service.MetodoPagoService;
import pe.com.calixtore.service.UsuarioService;
import pe.com.calixtore.service.VentaService;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final MetodoPagoService metodoPagoService;
    private final FiguraService figuraService;

    public VentaController(
        VentaService ventaService,
        ClienteService clienteService,
        UsuarioService usuarioService,
        MetodoPagoService metodoPagoService,
        FiguraService figuraService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
        this.metodoPagoService = metodoPagoService;
        this.figuraService = figuraService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("ventas", ventaService.findAll());
        model.addAttribute("activePage", "ventas");
        return "ventas/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        var form = new VentaForm();
        form.getItems().add(new VentaItemForm());
        model.addAttribute("form", form);
        cargarCombos(model);
        model.addAttribute("activePage", "ventas");
        return "ventas/form";
    }

    @PostMapping
    public String registrar(
        @Valid @ModelAttribute("form") VentaForm form,
        BindingResult bindingResult,
        Model model) {
        if (!FormularioHelper.guardar(
            bindingResult, () -> ventaService.registrar(toRequest(form)))) {
            cargarCombos(model);
            model.addAttribute("activePage", "ventas");
            return "ventas/form";
        }
        return "redirect:/ventas/listar";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("venta", ventaService.findById(id));
        model.addAttribute("activePage", "ventas");
        return "ventas/detalle";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
        @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        ventaService.disable(id);
        redirectAttributes.addFlashAttribute("mensaje",
            "Venta anulada. El stock volvió al inventario");
        return "redirect:/ventas/" + id;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("usuarios", usuarioService.findAll());
        model.addAttribute("metodosPago", metodoPagoService.findAll());
        model.addAttribute("figuras", figuraService.findAll());
    }

    private VentaDto.Request toRequest(VentaForm form) {
        var items = form.getItems().stream()
            .map(item -> new VentaDto.ItemRequest(
                item.getIdFigura(),
                item.getCantidad(),
                item.getDescuento()))
            .toList();
        return new VentaDto.Request(
            form.getIdCliente(),
            form.getIdUsuario(),
            form.getIdMetodoPago(),
            form.getDescuento(),
            items);
    }
}
