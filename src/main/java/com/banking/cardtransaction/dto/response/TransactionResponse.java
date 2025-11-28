package com.banking.cardtransaction.dto.response;

import com.banking.cardtransaction.domain.enums.AuthorizationStatus;
import com.banking.cardtransaction.domain.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para resposta de operações de transação.
 * 
 * Retorna informações sobre:
 * - Autorização
 * - Captura
 * - Estorno
 * 
 * @param success indica se a operação foi bem-sucedida
 * @param message mensagem descritiva
 * @param transactionId ID da transação
 * @param authorizationId ID da autorização
 * @param authorizationCode código de autorização (NSU)
 * @param status status da transação
 * @param authorizationStatus status da autorização
 * @param amount valor da operação
 * @param cardNumber número do cartão (mascarado)
 * @param timestamp data/hora da operação
 */
public record TransactionResponse(
        boolean success,
        String message,
        String transactionId,
        String authorizationId,
        String authorizationCode,
        TransactionStatus status,
        AuthorizationStatus authorizationStatus,
        BigDecimal amount,
        String cardNumber,
        LocalDateTime timestamp
) {
    /**
     * Construtor para resposta de sucesso com autorização.
     */
    public static TransactionResponse successWithAuthorization(
            String transactionId,
            String authorizationId,
            String authorizationCode,
            BigDecimal amount,
            String cardNumber
    ) {
        return new TransactionResponse(
                true,
                "Transaction authorized successfully",
                transactionId,
                authorizationId,
                authorizationCode,
                TransactionStatus.AUTHORIZED,
                AuthorizationStatus.ACTIVE,
                amount,
                maskCardNumber(cardNumber),
                LocalDateTime.now()
        );
    }
    
    /**
     * Construtor para resposta de captura bem-sucedida.
     */
    public static TransactionResponse successWithCapture(
            String transactionId,
            String authorizationId,
            BigDecimal amount,
            String cardNumber
    ) {
        return new TransactionResponse(
                true,
                "Transaction captured successfully",
                transactionId,
                authorizationId,
                null,
                TransactionStatus.CAPTURED,
                AuthorizationStatus.CAPTURED,
                amount,
                maskCardNumber(cardNumber),
                LocalDateTime.now()
        );
    }
    
    /**
     * Construtor para resposta de estorno bem-sucedido.
     */
    public static TransactionResponse successWithRefund(
            String transactionId,
            BigDecimal amount,
            String cardNumber
    ) {
        return new TransactionResponse(
                true,
                "Transaction refunded successfully",
                transactionId,
                null,
                null,
                TransactionStatus.REFUNDED,
                null,
                amount,
                maskCardNumber(cardNumber),
                LocalDateTime.now()
        );
    }
    
    /**
     * Construtor para resposta de erro.
     */
    public static TransactionResponse error(String message, String cardNumber) {
        return new TransactionResponse(
                false,
                message,
                null,
                null,
                null,
                TransactionStatus.DECLINED,
                null,
                null,
                cardNumber != null ? maskCardNumber(cardNumber) : null,
                LocalDateTime.now()
        );
    }
    
    /**
     * Mascara o número do cartão para segurança.
     * Mostra apenas os 4 últimos dígitos.
     * 
     * Exemplo: 4111111111111111 -> ************1111
     */
    private static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        
        int visibleDigits = 4;
        int maskedDigits = cardNumber.length() - visibleDigits;
        
        return "*".repeat(maskedDigits) + cardNumber.substring(maskedDigits);
    }
}
