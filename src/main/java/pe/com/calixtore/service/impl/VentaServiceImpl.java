package pe.com.calixtore.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.VentaDto;
import pe.com.calixtore.entity.DetalleVentaEntity;
import pe.com.calixtore.entity.FiguraEntity;
import pe.com.calixtore.entity.MovimientoInventarioEntity;
import pe.com.calixtore.entity.TipoMovimiento;
import pe.com.calixtore.entity.UsuarioEntity;
import pe.com.calixtore.entity.VentaEntity;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.exception.StockInsufficientException;
import pe.com.calixtore.mapper.VentaMapper;
import pe.com.calixtore.repository.ClienteRepository;
import pe.com.calixtore.repository.DetalleVentaRepository;
import pe.com.calixtore.repository.FiguraRepository;
import pe.com.calixtore.repository.MetodoPagoRepository;
import pe.com.calixtore.repository.MovimientoInventarioRepository;
import pe.com.calixtore.repository.UsuarioRepository;
import pe.com.calixtore.repository.VentaRepository;
import pe.com.calixtore.service.VentaService;

@Service
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final FiguraRepository figuraRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final MetodoPagoRepository metodoPagoRepository;

    public VentaServiceImpl(
        VentaRepository ventaRepository,
        DetalleVentaRepository detalleVentaRepository,
        MovimientoInventarioRepository movimientoRepository,
        FiguraRepository figuraRepository,
        ClienteRepository clienteRepository,
        UsuarioRepository usuarioRepository,
        MetodoPagoRepository metodoPagoRepository) {
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.figuraRepository = figuraRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.metodoPagoRepository = metodoPagoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDto.Response> findAll() {
        return ventaRepository.findByEstadoTrue().stream()
            .map(venta -> VentaMapper.toResponse(
                venta,
                detalleVentaRepository.findByVentaIdVentaOrderByIdDetalleVenta(
                    venta.getIdVenta())))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VentaDto.Response findById(Integer id) {
        var venta = findEntity(id);
        return VentaMapper.toResponse(
            venta,
            detalleVentaRepository.findByVentaIdVentaOrderByIdDetalleVenta(id));
    }

    @Override
    @Transactional
    public VentaDto.Response registrar(VentaDto.Request request) {
        validateRequest(request);

        var cliente = clienteRepository.findById(request.idCliente())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Cliente no encontrado: " + request.idCliente()));
        if (!cliente.getEstado()) {
            throw new BusinessRuleException("El cliente está inactivo");
        }

        var usuario = usuarioRepository.findById(request.idUsuario())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Usuario no encontrado: " + request.idUsuario()));
        if (!usuario.getEstado()) {
            throw new BusinessRuleException("El usuario está inactivo");
        }

        var metodoPago = metodoPagoRepository.findById(request.idMetodoPago())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Método de pago no encontrado: " + request.idMetodoPago()));
        if (!metodoPago.getEstado()) {
            throw new BusinessRuleException("El método de pago está inactivo");
        }

        Set<Integer> figurasProcesadas = new HashSet<>();
        List<LineaVenta> lineas = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descuentoDetalles = BigDecimal.ZERO;

        for (VentaDto.ItemRequest item : request.items()) {
            if (!figurasProcesadas.add(item.idFigura())) {
                throw new BusinessRuleException(
                    "Una figura no puede repetirse en una venta");
            }

            var figura = figuraRepository.findByIdForUpdate(item.idFigura())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Figura no encontrada: " + item.idFigura()));
            if (!figura.getEstado()) {
                throw new BusinessRuleException("La figura está inactiva");
            }
            if (figura.getStockActual() < item.cantidad()) {
                throw new StockInsufficientException(
                    "Stock insuficiente para la figura " + figura.getNombre());
            }

            BigDecimal precioBruto = figura.getPrecio()
                .multiply(BigDecimal.valueOf(item.cantidad()))
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal descuento = item.descuento()
                .setScale(2, RoundingMode.HALF_UP);
            if (descuento.compareTo(precioBruto) > 0) {
                throw new BusinessRuleException(
                    "El descuento excede el subtotal de la figura");
            }

            BigDecimal subtotalLinea = precioBruto.subtract(descuento)
                .setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(precioBruto);
            descuentoDetalles = descuentoDetalles.add(descuento);
            lineas.add(new LineaVenta(
                figura,
                item.cantidad(),
                figura.getPrecio(),
                descuento,
                subtotalLinea));
        }

        BigDecimal descuentoVenta = request.descuento()
            .setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuentoTotal = descuentoDetalles.add(descuentoVenta);
        if (descuentoTotal.compareTo(subtotal) > 0) {
            throw new BusinessRuleException(
                "El descuento total excede el subtotal de la venta");
        }
        BigDecimal total = subtotal.subtract(descuentoTotal)
            .setScale(2, RoundingMode.HALF_UP);

        var venta = VentaEntity.builder()
            .cliente(cliente)
            .usuario(usuario)
            .metodoPago(metodoPago)
            .fecha(LocalDateTime.now())
            .subtotal(subtotal)
            .descuento(descuentoTotal)
            .total(total)
            .estado(true)
            .build();
        ventaRepository.save(venta);

        List<DetalleVentaEntity> detalles = new ArrayList<>();
        for (LineaVenta linea : lineas) {
            var detalle = DetalleVentaEntity.builder()
                .venta(venta)
                .figura(linea.figura())
                .cantidad(linea.cantidad())
                .precioUnitario(linea.precioUnitario())
                .descuento(linea.descuento())
                .subtotal(linea.subtotal())
                .build();
            detalles.add(detalleVentaRepository.save(detalle));

            linea.figura().setStockActual(
                linea.figura().getStockActual() - linea.cantidad());
            figuraRepository.save(linea.figura());

            var movimiento = MovimientoInventarioEntity.builder()
                .figura(linea.figura())
                .usuario(usuario)
                .tipoMovimiento(TipoMovimiento.SALIDA)
                .cantidad(linea.cantidad())
                .observacion("Salida por venta #" + venta.getIdVenta())
                .fecha(LocalDateTime.now())
                .build();
            movimientoRepository.save(movimiento);
        }

        return VentaMapper.toResponse(venta, detalles);
    }

    @Override
    @Transactional
    public VentaDto.Response disable(Integer id) {
        var venta = ventaRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Venta no encontrada: " + id));
        if (!venta.getEstado()) {
            throw new BusinessRuleException("La venta ya está anulada");
        }
        venta.setEstado(false);
        ventaRepository.save(venta);

        var detalles = detalleVentaRepository
            .findByVentaIdVentaOrderByIdDetalleVenta(id);
        devolverStock(venta, detalles);
        return VentaMapper.toResponse(venta, detalles);
    }

    private void devolverStock(
        VentaEntity venta, List<DetalleVentaEntity> detalles) {
        var responsable = usuarioEnSesion(venta);
        for (DetalleVentaEntity detalle : detalles) {
            Integer idFigura = detalle.getFigura().getIdFigura();
            var figura = figuraRepository.findByIdForUpdate(idFigura)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Figura no encontrada: " + idFigura));
            figura.setStockActual(
                figura.getStockActual() + detalle.getCantidad());
            figuraRepository.save(figura);

            movimientoRepository.save(MovimientoInventarioEntity.builder()
                .figura(figura)
                .usuario(responsable)
                .tipoMovimiento(TipoMovimiento.INGRESO)
                .cantidad(detalle.getCantidad())
                .observacion("Ingreso por anulación de venta #"
                    + venta.getIdVenta())
                .fecha(LocalDateTime.now())
                .build());
        }
    }

    private UsuarioEntity usuarioEnSesion(VentaEntity venta) {
        var sesion = SecurityContextHolder.getContext().getAuthentication();
        if (sesion == null) {
            return venta.getUsuario();
        }
        return usuarioRepository
            .findByNombreUsuarioIgnoreCase(sesion.getName())
            .orElse(venta.getUsuario());
    }

    private void validateRequest(VentaDto.Request request) {
        if (request == null
            || request.items() == null
            || request.items().isEmpty()) {
            throw new BusinessRuleException(
                "La venta debe tener al menos un detalle");
        }
        if (request.descuento() == null
            || request.descuento().signum() < 0) {
            throw new BusinessRuleException(
                "El descuento de venta no puede ser negativo");
        }
    }

    private VentaEntity findEntity(Integer id) {
        return ventaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Venta no encontrada: " + id));
    }

    private record LineaVenta(
        FiguraEntity figura,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal descuento,
        BigDecimal subtotal
    ) {
    }
}
