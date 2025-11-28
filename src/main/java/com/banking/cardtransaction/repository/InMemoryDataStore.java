package com.banking.cardtransaction.repository;

import com.banking.cardtransaction.domain.entity.Authorization;
import com.banking.cardtransaction.domain.entity.Card;
import com.banking.cardtransaction.domain.entity.LedgerEntry;
import com.banking.cardtransaction.domain.entity.Transaction;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repositório em memória para armazenar todas as entidades do sistema.
 * 
 * ═══════════════════════════════════════════════════════════════════════════
 * FUNDAMENTOS DE HASHMAP - ESSENCIAL PARA ENTENDER ESTE CÓDIGO
 * ═══════════════════════════════════════════════════════════════════════════
 * 
 * O que é um HashMap?
 * - Estrutura de dados que armazena pares CHAVE-VALOR
 * - Permite busca, inserção e remoção em tempo O(1) (muito rápido!)
 * - Similar a um dicionário: você procura pela palavra (chave) e encontra a definição (valor)
 * 
 * Conceitos fundamentais:
 * 
 * 1. CHAVE (Key):
 *    - Identificador único para acessar um valor
 *    - Deve implementar equals() e hashCode()
 *    - Não pode haver chaves duplicadas
 *    - Exemplos: String (cardNumber), UUID (transactionId)
 * 
 * 2. VALOR (Value):
 *    - O dado que você quer armazenar
 *    - Pode ser qualquer objeto
 *    - Exemplos: Card, Transaction, Authorization
 * 
 * 3. HASH:
 *    - Função que converte a chave em um número (índice)
 *    - Determina onde o valor será armazenado internamente
 *    - Bom hash = distribuição uniforme = melhor performance
 * 
 * 4. BUCKET:
 *    - "Gaveta" onde os valores são armazenados
 *    - O hash da chave determina qual bucket usar
 *    - Se duas chaves têm o mesmo hash = COLISÃO (resolvida com lista encadeada)
 * 
 * ═══════════════════════════════════════════════════════════════════════════
 * POR QUE HASHMAP NESTE PROJETO?
 * ═══════════════════════════════════════════════════════════════════════════
 * 
 * 1. Busca por número de cartão: O(1)
 *    - Sem HashMap: percorrer lista inteira O(n)
 *    - Com HashMap: acesso direto cardsByNumber.get("4111111111111111")
 * 
 * 2. Busca por ID de transação: O(1)
 *    - Crucial para autorizar, capturar, estornar
 *    - transactions.get(transactionId) é instantâneo
 * 
 * 3. Thread-safety com ConcurrentHashMap:
 *    - Permite múltiplas threads acessarem simultaneamente
 *    - Essencial em aplicações web (múltiplas requisições)
 * 
 * ═══════════════════════════════════════════════════════════════════════════
 * ESTRUTURA DE ARMAZENAMENTO NESTE REPOSITÓRIO
 * ═══════════════════════════════════════════════════════════════════════════
 * 
 * cardsByNumber: Map<String, Card>
 * ├─ Chave: número do cartão (ex: "4111111111111111")
 * └─ Valor: objeto Card completo
 * 
 * cardsById: Map<String, Card>
 * ├─ Chave: ID interno do cartão (UUID)
 * └─ Valor: objeto Card completo
 * 
 * transactions: Map<String, Transaction>
 * ├─ Chave: ID da transação (UUID)
 * └─ Valor: objeto Transaction completo
 * 
 * authorizations: Map<String, Authorization>
 * ├─ Chave: ID da autorização (UUID)
 * └─ Valor: objeto Authorization completo
 * 
 * ledgerEntries: List<LedgerEntry>
 * └─ Lista sequencial (não é Map porque precisa manter ordem cronológica)
 * 
 * ═══════════════════════════════════════════════════════════════════════════
 * 
 * @author Banking System Team
 */
@Repository
public class InMemoryDataStore {
    
    // ═══════════════════════════════════════════════════════════════════════
    // MAPAS DE DADOS - ESTRUTURA PRINCIPAL
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Armazena cartões por número.
     * 
     * Por que ConcurrentHashMap?
     * - Thread-safe: múltiplas requisições podem acessar simultaneamente
     * - Melhor performance que Collections.synchronizedMap
     * - Permite leitura concorrente sem bloqueio
     * 
     * Exemplo de uso:
     * Card card = cardsByNumber.get("4111111111111111");
     * 
     * Complexidade: O(1) para get, put, remove
     */
    private final Map<String, Card> cardsByNumber = new ConcurrentHashMap<>();
    
    /**
     * Armazena cartões por ID interno.
     * Útil quando você tem o ID mas não o número do cartão.
     */
    private final Map<String, Card> cardsById = new ConcurrentHashMap<>();
    
    /**
     * Armazena todas as transações.
     * 
     * Chave: Transaction ID (UUID)
     * Valor: Objeto Transaction
     * 
     * Permite busca rápida: transactions.get(transactionId)
     */
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();
    
    /**
     * Armazena todas as autorizações.
     * 
     * Chave: Authorization ID (UUID)
     * Valor: Objeto Authorization
     * 
     * Crucial para operações de captura e cancelamento.
     */
    private final Map<String, Authorization> authorizations = new ConcurrentHashMap<>();
    
    /**
     * Armazena entradas do livro razão.
     * 
     * Por que List e não Map?
     * - Ledger precisa manter ordem cronológica
     * - Usado para histórico e auditoria
     * - Raramente buscamos por ID, geralmente listamos por cartão
     * 
     * Thread-safe através de Collections.synchronizedList
     */
    private final List<LedgerEntry> ledgerEntries = Collections.synchronizedList(new ArrayList<>());
    
    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS DE CARTÃO
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Salva um cartão no repositório.
     * 
     * IMPORTANTE: Armazenamos em DOIS maps diferentes:
     * 1. Por número do cartão (para busca por número)
     * 2. Por ID interno (para busca por ID)
     * 
     * Isso é um trade-off:
     * - Vantagem: busca rápida por qualquer chave
     * - Desvantagem: usa mais memória
     * 
     * @param card cartão a ser salvo
     */
    public void saveCard(Card card) {
        cardsByNumber.put(card.getCardNumber(), card);
        cardsById.put(card.getId(), card);
    }
    
    /**
     * Busca cartão por número.
     * 
     * Complexidade: O(1) - acesso direto ao HashMap
     * 
     * @param cardNumber número do cartão
     * @return Optional contendo o cartão ou vazio
     */
    public Optional<Card> findCardByNumber(String cardNumber) {
        return Optional.ofNullable(cardsByNumber.get(cardNumber));
    }
    
    /**
     * Busca cartão por ID.
     * 
     * @param cardId ID do cartão
     * @return Optional contendo o cartão ou vazio
     */
    public Optional<Card> findCardById(String cardId) {
        return Optional.ofNullable(cardsById.get(cardId));
    }
    
    /**
     * Retorna todos os cartões.
     * 
     * Note o uso de values():
     * - Map tem três "visões": keySet(), values(), entrySet()
     * - values() retorna apenas os valores (objetos Card)
     * 
     * @return lista de todos os cartões
     */
    public List<Card> findAllCards() {
        return new ArrayList<>(cardsByNumber.values());
    }
    
    /**
     * Verifica se um cartão existe.
     * 
     * containsKey() é O(1) - muito mais rápido que iterar
     * 
     * @param cardNumber número do cartão
     * @return true se existe
     */
    public boolean existsCardByNumber(String cardNumber) {
        return cardsByNumber.containsKey(cardNumber);
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS DE TRANSAÇÃO
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Salva uma transação.
     * 
     * put() sobrescreve se a chave já existir:
     * - Se transactionId não existe: cria nova entrada
     * - Se transactionId existe: atualiza valor
     * 
     * @param transaction transação a ser salva
     */
    public void saveTransaction(Transaction transaction) {
        transactions.put(transaction.getTransactionId(), transaction);
    }
    
    /**
     * Busca transação por ID.
     * 
     * @param transactionId ID da transação
     * @return Optional contendo a transação ou vazio
     */
    public Optional<Transaction> findTransactionById(String transactionId) {
        return Optional.ofNullable(transactions.get(transactionId));
    }
    
    /**
     * Busca transações de um cartão.
     * 
     * Este método demonstra STREAM API com HashMap:
     * 1. values() - pega todos os valores (Transactions)
     * 2. stream() - cria um stream para processamento
     * 3. filter() - filtra por cardId
     * 4. collect() - coleta em uma lista
     * 
     * Complexidade: O(n) - precisa verificar todas as transações
     * 
     * @param cardId ID do cartão
     * @return lista de transações do cartão
     */
    public List<Transaction> findTransactionsByCardId(String cardId) {
        return transactions.values()
                .stream()
                .filter(t -> t.getCardId().equals(cardId))
                .collect(Collectors.toList());
    }
    
    /**
     * Retorna todas as transações.
     */
    public List<Transaction> findAllTransactions() {
        return new ArrayList<>(transactions.values());
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS DE AUTORIZAÇÃO
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Salva uma autorização.
     */
    public void saveAuthorization(Authorization authorization) {
        authorizations.put(authorization.getAuthorizationId(), authorization);
    }
    
    /**
     * Busca autorização por ID.
     */
    public Optional<Authorization> findAuthorizationById(String authorizationId) {
        return Optional.ofNullable(authorizations.get(authorizationId));
    }
    
    /**
     * Busca autorizações de um cartão.
     */
    public List<Authorization> findAuthorizationsByCardId(String cardId) {
        return authorizations.values()
                .stream()
                .filter(a -> a.getCardId().equals(cardId))
                .collect(Collectors.toList());
    }
    
    /**
     * Busca autorizações ativas de um cartão.
     * 
     * Demonstra filtro composto (múltiplas condições).
     */
    public List<Authorization> findActiveAuthorizationsByCardId(String cardId) {
        return authorizations.values()
                .stream()
                .filter(a -> a.getCardId().equals(cardId))
                .filter(a -> a.getStatus().canBeCaptured())
                .collect(Collectors.toList());
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS DE LEDGER
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Adiciona entrada ao ledger.
     * 
     * Ledger é sequencial - ordem importa!
     */
    public void addLedgerEntry(LedgerEntry entry) {
        ledgerEntries.add(entry);
    }
    
    /**
     * Busca entradas do ledger de um cartão.
     * 
     * Como ledger é List (não Map), precisamos filtrar:
     * - Complexidade: O(n)
     * - Mas é aceitável pois ledger é usado para histórico, não busca frequente
     */
    public List<LedgerEntry> findLedgerEntriesByCardId(String cardId) {
        return ledgerEntries.stream()
                .filter(e -> e.getCardId().equals(cardId))
                .collect(Collectors.toList());
    }
    
    /**
     * Retorna todas as entradas do ledger.
     */
    public List<LedgerEntry> findAllLedgerEntries() {
        return new ArrayList<>(ledgerEntries);
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS UTILITÁRIOS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Limpa todos os dados (útil para testes).
     * 
     * clear() remove todas as entradas do Map.
     * Complexidade: O(n)
     */
    public void clearAll() {
        cardsByNumber.clear();
        cardsById.clear();
        transactions.clear();
        authorizations.clear();
        ledgerEntries.clear();
    }
    
    /**
     * Retorna estatísticas do repositório.
     */
    public Map<String, Integer> getStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("cards", cardsByNumber.size());
        stats.put("transactions", transactions.size());
        stats.put("authorizations", authorizations.size());
        stats.put("ledgerEntries", ledgerEntries.size());
        return stats;
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // INICIALIZAÇÃO COM DADOS DE EXEMPLO
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Inicializa o repositório com dados de exemplo.
     * Útil para testes e demonstração.
     */
    public void initializeSampleData() {
        // Cria cartões de exemplo
        Card card1 = new Card(
                "4111111111111111",
                "João Silva",
                "12345678900",
                new BigDecimal("5000.00")
        );
        
        Card card2 = new Card(
                "5555555555554444",
                "Maria Santos",
                "98765432100",
                new BigDecimal("10000.00")
        );
        
        Card card3 = new Card(
                "378282246310005",
                "Pedro Oliveira",
                "11122233344",
                new BigDecimal("15000.00")
        );
        
        saveCard(card1);
        saveCard(card2);
        saveCard(card3);
        
        System.out.println("✓ Repositório inicializado com " + cardsByNumber.size() + " cartões de exemplo");
    }
}
