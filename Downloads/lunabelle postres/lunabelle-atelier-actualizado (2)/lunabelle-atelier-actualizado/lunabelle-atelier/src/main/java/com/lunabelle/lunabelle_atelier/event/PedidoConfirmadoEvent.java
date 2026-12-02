package com.lunabelle.lunabelle_atelier.event;

/**
 * Evento publicado cuando un pedido cambia correctamente a CONFIRMADO.
 */
public record PedidoConfirmadoEvent(Long pedidoId, String cliente) {
}
