// What: says this class belongs to the com.arditcana.ledger package.
// Why here: Maven and Spring Boot find classes by package. The folder path must match this line exactly.
// Job link: real codebases at Apple group code into packages (like com.apple.commerce.tax) so big teams don't collide on class names.
package com.arditcana.ledger;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// LedgerChecks = plain-Java tests for the tax logic (no build tool or JUnit yet)
// Run it: it prints PASS/FAIL per check and exits with an error if any check fails.
// Prevents: a change to the date or rounding logic silently breaking tax amounts.
// Why it matters: App only PRINTS results for a human to read; these checks FAIL on their own,
// so an off-by-one date bug or a wrong rate can't slip through unnoticed.
public class LedgerChecks {

    private static int failures = 0;

    public static void main(String[] args) {
        // the same law-change scenario as App: 19% until June 30 2027, 21% from July 1 2027
        TaxCalculator calculator = new TaxCalculator(List.of(
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                            LocalDate.of(2024, 1, 1), LocalDate.of(2027, 6, 30)),
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                            LocalDate.of(2027, 7, 1), null)));
        BigDecimal price = new BigDecimal("9.99");

        // --- the four demo dates, including the two boundary days ---
        checkTax(calculator, price, LocalDate.of(2027, 6, 15), "1.90", "before law change");
        checkTax(calculator, price, LocalDate.of(2027, 6, 30), "1.90", "last day of old rule");
        checkTax(calculator, price, LocalDate.of(2027, 7, 1),  "2.10", "first day of new rule");
        checkTax(calculator, price, LocalDate.of(2027, 7, 15), "2.10", "after law change");

        // --- lookup errors: fail loudly instead of guessing ---
        // overlap: rejected as soon as the calculator is BUILT, not later at checkout
        // case 1: the old 19% rule was never given an end date
        expectThrows(IllegalStateException.class, "overlapping rules rejected when calculator is built (old rule never ends)",
                () -> new TaxCalculator(List.of(
                        new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                                    LocalDate.of(2024, 1, 1), null),
                        new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                                    LocalDate.of(2027, 7, 1), null))));
        // case 2: the old rule ends July 31 but the new one starts July 1 (a whole month of overlap)
        expectThrows(IllegalStateException.class, "overlapping rules rejected when calculator is built (one month overlap)",
                () -> new TaxCalculator(List.of(
                        new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                                    LocalDate.of(2024, 1, 1), LocalDate.of(2027, 7, 31)),
                        new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                                    LocalDate.of(2027, 7, 1), null))));
        // (back-to-back rules, June 30 then July 1, are accepted: the calculator above was built from them)

        // no rule: nothing exists for US music
        expectThrows(IllegalArgumentException.class, "missing rule is rejected",
                () -> new Purchase(ProductType.MUSIC, Country.US, LocalDate.of(2027, 8, 1), price, calculator));

        // --- bad input is rejected before anything is stored ---
        expectThrows(IllegalArgumentException.class, "negative price is rejected",
                () -> new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 8, 1),
                                   new BigDecimal("-9.99"), calculator));
        expectThrows(IllegalArgumentException.class, "price with fractions of a cent is rejected",
                () -> new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 8, 1),
                                   new BigDecimal("9.999"), calculator));
        expectThrows(NullPointerException.class, "missing purchase date is rejected",
                () -> new Purchase(ProductType.APP, Country.DE, null, price, calculator));
        expectThrows(IllegalArgumentException.class, "rule ending before it starts is rejected",
                () -> new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                                  LocalDate.of(2027, 7, 1), LocalDate.of(2027, 6, 30)));
        expectThrows(IllegalArgumentException.class, "rate of 19 (typo for 0.19) is rejected",
                () -> new TaxRule(Country.DE, ProductType.APP, new BigDecimal("19"),
                                  LocalDate.of(2024, 1, 1), null));
        expectThrows(IllegalArgumentException.class, "negative rate is rejected",
                () -> new TaxRule(Country.DE, ProductType.APP, new BigDecimal("-0.19"),
                                  LocalDate.of(2024, 1, 1), null));
        expectThrows(NullPointerException.class, "rule without a start date is rejected",
                () -> new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"), null, null));

        // a price like 9.990 is still a valid 2-decimal amount, stored as 9.99
        check("9.990 is accepted and stored as 9.99",
                new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 8, 1),
                             new BigDecimal("9.990"), calculator).getPrice().toString().equals("9.99"));

        if (failures > 0) {
            throw new AssertionError(failures + " check(s) failed");
        }
        System.out.println("All checks passed.");
    }

    // checks the tax for one purchase date, comparing the exact text (so 1.9 vs 1.90 also counts)
    private static void checkTax(TaxCalculator calculator, BigDecimal price, LocalDate date,
                                 String expectedTax, String name) {
        Purchase p = new Purchase(ProductType.APP, Country.DE, date, price, calculator);
        check(name + ": tax " + p.getTax() + " (expected " + expectedTax + ")",
                p.getTax().toString().equals(expectedTax));
    }

    // passes only if the code throws exactly the expected kind of error
    private static void expectThrows(Class<? extends Exception> expected, String name, Runnable code) {
        try {
            code.run();
            check(name + " (nothing was thrown)", false);
        } catch (Exception e) {
            check(name + " (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")",
                    expected.isInstance(e));
        }
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }
}
