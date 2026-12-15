// What: says this class belongs to the com.arditcana.ledger package.
// Why here: Maven and Spring Boot find classes by package. The folder path must match this line exactly.
// Job link: real codebases at Apple group code into packages (like com.apple.commerce.tax) so big teams don't collide on class names.
package com.arditcana.ledger;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class TaxRule {
     // All fields are final: a rule never changes after it's created.
    // Why here: when a law changes, we ADD a new rule instead of editing the old one, so past purchases keep their correct tax.
    // Job link: accounting and tax reporting need an accurate history; editing old rules would make past reports wrong.

    // which country this rule applies to; uses the Country enum so only valid countries are allowed
    private final Country country;

    // which kind of product this rule applies to (APP, MUSIC...); countries tax product types differently
    private final ProductType productType;

    // the tax rate as an exact decimal, e.g. 0.19 = 19%; BigDecimal because this is money math
    private final BigDecimal rate;

    // first day this rule is in effect
    private final LocalDate effectiveFrom;

    // last day this rule is in effect; null means "no end date, still active"
    // Job link: lets a new law be scheduled ahead of time without breaking current purchases
    private final LocalDate effectiveTo;



//constructor:

    // constructor: builds a rule with all 5 values; there are no setters, so this is the only time they're set
    // Why here: forces every rule to be complete and valid from the moment it exists
    public TaxRule(Country country, ProductType productType, BigDecimal rate,
                   LocalDate effectiveFrom, LocalDate effectiveTo) {
        // Objects.requireNonNull = fail right here if a required value is missing
        // Prevents: an incomplete rule that only crashes later, in the middle of taxing a purchase.
        // Why it matters: a bad rule should be rejected when it's loaded, not discovered at checkout.
        this.country = Objects.requireNonNull(country, "country");
        this.productType = Objects.requireNonNull(productType, "productType");
        this.rate = Objects.requireNonNull(rate, "rate");
        // the rate must be a fraction from 0 up to (not including) 1: 0.19 means 19%
        // Prevents: a typo like 19 instead of 0.19 (tax 189.81 on a 9.99 app) or a negative rate (negative tax).
        // Why it matters: one bad rate overcharges or undercharges every purchase in that country.
        if (rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("Tax rate must be from 0 up to 1 (0.19 = 19%): " + rate);
        }
        this.effectiveFrom = Objects.requireNonNull(effectiveFrom, "effectiveFrom");
        // effectiveTo may be null on purpose ("still active"), but it can't end before it starts
        // Prevents: a rule with backwards dates that can never match, so it silently does nothing.
        // Why it matters: a law that "exists" in the data but never applies means wrong tax with no error.
        if (effectiveTo != null && effectiveTo.isBefore(effectiveFrom)) {
            throw new IllegalArgumentException(
                    "Tax rule ends (" + effectiveTo + ") before it starts (" + effectiveFrom + ")");
        }
        this.effectiveTo = effectiveTo;
    }

       // getter: hands back this rule's country so the calculator can check if it matches a purchase
    // Country = the return type (what this method gives back)
    public Country getCountry() {
        return country;
    }

    public ProductType getProductType() {
        return productType;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }


    // isActiveOn = does this rule apply on the given date?
    // Why here: the calculator uses this to pick the rule that was in effect on the purchase date.
    // Job link: when a law changes, purchases before the change use the old rate and purchases after use the new one.
    public boolean isActiveOn(LocalDate date) {
        // 1. if date is before effectiveFrom → return false
        if (date.isBefore(effectiveFrom)) {
            return false;
        }
        // 2. if effectiveTo is not null AND date is after effectiveTo → return false
        if (effectiveTo != null && date.isAfter(effectiveTo)) {
            return false;
        }
        // 3. otherwise → return true
        return true;
    }

    // overlaps = could this rule and another one BOTH apply to the same purchase?
    // true when they're for the same country and product type AND their date ranges share at least one day
    // (each one starts on or before the other ends; a null end date means "never ends")
    // Why here: the calculator uses this to reject overlapping rules as soon as they are loaded.
    public boolean overlaps(TaxRule other) {
        return country == other.country
                && productType == other.productType
                && (other.effectiveTo == null || !effectiveFrom.isAfter(other.effectiveTo))
                && (effectiveTo == null || !other.effectiveFrom.isAfter(effectiveTo));
    }

    // toString = controls what prints when you println a TaxRule
    // Why here: lets us quickly see a rule while testing and debugging (e.g. "DE APP 0.19 from 2024-01-01 to null")
    // Job link: the posting mentions triaging and debugging issues; readable output makes it fast to spot a wrong rule
    @Override
    public String toString() {
        return country + " " + productType + " " + rate
                + " from " + effectiveFrom + " to " + effectiveTo;
    }
}
