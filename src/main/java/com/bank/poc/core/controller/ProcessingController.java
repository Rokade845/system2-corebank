package com.bank.poc.core.controller;

import com.bank.poc.core.dto.TransactionRequest;
import com.bank.poc.core.dto.TransactionResponse;
import com.bank.poc.core.entity.Card;
import com.bank.poc.core.entity.Transaction;
import com.bank.poc.core.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProcessingController {

    @Autowired
    private CardService cardService;

    @PostMapping("/process")
    public ResponseEntity<TransactionResponse> processTransaction(@RequestBody TransactionRequest request) {
        Transaction transaction = cardService.processTransaction(
            request.getCardNumber(),
            request.getPin(),
            request.getAmount(),
            request.getType()
        );

        TransactionResponse response = new TransactionResponse();
        response.setSuccess("SUCCESS".equals(transaction.getStatus()));
        response.setMessage(transaction.getStatus());
        response.setStatus(transaction.getStatus());
        response.setReason(transaction.getReason());
        response.setTransactionId(transaction.getId());

        if (response.isSuccess()) {
            Card card = cardService.getCardDetails(request.getCardNumber());
            if (card != null) {
                response.setBalance(card.getBalance());
            }
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions/{cardNumber}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(@PathVariable String cardNumber) {
        List<Transaction> transactions = cardService.getTransactionHistory(cardNumber);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = cardService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/card/{cardNumber}")
    public ResponseEntity<Card> getCardDetails(@PathVariable String cardNumber) {
        Card card = cardService.getCardDetails(cardNumber);
        if (card != null) {
            // Don't expose PIN hash in response
            card.setPinHash(null);
            return ResponseEntity.ok(card);
        }
        return ResponseEntity.notFound().build();
    }
}

