# Notes

## From Step 2: what I can now explain in an interview

- **Why BigDecimal and not double for money:** double has rounding errors, and BigDecimal is exact. Accounting has to balance.
- **Immutability:** every field is final with no setters. When a law changes, you add a new rule instead of editing the old one, so past purchases and audits stay correct.
- **Effective dates:** each rule knows when it applies, so a tax change can even be scheduled ahead of time.
- **Null-safety and short-circuiting:** checking `effectiveTo != null &&` first prevents a NullPointerException.
