package com.arditcana.ledger;

import java.util.List;
import java.util.Optional;

// What: an interface, a list of what a purchase store must be able to do, with no "how".
// Why here: PurchaseService depends on this, not on a specific storage, so the storage can be swapped.
// Job link: "coding to an interface" lets a team move from in-memory to PostgreSQL to Cassandra without rewriting business logic.
public interface PurchaseRepository {

    // What: stores a purchase and returns it.
    Purchase save(Purchase purchase);

    // What: finds one purchase by id. Optional means "might be empty" instead of returning null.
    // Why here: forces the caller to handle "not found". It becomes a 404 in Step 6.
    Optional<Purchase> findById(String id);

    // What: all purchases in one country.
    // Job link: per-country reporting is what tax and finance teams ask for.
    List<Purchase> findByCountry(Country country);
}
