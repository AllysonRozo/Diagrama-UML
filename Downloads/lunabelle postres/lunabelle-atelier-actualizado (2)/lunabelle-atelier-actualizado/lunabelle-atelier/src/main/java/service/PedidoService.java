
package service;

import com.model.Pedido;
import com.model.DetallePedido;
import com.model.HorarioEntrega;
import com.repository.PedidoRepository;
import com.repository.HorarioEntregaRepository;
import com.lunabelle.lunabelle_atelier.event.PedidoConfirmadoEvent;
import org.springframework.context.ApplicationEventPublisher;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final HorarioEntregaRepository horarioRepository;
    private final ApplicationEventPublisher eventPublisher;

    private static final int MAX_PEDIDOS_POR_HORARIO = 2;

    private static final List<String> ESTADOS_ACTIVOS =
            List.of("PENDIENTE", "CONFIRMADO");

    public PedidoService(
            PedidoRepository pedidoRepository,
            HorarioEntregaRepository horarioRepository,
            ApplicationEventPublisher eventPublisher) {

        this.pedidoRepository = pedidoRepository;
        this.horarioRepository = horarioRepository;
        this.eventPublisher = eventPublisher;
    }

    public Pedido crearPedido(Pedido pedido) {

        // Validar productos
        if (pedido.getDetalles() == null ||
                pedido.getDetalles().isEmpty()) {

            throw new IllegalArgumentException(
                    "El pedido debe contener al menos un producto"
            );
        }

        // Validar precios y cantidades
        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedido detalle : pedido.getDetalles()) {

            if (detalle.getPrecioUnitario() == null ||
                    detalle.getPrecioUnitario().compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "El precio del producto no puede ser negativo"
                );
            }

            if (detalle.getCantidad() == null ||
                    detalle.getCantidad() <= 0) {

                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor que cero"
                );
            }

            BigDecimal subtotal = detalle.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(detalle.getCantidad()));

            total = total.add(subtotal);
        }

        // Validar horario seleccionado
        if (pedido.getHorarioEntrega() == null ||
                pedido.getHorarioEntrega().getId() == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un horario de entrega"
            );
        }

        Long horarioId = pedido.getHorarioEntrega().getId();

        HorarioEntrega horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El horario de entrega no existe"
                ));

        // Comprobar que el horario esté activo
        if (!horario.isActivo()) {
            throw new IllegalStateException(
                    "El horario de entrega está deshabilitado"
            );
        }

        // Comprobar anticipación mínima de dos horas
        LocalDateTime fechaHoraEntrega = horario.getFechaHora();

        if (fechaHoraEntrega == null ||
                fechaHoraEntrega.isBefore(LocalDateTime.now().plusHours(2))) {

            throw new IllegalArgumentException(
                    "El pedido debe realizarse con al menos dos horas de anticipación"
            );
        }

        // Comprobar capacidad del horario
        long pedidosActivos = pedidoRepository.contarPedidosActivos(
                horarioId,
                ESTADOS_ACTIVOS
        );

        if (pedidosActivos >= MAX_PEDIDOS_POR_HORARIO) {
            throw new IllegalStateException(
                    "El horario de entrega ya alcanzó su capacidad máxima"
            );
        }

        // Calcular total y anticipo
        pedido.setTotal(total);

        BigDecimal anticipo = total.multiply(new BigDecimal("0.50"));
        pedido.setAnticipo(anticipo);

        pedido.setFechaHoraEntrega(fechaHoraEntrega);
        pedido.setHorarioEntrega(horario);

        if (pedido.getEstado() == null || pedido.getEstado().isBlank()) {
            pedido.setEstado("PENDIENTE");
        }

        return pedidoRepository.save(pedido);
    }

    public Pedido confirmarPedido(Long pedidoId) {

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pedido no existe"
                ));

        if (!"PENDIENTE".equals(pedido.getEstado())) {
            throw new IllegalStateException(
                    "Solo se pueden confirmar pedidos pendientes"
            );
        }

        pedido.setEstado("CONFIRMADO");
        Pedido pedidoConfirmado = pedidoRepository.save(pedido);

        eventPublisher.publishEvent(new PedidoConfirmadoEvent(
                pedidoConfirmado.getId(),
                pedidoConfirmado.getCliente()
        ));

        return pedidoConfirmado;
    }

}
