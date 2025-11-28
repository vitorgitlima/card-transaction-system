# 🏦 Card Transaction System - Sistema Bancário Completo

Sistema bancário de cartões e transações desenvolvido com Spring Boot, JWT e Kafka.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Arquitetura](#arquitetura)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Como Rodar](#como-rodar)
- [Endpoints da API](#endpoints-da-api)
- [Exemplos de Uso](#exemplos-de-uso)
- [Fundamentos de HashMap](#fundamentos-de-hashmap)
- [Estrutura do Projeto](#estrutura-do-projeto)

## 🎯 Sobre o Projeto

Este é um projeto didático completo que demonstra:

- ✅ **Autenticação JWT** com Spring Security
- ✅ **Processamento de transações bancárias** com autorização, captura e estorno
- ✅ **Arquitetura orientada a eventos** com Apache Kafka
- ✅ **Clean Architecture** com separação em camadas
- ✅ **Uso correto de BigDecimal** para valores monetários
- ✅ **HashMaps e estruturas de dados** eficientes
- ✅ **Records do Java 17** para DTOs imutáveis
- ✅ **Testes** unitários e de integração

## 🏗️ Arquitetura

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │ HTTP/REST
       ▼
┌─────────────────────────────────┐
│        Controllers              │
│  - AuthController               │
│  - TransactionController        │
└────────┬────────────────────────┘
         │
         ▼
┌─────────────────────────────────┐
│          Services               │
│  - CardService                  │
│  - AuthorizationService         │
│  - TransactionService           │
│  - LedgerService                │
└────┬────────────────────┬───────┘
     │                    │
     ▼                    ▼
┌─────────────┐    ┌─────────────┐
│ Repository  │    │ EventPublish│
│ (HashMap)   │    │   (Kafka)   │
└─────────────┘    └──────┬──────┘
                          │
                          ▼
                   ┌─────────────┐
                   │   Consumers │
                   └─────────────┘
```

## 🛠️ Tecnologias

- **Java 17+** - Records, Text Blocks, Pattern Matching
- **Spring Boot 3.2.0** - Framework principal
- **Spring Security** - Autenticação e autorização
- **JWT (JSON Web Token)** - Tokens de autenticação
- **Apache Kafka** - Mensageria e eventos
- **Maven** - Gerenciamento de dependências
- **JUnit 5** - Testes unitários
- **MockMvc** - Testes de controllers

## 📦 Pré-requisitos

- Java 17 ou superior
- Maven 3.6+
- Docker e Docker Compose (para Kafka)

## 🚀 Como Rodar

### 1. Clone o repositório

```bash
git clone <repository-url>
cd card-transaction-system
```

### 2. Suba o Kafka com Docker Compose

```bash
docker-compose up -d
```

Isso iniciará:
- Zookeeper na porta 2181
- Kafka na porta 9092
- Kafka UI na porta 8090 (acesse http://localhost:8090)

### 3. Compile o projeto

```bash
mvn clean install
```

### 4. Execute a aplicação

```bash
mvn spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080/api`

## 🔐 Endpoints da API

### Autenticação

#### POST /api/auth/login

Autentica um usuário e retorna um token JWT.

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "expiresIn": 86400000
}
```

**Usuários disponíveis:**
- admin / admin123
- user / user123

### Transações

#### POST /api/transactions/authorize

Autoriza uma transação (congela o valor).

**Headers:**
```
Authorization: Bearer {token}
```

**Request:**
```json
{
  "cardNumber": "4111111111111111",
  "amount": 150.00,
  "description": "Compra na Magazine Luiza",
  "merchantName": "Magazine Luiza",
  "merchantCategory": "RETAIL"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Transaction authorized successfully",
  "transactionId": "uuid-transaction",
  "authorizationId": "uuid-authorization",
  "authorizationCode": "123456789012",
  "status": "AUTHORIZED",
  "amount": 150.00,
  "cardNumber": "************1111",
  "timestamp": "2024-01-15T10:30:00"
}
```

#### POST /api/transactions/capture

Captura uma autorização (efetiva o débito).

**Request:**
```json
{
  "authorizationId": "uuid-authorization",
  "amount": 150.00
}
```

#### POST /api/transactions/refund

Estorna uma transação.

**Request:**
```json
{
  "transactionId": "uuid-transaction",
  "amount": 150.00,
  "reason": "Produto com defeito"
}
```

#### GET /api/transactions/balance/{cardNumber}

Consulta o saldo de um cartão.

**Response:**
```json
{
  "cardNumber": "************1111",
  "availableBalance": 4850.00,
  "authorizedAmount": 150.00,
  "totalBalance": 5000.00,
  "creditLimit": 5000.00,
  "timestamp": "2024-01-15T10:30:00"
}
```

## 💡 Exemplos de Uso

### Fluxo completo de uma compra

```bash
# 1. Fazer login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Salve o token retornado

# 2. Autorizar compra
curl -X POST http://localhost:8080/api/transactions/authorize \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "4111111111111111",
    "amount": 150.00,
    "description": "Compra teste",
    "merchantName": "Loja ABC"
  }'

# Salve o authorizationId retornado

# 3. Capturar a transação
curl -X POST http://localhost:8080/api/transactions/capture \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "authorizationId": "{authorizationId}",
    "amount": 150.00
  }'

# 4. Consultar saldo
curl http://localhost:8080/api/transactions/balance/4111111111111111 \
  -H "Authorization: Bearer {token}"
```

## 🗺️ Fundamentos de HashMap

### O que é um HashMap?

HashMap é uma estrutura de dados que armazena pares **CHAVE-VALOR**:

```
┌────────────────────────────────────┐
│          HashMap                   │
├────────────┬───────────────────────┤
│   Chave    │        Valor          │
├────────────┼───────────────────────┤
│ "4111..."  │ Card{saldo: 5000}     │
│ "5555..."  │ Card{saldo: 10000}    │
│ "uuid-1"   │ Transaction{...}      │
└────────────┴───────────────────────┘
```

### Por que HashMap neste projeto?

**1. Busca rápida O(1)**
```java
// Sem HashMap: O(n) - percorre lista inteira
for (Card card : cards) {
    if (card.getCardNumber().equals(cardNumber)) {
        return card;  // Pode demorar muito!
    }
}

// Com HashMap: O(1) - acesso direto
Card card = cardsByNumber.get(cardNumber);  // Instantâneo!
```

**2. Operações eficientes**
- `get(key)` - busca: O(1)
- `put(key, value)` - inserção: O(1)
- `remove(key)` - remoção: O(1)
- `containsKey(key)` - verifica existência: O(1)

### Como funciona internamente?

```
1. Hash Function:
   cardNumber "4111..." → hash() → 12345

2. Bucket Selection:
   hash 12345 → bucket[5]

3. Storage:
   bucket[5] → [Card object]

4. Retrieval:
   get("4111...") → hash() → 12345 → bucket[5] → Card
```

### Estruturas usadas neste projeto

```java
// Cartões por número (busca rápida)
Map<String, Card> cardsByNumber = new ConcurrentHashMap<>();

// Transações por ID
Map<String, Transaction> transactions = new ConcurrentHashMap<>();

// Autorizações por ID
Map<String, Authorization> authorizations = new ConcurrentHashMap<>();

// Ledger (lista sequencial - mantém ordem)
List<LedgerEntry> ledgerEntries = Collections.synchronizedList(new ArrayList<>());
```

### Por que ConcurrentHashMap?

```java
// HashMap normal - NÃO thread-safe
Map<String, Card> cards = new HashMap<>();
// ❌ Múltiplas threads podem causar corrução de dados

// ConcurrentHashMap - thread-safe
Map<String, Card> cards = new ConcurrentHashMap<>();
// ✅ Múltiplas threads podem acessar simultaneamente
```

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/banking/cardtransaction/
│   │   ├── config/              # Configurações
│   │   │   ├── SecurityConfig.java
│   │   │   ├── KafkaProducerConfig.java
│   │   │   └── KafkaConsumerConfig.java
│   │   ├── security/            # Segurança e JWT
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── JwtTokenUtil.java
│   │   │   └── UserDetailsServiceImpl.java
│   │   ├── controller/          # Controllers REST
│   │   │   ├── AuthController.java
│   │   │   └── TransactionController.java
│   │   ├── dto/                 # DTOs (Records)
│   │   │   ├── request/
│   │   │   └── response/
│   │   ├── domain/              # Entidades do domínio
│   │   │   ├── entity/
│   │   │   │   ├── Card.java
│   │   │   │   ├── Transaction.java
│   │   │   │   ├── Authorization.java
│   │   │   │   └── LedgerEntry.java
│   │   │   └── enums/
│   │   ├── service/             # Lógica de negócio
│   │   │   ├── CardService.java
│   │   │   ├── AuthorizationService.java
│   │   │   ├── TransactionService.java
│   │   │   └── LedgerService.java
│   │   ├── event/               # Eventos Kafka
│   │   │   ├── publisher/
│   │   │   └── consumer/
│   │   ├── exception/           # Exceções customizadas
│   │   └── repository/          # Repositório in-memory
│   └── resources/
│       └── application.yml
└── test/                        # Testes
```

## 🧪 Executar Testes

```bash
mvn test
```

## 📊 Monitoramento

- **Kafka UI**: http://localhost:8090
- **Application Health**: http://localhost:8080/api/actuator/health (se habilitado)

## 📚 Conceitos Aprendidos

### 1. BigDecimal para Valores Monetários

```java
// ❌ NUNCA faça isso
double saldo = 100.00;
double compra = 0.10;
double resultado = saldo - compra;  // 99.89999999999999

// ✅ Use BigDecimal
BigDecimal saldo = new BigDecimal("100.00");
BigDecimal compra = new BigDecimal("0.10");
BigDecimal resultado = saldo.subtract(compra);  // 99.90
```

### 2. Records (Java 17+)

```java
// Antes: ~30 linhas
public class LoginRequest {
    private String username;
    private String password;
    // getters, setters, equals, hashCode, toString...
}

// Agora: 1 linha
public record LoginRequest(String username, String password) {}
```

### 3. Autorização vs Captura

```
Cliente passa o cartão → AUTORIZAÇÃO (congela R$ 100)
         ↓
   Merchant finaliza → CAPTURA (debita R$ 100)
         ↓
     Cliente devolve → ESTORNO (devolve R$ 100)
```

### 4. Eventos Kafka

```
Autorização criada → Kafka Topic: transaction.authorized
Captura realizada  → Kafka Topic: transaction.captured
Estorno efetivado  → Kafka Topic: transaction.refunded
Saldo atualizado   → Kafka Topic: balance.updated
```

## 🤝 Contribuindo

Este é um projeto didático. Sinta-se à vontade para:
- Adicionar novos recursos
- Melhorar a documentação
- Criar mais casos de teste
- Implementar persistência real (PostgreSQL, MongoDB)

## 📝 Licença

Projeto educacional - Use livremente para aprender!

## 👥 Autores

Banking System Team

---

**Dica**: Este projeto é perfeito para estudar:
- Spring Boot avançado
- JWT e Segurança
- Kafka e Eventos
- Clean Architecture
- Domínio financeiro
- Estruturas de dados (HashMap, ArrayList)
- Java moderno (Records, Text Blocks)
