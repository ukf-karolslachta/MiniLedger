package com.miniledger.validation;

import com.miniledger.domain.RawTransactionRow;
import com.miniledger.domain.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TransactionValidator {
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^[A-Z]{3}$");

    public ValidationResult validate(RawTransactionRow row) {
        String transactionId = row.column(0);
        if (transactionId.isEmpty()) {
            return ValidationResult.invalid("MISSING_TXN_ID");
        }

        String accountId = row.column(1);
        if (accountId.isEmpty()) {
            return ValidationResult.invalid("MISSING_ACCOUNT_ID");
        }

        Instant timestamp;
        try {
            timestamp = Instant.parse(row.column(2));
        } catch (DateTimeParseException ex) {
            return ValidationResult.invalid("INVALID_TIMESTAMP");
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(row.column(3));
        } catch (NumberFormatException ex) {
            return ValidationResult.invalid("INVALID_AMOUNT");
        }
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return ValidationResult.invalid("ZERO_AMOUNT");
        }

        String currency = row.column(4).toUpperCase(Locale.ROOT);
        if (!CURRENCY_PATTERN.matcher(currency).matches()) {
            return ValidationResult.invalid("INVALID_CURRENCY");
        }

        Transaction transaction = new Transaction(
                transactionId,
                accountId,
                timestamp,
                amount,
                currency,
                row.column(5),
                row.column(6)
        );
        return ValidationResult.valid(transaction);
    }
}
