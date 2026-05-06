package com.miniledger.application;

import com.miniledger.csv.CsvTransactionReader;
import com.miniledger.domain.ProcessingReport;
import com.miniledger.processing.LedgerProcessor;
import com.miniledger.reporting.ReportRenderer;
import com.miniledger.service.ExchangeRateProvider;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvLedgerApplication {
    private final CsvTransactionReader reader;
    private final LedgerProcessor processor;
    private final ReportRenderer renderer;

    public CsvLedgerApplication(ExchangeRateProvider exchangeRateProvider) {
        this.reader = new CsvTransactionReader();
        this.processor = new LedgerProcessor(exchangeRateProvider);
        this.renderer = new ReportRenderer();
    }

    public String run(Path inputFile) throws IOException {
        try (var lines = Files.lines(inputFile)) {
            List<String> csvLines = lines.toList();
            ProcessingReport report = processor.process(reader.read(csvLines));
            return renderer.render(report);
        }
    }
}
