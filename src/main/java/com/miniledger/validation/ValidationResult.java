package com.miniledger.validation;

import com.miniledger.domain.Transaction;

public final class ValidationResult {
    private final Transaction transaction;
    private final String reasonCode;

    private ValidationResult(Transaction transaction, String reasonCode) {
        this.transaction = transaction;
        this.reasonCode = reasonCode;
    }

    public static ValidationResult valid(Transaction transaction) {
        return new ValidationResult(transaction, null);
    }

    public static ValidationResult invalid(String reasonCode) {
        return new ValidationResult(null, reasonCode);
    }

    public boolean isInvalid() {
        return reasonCode != null;
    }

    public Transaction transaction() {
        return transaction;
    }

    public String reasonCode() {
        return reasonCode;
    }
}
