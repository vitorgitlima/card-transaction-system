package com.banking.cardtransaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Classe principal da aplicação de sistema bancário de cartões e transações.
 * 
 * Esta aplicação demonstra:
 * - Autenticação JWT
 * - Processamento de transações bancárias
 * - Arquitetura orientada a eventos com Kafka
 * - Clean Architecture com separação de camadas
 * 
 * @author Banking System Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableKafka  // Habilita suporte ao Kafka
public class CardTransactionApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardTransactionApplication.class, args);
        
        System.out.println("""
                
                ╔═══════════════════════════════════════════════════════════╗
                ║   Card Transaction System - Sistema Bancário Iniciado    ║
                ╠═══════════════════════════════════════════════════════════╣
                ║   Porta: 8080                                             ║
                ║   Context Path: /api                                      ║
                ║   Endpoints disponíveis:                                  ║
                ║   - POST /api/auth/login                                  ║
                ║   - POST /api/transactions/authorize                      ║
                ║   - POST /api/transactions/capture                        ║
                ║   - POST /api/transactions/refund                         ║
                ║   - GET  /api/transactions/balance/{cardNumber}           ║
                ╚═══════════════════════════════════════════════════════════╝
                """);
    }
}
