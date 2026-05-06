package com.miniledger.domain;

public record DeadLetterEntry(int lineNumber, String rawRow, String reasonCode) {
}
