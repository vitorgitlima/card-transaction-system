package com.banking.cardtransaction.domain.enums;

/**
 * Enum que representa os possíveis status de uma transação no sistema bancário.
 * 
 * Fluxo típico de uma transação:
 * 1. PENDING -> transação criada, aguardando processamento
 * 2. AUTHORIZED -> autorização aprovada, valor congelado
 * 3. CAPTURED -> transação efetivada, débito realizado
 * 4. REFUNDED -> estorno realizado
 * 5. CANCELLED -> transação cancelada antes da captura
 * 6. DECLINED -> transação negada (ex: saldo insuficiente)
 * 
 * @author Banking System Team
 */
public enum TransactionStatus {
    /**
     * Transação criada, aguardando processamento.
     * Estado inicial de qualquer transação.
     */
    PENDING("Pendente", "Aguardando processamento"),
    
    /**
     * Autorização aprovada com sucesso.
     * O valor foi "congelado" mas ainda não debitado.
     */
    AUTHORIZED("Autorizado", "Valor reservado, aguardando captura"),
    
    /**
     * Transação efetivamente capturada.
     * O débito foi realizado na conta do cliente.
     */
    CAPTURED("Capturado", "Transação efetivada"),
    
    /**
     * Transação estornada.
     * O valor foi devolvido ao cliente.
     */
    REFUNDED("Estornado", "Valor devolvido ao cliente"),
    
    /**
     * Transação cancelada antes da captura.
     * O valor congelado foi liberado.
     */
    CANCELLED("Cancelado", "Autorização cancelada"),
    
    /**
     * Transação negada.
     * Pode ser por saldo insuficiente, cartão bloqueado, etc.
     */
    DECLINED("Negado", "Transação recusada");
    
    private final String displayName;
    private final String description;
    
    TransactionStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Verifica se a transação está em um estado final (não pode mais mudar).
     */
    public boolean isFinalState() {
        return this == CAPTURED || this == REFUNDED || this == CANCELLED || this == DECLINED;
    }
    
    /**
     * Verifica se a transação pode ser capturada.
     */
    public boolean canBeCaptured() {
        return this == AUTHORIZED;
    }
    
    /**
     * Verifica se a transação pode ser estornada.
     */
    public boolean canBeRefunded() {
        return this == CAPTURED;
    }
}
