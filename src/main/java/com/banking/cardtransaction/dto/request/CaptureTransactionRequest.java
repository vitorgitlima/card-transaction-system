package com.banking.cardtransaction.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO para requisição de captura de transação.
 * 
 * A captura é o processo de efetivar uma autorização prévia:
 * - Recebe o ID da autorização
 * - Pode capturar valor total ou parcial
 * - Efetiva o débito na conta
 * 
 * Casos de uso:
 * 
 * 1. Captura total:
 *    - Autorizado: R$ 100,00
 *    - Capturado: R$ 100,00
 * 
 * 2. Captura parcial:
 *    - Hotel autorizou: R$ 500,00 (estimativa)
 *    - Cliente gastou: R$ 300,00
 *    - Captura: R$ 300,00
 *    - Libera: R$ 200,00
 * 
 * @param authorizationId ID da autorização a capturar
 * @param amount valor a capturar (opcional, null = captura total)
 */
public record CaptureTransactionRequest(
        @NotBlank(message = "Authorization ID is required")
        String authorizationId,
        
        BigDecimal amount  // Opcional - se null, captura valor total
) {
    /**
     * Construtor compacto.
     */
    public CaptureTransactionRequest {
        if (authorizationId != null) {
            authorizationId = authorizationId.trim();
        }
        
        if (amount != null) {
            amount = amount.setScale(2, BigDecimal.ROUND_HALF_UP);
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }
        }
    }
}
