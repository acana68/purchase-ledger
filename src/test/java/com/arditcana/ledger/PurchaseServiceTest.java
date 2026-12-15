package com.arditcana.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

// What: @SpringBootTest starts the whole Spring app inside the test (without opening a real port).
// Why here: proves Spring finds TaxConfig and PurchaseService and wires them together.
// Job link: a wiring test catches a broken setup before deployment, not after.
@SpringBootTest
class PurchaseServiceTest {

    // What: a clock stopped at midnight UTC on the given day.
    // Why here: "today" is fixed, so the tests give the same answer whatever day they run.
    static Clock fixedClockOn(LocalDate day) {
        return Clock.fixed(day.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }

    // What: test-only beans, added on top of the app's own setup.
    // @Primary = when two Clock beans exist, Spring injects this one instead of TaxConfig's real clock.
    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock testClock() {
            return fixedClockOn(LocalDate.of(2027, 7, 1));
        }
    }

    // What: @Autowired asks Spring to inject these into the test.
    @Autowired
    private PurchaseService purchaseService;
    @Autowired
    private TaxCalculator taxCalculator;
    @Autowired
    private PurchaseRepository purchaseRepository;

    // Why here: proves Spring injected the calculator AND the clock: the purchase is dated by the clock, not by the caller.
    @Test
    void firstDayOfNewRuleGets21Percent() {
        Purchase p = purchaseService.recordPurchase(ProductType.APP, Country.DE, new BigDecimal("9.99"));
        assertEquals(LocalDate.of(2027, 7, 1), p.getDate());
        assertEquals(new BigDecimal("2.10"), p.getTax());
    }

    // Why here: the day before the law change must still get the old 19%. Same Spring-built rules and store, another clock.
    @Test
    void lastDayOfOldRuleGets19Percent() {
        PurchaseService service = new PurchaseService(taxCalculator, purchaseRepository,
                fixedClockOn(LocalDate.of(2027, 6, 30)));
        Purchase p = service.recordPurchase(ProductType.APP, Country.DE, new BigDecimal("9.99"));
        assertEquals(LocalDate.of(2027, 6, 30), p.getDate());
        assertEquals(new BigDecimal("1.90"), p.getTax());
    }

    // What: a recorded purchase can be found again through the service.
    // Why here: proves Spring injected the repository and the service saves into it.
    @Test
    void recordedPurchaseCanBeFoundAgain() {
        Purchase p = purchaseService.recordPurchase(ProductType.APP, Country.GB, new BigDecimal("9.99"));
        assertEquals(p, purchaseService.findPurchase(p.getId()).orElseThrow());
    }
}
