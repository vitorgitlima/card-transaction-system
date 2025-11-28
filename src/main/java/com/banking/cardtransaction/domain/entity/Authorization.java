package com.banking.cardtransaction.domain.entity;

import com.banking.cardtransaction.domain.enums.AuthorizationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade que representa uma Autorização de Transação.
 * 
 * Conceito de Autorização no mundo de cartões:
 * 1. Cliente passa o cartão na maquininha
 * 2. Sistema cria uma AUTORIZAÇÃO (congela o valor)
 * 3. Merchant pode CAPTURAR depois (efetiva o débito)
 * 4. Ou pode CANCELAR (libera o valor congelado)
 * 
 * Por que autorização separada da captura?
 * - Hotéis: autorizam valor estimado, capturam valor real no checkout
 * - Postos de gasolina: autorizam R$ 200, capturam valor real abastecido
 * - Permite ajuste do valor entre autorização e captura
 * 
 * Analogia com HashMap:
 * As autorizações são armazenadas em um HashMap onde:
 * - CHAVE (Key): authorizationId (String/UUID)
 * - VALOR (Value): objeto Authorization
 * 
 * Isso permite:
 * - Busca O(1) por ID: authorizations.get(authId)
 * - Verificação rápida de existência: authorizations.containsKey(authId)
 * - Atualização eficiente: authorizations.put(authId, updatedAuth)
 * 
 * @author Banking System Team
 */
public class Authorization {
    
    /**
     * ID único da autorização.
     * Este será a CHAVE no HashMap de autorizações.
     */
    private final String authorizationId;
    
    /**
     * ID do cartão associado.
     */
    private final String cardId;
    
    /**
     * Número do cartão (para referência rápida).
     */
    private final String cardNumber;
    
    /**
     * Valor autorizado (congelado).
     * IMPORTANTE: Use BigDecimal para valores monetários!
     */
    private final BigDecimal amount;
    
    /**
     * Valor que foi efetivamente capturado.
     * Pode ser menor ou igual ao valor autorizado.
     */
    private BigDecimal capturedAmount;
    
    /**
     * Descrição da transação.
     */
    private final String description;
    
    /**
     * Nome do merchant/estabelecimento.
     */
    private final String merchantName;
    
    /**
     * Status atual da autorização.
     */
    private AuthorizationStatus status;
    
    /**
     * Código de autorização (como NSU).
     * Gerado pelo sistema para identificação externa.
     */
    private final String authorizationCode;
    
    /**
     * Data/hora de criação da autorização.
     */
    private final LocalDateTime createdAt;
    
    /**
     * Data/hora de captura (se já foi capturada).
     */
    private LocalDateTime capturedAt;
    
    /**
     * Data/hora de expiração.
     * Tipicamente 7-30 dias após criação.
     */
    private final LocalDateTime expiresAt;
    
    /**
     * Construtor principal.
     */
    public Authorization(String cardId, String cardNumber, BigDecimal amount, 
                        String description, String merchantName) {
        this.authorizationId = UUID.randomUUID().toString();
        this.cardId = Objects.requireNonNull(cardId, "Card ID cannot be null");
        this.cardNumber = Objects.requireNonNull(cardNumber, "Card number cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.description = description;
        this.merchantName = merchantName;
        
        this.capturedAmount = BigDecimal.ZERO;
        this.status = AuthorizationStatus.ACTIVE;
        this.authorizationCode = generateAuthorizationCode();
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusDays(30); // 30 dias para expirar
    }
    
    /**
     * Gera um código de autorização único.
     * Similar ao NSU (Número Sequencial Único) em sistemas reais.
     * 
     * @return código de autorização de 12 dígitos
     */
    private String generateAuthorizationCode() {
        // Em produção, isso seria um código sequencial ou algorítmico
        return String.format("%012d", System.currentTimeMillis() % 1000000000000L);
    }
    
    /**
     * Captura a autorização (total ou parcial).
     * 
     * Conceito importante:
     * - Captura TOTAL: captura o valor total autorizado
     * - Captura PARCIAL: captura valor menor (ex: hotel autorizou R$ 500, gastou R$ 300)
     * 
     * @param amountToCapture valor a capturar
     * @throws IllegalStateException se não puder ser capturada
     * @throws IllegalArgumentException se o valor for inválido
     */
    public void capture(BigDecimal amountToCapture) {
        if (!status.canBeCaptured()) {
            throw new IllegalStateException(
                "Cannot capture authorization in status: " + status
            );
        }
        
        if (amountToCapture.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Capture amount must be positive");
        }
        
        if (amountToCapture.compareTo(amount) > 0) {
            throw new IllegalArgumentException(
                "Capture amount cannot exceed authorized amount"
            );
        }
        
        this.capturedAmount = amountToCapture;
        this.status = AuthorizationStatus.CAPTURED;
        this.capturedAt = LocalDateTime.now();
    }
    
    /**
     * Libera/cancela a autorização.
     * Usado quando a compra é cancelada antes da captura.
     */
    public void release() {
        if (status.isFinalState()) {
            throw new IllegalStateException(
                "Cannot release authorization in final state: " + status
            );
        }
        
        this.status = AuthorizationStatus.RELEASED;
    }
    
    /**
     * Marca como expirada.
     */
    public void markAsExpired() {
        if (status == AuthorizationStatus.ACTIVE) {
            this.status = AuthorizationStatus.EXPIRED;
        }
    }
    
    /**
     * Verifica se a autorização está expirada.
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Calcula o valor não capturado (diferença entre autorizado e capturado).
     * Este valor precisa ser liberado de volta ao saldo disponível.
     */
    public BigDecimal getUncapturedAmount() {
        return amount.subtract(capturedAmount);
    }
    
    // Getters
    public String getAuthorizationId() {
        return authorizationId;
    }
    
    public String getCardId() {
        return cardId;
    }
    
    public String getCardNumber() {
        return cardNumber;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public BigDecimal getCapturedAmount() {
        return capturedAmount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getMerchantName() {
        return merchantName;
    }
    
    public AuthorizationStatus getStatus() {
        return status;
    }
    
    public String getAuthorizationCode() {
        return authorizationCode;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getCapturedAt() {
        return capturedAt;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Authorization that = (Authorization) o;
        return Objects.equals(authorizationId, that.authorizationId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(authorizationId);
    }
    
    @Override
    public String toString() {
        return "Authorization{" +
                "authorizationId='" + authorizationId + '\'' +
                ", cardNumber='****" + cardNumber.substring(cardNumber.length() - 4) + '\'' +
                ", amount=" + amount +
                ", capturedAmount=" + capturedAmount +
                ", status=" + status +
                ", authorizationCode='" + authorizationCode + '\'' +
                ", merchantName='" + merchantName + '\'' +
                '}';
    }
}
