package com.banking.cardtransaction.exception;

/**
 * Exceção lançada quando uma autorização não é encontrada.
 */
public class AuthorizationNotFoundException extends RuntimeException {
    public AuthorizationNotFoundException(String message) {
        super(message);
    }
    
    public AuthorizationNotFoundException(String authorizationId) {
        super("Authorization not found: " + authorizationId);
    }
}
