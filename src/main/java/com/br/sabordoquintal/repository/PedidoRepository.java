package com.br.sabordoquintal.repository;

import com.br.sabordoquintal.model.pedido;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PedidoRepository extends JpaRepository<pedido, Long> {

    // Calcular o total de vendas realizadas no dia
    @Query("""
        SELECT COALESCE(SUM(p.total), 0)
        FROM pedido p
        WHERE p.dataPedido >= :inicio
        AND p.dataPedido < :fim
    """)
    BigDecimal calcularVendasDoDia(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}