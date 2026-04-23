package com.ebac.processingservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Documento MongoDB — armazenado na collection "pedidos".
 *
 * Decisão NoSQL: usamos @Document em vez de @Entity (JPA/SQL).
 * O MongoDB não exige schema fixo, o que permite adicionar novos campos
 * no futuro sem migrações de banco de dados — vantagem chave do NoSQL.
 *
 * O campo `id` é mapeado para o _id do MongoDB (String em vez de ObjectId
 * para manter o UUID gerado pelo order-service).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "pedidos")
public class OrderDocument {

    @Id
    private String id;
    private String produto;
    private Integer quantidade;
    private BigDecimal valor;
    private String status;
    private LocalDateTime timestamp;
    private LocalDateTime processadoEm;
}
