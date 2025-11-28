package com.banking.cardtransaction.domain.entity;

import com.banking.cardtransaction.domain.enums.TransactionStatus;
import com.banking.cardtransaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade que representa uma Transação no sistema bancário.
 * 
 * Uma transação é o registro completo de uma operação financeira,
 * diferente de uma Autorização que é apenas uma reserva de valor.
 * 
 * Relação entre Authorization e Transaction:
 * - Authorization: "congela" o valor, é temporária
 * - Transaction: registra a operação efetiva, é permanente
 * - Uma Authorization pode gerar uma ou mais Transactions (captura + estorno)
 * 
 * Exemplo de fluxo:
 * 1. Authorization criada -> R$ 100 congelados
 * 2. Capture -> Transaction PURCHASE de R$ 100 criada
 * 3. Refund -> Transaction REFUND de R$ 100 criada
 * 
 * @author Banking System Team
 */
public class Transaction {
    
    /**
     * ID único da transação.
     * Será a CHAVE no HashMap de transações.
     */
    private final String transactionId;
    
    /**
     * ID do cartão.
     */
    private final String cardId;
    
    /**
     * Número do cartão.
     */
    private final String cardNumber;
    
    /**
     * ID da autorização relacionada (se houver).
     * Null para transações diretas sem autorização prévia.
     */
    private final String authorizationId;
    
    /**
     * Tipo da transação (PURCHASE, REFUND, etc).
     */
    private final TransactionType type;
    
    /**
     * Valor da transação.
     * SEMPRE positivo - o sinal é determinado pelo tipo.
     */
    private final BigDecimal amount;
    
    /**
     * Status da transação.
     */
    private TransactionStatus status;
    
    /**
     * Descrição/histórico da transação.
     */
    private final String description;
    
    /**
     * Nome do estabelecimento.
     */
    private final String merchantName;
    
    /**
     * Categoria do merchant (opcional).
     */
    private final String merchantCategory;
    
    /**
     * ID da transação original (para estornos).
     * Permite rastrear qual transação está sendo estornada.
     */
    private final String originalTransactionId;
    
    /**
     * Data/hora de criação.
     */
    private final LocalDateTime createdAt;
    
    /**
     * Data/hora de processamento.
     */
    private LocalDateTime processedAt;
    
    /**
     * Mensagem de erro (se a transação foi negada).
     */
    private String errorMessage;
    
    /**
     * Construtor para transação com autorização prévia.
     */
    public Transaction(String cardId, String cardNumber, String authorizationId,
                      TransactionType type, BigDecimal amount, String description,
                      String merchantName, String merchantCategory) {
        this(cardId, cardNumber, authorizationId, type, amount, description,
             merchantName, merchantCategory, null);
    }
    
    /**
     * Construtor completo.
     */
    public Transaction(String cardId, String cardNumber, String authorizationId,
                      TransactionType type, BigDecimal amount, String description,
                      String merchantName, String merchantCategory, 
                      String originalTransactionId) {
        this.transactionId = UUID.randomUUID().toString();
        this.cardId = Objects.requireNonNull(cardId, "Card ID cannot be null");
        this.cardNumber = Objects.requireNonNull(cardNumber, "Card number cannot be null");
        this.authorizationId = authorizationId;
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        this.description = description;
        this.merchantName = merchantName;
        this.merchantCategory = merchantCategory;
        this.originalTransactionId = originalTransactionId;
        this.status = TransactionStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * Marca a transação como processada/capturada.
     */
    public void markAsCaptured() {
        if (status.isFinalState()) {
            throw new IllegalStateException(
                "Cannot capture transaction in final state: " + status
            );
        }
        
        this.status = TransactionStatus.CAPTURED;
        this.processedAt = LocalDateTime.now();
    }
    
    /**
     * Marca a transação como autorizada.
     */
    public void markAsAuthorized() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                "Can only authorize pending transactions"
            );
        }
        
        this.status = TransactionStatus.AUTHORIZED;
        this.processedAt = LocalDateTime.now();
    }
    
    /**
     * Marca a transação como negada.
     */
    public void markAsDeclined(String reason) {
        this.status = TransactionStatus.DECLINED;
        this.errorMessage = reason;
        this.processedAt = LocalDateTime.now();
    }
    
    /**
     * Marca a transação como estornada.
     */
    public void markAsRefunded() {
        if (status != TransactionStatus.CAPTURED) {
            throw new IllegalStateException(
                "Can only refund captured transactions"
            );
        }
        
        this.status = TransactionStatus.REFUNDED;
    }
    
    /**
     * Marca a transação como cancelada.
     */
    public void markAsCancelled() {
        if (status.isFinalState()) {
            throw new IllegalStateException(
                "Cannot cancel transaction in final state: " + status
            );
        }
        
        this.status = TransactionStatus.CANCELLED;
        this.processedAt = LocalDateTime.now();
    }
    
    /**
     * Retorna o valor efetivo da transação (com sinal).
     * - Débitos retornam valor negativo
     * - Créditos retornam valor positivo
     */
    public BigDecimal getEffectiveAmount() {
        return type.isDebit() ? amount.negate() : amount;
    }
    
    /**
     * Verifica se é uma transação de estorno.
     */
    public boolean isRefund() {
        return type == TransactionType.REFUND;
    }
    
    /**
     * Verifica se a transação foi bem-sucedida.
     */
    public boolean isSuccessful() {
        return status == TransactionStatus.CAPTURED || 
               status == TransactionStatus.REFUNDED;
    }
    
    // Getters
    public String getTransactionId() {
        return transactionId;
    }
    
    public String getCardId() {
        return cardId;
    }
    
    public String getCardNumber() {
        return cardNumber;
    }
    
    public String getAuthorizationId() {
        return authorizationId;
    }
    
    public TransactionType getType() {
        return type;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public TransactionStatus getStatus() {
        return status;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getMerchantName() {
        return merchantName;
    }
    
    public String getMerchantCategory() {
        return merchantCategory;
    }
    
    public String getOriginalTransactionId() {
        return originalTransactionId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }
    
    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", cardNumber='****" + cardNumber.substring(cardNumber.length() - 4) + '\'' +
                ", type=" + type +
                ", amount=" + amount +
                ", status=" + status +
                ", merchantName='" + merchantName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
