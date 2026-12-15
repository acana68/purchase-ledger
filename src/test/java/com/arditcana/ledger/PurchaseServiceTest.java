package com.arditcana.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// What: @SpringBootTest starts the whole Spring app inside the test (without opening a real port).
// Why here: proves Spring finds TaxConfig and PurchaseService and wires them together.
// Job link: a wiring test catches a broken setup before deployment, not after.
@SpringBootTest
class PurchaseServiceTest {

    // What: @Autowired asks Spring to inject the service into this test.
    @Autowired
    private PurchaseService purchaseService;

    @Test
    void springInjectsCalculatorWithConfiguredRules() {
        Purchase p = purchaseService.recordPurchase(ProductType.APP, Country.DE,
                LocalDate.of(2027, 7, 1), new BigDecimal("9.99"));
        assertEquals(new BigDecimal("2.10"), p.getTax());
    }

    // What: a recorded purchase can be found again through the service.
    // Why here: proves Spring injected the repository and the service saves into it.
    @Test
    void recordedPurchaseCanBeFoundAgain() {
        Purchase p = purchaseService.recordPurchase(ProductType.APP, Country.GB,
                LocalDate.of(2027, 1, 1), new BigDecimal("9.99"));
        assertEquals(p, purchaseService.findPurchase(p.getId()).orElseThrow());
    }
}
