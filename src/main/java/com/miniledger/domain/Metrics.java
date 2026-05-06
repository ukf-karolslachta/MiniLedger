package com.miniledger.domain;

public record Metrics(int inputRows, int validRows, int invalidRows, int enrichedRows, int deadLetterRows) {
}
