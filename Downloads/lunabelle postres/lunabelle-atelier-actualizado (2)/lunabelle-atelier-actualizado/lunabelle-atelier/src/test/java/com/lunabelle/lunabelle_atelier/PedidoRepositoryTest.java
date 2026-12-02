
package com.lunabelle.lunabelle_atelier;

import com.model.DetallePedido;
import com.model.HorarioEntrega;
import com.model.Pedido;
import com.repository.HorarioEntregaRepository;
import com.repository.PedidoRepository;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest

@Import(JpaTestConfig.class)
class PedidoRepositoryTest {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private HorarioEntregaRepository horarioRepository;

    @Test
    void contarPedidosActivosDebeExcluirCancelados() {

        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(4), true);

        horario = horarioRepository.saveAndFlush(horario);

        pedidoRepository.saveAndFlush(crearPedido(horario, "PENDIENTE"));
        pedidoRepository.saveAndFlush(crearPedido(horario, "CONFIRMADO"));
        pedidoRepository.saveAndFlush(crearPedido(horario, "CANCELADO"));

        long resultado = pedidoRepository.contarPedidosActivos(
                horario.getId(),
                List.of("PENDIENTE", "CONFIRMADO")
        );

        assertEquals(2, resultado);
    }

    @Test
    void horarioSinPedidosDebeTenerCeroPedidosActivos() {

        HorarioEntrega horario = new HorarioEntrega(
                LocalDateTime.now().plusHours(5), true);

        horario = horarioRepository.saveAndFlush(horario);

        long resultado = pedidoRepository.contarPedidosActivos(
                horario.getId(),
                List.of("PENDIENTE", "CONFIRMADO")
        );

        assertEquals(0, resultado);
    }

    private Pedido crearPedido(HorarioEntrega horario, String estado) {

        DetallePedido detalle = new DetallePedido(
                "Torta de chocolate",
                1,
                new BigDecimal("15000")
        );

        Pedido pedido = new Pedido(
                "María",
                LocalDate.now(),
                estado,
                new BigDecimal("15000"),
                List.of(detalle)
        );

        pedido.setHorarioEntrega(horario);

        return pedido;
    }
}
