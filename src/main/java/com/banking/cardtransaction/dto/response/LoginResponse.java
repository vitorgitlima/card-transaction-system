package com.banking.cardtransaction.dto.response;

/**
 * DTO para resposta de login.
 * 
 * Contém o token JWT que será usado nas requisições subsequentes.
 * 
 * @param token JWT token
 * @param type tipo do token (sempre "Bearer")
 * @param username nome do usuário autenticado
 * @param expiresIn tempo de expiração em millisegundos
 */
public record LoginResponse(
        String token,
        String type,
        String username,
        Long expiresIn
) {
    /**
     * Construtor simplificado.
     */
    public LoginResponse(String token, String username, Long expiresIn) {
        this(token, "Bearer", username, expiresIn);
    }
}
