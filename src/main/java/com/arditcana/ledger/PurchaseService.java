package com.arditcana.ledger;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;

// What: @Service marks this as a Spring-managed class that holds business operations.
// Why here: it's the one place that records purchases. The REST controller (Step 6) will call it.
// Job link: the controller -> service -> repository layering is the standard shape of Spring commerce services.
@Service
public class PurchaseService {

    private final TaxCalculator taxCalculator;

    // What: constructor injection. Spring sees this constructor needs a TaxCalculator and passes in the one from TaxConfig.
    // Why here: the service never builds its own calculator, so a test can pass in any calculator it wants.
    // Job link: "What is dependency injection?" is one of the most common Java interview questions. This is the answer.
    public PurchaseService(TaxCalculator taxCalculator) {
        this.taxCalculator = taxCalculator;
    }

    // What: creates a purchase with tax locked in for its date.
    // Why here: Step 5 will also save it to a repository here.
    public Purchase recordPurchase(ProductType productType, Country country, LocalDate date, BigDecimal price) {
        return new Purchase(productType, country, date, price, taxCalculator);
    }
}
