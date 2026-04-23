# Order Management System — Microsserviços com Kafka e MongoDB

Sistema de gerenciamento de pedidos demonstrando arquitetura de microsserviços
com comunicação assíncrona via Apache Kafka e persistência NoSQL com MongoDB.

## Arquitetura

```
Usuário → order-service (8080) → Kafka "pedidos"
                                       ├→ print-service (8082)    → Console formatado + simulação de status
                                       └→ processing-service (8081) → MongoDB (pedidos-db)
```

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker e Docker Compose

---

## 1. Subindo a infraestrutura (Kafka + MongoDB)

```bash
# Na raiz do projeto (onde está o docker-compose.yml)
cd order-management-system

docker-compose up -d
```

Aguarde ~20 segundos para o Kafka inicializar completamente.

Verificar se os containers estão rodando:

```bash
docker-compose ps
```

Resultado esperado:
```
NAME          STATUS
zookeeper     Up
kafka         Up
mongodb       Up
```

---

## 2. Compilando os serviços

Abra **3 terminais separados** e compile cada serviço:

```bash
# Terminal 1 — order-service
cd order-management-system/order-service
mvn clean package -DskipTests

# Terminal 2 — processing-service
cd order-management-system/processing-service
mvn clean package -DskipTests

# Terminal 3 — print-service
cd order-management-system/print-service
mvn clean package -DskipTests
```

---

## 3. Iniciando os microsserviços

Em cada terminal, execute o respectivo serviço:

```bash
# Terminal 1
cd order-management-system/order-service
mvn spring-boot:run

# Terminal 2
cd order-management-system/processing-service
mvn spring-boot:run

# Terminal 3
cd order-management-system/print-service
mvn spring-boot:run
```

---

## 4. Testando com curl

### Criando um pedido (POST /orders)

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "produto": "Notebook Dell XPS 15",
    "quantidade": 2,
    "valor": 8999.90
  }'
```

### Exemplo de payload

```json
{
  "produto": "Notebook Dell XPS 15",
  "quantidade": 2,
  "valor": 8999.90
}
```

### Resposta esperada (HTTP 201 Created)

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "produto": "Notebook Dell XPS 15",
  "quantidade": 2,
  "valor": 8999.90,
  "status": "RECEBIDO",
  "timestamp": "2024-01-15T10:30:00"
}
```

### Testando com Postman

1. Método: `POST`
2. URL: `http://localhost:8080/orders`
3. Body → raw → JSON:
```json
{
  "produto": "Mouse Logitech MX Master 3",
  "quantidade": 1,
  "valor": 499.90
}
```

---

## 5. Verificando os logs

### print-service (Terminal 3)
Você verá o pedido formatado e a simulação de status:

```
╔══════════════════════════════════════════╗
║           NOVO PEDIDO RECEBIDO           ║
╠══════════════════════════════════════════╣
║  ID:         550e8400-...
║  Produto:    Notebook Dell XPS 15
║  Quantidade: 2
║  Valor:      R$ 8999.90
║  Status:     RECEBIDO
║  Timestamp:  2024-01-15T10:30:00
╚══════════════════════════════════════════╝
[550e8400-...] Status: RECEBIDO
[550e8400-...] Status: PROCESSANDO
[550e8400-...] Status: CONCLUÍDO
```

### processing-service (Terminal 2)
```
Mensagem recebida do Kafka | id=550e8400-... | produto=Notebook Dell XPS 15
Pedido salvo: 550e8400-...
```

---

## 6. Verificando os dados no MongoDB

### Via Docker (MongoDB Shell)

```bash
# Acessar o container do MongoDB
docker exec -it mongodb mongosh

# Selecionar o banco de dados
use pedidos-db

# Listar todos os pedidos
db.pedidos.find().pretty()

# Buscar por produto específico
db.pedidos.find({ produto: "Notebook Dell XPS 15" }).pretty()

# Contar total de pedidos
db.pedidos.countDocuments()

# Ver apenas ids e produtos
db.pedidos.find({}, { id: 1, produto: 1, status: 1 })
```

### Exemplo de documento no MongoDB

```json
{
  "_id": "550e8400-e29b-41d4-a716-446655440000",
  "produto": "Notebook Dell XPS 15",
  "quantidade": 2,
  "valor": 8999.90,
  "status": "RECEBIDO",
  "timestamp": "2024-01-15T10:30:00",
  "processadoEm": "2024-01-15T10:30:01"
}
```

---

## 7. Monitoramento — Spring Boot Actuator

Todos os 3 microsserviços expõem os seguintes endpoints:

### Health Check

```bash
# order-service
curl http://localhost:8080/actuator/health

# processing-service
curl http://localhost:8081/actuator/health

# print-service
curl http://localhost:8082/actuator/health
```

### Métricas

```bash
# Listar todas as métricas disponíveis
curl http://localhost:8080/actuator/metrics

# Métrica específica (ex: memória usada)
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Tempo de resposta HTTP
curl http://localhost:8080/actuator/metrics/http.server.requests
```

### Informações do serviço

```bash
curl http://localhost:8080/actuator/info
```

---

## 8. Parando o ambiente

```bash
# Parar os microsserviços: Ctrl+C em cada terminal

# Parar e remover os containers Docker
cd order-management-system
docker-compose down

# Para também remover os dados persistidos do MongoDB:
docker-compose down -v
```

---

## Conceitos demonstrados

| Conceito | Onde ver |
|---|---|
| **NoSQL / MongoDB** | `processing-service` → `OrderDocument.java`, `OrderRepository.java` |
| **Kafka Producer** | `order-service` → `OrderProducer.java` |
| **Kafka Consumer** | `processing-service` → `OrderConsumer.java` |
| **Kafka Consumer** | `print-service` → `PrintConsumer.java` |
| **Fan-out (múltiplos consumers)** | Ambos consumers lendo o mesmo tópico "pedidos" |
| **Consumer Groups** | `processing-group` e `print-group` independentes |
| **Comunicação assíncrona** | order-service retorna 201 sem esperar o processamento |
| **Microsserviços isolados** | 3 serviços com dependências e portas independentes |
| **Actuator** | `/actuator/health` e `/actuator/metrics` em todos os serviços |
