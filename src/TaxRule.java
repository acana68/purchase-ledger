import java.math.BigDecimal;
import java.time.LocalDate;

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
        this.country = country;
        this.productType = productType;
        this.rate = rate;
        this.effectiveFrom = effectiveFrom;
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

    // toString = controls what prints when you println a TaxRule
    // Why here: lets us quickly see a rule while testing and debugging (e.g. "DE APP 0.19 from 2024-01-01 to null")
    // Job link: the posting mentions triaging and debugging issues; readable output makes it fast to spot a wrong rule
    @Override
    public String toString() {
        return country + " " + productType + " " + rate
                + " from " + effectiveFrom + " to " + effectiveTo;
    }
}

// From Step 2:
// What you can now explain in an interview:

// Why BigDecimal and not double for money: double has rounding errors, and BigDecimal is exact. Accounting has to balance.
// Immutability: every field is final with no setters. When a law changes, you add a new rule instead of editing the old one, so past purchases and audits stay correct.
// Effective dates: each rule knows when it applies, so a tax change can even be scheduled ahead of time.
// Null-safety and short-circuiting: checking effectiveTo != null && first prevents a NullPointerException.