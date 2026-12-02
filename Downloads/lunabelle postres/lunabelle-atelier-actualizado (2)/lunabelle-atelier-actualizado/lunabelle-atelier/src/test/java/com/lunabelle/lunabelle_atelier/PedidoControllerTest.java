
package com.lunabelle.lunabelle_atelier;

import com.controller.PedidoController;
import com.controller.GlobalExceptionHandler;
import com.model.Pedido;
import service.PedidoService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@ContextConfiguration(classes = PedidoControllerTest.MvcConfig.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    void crearPedidoDebeRetornar201() throws Exception {

        Pedido pedido = new Pedido();
        pedido.setCliente("Ana");
        pedido.setEstado("PENDIENTE");

        when(pedidoService.crearPedido(any(Pedido.class)))
                .thenReturn(pedido);

        String json = """
                {
                    "cliente": "Ana",
                    "fecha": "2026-12-10"
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cliente").value("Ana"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void datosInvalidosDebenRetornar400() throws Exception {

        String json = """
                {
                    "cliente": "",
                    "fecha": null
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void horarioSinCuposDebeRetornar409() throws Exception {

        when(pedidoService.crearPedido(any(Pedido.class)))
                .thenThrow(new IllegalStateException(
                        "El horario de entrega ya alcanzó su capacidad máxima"
                ));

        String json = """
                {
                    "cliente": "Ana",
                    "fecha": "2026-12-10"
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void reglaDeNegocioIncumplidaDebeRetornar422() throws Exception {

        when(pedidoService.crearPedido(any(Pedido.class)))
                .thenThrow(new IllegalArgumentException(
                        "Debe seleccionar un horario de entrega"
                ));

        String json = """
                {
                    "cliente": "Ana",
                    "fecha": "2026-12-10"
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("Unprocessable Entity"));
    }

    @Configuration
    @Import({
            PedidoController.class,
            GlobalExceptionHandler.class
    })
    static class MvcConfig {
    }
}
