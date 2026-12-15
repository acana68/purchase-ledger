package com.arditcana.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LedgerTest {

    private TaxCalculator calculator;

    @BeforeEach
    void setUp() {
        TaxRule oldRule = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                LocalDate.of(2024, 1, 1), LocalDate.of(2027, 6, 30));
        TaxRule newRule = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                LocalDate.of(2027, 7, 1), null);
        calculator = new TaxCalculator(List.of(oldRule, newRule));
    }

    private Purchase buy(String price, LocalDate date) {
        return new Purchase(ProductType.APP, Country.DE, date, new BigDecimal(price), calculator);
    }

    // What: a date in the middle of the old law uses 19%.
    // Why here: checks the old rule away from the boundary, not only on its last day.
    @Test
    void dateBeforeLawChangeUsesOldRate() {
        assertEquals(new BigDecimal("1.90"), buy("9.99", LocalDate.of(2027, 6, 15)).getTax());
    }

    @Test
    void lastDayOfOldRuleUsesOldRate() {
        assertEquals(new BigDecimal("1.90"), buy("9.99", LocalDate.of(2027, 6, 30)).getTax());
    }
    // What: the first day of the new law uses 21%.
    // Why here: pairs with the last-day test, so both sides of the boundary are checked.
    @Test
    void firstDayOfNewRuleUsesNewRate() {
        assertEquals(new BigDecimal("2.10"), buy("9.99", LocalDate.of(2027, 7, 1)).getTax());
    }

    // What: total = price + tax.
    // Job link: the total is what the customer is charged, so it must be exact.
    @Test
    void totalIsPricePlusTax() {
        assertEquals(new BigDecimal("12.09"), buy("9.99", LocalDate.of(2027, 7, 15)).getTotal());
    }

    // What: two rules covering the same days must fail when the calculator is built.
    // Why here: () -> ... is a lambda, a small piece of code JUnit runs and expects to throw.
    // Job link: catches a bad law at startup instead of a checkout outage on the day it takes effect.
    @Test
    void overlappingRulesAreRejectedWhenCalculatorIsBuilt() {
        TaxRule a = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                LocalDate.of(2024, 1, 1), LocalDate.of(2027, 7, 31));
        TaxRule b = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                LocalDate.of(2027, 7, 1), null);
        assertThrows(IllegalStateException.class, () -> new TaxCalculator(List.of(a, b)));
    }

    // What: an old rule that was never given an end date overlaps the new rule and is rejected.
    // Why here: forgetting to end the old rule is the likeliest mistake; it tests the null end-date branch of overlaps().
    @Test
    void oldRuleWithNoEndDateIsRejectedWhenCalculatorIsBuilt() {
        TaxRule a = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                LocalDate.of(2024, 1, 1), null);
        TaxRule b = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                LocalDate.of(2027, 7, 1), null);
        assertThrows(IllegalStateException.class, () -> new TaxCalculator(List.of(a, b)));
    }

    // What: no rule for a country/product fails loudly instead of charging 0 tax.
    @Test
    void missingRuleIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Purchase(ProductType.MUSIC, Country.US,
                LocalDate.of(2027, 8, 1), new BigDecimal("9.99"), calculator));
    }

    // What: bad prices are rejected.
    // Job link: money input is validated at the edge so bad data never reaches the ledger.
    @Test
    void negativePriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> buy("-9.99", LocalDate.of(2027, 7, 1)));
    }

    @Test
    void priceWithFractionOfACentIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> buy("9.999", LocalDate.of(2027, 7, 1)));
    }

    // What: a rate of 19 (typo for 0.19) is rejected.
    // Job link: one typo in rule data would overcharge every customer in that country.
    @Test
    void rateTypoIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TaxRule(Country.DE, ProductType.APP,
                new BigDecimal("19"), LocalDate.of(2024, 1, 1), null));
    }

    // What: 9.990 is accepted and stored as 9.99.
    @Test
    void trailingZeroIsNormalized() {
        assertEquals("9.99", buy("9.990", LocalDate.of(2027, 7, 1)).getPrice().toString());
    }
        // What: a rule that ends before it starts is rejected.
    // Why here: catches swapped dates in rule data before they silently never match.
    @Test
    void ruleEndingBeforeItStartsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TaxRule(Country.DE, ProductType.APP,
                new BigDecimal("0.19"), LocalDate.of(2027, 7, 1), LocalDate.of(2027, 6, 30)));
    }

    // What: a negative rate is rejected.
    @Test
    void negativeRateIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TaxRule(Country.DE, ProductType.APP,
                new BigDecimal("-0.19"), LocalDate.of(2024, 1, 1), null));
    }

    // What: a rule with no start date is rejected.
    // Why here: without a start date we can't know when the law begins.
    @Test
    void ruleWithoutStartDateIsRejected() {
        assertThrows(NullPointerException.class, () -> new TaxRule(Country.DE, ProductType.APP,
                new BigDecimal("0.19"), null, null));
    }

    // What: a purchase with no date is rejected.
    // Why here: without a date we can't know which tax law applies.
    @Test
    void missingPurchaseDateIsRejected() {
        assertThrows(NullPointerException.class, () -> buy("9.99", null));
    }
}