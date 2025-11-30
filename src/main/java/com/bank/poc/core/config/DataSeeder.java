package com.bank.poc.core.config;

import com.bank.poc.core.entity.Card;
import com.bank.poc.core.repository.CardRepository;
import com.bank.poc.core.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private CardRepository cardRepository;
    
    @Autowired
    private SecurityUtil securityUtil;

    @Override
    public void run(String... args) throws Exception {
        // Seed initial card data
        if (cardRepository.count() == 0) {
            Card card = new Card();
            card.setCardNumber("4123456789012345");
            card.setPinHash(securityUtil.hashPin("1234"));
            card.setBalance(1000.00);
            card.setCustomerName("John Doe");
            cardRepository.save(card);

            System.out.println("Initial card seeded: 4123456789012345, PIN: 1234, Balance: 1000.00");
        }
    }
}

