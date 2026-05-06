package com.miniledger.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Transaction(
        String transactionId,
        String accountId,
        Instant timestamp,
        BigDecimal amount,
        String currency,
        String merchant,
        String category
) {
}
