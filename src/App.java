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
        // Germany taxes apps at 19%, starting Jan 1 2024, with no end date (null)
        // Why here: tests that a TaxRule builds correctly and prints readably
        TaxRule rule = new TaxRule(Country.DE, ProductType.APP, new BigDecimal("0.19"),
                                   LocalDate.of(2024, 1, 1), null);
        System.out.println(rule);

        // a date before the rule started: should be false
        // Why here: proves old purchases won't use a rule that didn't exist yet
        System.out.println(rule.isActiveOn(LocalDate.of(2023, 6, 1)));

        // a date after the rule started: should be true
        System.out.println(rule.isActiveOn(LocalDate.of(2026, 12, 8)));


    }
}

// From Step 2:
// What you can now explain in an interview:

// Why BigDecimal and not double for money: double has rounding errors, and BigDecimal is exact. Accounting has to balance.
// Immutability: every field is final with no setters. When a law changes, you add a new rule instead of editing the old one, so past purchases and audits stay correct.
// Effective dates: each rule knows when it applies, so a tax change can even be scheduled ahead of time.
// Null-safety and short-circuiting: checking effectiveTo != null && first prevents a NullPointerException. 