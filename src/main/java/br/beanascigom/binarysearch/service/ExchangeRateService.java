package br.beanascigom.binarysearch.service;

import br.beanascigom.binarysearch.client.AwesomeApiClient;
import br.beanascigom.binarysearch.exception.InvalidExchangeRateRequestException;
import br.beanascigom.binarysearch.mapper.AwesomeApiExchangeRateMapper;
import br.beanascigom.binarysearch.model.ExchangeRate;
import org.springframework.stereotype.Service;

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
