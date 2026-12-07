package br.beanascigom.binarysearch.model;

import java.math.BigDecimal;
import java.time.Instant;

public record ExchangeRate(
        String baseCurrency,
        String quoteCurrency,
        BigDecimal bid,
        BigDecimal ask,
        BigDecimal high,
        BigDecimal low,
        Instant timestamp
) {
}
