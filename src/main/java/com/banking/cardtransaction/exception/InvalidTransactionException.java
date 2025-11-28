package com.banking.cardtransaction.exception;

/**
 * Exceção lançada quando uma transação é inválida.
 */
public class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(String message) {
        super(message);
    }
}
