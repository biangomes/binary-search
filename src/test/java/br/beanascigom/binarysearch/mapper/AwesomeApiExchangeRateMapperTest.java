package br.beanascigom.binarysearch.mapper;

import br.beanascigom.binarysearch.dto.AwesomeApiExchangeRateResponse;
import br.beanascigom.binarysearch.exception.InvalidExternalResponseException;
import br.beanascigom.binarysearch.model.ExchangeRate;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AwesomeApiExchangeRateMapperTest {

    private final AwesomeApiExchangeRateMapper mapper = new AwesomeApiExchangeRateMapper();

    @Test
    void shouldMapCompleteResponseWithSecondTimestamp() {
        AwesomeApiExchangeRateResponse response = response(
                "USD", "BRL", "5.734", "5.7279", "5.7276", "5.7282", "1618315045"
        );

        ExchangeRate result = mapper.toDomain(List.of(response), "usd", "brl").get(0);

        assertEquals("USD", result.baseCurrency());
        assertEquals(new BigDecimal("5.7276"), result.bid());
        assertEquals(Instant.ofEpochSecond(1618315045), result.timestamp());
    }

    @Test
    void shouldUseRequestedPairAndNormalizeMillisecondTimestamp() {
        AwesomeApiExchangeRateResponse response = response(
                null, null, "5.734", "5.7279", "5.7276", "5.7282", "1618315045000"
        );

        ExchangeRate result = mapper.toDomain(List.of(response), "USD", "BRL").get(0);

        assertEquals("USD", result.baseCurrency());
        assertEquals("BRL", result.quoteCurrency());
        assertEquals(Instant.ofEpochMilli(1618315045000L), result.timestamp());
    }

    @Test
    void shouldRejectInvalidExternalValue() {
        AwesomeApiExchangeRateResponse response = response(
                "USD", "BRL", "invalid", "5.7279", "5.7276", "5.7282", "1618315045"
        );

        assertThrows(
                InvalidExternalResponseException.class,
                () -> mapper.toDomain(List.of(response), "USD", "BRL")
        );
    }

    private AwesomeApiExchangeRateResponse response(
            String code,
            String codein,
            String high,
            String low,
            String bid,
            String ask,
            String timestamp
    ) {
        return new AwesomeApiExchangeRateResponse(
                code, codein, "Pair", high, low, bid, ask, timestamp, null
        );
    }
}
