package com.miniledger.fx;

import com.miniledger.service.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

public final class FixedExchangeRateProvider implements ExchangeRateProvider {
    private final Map<RateKey, BigDecimal> rates = Map.of(
            new RateKey("USD", LocalDate.parse("2026-04-28")), new BigDecimal("0.90"),
            new RateKey("EUR", LocalDate.parse("2026-04-29")), new BigDecimal("0.98")
    );

    @Override
    public Optional<BigDecimal> rateToChf(String currency, LocalDate date) {
        if ("CHF".equals(currency)) {
            return Optional.of(BigDecimal.ONE);
        }
        return Optional.ofNullable(rates.get(new RateKey(currency, date)));
    }

    private record RateKey(String currency, LocalDate date) {
    }
}
