package com.banking.cardtransaction.service;

import com.banking.cardtransaction.domain.entity.Card;
import com.banking.cardtransaction.exception.CardNotFoundException;
import com.banking.cardtransaction.repository.InMemoryDataStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardService {

    private final InMemoryDataStore dataStore;

    public CardService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;

        dataStore.initializeSampleData();
    }

    public Card findByCardNumber(String cardNumber) {

        return dataStore.findCardByNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException("Card not found: " + cardNumber));
    }

    public Card findById(String cardId) {

        return dataStore.findCardById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found: " + cardId));
    }

    public List<Card> findAll() {

        return dataStore.findAllCards();
    }

    public void save(Card card) {

        dataStore.saveCard(card);
    }
}
