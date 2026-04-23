package com.ebac.processingservice.consumer;

import com.ebac.processingservice.model.OrderDocument;
import com.ebac.processingservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Consumer Kafka do processing-service.
 *
 * Pertence ao group-id "processing-group" — cada mensagem do tópico "pedidos"
 * é consumida por exatamente um membro deste grupo, garantindo que o pedido
 * seja gravado no MongoDB uma única vez (sem duplicidade).
 *
 * Desafio de microsserviços demonstrado aqui: se este serviço estiver fora do ar
 * quando uma mensagem chega, o Kafka a mantém retida. Ao reiniciar, o serviço
 * retoma do último offset confirmado (auto-offset-reset: earliest).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "pedidos", groupId = "processing-group")
    public void consumirPedido(OrderDocument order) {
        log.info("Mensagem recebida do Kafka | id={} | produto={}", order.getId(), order.getProduto());

        // Enriquece o documento com o timestamp de processamento antes de persistir
        order.setProcessadoEm(LocalDateTime.now());

        orderRepository.save(order);

        log.info("Pedido salvo: {}", order.getId());
    }
}
