package com.miniledger.csv;

import com.miniledger.domain.RawTransactionRow;

import java.util.ArrayList;
import java.util.List;

public final class CsvTransactionReader {
    public List<RawTransactionRow> read(List<String> lines) {
        List<RawTransactionRow> rows = new ArrayList<>();
        if (lines.isEmpty()) {
            return rows;
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) {
                continue;
            }
            rows.add(new RawTransactionRow(i + 1, splitCsvLine(line)));
        }
        return rows;
    }

    private List<String> splitCsvLine(String line) {
        String[] parts = line.split(",", -1);
        List<String> values = new ArrayList<>(parts.length);
        for (String part : parts) {
            values.add(part.trim());
        }
        return values;
    }
}
