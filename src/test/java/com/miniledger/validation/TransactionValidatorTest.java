package com.miniledger.validation;

import com.miniledger.domain.RawTransactionRow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionValidatorTest {
    private final TransactionValidator validator = new TransactionValidator();

    @Test
    void acceptsValidTransaction() {
        ValidationResult result = validator.validate(row("t1", "A1", "2026-04-28T10:15:00Z", "100.00", "USD", "Amazon", "retail"));

        assertFalse(result.isInvalid());
        assertEquals("A1", result.transaction().accountId());
        assertEquals("USD", result.transaction().currency());
    }

    @Test
    void rejectsMissingAccountId() {
        ValidationResult result = validator.validate(row("t5", "", "2026-04-29T12:10:00Z", "10.00", "CHF", "Migros", "groceries"));

        assertTrue(result.isInvalid());
        assertEquals("MISSING_ACCOUNT_ID", result.reasonCode());
    }

    @Test
    void rejectsZeroAmount() {
        ValidationResult result = validator.validate(row("t6", "A1", "2026-04-28T12:30:00Z", "0", "CHF", "Coop", "groceries"));

        assertTrue(result.isInvalid());
        assertEquals("ZERO_AMOUNT", result.reasonCode());
    }

    @Test
    void rejectsBadTimestamp() {
        ValidationResult result = validator.validate(row("t7", "A1", "2026-04-28 12:30:00", "10.00", "CHF", "Coop", "groceries"));

        assertTrue(result.isInvalid());
        assertEquals("INVALID_TIMESTAMP", result.reasonCode());
    }

    private RawTransactionRow row(String... values) {
        return new RawTransactionRow(2, List.of(values));
    }
}
