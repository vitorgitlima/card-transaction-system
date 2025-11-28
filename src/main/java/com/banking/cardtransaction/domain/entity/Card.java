package com.banking.cardtransaction.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade que representa um Cartão Bancário no sistema.
 * 
 * IMPORTANTE - Uso de BigDecimal para valores monetários:
 * - NUNCA use double ou float para dinheiro (imprecisão de ponto flutuante)
 * - BigDecimal garante precisão exata
 * - Use setScale para definir casas decimais (ex: 2 para reais)
 * - Use ROUND_HALF_UP para arredondamento bancário
 * 
 * Conceitos importantes:
 * - availableBalance: saldo disponível para uso
 * - authorizedAmount: valor congelado em autorizações pendentes
 * - totalBalance: saldo real = availableBalance + authorizedAmount
 * 
 * Exemplo:
 * - Cliente tem R$ 1000,00 de saldo
 * - Faz compra de R$ 200,00 que é AUTORIZADA
 * - availableBalance = R$ 800,00 (pode gastar)
 * - authorizedAmount = R$ 200,00 (congelado)
 * - totalBalance = R$ 1000,00 (saldo real)
 * 
 * @author Banking System Team
 */
public class Card {
    
    /**
     * Identificador único do cartão (UUID).
     * UUID é preferível a Long para IDs distribuídos.
     */
    private final String id;
    
    /**
     * Número do cartão (ex: "4111111111111111").
     * Em produção, seria criptografado.
     */
    private final String cardNumber;
    
    /**
     * Nome do titular do cartão.
     */
    private final String holderName;
    
    /**
     * CPF do titular (em produção, criptografado).
     */
    private final String holderDocument;
    
    /**
     * Saldo disponível para uso.
     * Este é o valor que o cliente pode efetivamente gastar.
     */
    private BigDecimal availableBalance;
    
    /**
     * Valor total congelado em autorizações pendentes.
     * Soma de todas as autorizações ACTIVE.
     */
    private BigDecimal authorizedAmount;
    
    /**
     * Limite total do cartão.
     */
    private final BigDecimal creditLimit;
    
    /**
     * Indica se o cartão está ativo.
     */
    private boolean active;
    
    /**
     * Data de criação do cartão.
     */
    private final LocalDateTime createdAt;
    
    /**
     * Data da última atualização.
     */
    private LocalDateTime updatedAt;
    
    /**
     * Construtor principal.
     * Note que usamos um padrão imutável onde possível.
     */
    public Card(String cardNumber, String holderName, String holderDocument, BigDecimal creditLimit) {
        this.id = UUID.randomUUID().toString();
        this.cardNumber = Objects.requireNonNull(cardNumber, "Card number cannot be null");
        this.holderName = Objects.requireNonNull(holderName, "Holder name cannot be null");
        this.holderDocument = Objects.requireNonNull(holderDocument, "Holder document cannot be null");
        this.creditLimit = Objects.requireNonNull(creditLimit, "Credit limit cannot be null");
        
        // Inicializa com o limite total disponível
        this.availableBalance = creditLimit;
        this.authorizedAmount = BigDecimal.ZERO;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Calcula o saldo total (disponível + autorizado).
     * 
     * @return saldo total do cartão
     */
    public BigDecimal getTotalBalance() {
        return availableBalance.add(authorizedAmount);
    }
    
    /**
     * Verifica se há saldo disponível suficiente.
     * 
     * @param amount valor a verificar
     * @return true se há saldo suficiente
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        return availableBalance.compareTo(amount) >= 0;
    }
    
    /**
     * Reserva um valor (autorização).
     * Reduz o saldo disponível e aumenta o valor autorizado.
     * 
     * IMPORTANTE: Este método implementa a lógica de "congelamento" de saldo.
     * 
     * @param amount valor a reservar
     * @throws IllegalArgumentException se não houver saldo suficiente
     */
    public void authorizeAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        if (!hasSufficientBalance(amount)) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        
        // Move o valor do disponível para o autorizado
        this.availableBalance = this.availableBalance.subtract(amount);
        this.authorizedAmount = this.authorizedAmount.add(amount);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Captura um valor previamente autorizado.
     * Remove do valor autorizado (o débito já foi efetivado).
     * 
     * @param amount valor a capturar
     */
    public void captureAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        if (authorizedAmount.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient authorized amount");
        }
        
        // Simplesmente remove do autorizado
        // O débito já está refletido (o saldo disponível já foi reduzido na autorização)
        this.authorizedAmount = this.authorizedAmount.subtract(amount);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Libera uma autorização (cancela).
     * Devolve o valor do autorizado para o disponível.
     * 
     * @param amount valor a liberar
     */
    public void releaseAuthorization(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        if (authorizedAmount.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient authorized amount to release");
        }
        
        // Move do autorizado de volta para o disponível
        this.authorizedAmount = this.authorizedAmount.subtract(amount);
        this.availableBalance = this.availableBalance.add(amount);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Estorna um valor (adiciona ao saldo disponível).
     * 
     * @param amount valor a estornar
     */
    public void refundAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        this.availableBalance = this.availableBalance.add(amount);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Debita um valor diretamente (sem autorização prévia).
     * Útil para ajustes ou transações sem autorização.
     * 
     * @param amount valor a debitar
     */
    public void debitAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        if (!hasSufficientBalance(amount)) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        
        this.availableBalance = this.availableBalance.subtract(amount);
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getCardNumber() {
        return cardNumber;
    }
    
    public String getHolderName() {
        return holderName;
    }
    
    public String getHolderDocument() {
        return holderDocument;
    }
    
    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }
    
    public BigDecimal getAuthorizedAmount() {
        return authorizedAmount;
    }
    
    public BigDecimal getCreditLimit() {
        return creditLimit;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return Objects.equals(id, card.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Card{" +
                "id='" + id + '\'' +
                ", cardNumber='****" + cardNumber.substring(cardNumber.length() - 4) + '\'' +
                ", holderName='" + holderName + '\'' +
                ", availableBalance=" + availableBalance +
                ", authorizedAmount=" + authorizedAmount +
                ", totalBalance=" + getTotalBalance() +
                ", active=" + active +
                '}';
    }
}
