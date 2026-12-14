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
              // SCENARIO: Germany raises the tax on apps from 19% to 21%, starting July 1, 2027
        // Notice: we don't EDIT the old rule. We give it an END date, and ADD a new rule.
        // Job link: "requirements... can change quickly as legislative bodies update local laws"

        List<TaxRule> rules = List.of(
                // OLD rule: 19%, from Jan 1 2024, now ENDS June 30 2027 (the day before the new law starts)
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                            LocalDate.of(2024, 1, 1), LocalDate.of(2027, 6, 30)),
                // NEW rule: 21%, starting July 1 2027, no end date yet (null = still active)
                new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.21"),
                            LocalDate.of(2027, 7, 1), null)
        );

        // the calculator now holds both versions of Germany's app tax
        TaxCalculator calculator = new TaxCalculator(rules);

        // same price for every purchase so the only thing that changes is the date
        BigDecimal price = new BigDecimal("9.99");

        // a purchase BEFORE the law changes: should use 19% → 9.99 × 0.19 = 1.8981 → 1.90
        Purchase before = new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 6, 15), price, calculator);

        // a purchase AFTER the law changes: should use 21% → 9.99 × 0.21 = 2.0979 → 2.10
        Purchase after = new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 7, 15), price, calculator);

        // EDGE CASES: the exact last day of the old rule and the exact first day of the new one
        // Why here: off-by-one date bugs are common; testing the boundaries proves the logic is right
        Purchase lastDayOld  = new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 6, 30), price, calculator);
        Purchase firstDayNew = new Purchase(ProductType.APP, Country.DE, LocalDate.of(2027, 7, 1),  price, calculator);

        // print them in date order so the switch from 19% to 21% is easy to see
        System.out.println("Before law change:  " + before);
        System.out.println("Last day old rule:  " + lastDayOld);
        System.out.println("First day new rule: " + firstDayNew);
        System.out.println("After law change:   " + after);
    }
}

// From Step 2:
// What you can now explain in an interview:

// Why BigDecimal and not double for money: double has rounding errors, and BigDecimal is exact. Accounting has to balance.
// Immutability: every field is final with no setters. When a law changes, you add a new rule instead of editing the old one, so past purchases and audits stay correct.
// Effective dates: each rule knows when it applies, so a tax change can even be scheduled ahead of time.
// Null-safety and short-circuiting: checking effectiveTo != null && first prevents a NullPointerException. 