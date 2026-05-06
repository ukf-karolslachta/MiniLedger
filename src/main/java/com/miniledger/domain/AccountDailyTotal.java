package com.miniledger.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountDailyTotal(String accountId, LocalDate bookingDate, BigDecimal totalChf) {
}
