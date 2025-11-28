package com.banking.cardtransaction.domain.entity;

import com.banking.cardtransaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade que representa uma entrada no Livro Razão (Ledger).
 * 
 * Conceito de Ledger (Livro Razão):
 * - Registro contábil de TODAS as movimentações
 * - Cada débito ou crédito gera uma entrada
 * - Permite auditoria completa
 * - Saldo pode ser recalculado somando todas as entradas
 * 
 * Diferença entre Transaction e LedgerEntry:
 * - Transaction: visão do cliente (compra, estorno, etc)
 * - LedgerEntry: visão contábil (débito/crédito com saldo atualizado)
 * 
 * Uma Transaction pode gerar múltiplas LedgerEntries:
 * Exemplo de autorização:
 * 1. LedgerEntry: -R$ 100 no saldo disponível
 * 2. LedgerEntry: +R$ 100 no saldo autorizado
 * 
 * Exemplo de captura:
 * 1. LedgerEntry: -R$ 100 no saldo autorizado
 * 
 * Importância do Ledger:
 * - Rastreabilidade completa
 * - Reconciliação bancária
 * - Auditoria e compliance
 * - Detecção de fraudes
 * 
 * Analogia com ArrayList vs HashMap:
 * - O Ledger é como um ArrayList (lista sequencial/cronológica)
 * - Cada entrada tem um índice implícito (ordem de inserção)
 * - Usado para: histórico, cálculo de saldo, auditoria
 * 
 * Enquanto isso:
 * - Transactions são em HashMap (busca rápida por ID)
 * - Cards são em HashMap (busca rápida por número)
 * 
 * @author Banking System Team
 */
public class LedgerEntry {
    
    /**
     * ID único da entrada.
     */
    private final String entryId;
    
    /**
     * ID do cartão.
     */
    private final String cardId;
    
    /**
     * Número do cartão.
     */
    private final String cardNumber;
    
    /**
     * ID da transação relacionada.
     */
    private final String transactionId;
    
    /**
     * ID da autorização relacionada (se houver).
     */
    private final String authorizationId;
    
    /**
     * Tipo de movimento.
     */
    private final TransactionType type;
    
    /**
     * Valor do movimento.
     * - Positivo: crédito (aumenta saldo)
     * - Negativo: débito (reduz saldo)
     */
    private final BigDecimal amount;
    
    /**
     * Saldo APÓS este lançamento.
     * Permite reconstruir o saldo em qualquer ponto no tempo.
     */
    private final BigDecimal balanceAfter;
    
    /**
     * Descrição do lançamento.
     */
    private final String description;
    
    /**
     * Tipo de saldo afetado.
     * - AVAILABLE: saldo disponível
     * - AUTHORIZED: saldo autorizado/congelado
     */
    private final BalanceType balanceType;
    
    /**
     * Data/hora do lançamento.
     */
    private final LocalDateTime timestamp;
    
    /**
     * Enum para tipo de saldo.
     */
    public enum BalanceType {
        AVAILABLE("Disponível"),
        AUTHORIZED("Autorizado");
        
        private final String displayName;
        
        BalanceType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Construtor completo.
     */
    public LedgerEntry(String cardId, String cardNumber, String transactionId,
                      String authorizationId, TransactionType type, BigDecimal amount,
                      BigDecimal balanceAfter, String description, BalanceType balanceType) {
        this.entryId = UUID.randomUUID().toString();
        this.cardId = Objects.requireNonNull(cardId, "Card ID cannot be null");
        this.cardNumber = Objects.requireNonNull(cardNumber, "Card number cannot be null");
        this.transactionId = transactionId;
        this.authorizationId = authorizationId;
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.balanceAfter = Objects.requireNonNull(balanceAfter, "Balance after cannot be null");
        this.description = description;
        this.balanceType = Objects.requireNonNull(balanceType, "Balance type cannot be null");
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Construtor simplificado (sem autorização).
     */
    public LedgerEntry(String cardId, String cardNumber, String transactionId,
                      TransactionType type, BigDecimal amount, BigDecimal balanceAfter,
                      String description, BalanceType balanceType) {
        this(cardId, cardNumber, transactionId, null, type, amount, 
             balanceAfter, description, balanceType);
    }
    
    /**
     * Verifica se é um lançamento de débito.
     */
    public boolean isDebit() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }
    
    /**
     * Verifica se é um lançamento de crédito.
     */
    public boolean isCredit() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Retorna o valor absoluto do movimento.
     */
    public BigDecimal getAbsoluteAmount() {
        return amount.abs();
    }
    
    // Getters
    public String getEntryId() {
        return entryId;
    }
    
    public String getCardId() {
        return cardId;
    }
    
    public String getCardNumber() {
        return cardNumber;
    }
    
    public String getTransactionId() {
        return transactionId;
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
    
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
    
    public String getDescription() {
        return description;
    }
    
    public BalanceType getBalanceType() {
        return balanceType;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LedgerEntry that = (LedgerEntry) o;
        return Objects.equals(entryId, that.entryId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(entryId);
    }
    
    @Override
    public String toString() {
        return "LedgerEntry{" +
                "entryId='" + entryId + '\'' +
                ", cardNumber='****" + cardNumber.substring(cardNumber.length() - 4) + '\'' +
                ", type=" + type +
                ", amount=" + amount +
                ", balanceAfter=" + balanceAfter +
                ", balanceType=" + balanceType +
                ", timestamp=" + timestamp +
                '}';
    }
}
