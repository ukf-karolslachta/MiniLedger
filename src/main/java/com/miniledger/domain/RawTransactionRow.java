package com.miniledger.domain;

import java.util.List;

public record RawTransactionRow(int lineNumber, List<String> columns) {
    public String column(int index) {
        return index < columns.size() ? columns.get(index) : "";
    }

    public String originalRow() {
        return String.join(",", columns);
    }
}
