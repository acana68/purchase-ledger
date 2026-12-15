package com.arditcana.ledger;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

// What: @Service marks this as a Spring-managed class that holds business operations.
// Why here: it's the one place that records purchases. The REST controller (Step 6) will call it.
// Job link: the controller -> service -> repository layering is the standard shape of Spring commerce services.
@Service
public class PurchaseService {

    private final TaxCalculator taxCalculator;
    private final PurchaseRepository purchaseRepository;
    private final Clock clock;

    // What: Spring injects three things: the calculator, the repository, and the clock.
    // Why here: the service asks for the PurchaseRepository interface, not InMemoryPurchaseRepository,
    // so switching to PostgreSQL later doesn't touch this file. The clock comes in the same way, so tests can fix the date.
    public PurchaseService(TaxCalculator taxCalculator, PurchaseRepository purchaseRepository, Clock clock) {
        this.taxCalculator = taxCalculator;
        this.purchaseRepository = purchaseRepository;
        this.clock = clock;
    }

    // What: creates the purchase dated today (by the server's clock) with tax locked in, then saves it.
    // Why here: the server decides the date, because the date picks the tax rate.
    public Purchase recordPurchase(ProductType productType, Country country, BigDecimal price) {
        Purchase purchase = new Purchase(productType, country, LocalDate.now(clock), price, taxCalculator);
        return purchaseRepository.save(purchase);
    }

    public Optional<Purchase> findPurchase(String id) {
        return purchaseRepository.findById(id);
    }

    public List<Purchase> findPurchasesByCountry(Country country) {
        return purchaseRepository.findByCountry(country);
    }
}
