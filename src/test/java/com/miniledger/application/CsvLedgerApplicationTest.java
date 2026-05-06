package com.miniledger.application;

import com.miniledger.fx.FixedExchangeRateProvider;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvLedgerApplicationTest {
    @Test
    void rendersExpectedReportForExampleInput() throws Exception {
        CsvLedgerApplication application = new CsvLedgerApplication(new FixedExchangeRateProvider());

        String report = application.run(Path.of("src/test/resources/input/example_transactions.csv"));

        assertEquals("""
                AGGREGATES
                account_id,date,total_chf
                A1,2026-04-28,140.00
                A2,2026-04-29,78.40

                METRICS
                input_rows=6
                valid_rows=4
                invalid_rows=2
                enriched_rows=3
                dead_letter_rows=3

                DEAD_LETTERS
                line_number,reason_code,raw_row
                5,MISSING_RATE,t4,A2,2026-04-29T12:00:00Z,12.00,GBP,Tesco,retail
                6,MISSING_ACCOUNT_ID,t5,,2026-04-29T12:10:00Z,10.00,CHF,Migros,groceries
                7,ZERO_AMOUNT,t6,A1,2026-04-28T12:30:00Z,0,CHF,Coop,groceries""", report);
    }
}
