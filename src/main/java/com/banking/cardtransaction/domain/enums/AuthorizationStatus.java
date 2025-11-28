package com.banking.cardtransaction.domain.enums;

/**
 * Enum que representa o status de uma autorização de transação.
 * 
 * No fluxo de autorização de cartões:
 * 1. Cliente faz uma compra
 * 2. Sistema AUTORIZA a transação (congela o valor)
 * 3. Posteriormente, o merchant CAPTURA a transação (efetiva o débito)
 * 
 * Uma autorização pode ter os seguintes estados:
 * - ACTIVE: ativa, aguardando captura
 * - CAPTURED: já foi capturada
 * - RELEASED: foi liberada/cancelada
 * - EXPIRED: expirou sem ser capturada
 * 
 * @author Banking System Team
 */
public enum AuthorizationStatus {
    /**
     * Autorização ativa, aguardando captura.
     * O valor está "congelado" no saldo do cliente.
     */
    ACTIVE("Ativa", "Aguardando captura"),
    
    /**
     * Autorização foi capturada.
     * O débito foi efetivado.
     */
    CAPTURED("Capturada", "Transação efetivada"),
    
    /**
     * Autorização foi liberada/cancelada.
     * O valor congelado voltou ao saldo disponível.
     */
    RELEASED("Liberada", "Cancelada pelo merchant ou sistema"),
    
    /**
     * Autorização expirou.
     * Tipicamente autorizações expiram em 7-30 dias.
     */
    EXPIRED("Expirada", "Tempo de captura excedido");
    
    private final String displayName;
    private final String description;
    
    AuthorizationStatus(String displayName, String description) {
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
     * Verifica se a autorização pode ser capturada.
     */
    public boolean canBeCaptured() {
        return this == ACTIVE;
    }
    
    /**
     * Verifica se a autorização está em estado final.
     */
    public boolean isFinalState() {
        return this == CAPTURED || this == RELEASED || this == EXPIRED;
    }
}
