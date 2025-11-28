package com.banking.cardtransaction.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO para requisição de autorização de transação.
 * 
 * Este DTO representa uma solicitação para AUTORIZAR uma compra.
 * A autorização "congela" o valor mas não debita ainda.
 * 
 * Fluxo típico:
 * 1. Cliente passa cartão na máquina
 * 2. Sistema recebe AuthorizeTransactionRequest
 * 3. Valida saldo e cria autorização
 * 4. Retorna código de autorização
 * 5. Posteriormente, merchant captura a transação
 * 
 * @param cardNumber número do cartão
 * @param amount valor a autorizar
 * @param description descrição da compra
 * @param merchantName nome do estabelecimento
 * @param merchantCategory categoria do estabelecimento
 */
public record AuthorizeTransactionRequest(
        @NotBlank(message = "Card number is required")
        String cardNumber,
        
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,
        
        String description,
        
        @NotBlank(message = "Merchant name is required")
        String merchantName,
        
        String merchantCategory
) {
    /**
     * Construtor compacto com validações.
     */
    public AuthorizeTransactionRequest {
        if (cardNumber != null) {
            cardNumber = cardNumber.replaceAll("\\s", ""); // Remove espaços
        }
        
        if (amount != null) {
            // Garante 2 casas decimais (padrão para real)
            amount = amount.setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        
        if (merchantName != null) {
            merchantName = merchantName.trim();
        }
    }
}
