package com.ebac.orderservice.controller;

import com.ebac.orderservice.model.Order;
import com.ebac.orderservice.producer.OrderProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * Endpoint REST de entrada do sistema.
 *
 * POST /orders recebe o payload, cria o pedido com metadados (id, status, timestamp)
 * e publica assincronamente no Kafka — retornando 201 imediatamente sem esperar
 * que os consumers processem. Isso é o benefício central da arquitetura assíncrona.
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderProducer orderProducer;

    @PostMapping
    public ResponseEntity<Order> criarPedido(@RequestBody OrderRequest request) {
        log.info("Recebendo novo pedido | produto={} | quantidade={} | valor={}",
                request.produto(), request.quantidade(), request.valor());

        Order order = Order.newOrder(request.produto(), request.quantidade(), request.valor());

        orderProducer.enviarPedido(order);

        log.info("Pedido criado e enviado ao Kafka | id={}", order.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /**
     * DTO de entrada — separado do modelo Order para não expor campos internos
     * (id, status, timestamp) na API pública.
     */
    public record OrderRequest(String produto, Integer quantidade, BigDecimal valor) {}
}
