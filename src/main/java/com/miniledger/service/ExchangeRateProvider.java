package com.miniledger.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface ExchangeRateProvider {
    Optional<BigDecimal> rateToChf(String currency, LocalDate date);
}
