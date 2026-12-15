package com.arditcana.ledger;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

// What: @Repository marks this as Spring's storage class. Spring creates one and injects it wherever PurchaseRepository is needed.
// Why here: a simple store so the API works now. Phase 3 replaces it with PostgreSQL.
// Job link: teams often start with an in-memory version to build and test the API before the database is ready.
@Repository
public class InMemoryPurchaseRepository implements PurchaseRepository {

    // What: a Map from purchase id to purchase. ConcurrentHashMap is safe when many requests hit it at once.
    // Why here: a web server handles requests on several threads, and a plain HashMap can break under that.
    // Job link: commerce services handle many purchases at the same moment, so thread safety matters.
    private final Map<String, Purchase> purchases = new ConcurrentHashMap<>();

    @Override
    public Purchase save(Purchase purchase) {
        purchases.put(purchase.getId(), purchase);
        return purchase;
    }

    @Override
    public Optional<Purchase> findById(String id) {
        return Optional.ofNullable(purchases.get(id));
    }

    // What: a stream goes through every purchase and keeps only the ones for this country.
    @Override
    public List<Purchase> findByCountry(Country country) {
        return purchases.values().stream()
                .filter(p -> p.getCountry() == country)
                .toList();
    }
}
