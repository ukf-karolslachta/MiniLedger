package com.miniledger.reporting;

import com.miniledger.domain.AccountDailyTotal;
import com.miniledger.domain.DeadLetterEntry;
import com.miniledger.domain.Metrics;
import com.miniledger.domain.ProcessingReport;

import java.math.RoundingMode;
import java.util.StringJoiner;

public final class ReportRenderer {
    public String render(ProcessingReport report) {
        StringJoiner joiner = new StringJoiner(System.lineSeparator());
        joiner.add("AGGREGATES");
        joiner.add("account_id,date,total_chf");
        for (AccountDailyTotal total : report.totals()) {
            joiner.add(total.accountId() + "," + total.bookingDate() + "," + total.totalChf().setScale(2, RoundingMode.HALF_UP).toPlainString());
        }

        joiner.add("");
        joiner.add("METRICS");
        joiner.add("input_rows=" + report.metrics().inputRows());
        joiner.add("valid_rows=" + report.metrics().validRows());
        joiner.add("invalid_rows=" + report.metrics().invalidRows());
        joiner.add("enriched_rows=" + report.metrics().enrichedRows());
        joiner.add("dead_letter_rows=" + report.metrics().deadLetterRows());

        joiner.add("");
        joiner.add("DEAD_LETTERS");
        joiner.add("line_number,reason_code,raw_row");
        for (DeadLetterEntry deadLetter : report.deadLetters()) {
            joiner.add(deadLetter.lineNumber() + "," + deadLetter.reasonCode() + "," + deadLetter.rawRow());
        }

        return joiner.toString();
    }
}
