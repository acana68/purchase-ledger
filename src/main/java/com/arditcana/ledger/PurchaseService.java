package com.arditcana.ledger;

import java.math.BigDecimal;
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

    // What: Spring now injects two things: the calculator and the repository.
    // Why here: the service asks for the PurchaseRepository interface, not InMemoryPurchaseRepository,
    // so switching to PostgreSQL later doesn't touch this file.
    public PurchaseService(TaxCalculator taxCalculator, PurchaseRepository purchaseRepository) {
        this.taxCalculator = taxCalculator;
        this.purchaseRepository = purchaseRepository;
    }

    // What: creates the purchase with tax locked in, then saves it.
    public Purchase recordPurchase(ProductType productType, Country country, LocalDate date, BigDecimal price) {
        Purchase purchase = new Purchase(productType, country, date, price, taxCalculator);
        return purchaseRepository.save(purchase);
    }

    public Optional<Purchase> findPurchase(String id) {
        return purchaseRepository.findById(id);
    }

    public List<Purchase> findPurchasesByCountry(Country country) {
        return purchaseRepository.findByCountry(country);
    }
}
