package com.ebac.orderservice.producer;

import com.ebac.orderservice.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Producer Kafka — publica mensagens no tópico "pedidos".
 *
 * Decisão arquitetural: usamos o `id` do pedido como chave da mensagem Kafka.
 * Isso garante que pedidos do mesmo ID sempre vão para a mesma partição
 * (ordenação por pedido), enquanto diferentes IDs são distribuídos entre partições.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProducer {

    private final KafkaTemplate<String, Order> kafkaTemplate;

    @Value("${kafka.topic.pedidos}")
    private String topicoPedidos;

    public void enviarPedido(Order order) {
        CompletableFuture<SendResult<String, Order>> future =
                kafkaTemplate.send(topicoPedidos, order.getId(), order);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Pedido publicado no Kafka | id={} | partição={} | offset={}",
                        order.getId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Falha ao publicar pedido no Kafka | id={} | erro={}",
                        order.getId(), ex.getMessage());
            }
        });
    }
}
