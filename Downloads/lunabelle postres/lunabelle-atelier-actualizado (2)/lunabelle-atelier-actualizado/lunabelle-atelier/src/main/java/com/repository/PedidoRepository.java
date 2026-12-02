
package com.repository;

import com.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("""
        SELECT COUNT(p)
        FROM Pedido p
        WHERE p.horarioEntrega.id = :horarioId
        AND p.estado IN :estados
    """)
    long contarPedidosActivos(
            @Param("horarioId") Long horarioId,
            @Param("estados") List<String> estados
    );
}
