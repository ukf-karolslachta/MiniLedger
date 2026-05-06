package com.miniledger.processing;

import com.miniledger.domain.ProcessingReport;
import com.miniledger.domain.RawTransactionRow;
import com.miniledger.fx.FixedExchangeRateProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LedgerProcessorTest {
    private final LedgerProcessor processor = new LedgerProcessor(new FixedExchangeRateProvider());

    @Test
    void aggregatesDailyTotalsInSortedOrder() {
        List<RawTransactionRow> rows = List.of(
                row(2, "t1", "A2", "2026-04-29T09:30:00Z", "80.00", "EUR", "UBS", "banking"),
                row(3, "t2", "A1", "2026-04-28T11:00:00Z", "50.00", "CHF", "Coop", "groceries"),
                row(4, "t3", "A1", "2026-04-28T10:15:00Z", "100.00", "USD", "Amazon", "retail")
        );

        ProcessingReport report = processor.process(rows);

        assertEquals(2, report.totals().size());
        assertEquals("A1", report.totals().get(0).accountId());
        assertEquals("140.00", report.totals().get(0).totalChf().toPlainString());
        assertEquals("A2", report.totals().get(1).accountId());
        assertEquals("78.40", report.totals().get(1).totalChf().toPlainString());
    }

    @Test
    void sendsMissingRateRowsToDeadLetter() {
        ProcessingReport report = processor.process(List.of(
                row(2, "t4", "A2", "2026-04-29T12:00:00Z", "12.00", "GBP", "Tesco", "retail")
        ));

        assertEquals(0, report.totals().size());
        assertEquals(1, report.deadLetters().size());
        assertEquals("MISSING_RATE", report.deadLetters().get(0).reasonCode());
        assertEquals(1, report.metrics().validRows());
        assertEquals(0, report.metrics().invalidRows());
        assertEquals(0, report.metrics().enrichedRows());
        assertEquals(1, report.metrics().deadLetterRows());
    }

    private RawTransactionRow row(int lineNumber, String... values) {
        return new RawTransactionRow(lineNumber, List.of(values));
    }
}
