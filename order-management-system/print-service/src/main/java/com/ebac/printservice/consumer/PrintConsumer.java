package com.ebac.printservice.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Consumer Kafka do print-service.
 *
 * Pertence ao group-id "print-group" — independente do "processing-group".
 * Isso demonstra um conceito central de Kafka: múltiplos consumer groups podem
 * consumir o mesmo tópico de forma completamente independente, cada um recebendo
 * todas as mensagens (fan-out). O Kafka age como um barramento de eventos.
 *
 * A simulação de status em memória ilustra como um microsserviço pode ter
 * seu próprio ciclo de vida de processamento sem depender de outros serviços.
 */
@Slf4j
@Component
public class PrintConsumer {

    @KafkaListener(topics = "pedidos", groupId = "print-group")
    public void imprimirPedido(OrderMessage order) {
        imprimirDetalhes(order);
        simularTransicaoDeStatus(order.getId());
    }

    private void imprimirDetalhes(OrderMessage order) {
        log.info("""
                ╔══════════════════════════════════════════╗
                ║           NOVO PEDIDO RECEBIDO           ║
                ╠══════════════════════════════════════════╣
                ║  ID:         {}
                ║  Produto:    {}
                ║  Quantidade: {}
                ║  Valor:      R$ {}
                ║  Status:     {}
                ║  Timestamp:  {}
                ╚══════════════════════════════════════════╝""",
                order.getId(), order.getProduto(), order.getQuantidade(),
                order.getValor(), order.getStatus(), order.getTimestamp());
    }

    /**
     * Simula as transições de status em memória.
     * Em produção, isso seria persistido e propagado via eventos adicionais.
     */
    private void simularTransicaoDeStatus(String orderId) {
        log.info("[{}] Status: RECEBIDO", orderId);

        try {
            Thread.sleep(500);
            log.info("[{}] Status: PROCESSANDO", orderId);

            Thread.sleep(1000);
            log.info("[{}] Status: CONCLUÍDO", orderId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[{}] Simulação de status interrompida", orderId);
        }
    }

    /**
     * DTO local para deserialização — desacoplado do modelo do order-service.
     * Em microsserviços, cada serviço define seu próprio modelo de dados
     * em vez de compartilhar classes via dependência (evita acoplamento).
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderMessage {
        private String id;
        private String produto;
        private Integer quantidade;
        private BigDecimal valor;
        private String status;
        private LocalDateTime timestamp;
    }
}
