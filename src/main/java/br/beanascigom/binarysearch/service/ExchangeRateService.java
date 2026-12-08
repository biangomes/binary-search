package br.beanascigom.binarysearch.service;

import br.beanascigom.binarysearch.client.AwesomeApiClient;
import br.beanascigom.binarysearch.exception.InvalidExchangeRateRequestException;
import br.beanascigom.binarysearch.mapper.AwesomeApiExchangeRateMapper;
import br.beanascigom.binarysearch.model.ExchangeRate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ExchangeRateService {

    private final AwesomeApiClient client;
    private final AwesomeApiExchangeRateMapper mapper;

    public ExchangeRateService(AwesomeApiClient client, AwesomeApiExchangeRateMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    public List<ExchangeRate> findExchangeRates(String baseCurrency, String quoteCurrency, Integer limit) {
        String normalizedBase = validateCurrency(baseCurrency, "baseCurrency");
        String normalizedQuote = validateCurrency(quoteCurrency, "quoteCurrency");
        validateLimit(limit);

        return mapper.toDomain(
                client.getDailyRates(normalizedBase, normalizedQuote, limit),
                normalizedBase,
                normalizedQuote
        );
    }

    public List<ExchangeRate> findExchangeRatesBetweenTwoValues(
        String baseCurrency,
        String quoteCurrency,
        Integer limit,
        BigDecimal minValue,
        BigDecimal maxValue
    ) {
        String normalizedBase = validateCurrency(baseCurrency, "baseCurrency");
        String normalizedQuote = validateCurrency(quoteCurrency, "quoteCurrency");
        validateLimit(limit);
        validateRange(minValue, maxValue);

        var exchangeRates = new ArrayList<>(mapper.toDomain(
                client.getDailyRates(normalizedBase, normalizedQuote, limit),
                normalizedBase,
                normalizedQuote
        ));
        exchangeRates.sort(Comparator.comparing(ExchangeRate::bid));

        int fromIndex = lowerBound(exchangeRates, minValue);
        int toIndex = upperBound(exchangeRates, maxValue);
        return List.copyOf(exchangeRates.subList(fromIndex, toIndex));
    }

    private void validateRange(BigDecimal minValue, BigDecimal maxValue) {
        if (minValue == null || maxValue == null
                || minValue.signum() < 0
                || maxValue.signum() < 0
                || minValue.compareTo(maxValue) > 0) {
            throw new InvalidExchangeRateRequestException("Parâmetros de intervalo inválidos");
        }
    }

    private int lowerBound(List<ExchangeRate> exchangeRates, BigDecimal value) {
        int left = 0;
        int right = exchangeRates.size();

        while (left < right) {
            int middle = left + (right - left) / 2;
            if (exchangeRates.get(middle).bid().compareTo(value) < 0) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
    }

    private int upperBound(List<ExchangeRate> exchangeRates, BigDecimal value) {
        int left = 0;
        int right = exchangeRates.size();

        while (left < right) {
            int middle = left + (right - left) / 2;
            if (exchangeRates.get(middle).bid().compareTo(value) <= 0) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
    }

    private String validateCurrency(String currency, String field) {
        if (currency == null || !currency.trim().matches("[A-Za-z]{3}")) {
            throw new InvalidExchangeRateRequestException("Parâmetro inválido: " + field);
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }

    private void validateLimit(Integer limit) {
        if (limit == null || limit < 1 || limit > 360) {
            throw new InvalidExchangeRateRequestException("Parâmetro inválido: limit");
        }
    }
}
