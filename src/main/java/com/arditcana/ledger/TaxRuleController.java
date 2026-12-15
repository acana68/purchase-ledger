package com.arditcana.ledger;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// What: @RestController means "this class answers HTTP requests, and return values become JSON".
// Why here: lets anyone see which tax rules are loaded, which is useful for checking a law change went in.
@RestController
public class TaxRuleController {

    private final TaxCalculator taxCalculator;

    // What: constructor injection again. Spring hands in the same shared calculator.
    public TaxRuleController(TaxCalculator taxCalculator) {
        this.taxCalculator = taxCalculator;
    }

    // What: GET /tax-rules returns every rule as JSON.
    @GetMapping("/tax-rules")
    public List<TaxRule> getTaxRules() {
        return taxCalculator.getRules();
    }
}
