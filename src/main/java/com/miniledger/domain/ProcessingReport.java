package com.miniledger.domain;

import java.util.List;

public record ProcessingReport(List<AccountDailyTotal> totals, Metrics metrics, List<DeadLetterEntry> deadLetters) {
}
