package pe.com.calixtore.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.com.calixtore.dto.VentaDto;
import pe.com.calixtore.entity.ClienteEntity;
import pe.com.calixtore.entity.DetalleVentaEntity;
import pe.com.calixtore.entity.FiguraEntity;
import pe.com.calixtore.entity.MetodoPagoEntity;
import pe.com.calixtore.entity.UsuarioEntity;
import pe.com.calixtore.entity.VentaEntity;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.repository.ClienteRepository;
import pe.com.calixtore.repository.DetalleVentaRepository;
import pe.com.calixtore.repository.FiguraRepository;
import pe.com.calixtore.repository.MetodoPagoRepository;
import pe.com.calixtore.repository.MovimientoInventarioRepository;
import pe.com.calixtore.repository.UsuarioRepository;
import pe.com.calixtore.repository.VentaRepository;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @Mock
    private MovimientoInventarioRepository movimientoRepository;

    @Mock
    private FiguraRepository figuraRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private MetodoPagoRepository metodoPagoRepository;

    @InjectMocks
    private VentaServiceImpl service;

    @Test
    void registraVentaCalculaTotalesYActualizaStock() {
        var cliente = ClienteEntity.builder()
            .idCliente(1)
            .nombres("Carlos")
            .apellidos("Huaman")
            .estado(true)
            .build();
        var usuario = UsuarioEntity.builder()
            .idUsuario(2)
            .nombreUsuario("vendedor1")
            .estado(true)
            .build();
        var metodoPago = MetodoPagoEntity.builder()
            .idMetodoPago(3)
            .nombre("EFECTIVO")
            .estado(true)
            .build();
        var figura = FiguraEntity.builder()
            .idFigura(4)
            .nombre("Figura prueba")
            .precio(new BigDecimal("100.00"))
            .stockActual(5)
            .estado(true)
            .build();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(usuario));
        when(metodoPagoRepository.findById(3))
            .thenReturn(Optional.of(metodoPago));
        when(figuraRepository.findByIdForUpdate(4))
            .thenReturn(Optional.of(figura));
        when(ventaRepository.save(any())).thenAnswer(invocation -> {
            var venta = invocation.<pe.com.calixtore.entity.VentaEntity>
                getArgument(0);
            venta.setIdVenta(10);
            return venta;
        });
        when(detalleVentaRepository.save(any())).thenAnswer(
            invocation -> invocation.getArgument(0));
        when(figuraRepository.save(any())).thenAnswer(
            invocation -> invocation.getArgument(0));
        when(movimientoRepository.save(any())).thenAnswer(
            invocation -> invocation.getArgument(0));

        var request = new VentaDto.Request(
            1,
            2,
            3,
            new BigDecimal("5.00"),
            List.of(new VentaDto.ItemRequest(
                4,
                2,
                new BigDecimal("10.00"))));

        var result = service.registrar(request);

        assertThat(result.subtotal()).isEqualByComparingTo("200.00");
        assertThat(result.descuento()).isEqualByComparingTo("15.00");
        assertThat(result.total()).isEqualByComparingTo("185.00");
        assertThat(figura.getStockActual()).isEqualTo(3);
        verify(movimientoRepository).save(any());
    }

    @Test
    void anularVentaDevuelveElStockUnaSolaVez() {
        var usuario = UsuarioEntity.builder()
            .idUsuario(2).nombreUsuario("vendedor1").build();
        var venta = VentaEntity.builder()
            .idVenta(10)
            .cliente(ClienteEntity.builder()
                .idCliente(1).nombres("Carlos").apellidos("Huaman").build())
            .usuario(usuario)
            .metodoPago(MetodoPagoEntity.builder()
                .idMetodoPago(3).nombre("EFECTIVO").build())
            .estado(true)
            .build();
        var figura = FiguraEntity.builder()
            .idFigura(4).nombre("Figura prueba").stockActual(3).build();
        when(ventaRepository.findByIdForUpdate(10))
            .thenReturn(Optional.of(venta));
        when(detalleVentaRepository
            .findByVentaIdVentaOrderByIdDetalleVenta(10))
            .thenReturn(List.of(DetalleVentaEntity.builder()
                .figura(figura).cantidad(2).build()));
        when(figuraRepository.findByIdForUpdate(4))
            .thenReturn(Optional.of(figura));

        var result = service.disable(10);

        assertThat(result.estado()).isFalse();
        assertThat(figura.getStockActual()).isEqualTo(5);
        assertThatThrownBy(() -> service.disable(10))
            .isInstanceOf(BusinessRuleException.class);
        assertThat(figura.getStockActual()).isEqualTo(5);
        verify(movimientoRepository).save(any());
    }
}
