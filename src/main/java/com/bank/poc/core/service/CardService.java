package com.bank.poc.core.service;

import com.bank.poc.core.entity.Card;
import com.bank.poc.core.entity.Transaction;
import com.bank.poc.core.repository.CardRepository;
import com.bank.poc.core.repository.TransactionRepository;
import com.bank.poc.core.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CardService {

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private SecurityUtil securityUtil;

    public String hashPin(String pin) {
        return securityUtil.hashPin(pin);
    }

    public Card findCardByNumber(String cardNumber) {
        return cardRepository.findById(cardNumber).orElse(null);
    }

    public boolean validatePin(Card card, String pin) {
        if (card == null) {
            return false;
        }
        String inputPinHash = hashPin(pin);
        return card.getPinHash().equals(inputPinHash);
    }

    @Transactional
    public Transaction processTransaction(String cardNumber, String pin, double amount, String type) {
        Card card = findCardByNumber(cardNumber);
        
        Transaction transaction = new Transaction();
        transaction.setCardNumber(cardNumber);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setTimestamp(LocalDateTime.now());

        if (card == null) {
            transaction.setStatus("FAILED");
            transaction.setReason("Card not found");
            transactionRepository.save(transaction);
            return transaction;
        }

        if (!validatePin(card, pin)) {
            transaction.setStatus("FAILED");
            transaction.setReason("Invalid PIN");
            transactionRepository.save(transaction);
            return transaction;
        }

        if ("withdraw".equals(type)) {
            if (card.getBalance() < amount) {
                transaction.setStatus("FAILED");
                transaction.setReason("Insufficient balance");
                transactionRepository.save(transaction);
                return transaction;
            }
            card.setBalance(card.getBalance() - amount);
        } else if ("topup".equals(type)) {
            card.setBalance(card.getBalance() + amount);
        } else {
            transaction.setStatus("FAILED");
            transaction.setReason("Invalid transaction type");
            transactionRepository.save(transaction);
            return transaction;
        }

        cardRepository.save(card);
        transaction.setStatus("SUCCESS");
        transaction.setReason("Transaction completed");
        transactionRepository.save(transaction);
        return transaction;
    }

    public List<Transaction> getTransactionHistory(String cardNumber) {
        return transactionRepository.findByCardNumberOrderByTimestampDesc(cardNumber);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Card getCardDetails(String cardNumber) {
        return findCardByNumber(cardNumber);
    }
}

