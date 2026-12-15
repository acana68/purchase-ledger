package com.arditcana.ledger;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// What: a configuration class, Spring's recipe book for building objects.
// Why here: TaxCalculator stays plain Java (no Spring inside it), so we tell Spring how to build it here.
// Job link: keeping business logic free of framework code makes it easier to test and reuse.
@Configuration
public class TaxConfig {

    // What: the clock the app reads "today" from. systemDefaultZone() = the server's real time and time zone.
    // Why here: PurchaseService asks this clock for the purchase date instead of calling LocalDate.now() directly,
    // so tests can hand in a fixed clock set to any day (like the day a new tax law starts).
    // Job link: injecting a Clock is the standard way to make time-dependent code testable.
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    // What: @Bean means "Spring, call this once at startup and share the result with anyone who needs it."
    // Why here: one shared calculator, loaded with the rules. The overlap check runs here at startup.
    // Job link: in Phase 3 these rules come from PostgreSQL instead of being typed in code.
    @Bean
    public TaxCalculator taxCalculator() {
        return new TaxCalculator(List.of(
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                        LocalDate.of(2024, 1, 1), LocalDate.of(2027, 6, 30)),
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                        LocalDate.of(2027, 7, 1), null),
                new TaxRule(Country.DE, ProductType.BOOK, new BigDecimal("0.07"),
                        LocalDate.of(2024, 1, 1), null),
                new TaxRule(Country.GB, ProductType.APP, new BigDecimal("0.20"),
                        LocalDate.of(2024, 1, 1), null)));
    }
}
