package com.banking.cardtransaction.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO (Data Transfer Object) para requisição de login.
 * 
 * Por que usar Records (Java 17+)?
 * - Imutável por padrão (todos os campos são final)
 * - Gera automaticamente: constructor, getters, equals, hashCode, toString
 * - Código mais limpo e conciso
 * - Semântica clara: "Este é um dado, não uma entidade com comportamento"
 * 
 * Comparação:
 * 
 * ANTES (classe tradicional): ~30 linhas
 * public class LoginRequest {
 *     private String username;
 *     private String password;
 *     // constructor, getters, setters, equals, hashCode, toString...
 * }
 * 
 * AGORA (record): 2 linhas
 * public record LoginRequest(String username, String password) {}
 * 
 * @param username nome de usuário
 * @param password senha
 */
public record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,
        
        @NotBlank(message = "Password is required")
        String password
) {
    /**
     * Construtor compacto (compact constructor).
     * Valida os dados antes de criar o record.
     */
    public LoginRequest {
        if (username != null) {
            username = username.trim();
        }
        if (password != null) {
            password = password.trim();
        }
    }
}
