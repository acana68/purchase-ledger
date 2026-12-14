// BigDecimal = exact decimal numbers for money (no rounding errors like double)
import java.math.BigDecimal;
// RoundingMode = the rule for rounding money to cents (HALF_UP = normal rounding)
import java.math.RoundingMode;
// LocalDate = a calendar date, used to pick the rule in effect on the purchase date
import java.time.LocalDate;
// List = an ordered collection; we keep every tax rule in one
import java.util.List;

// TaxCalculator = holds all tax rules and finds the right one for a purchase
// Why here: keeps all tax logic in one place instead of scattered across the app
// Job link: Apple's Commerce team handles "dissimilar taxation... country specific" rules; this is that lookup in miniature
public class TaxCalculator {

    // every tax rule we know about, for all countries and product types
    // Why here: rules are DATA, so adding a new law = adding a rule to this list, not rewriting code
    private final List<TaxRule> rules;

    // constructor: the calculator is handed its rules when it's created
    // Why here: whoever builds the calculator decides which rules exist (later, they'll come from a database)
    public TaxCalculator(List<TaxRule> rules) {
        this.rules = rules;
    }

    // findRule = find the ONE rule that matches this country, product type, and date
    // Why here: the right tax depends on all three; a purchase from 2023 must use 2023's rule
    // Job link: "requirements... change quickly as legislative bodies update local laws"
    public TaxRule findRule(Country country, ProductType productType, LocalDate date) {

        // loop through every rule, one at a time
        for (TaxRule rule : rules) {

            // a rule matches only if ALL three line up: same country AND same product type AND active on this date
            // == works for enums because each enum value exists exactly once
            // && = "and"; if an earlier check is false, Java skips the rest (short-circuit)
            if (rule.getCountry() == country
                    && rule.getProductType() == productType
                    && rule.isActiveOn(date)) {
                return rule;   // found it: hand it back and stop the method here
            }
        }

        // we only reach this line if NO rule matched
        // throw = stop and report an error instead of guessing
        // Why here: silently returning 0 tax would be a real financial bug
        throw new IllegalArgumentException(
                "No tax rule for " + country + " " + productType + " on " + date);
    }

    // calculateTax = price × the matching rule's rate, rounded to cents
    // Job link: accounting systems must balance to the penny across millions of purchases
    public BigDecimal calculateTax(Country country, ProductType productType,
                                   LocalDate date, BigDecimal price) {

        // step 1: find the rule that applies (throws an error if none exists)
        TaxRule rule = findRule(country, productType, date);

        // step 2: multiply price by the rate; BigDecimal uses .multiply() instead of *
        BigDecimal rawTax = price.multiply(rule.getRate());

        // step 3: round to 2 decimal places (cents) with normal rounding
        // Why here: 9.99 × 0.19 = 1.8981, but you can't charge a fraction of a cent
        return rawTax.setScale(2, RoundingMode.HALF_UP);
    }
}