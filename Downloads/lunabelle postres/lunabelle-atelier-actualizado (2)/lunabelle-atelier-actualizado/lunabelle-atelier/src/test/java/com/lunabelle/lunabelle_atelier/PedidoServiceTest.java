
package com.lunabelle.lunabelle_atelier;

import com.model.Pedido;
import com.model.DetallePedido;
import com.model.HorarioEntrega;
import service.PedidoService;
import com.repository.PedidoRepository;
import com.repository.HorarioEntregaRepository;
import com.lunabelle.lunabelle_atelier.event.PedidoConfirmadoEvent;
import org.springframework.context.ApplicationEventPublisher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private HorarioEntregaRepository horarioRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private PedidoService pedidoService;

    // PRUEBA 1: Crear pedido correctamente y calcular anticipo

    @Test
    void crearPedidoCorrectamente() {

        // Arrange
        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(3), true
        );
        horario.setId(1L);

        DetallePedido detalle = new DetallePedido(
                "Torta de chocolate",
                2,
                new BigDecimal("15000")
        );

        Pedido pedido = new Pedido(
                "María",
                LocalDate.now(),
                "PENDIENTE",
                BigDecimal.ZERO,
                List.of(detalle)
        );

        pedido.setHorarioEntrega(horario);

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(pedidoRepository.contarPedidosActivos(
                eq(1L), anyList()))
                .thenReturn(0L);

        when(pedidoRepository.save(pedido))
                .thenReturn(pedido);

        // Act
        Pedido resultado = pedidoService.crearPedido(pedido);

        // Assert
        assertNotNull(resultado);
        assertEquals(new BigDecimal("30000"), resultado.getTotal());
        assertEquals(new BigDecimal("15000.00"), resultado.getAnticipo());
        assertEquals("PENDIENTE", resultado.getEstado());

        verify(pedidoRepository, times(1)).save(pedido);
    }

    // PRUEBA 2: Rechazar pedido sin productos

    @Test
    void rechazarPedidoSinProductos() {

        // Arrange
        Pedido pedido = new Pedido(
                "María",
                LocalDate.now(),
                "PENDIENTE",
                BigDecimal.ZERO,
                List.of()
        );

        // Act y Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.crearPedido(pedido)
        );

        verify(pedidoRepository, never()).save(any());
    }

    // PRUEBA 3: Rechazar precio negativo

    @Test
    void rechazarProductoConPrecioNegativo() {

        // Arrange
        DetallePedido detalle = new DetallePedido(
                "Torta de fresa",
                1,
                new BigDecimal("-5000")
        );

        Pedido pedido = new Pedido(
                "María",
                LocalDate.now(),
                "PENDIENTE",
                BigDecimal.ZERO,
                List.of(detalle)
        );

        // Act y Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.crearPedido(pedido)
        );

        verify(pedidoRepository, never()).save(any());
    }

    // PRUEBA 4: Rechazar horario lleno

    @Test
    void rechazarHorarioConDosPedidosActivos() {

        // Arrange
        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(4), true
        );
        horario.setId(1L);

        Pedido pedido = crearPedidoConHorario(horario);

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(pedidoRepository.contarPedidosActivos(
                eq(1L), anyList()))
                .thenReturn(2L);

        // Act y Assert
        assertThrows(
                IllegalStateException.class,
                () -> pedidoService.crearPedido(pedido)
        );

        verify(pedidoRepository, never()).save(any());
    }

    // PRUEBA 5: Rechazar entrega con menos de dos horas

    @Test
    void rechazarHorarioConAnticipacionInsuficiente() {

        // Arrange
        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(1)
                        .plusMinutes(59), true
        );
        horario.setId(1L);

        Pedido pedido = crearPedidoConHorario(horario);

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        // Act y Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.crearPedido(pedido)
        );

        verify(pedidoRepository, never()).save(any());
    }

    // PRUEBA 6: Permitir entrega con más de dos horas

    @Test
    void permitirHorarioConAnticipacionSuficiente() {

        // Arrange
        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(2)
                        .plusMinutes(1), true
        );
        horario.setId(1L);

        Pedido pedido = crearPedidoConHorario(horario);

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(pedidoRepository.contarPedidosActivos(
                eq(1L), anyList()))
                .thenReturn(0L);

        when(pedidoRepository.save(pedido))
                .thenReturn(pedido);

        // Act
        Pedido resultado = pedidoService.crearPedido(pedido);

        // Assert
        assertNotNull(resultado);
        verify(pedidoRepository).save(pedido);
    }

    // PRUEBA 7: Rechazar horario inexistente

    @Test
    void rechazarHorarioInexistente() {

        // Arrange
        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(3), true
        );
        horario.setId(99L);

        Pedido pedido = crearPedidoConHorario(horario);

        when(horarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act y Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.crearPedido(pedido)
        );

        verify(pedidoRepository, never()).save(any());
    }

    // PRUEBA 8: Rechazar horario deshabilitado

    @Test
    void rechazarHorarioDeshabilitado() {

        // Arrange
        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(3), false
        );
        horario.setId(1L);

        Pedido pedido = crearPedidoConHorario(horario);

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        // Act y Assert
        assertThrows(
                IllegalStateException.class,
                () -> pedidoService.crearPedido(pedido)
        );

        verify(pedidoRepository, never()).save(any());
    }


    // PRUEBA 9: Confirmar pedido y publicar evento

    @Test
    void confirmarPedidoDebePublicarEvento() {
        Pedido pedido = new Pedido();
        pedido.setId(10L);
        pedido.setCliente("María");
        pedido.setEstado("PENDIENTE");

        when(pedidoRepository.findById(10L))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        Pedido resultado = pedidoService.confirmarPedido(10L);

        assertEquals("CONFIRMADO", resultado.getEstado());
        verify(pedidoRepository).save(pedido);
        verify(eventPublisher).publishEvent(
                any(PedidoConfirmadoEvent.class)
        );
    }

    // PRUEBA 10: No publicar evento si el pedido no existe

    @Test
    void confirmarPedidoInexistenteNoDebePublicarEvento() {
        when(pedidoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.confirmarPedido(99L)
        );

        verify(eventPublisher, never()).publishEvent(any());
        verify(pedidoRepository, never()).save(any());
    }

    // PRUEBA 11: No publicar evento si el pedido no está pendiente

    @Test
    void confirmarPedidoNoPendienteNoDebePublicarEvento() {
        Pedido pedido = new Pedido();
        pedido.setId(11L);
        pedido.setCliente("María");
        pedido.setEstado("CANCELADO");

        when(pedidoRepository.findById(11L))
                .thenReturn(Optional.of(pedido));

        assertThrows(
                IllegalStateException.class,
                () -> pedidoService.confirmarPedido(11L)
        );

        verify(eventPublisher, never()).publishEvent(any());
        verify(pedidoRepository, never()).save(any());
    }

    // MÉTODO AUXILIAR PARA CREAR PEDIDOS

    private Pedido crearPedidoConHorario(HorarioEntrega horario) {

        DetallePedido detalle = new DetallePedido(
                "Torta de chocolate",
                2,
                new BigDecimal("15000")
        );

        Pedido pedido = new Pedido(
                "María",
                LocalDate.now(),
                "PENDIENTE",
                BigDecimal.ZERO,
                List.of(detalle)
        );

        pedido.setHorarioEntrega(horario);

        return pedido;
    }
}
