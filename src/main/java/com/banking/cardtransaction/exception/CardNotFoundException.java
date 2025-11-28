package com.banking.cardtransaction.exception;

/**
 * Exceção lançada quando um cartão não é encontrado.
 */
public class CardNotFoundException extends RuntimeException {
    public CardNotFoundException(String message) {
        super(message);
    }
    
    public CardNotFoundException(String cardNumber, boolean byNumber) {
        super("Card not found: " + cardNumber);
    }
}
