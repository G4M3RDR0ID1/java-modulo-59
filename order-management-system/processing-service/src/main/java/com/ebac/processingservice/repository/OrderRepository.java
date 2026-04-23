package com.ebac.processingservice.repository;

import com.ebac.processingservice.model.OrderDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório MongoDB — estende MongoRepository para operações CRUD automáticas.
 *
 * O Spring Data MongoDB gera a implementação em tempo de execução,
 * sem necessidade de SQL ou queries manuais — demonstrando a abstração NoSQL.
 */
@Repository
public interface OrderRepository extends MongoRepository<OrderDocument, String> {
}
