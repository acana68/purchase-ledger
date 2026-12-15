# Purchase Ledger

A small Java model of a digital-store purchase ledger. Each purchase is taxed using the rule that was in force in its country, for its product type, on its purchase date. The tax is then locked into the purchase record for good.

The demo (`App`) walks through a law change: Germany raises the tax on apps from 19% to 21% on July 1, 2027. Purchases before the change keep 19%, purchases from that day on get 21%, and the boundary days are handled exactly.

## Design decisions

- **BigDecimal for all money.** `double` can't represent amounts like 0.10 exactly, and the errors add up across many transactions. Tax is rounded once, to cents, with `HALF_UP`. Prices must be zero or more with at most 2 decimals.
- **Immutable, time-versioned rules.** A `TaxRule` has a rate, a start date and an optional end date (`null` = still active), and never changes once created. When a law changes, the old rule gets an end date and a new rule is added, so past purchases and audits stay correct and a change can be scheduled ahead of time.
- **Rules as data.** Countries and product types are enums because they rarely change. Rates change often, so they live in data (`TaxRule` objects) that the `TaxCalculator` looks up. A new law means adding a rule, not changing code.
- **Fail loudly.** Overlapping rules (two rules that could apply to the same purchase) are rejected as soon as the calculator is built, so a mistake in a law scheduled ahead is caught right away. If no rule matches a purchase, the calculator throws an error instead of guessing. Bad input (missing values, negative prices, fractions of a cent, a rate outside 0 to 1, a rule that ends before it starts) is rejected when the object is created.
- **Immutable purchases.** A `Purchase` gets a random UUID, calculates its tax once, and has no setters. Like an accounting entry, it is corrected with a new record, never edited.

## What's built

| File | What it does |
|---|---|
| `src/main/java/com/arditcana/ledger/Country.java`, `src/main/java/com/arditcana/ledger/ProductType.java` | The allowed countries and product types |
| `src/main/java/com/arditcana/ledger/TaxRule.java` | One tax rate for a country and product type, with effective dates |
| `src/main/java/com/arditcana/ledger/TaxCalculator.java` | Finds the single matching rule and calculates tax rounded to cents |
| `src/main/java/com/arditcana/ledger/Purchase.java` | An immutable purchase record: id, price, locked-in tax, total |
| `src/main/java/com/arditcana/ledger/App.java` | Demo of the July 2027 German law change |
| `src/main/java/com/arditcana/ledger/LedgerChecks.java` | Self-checking tests: boundary dates, overlapping/missing rules, bad input |

## How to run

Requires Java 17+ and Maven.

```
mvn compile
java -cp target/classes com.arditcana.ledger.App
java -cp target/classes com.arditcana.ledger.LedgerChecks
```

## Roadmap

- **JUnit:** move `LedgerChecks` into a proper JUnit 5 test suite under a Maven or Gradle build.
- **CI:** run the build and tests on every push (e.g. GitHub Actions).
- **Spring Boot API:** REST endpoints to record purchases and manage tax rules.
- **PostgreSQL:** store purchases and rules, with constraints that block overlapping rule dates.
- **Cassandra / Redis reporting:** Cassandra for high-volume, append-only purchase history and reporting reads; Redis to cache active tax rules.
- **Load testing:** measure purchase throughput and rule-lookup latency under realistic traffic.
- **Monitoring:** metrics, logs and alerts for errors such as missing or overlapping rules.

Study notes are in [NOTES.md](NOTES.md).
