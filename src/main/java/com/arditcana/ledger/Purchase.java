// What: says this class belongs to the com.arditcana.ledger package.
// Why here: Maven and Spring Boot find classes by package. The folder path must match this line exactly.
// Job link: real codebases at Apple group code into packages (like com.apple.commerce.tax) so big teams don't collide on class names.
package com.arditcana.ledger;
// BigDecimal = exact money math (no rounding errors like double)
import java.math.BigDecimal;
// LocalDate = the date the purchase happened
import java.time.LocalDate;
// UUID = a randomly generated unique ID, like "3f2a9c1e-..."
import java.util.UUID;
// Objects.requireNonNull = fail immediately if a required value is missing
import java.util.Objects;

// Purchase = one completed sale: what was bought, where, when, and how much (price, tax, total)
// Why here: this is the record the ledger keeps; every financial report is built from these
// Job link: Apple's Commerce team "accounts for each purchase across many different reporting and financial systems"
public class Purchase {

    // unique ID for this purchase
    // Why here: two purchases can look identical (same app, price, day); the ID tells them apart
    // Job link: at huge scale, every record needs a unique ID so systems can track and reconcile it
    private final String id;

    // what kind of product was bought (APP, MUSIC...)
    private final ProductType productType;

    // which country the purchase happened in (decides which tax rule applies)
    private final Country country;

    // the date of the purchase (decides WHICH version of the tax rule applies)
    private final LocalDate date;

    // the price before tax
    private final BigDecimal price;

    // the tax charged, calculated once and saved forever
    // Why here: if the law changes later, this purchase must keep the tax it was ACTUALLY charged
    private final BigDecimal tax;

    // price + tax
    private final BigDecimal total;

    // all fields are final: a completed purchase is a historical record and must never change
    // Job link: accounting records are append-only; mistakes are fixed with new entries, never by editing old ones

    // constructor: builds a purchase and calculates its tax right away using the calculator
    // Why here: tax is locked in at the moment of purchase, using the rule active on that date
    // The calculator is passed in (not created here) = simple dependency injection; makes it easy to swap or test
    public Purchase(ProductType productType, Country country, LocalDate date,
                    BigDecimal price, TaxCalculator calculator) {
        // check every input BEFORE building the record
        // Prevents: a broken purchase being stored. Because purchases are immutable, a bad one
        // could never be corrected in place.
        // Why it matters: the ledger is the source for every financial report; garbage in stays forever.
        Objects.requireNonNull(productType, "productType");
        Objects.requireNonNull(country, "country");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(calculator, "calculator");
        // Prevents: negative sales (and negative tax). Refunds should be their own records, not negative purchases.
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Price cannot be negative: " + price);
        }
        // Prevents: fractions of a cent (9.999), which would give a total like 11.899 that no one can pay.
        // stripTrailingZeros() so 9.990 still counts as a valid 2-decimal price
        if (price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Price has more than 2 decimals: " + price);
        }

        // UUID.randomUUID() makes a new unique ID; toString() turns it into text
        this.id = UUID.randomUUID().toString();
        this.productType = productType;
        this.country = country;
        this.date = date;
        // setScale(2) = always store exactly 2 decimals (10 → 10.00) so every amount in the ledger looks the same
        this.price = price.setScale(2);
        // ask the calculator for the tax on this exact country, product, date, and price
        this.tax = calculator.calculateTax(country, productType, date, this.price);
        // total = price + tax; BigDecimal uses .add() instead of +
        this.total = this.price.add(tax);
    }

    // getters only, no setters: purchases are immutable historical records
    public String getId() { return id; }
    public ProductType getProductType() { return productType; }
    public Country getCountry() { return country; }
    public LocalDate getDate() { return date; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getTax() { return tax; }
    public BigDecimal getTotal() { return total; }

    // toString = readable one-line summary for testing and debugging
    // substring(0, 8) = show only the first 8 characters of the long ID so it's easier to read
    @Override
    public String toString() {
        return id.substring(0, 8) + "  " + date + "  " + country + "  " + productType
                + "  price " + price + "  tax " + tax + "  total " + total;
    }
}