package com.banking.cardtransaction.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para resposta de consulta de saldo.
 * 
 * Retorna informações detalhadas sobre os saldos do cartão:
 * - Saldo disponível: quanto pode gastar agora
 * - Saldo autorizado: quanto está "congelado"
 * - Saldo total: saldo real da conta
 * - Limite: limite de crédito
 * 
 * @param cardNumber número do cartão (mascarado)
 * @param availableBalance saldo disponível
 * @param authorizedAmount valor em autorizações pendentes
 * @param totalBalance saldo total
 * @param creditLimit limite de crédito
 * @param timestamp momento da consulta
 */
public record BalanceResponse(
        String cardNumber,
        BigDecimal availableBalance,
        BigDecimal authorizedAmount,
        BigDecimal totalBalance,
        BigDecimal creditLimit,
        LocalDateTime timestamp
) {
    /**
     * Construtor que mascara o número do cartão automaticamente.
     */
    public BalanceResponse {
        cardNumber = maskCardNumber(cardNumber);
    }
    
    /**
     * Mascara o número do cartão.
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
