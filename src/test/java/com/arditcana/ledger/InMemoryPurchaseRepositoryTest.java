package com.arditcana.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// What: plain unit tests with no Spring. We build the repository with "new".
// Why here: fast, and shows the repository works on its own.
class InMemoryPurchaseRepositoryTest {

    private InMemoryPurchaseRepository repository;
    private TaxCalculator calculator;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPurchaseRepository();
        calculator = new TaxCalculator(List.of(
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"), LocalDate.of(2024, 1, 1), null),
                new TaxRule(Country.GB, ProductType.APP, new BigDecimal("0.20"), LocalDate.of(2024, 1, 1), null)));
    }

    private Purchase buy(Country country) {
        return new Purchase(ProductType.APP, country, LocalDate.of(2027, 1, 1), new BigDecimal("9.99"), calculator);
    }

    @Test
    void savedPurchaseCanBeFoundById() {
        Purchase saved = repository.save(buy(Country.DE));
        assertEquals(saved, repository.findById(saved.getId()).orElseThrow());
    }

    @Test
    void unknownIdReturnsEmpty() {
        assertTrue(repository.findById("does-not-exist").isEmpty());
    }

    @Test
    void findByCountryReturnsOnlyThatCountry() {
        repository.save(buy(Country.DE));
        repository.save(buy(Country.DE));
        repository.save(buy(Country.GB));
        assertEquals(2, repository.findByCountry(Country.DE).size());
    }
}
