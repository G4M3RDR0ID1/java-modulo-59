package com.ebac.orderservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Modelo de pedido dinâmico — sem schema fixo, refletindo a flexibilidade do NoSQL.
 * O campo `id` é gerado automaticamente (UUID) e o `timestamp` registra o momento
 * exato em que o pedido foi criado no sistema.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private String id;
    private String produto;
    private Integer quantidade;
    private BigDecimal valor;
    private String status;
    private LocalDateTime timestamp;

    /**
     * Factory method que pré-preenche id, status inicial e timestamp,
     * garantindo consistência ao criar um pedido novo.
     */
    public static Order newOrder(String produto, Integer quantidade, BigDecimal valor) {
        return Order.builder()
                .id(UUID.randomUUID().toString())
                .produto(produto)
                .quantidade(quantidade)
                .valor(valor)
                .status("RECEBIDO")
                .timestamp(LocalDateTime.now())
                .build();
    }
}
