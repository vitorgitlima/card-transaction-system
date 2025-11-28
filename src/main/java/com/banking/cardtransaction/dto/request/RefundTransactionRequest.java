package com.banking.cardtransaction.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

/**
 * DTO para requisição de estorno de transação.
 * 
 * Estorno = devolução do valor ao cliente
 * 
 * Casos de uso:
 * - Cliente devolveu produto
 * - Cobrança indevida
 * - Erro no valor cobrado
 * 
 * Tipos de estorno:
 * 
 * 1. Estorno total:
 *    - Transação original: R$ 100,00
 *    - Estorno: R$ 100,00
 * 
 * 2. Estorno parcial:
 *    - Transação original: R$ 100,00
 *    - Estorno: R$ 30,00 (devolveu apenas 1 item)
 * 
 * @param transactionId ID da transação a estornar
 * @param amount valor a estornar (opcional, null = estorno total)
 * @param reason motivo do estorno
 */
public record RefundTransactionRequest(
        @NotBlank(message = "Transaction ID is required")
        String transactionId,
        
        BigDecimal amount,  // Opcional - se null, estorna valor total
        
        String reason
) {
    /**
     * Construtor compacto.
     */
    public RefundTransactionRequest {
        if (transactionId != null) {
            transactionId = transactionId.trim();
        }
        
        if (amount != null) {
            amount = amount.setScale(2, BigDecimal.ROUND_HALF_UP);
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Refund amount must be greater than zero");
            }
        }
        
        if (reason != null) {
            reason = reason.trim();
        }
    }
}
