package com.miniledger.processing;

import com.miniledger.domain.AccountDailyTotal;
import com.miniledger.domain.DeadLetterEntry;
import com.miniledger.domain.Metrics;
import com.miniledger.domain.ProcessingReport;
import com.miniledger.domain.RawTransactionRow;
import com.miniledger.domain.Transaction;
import com.miniledger.service.ExchangeRateProvider;
import com.miniledger.validation.ValidationResult;
import com.miniledger.validation.TransactionValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LedgerProcessor {
    private final TransactionValidator validator = new TransactionValidator();
    private final ExchangeRateProvider exchangeRateProvider;

    public LedgerProcessor(ExchangeRateProvider exchangeRateProvider) {
        this.exchangeRateProvider = exchangeRateProvider;
    }

    public ProcessingReport process(List<RawTransactionRow> rows) {
        List<DeadLetterEntry> deadLetters = new ArrayList<>();
        Map<TotalKey, BigDecimal> totals = new LinkedHashMap<>();
        int validRows = 0;
        int enrichedRows = 0;

        for (RawTransactionRow row : rows) {
            ValidationResult result = validator.validate(row);
            if (result.isInvalid()) {
                deadLetters.add(new DeadLetterEntry(row.lineNumber(), row.originalRow(), result.reasonCode()));
                continue;
            }

            validRows++;
            Transaction transaction = result.transaction();
            LocalDate bookingDate = transaction.timestamp().atZone(ZoneOffset.UTC).toLocalDate();
            BigDecimal rate = exchangeRateProvider.rateToChf(transaction.currency(), bookingDate).orElse(null);

            if (rate == null) {
                deadLetters.add(new DeadLetterEntry(row.lineNumber(), row.originalRow(), "MISSING_RATE"));
                continue;
            }

            BigDecimal converted = transaction.amount()
                    .multiply(rate)
                    .setScale(2, RoundingMode.HALF_UP);

            totals.merge(
                    new TotalKey(transaction.accountId(), bookingDate),
                    converted,
                    BigDecimal::add
            );
            enrichedRows++;
        }

        List<AccountDailyTotal> sortedTotals = totals.entrySet().stream()
                .map(entry -> new AccountDailyTotal(
                        entry.getKey().accountId(),
                        entry.getKey().bookingDate(),
                        entry.getValue().setScale(2, RoundingMode.HALF_UP)
                ))
                .sorted(Comparator
                        .comparing(AccountDailyTotal::accountId)
                        .thenComparing(AccountDailyTotal::bookingDate))
                .toList();

        Metrics metrics = new Metrics(
                rows.size(),
                validRows,
                rows.size() - validRows,
                enrichedRows,
                deadLetters.size()
        );

        return new ProcessingReport(sortedTotals, metrics, deadLetters);
    }

    private record TotalKey(String accountId, LocalDate bookingDate) {
    }
}
