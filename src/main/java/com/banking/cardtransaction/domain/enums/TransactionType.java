package com.banking.cardtransaction.domain.enums;

/**
 * Enum que representa os tipos de transação no sistema bancário.
 * 
 * Cada tipo de transação tem comportamentos e regras específicas:
 * - PURCHASE: compra normal (débito)
 * - REFUND: estorno (crédito)
 * - WITHDRAWAL: saque
 * - ADJUSTMENT: ajuste manual (pode ser crédito ou débito)
 * 
 * @author Banking System Team
 */
public enum TransactionType {
    /**
     * Compra/Débito - subtrai do saldo
     */
    PURCHASE("Compra", true),
    
    /**
     * Estorno - adiciona ao saldo
     */
    REFUND("Estorno", false),
    
    /**
     * Saque - subtrai do saldo
     */
    WITHDRAWAL("Saque", true),
    
    /**
     * Ajuste - pode ser débito ou crédito dependendo do sinal do valor
     */
    ADJUSTMENT("Ajuste", true);
    
    private final String displayName;
    private final boolean isDebit;
    
    TransactionType(String displayName, boolean isDebit) {
        this.displayName = displayName;
        this.isDebit = isDebit;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Retorna true se a transação é débito (reduz saldo).
     */
    public boolean isDebit() {
        return isDebit;
    }
    
    /**
     * Retorna true se a transação é crédito (aumenta saldo).
     */
    public boolean isCredit() {
        return !isDebit;
    }
}
