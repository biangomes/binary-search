package br.beanascigom.binarysearch.mapper;

import br.beanascigom.binarysearch.dto.AwesomeApiExchangeRateResponse;
import br.beanascigom.binarysearch.exception.InvalidExternalResponseException;
import br.beanascigom.binarysearch.model.ExchangeRate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Component
public class AwesomeApiExchangeRateMapper {

    private static final long MILLISECONDS_THRESHOLD = 1_000_000_000_000L;

    public List<ExchangeRate> toDomain(
            List<AwesomeApiExchangeRateResponse> responses,
            String baseCurrency,
            String quoteCurrency
    ) {
        if (responses == null) {
            throw new InvalidExternalResponseException("Resposta externa ausente");
        }

        String normalizedBase = normalizeCurrency(baseCurrency);
        String normalizedQuote = normalizeCurrency(quoteCurrency);

        return responses.stream()
                .map(response -> toDomain(response, normalizedBase, normalizedQuote))
                .toList();
    }

    private ExchangeRate toDomain(
            AwesomeApiExchangeRateResponse response,
            String baseCurrency,
            String quoteCurrency
    ) {
        if (response == null) {
            throw new InvalidExternalResponseException("Registro externo ausente");
        }

        validateResponseCurrency(response.code(), baseCurrency, "base");
        validateResponseCurrency(response.codein(), quoteCurrency, "quote");

        return new ExchangeRate(
                baseCurrency,
                quoteCurrency,
                parseDecimal(response.bid(), "bid"),
                parseDecimal(response.ask(), "ask"),
                parseDecimal(response.high(), "high"),
                parseDecimal(response.low(), "low"),
                parseTimestamp(response.timestamp())
        );
    }

    private void validateResponseCurrency(String value, String expected, String field) {
        if (value != null && !value.isBlank() && !expected.equalsIgnoreCase(value.trim())) {
            throw new InvalidExternalResponseException(
                    "Moeda externa inválida para o campo " + field
            );
        }
    }

    private BigDecimal parseDecimal(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidExternalResponseException("Valor externo ausente: " + field);
        }

        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            throw new InvalidExternalResponseException(
                    "Valor externo inválido: " + field,
                    exception
            );
        }
    }

    private Instant parseTimestamp(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidExternalResponseException("Timestamp externo ausente");
        }

        try {
            long unixValue = Long.parseLong(value.trim());
            if (unixValue < 0) {
                throw new InvalidExternalResponseException("Timestamp externo negativo");
            }

            return unixValue >= MILLISECONDS_THRESHOLD
                    ? Instant.ofEpochMilli(unixValue)
                    : Instant.ofEpochSecond(unixValue);
        } catch (NumberFormatException | DateTimeException | ArithmeticException exception) {
            throw new InvalidExternalResponseException(
                    "Timestamp externo inválido",
                    exception
            );
        }
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || !currency.trim().matches("[A-Za-z]{3}")) {
            throw new InvalidExternalResponseException("Código de moeda inválido");
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}
