# Mini Ledger

Java 17 implementation of the "Mini Ledger" assignment from `MiniLedger_1.0.pdf`.

## What the program does

- Reads CSV payment transactions from a file.
- Validates each row into a domain model.
- Converts valid transaction amounts into CHF through an exchange-rate provider.
- Aggregates daily CHF totals by `account_id`.
- Produces deterministic text output.
- Tracks processing metrics and a dead-letter list for invalid rows.

## Assumptions

- The CSV format is exactly the one from the assignment and does not contain quoted commas.
- Aggregates are sorted by `account_id` and then by UTC booking date.
- Dead letters preserve input order.
- `valid_rows` means rows that pass field-level validation.
- `invalid_rows` counts only field-level validation failures.
- Rows with missing FX rates are still added to the dead-letter list and counted in `dead_letter_rows`.
- `enriched_rows` counts rows that were successfully converted to CHF and included in aggregates.

## Run

```bash
mvn test
mvn -q compile exec:java -Dexec.args="input/sample_transactions.csv"
```

## Output format

The application prints three sections:

1. `AGGREGATES`
2. `METRICS`
3. `DEAD_LETTERS`
