// BigDecimal = exact decimal math for money.
// Why here: every purchase price and tax amount in this ledger is money; double has rounding
// errors (0.1 + 0.2 = 0.30000000000000004) that add up across millions of transactions.
// Job link: Apple's Commerce team accounts for every purchase across financial systems;
// exact money math is required for accounting and tax reporting to balance.
import java.math.BigDecimal; 
// LocalDate = a calendar date (no time of day), like 2024-01-01.
// Why here: tax rules have start and end dates; to tax a purchase correctly we must know
// which rule was in effect on the purchase date.
// Job link: the posting says tax requirements "change quickly as legislative bodies update
// local laws"; tracking when each rule is effective is how a system handles that safely.
import java.time.LocalDate;

import java.util.List;   // List = a collection to hold our tax rules


public class App {
    public static void main(String[] args) throws Exception {
        // enum = fixed list of allowed values; typos become compile errors instead of hidden bugs.
        // Used for things that rarely change (product categories, countries).
        // Things that change often, like tax rates, are stored as data instead (see TaxRule).
        // enums prevent invalid data, makes code easier to read, groups related options cleanly, and can hold extra data and methods
        // ProductType covers the kinds of things being sold: apps, music, subscriptions, books. These matter because countries tax digital products differently. Some countries tax books at a lower rate than apps.
        // Country covers where the purchase happened, because tax rules are country-specific
    //    ProductType type = ProductType.MUSIC; // create a variable that can only hold a ProductType, and set it to MUSIC
    //    System.out.println(type); // prints MUSIC
    //    Country country = Country.DE; // same idea: a variable that can only hold a Country, set to DE (Germany)
    //    System.out.println(country); //prints DE


    //    for (Country c : Country.values()) { //values() is built into every enum; it gives back all values in order
    //     System.out.println(c); //prints US, DE, GB, JP, one per line
    //    }
               // build a small set of tax rules, like a real system would load from a database
        List<TaxRule> rules = List.of(
                // Germany: apps 19%, books at a reduced 7%
                new TaxRule(Country.DE, ProductType.APP,  new BigDecimal("0.19"), LocalDate.of(2024, 1, 1), null),
                new TaxRule(Country.DE, ProductType.BOOK, new BigDecimal("0.07"), LocalDate.of(2024, 1, 1), null),
                // UK: apps 20%
                new TaxRule(Country.GB, ProductType.APP,  new BigDecimal("0.20"), LocalDate.of(2024, 1, 1), null)
        );

        // create the calculator and hand it the rules
        TaxCalculator calculator = new TaxCalculator(rules);
        LocalDate today = LocalDate.of(2026, 12, 14);

        // 9.99 × 0.19 = 1.8981 → 1.90
        System.out.println("DE app tax: " + calculator.calculateTax(Country.DE, ProductType.APP, today, new BigDecimal("9.99")));
        // 14.99 × 0.07 = 1.0493 → 1.05
        System.out.println("DE book tax: " + calculator.calculateTax(Country.DE, ProductType.BOOK, today, new BigDecimal("14.99")));
        // 9.99 × 0.20 = 1.998 → 2.00
        System.out.println("GB app tax: " + calculator.calculateTax(Country.GB, ProductType.APP, today, new BigDecimal("9.99")));

        // Japan has NO rule, so this should throw; catch it and print the message instead of crashing
        try {
            calculator.calculateTax(Country.JP, ProductType.APP, today, new BigDecimal("9.99"));
        } catch (IllegalArgumentException e) {
            System.out.println("Expected error: " + e.getMessage());
        }
                // create real purchases; each one calculates and locks in its own tax
        Purchase p1 = new Purchase(ProductType.APP,  Country.DE, today, new BigDecimal("9.99"),  calculator);
        Purchase p2 = new Purchase(ProductType.BOOK, Country.DE, today, new BigDecimal("14.99"), calculator);

        // print each purchase using Purchase's toString()
        System.out.println(p1);
        System.out.println(p2);
    }
}

// From Step 2:
// What you can now explain in an interview:

// Why BigDecimal and not double for money: double has rounding errors, and BigDecimal is exact. Accounting has to balance.
// Immutability: every field is final with no setters. When a law changes, you add a new rule instead of editing the old one, so past purchases and audits stay correct.
// Effective dates: each rule knows when it applies, so a tax change can even be scheduled ahead of time.
// Null-safety and short-circuiting: checking effectiveTo != null && first prevents a NullPointerException. 