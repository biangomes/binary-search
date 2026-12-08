package br.beanascigom.binarysearch.service;

import br.beanascigom.binarysearch.client.AwesomeApiClient;
import br.beanascigom.binarysearch.dto.AwesomeApiExchangeRateResponse;
import br.beanascigom.binarysearch.exception.InvalidExchangeRateRequestException;
import br.beanascigom.binarysearch.mapper.AwesomeApiExchangeRateMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ExchangeRateServiceTest {

    private final AwesomeApiClient client = mock(AwesomeApiClient.class);
    private final AwesomeApiExchangeRateMapper mapper = mock(AwesomeApiExchangeRateMapper.class);
    private final ExchangeRateService service = new ExchangeRateService(client, mapper);

    @Test
    void shouldRejectInvalidRequestBeforeCallingClient() {
        assertThrows(
                InvalidExchangeRateRequestException.class,
                () -> service.findExchangeRates("US", "BRL", 30)
        );

        verifyNoInteractions(client, mapper);
    }

    @Test
    void shouldNormalizeRequestAndCallClient() {
        when(client.getDailyRates("USD", "BRL", 30)).thenReturn(List.of());
        when(mapper.toDomain(List.<AwesomeApiExchangeRateResponse>of(), "USD", "BRL"))
                .thenReturn(List.of());

        service.findExchangeRates("usd", "brl", 30);

        verify(client).getDailyRates("USD", "BRL", 30);
        verify(mapper).toDomain(List.of(), "USD", "BRL");
    }

    @Test
    void shouldRejectInvalidRangeBeforeCallingClient() {
        assertThrows(
                InvalidExchangeRateRequestException.class,
                () -> service.findExchangeRatesBetweenTwoValues(
                        "USD",
                        "BRL",
                        30,
                        new BigDecimal("5.80"),
                        new BigDecimal("5.70")
                )
        );

        assertThrows(
                InvalidExchangeRateRequestException.class,
                () -> service.findExchangeRatesBetweenTwoValues(
                        "USD",
                        "BRL",
                        30,
                        new BigDecimal("-1"),
                        new BigDecimal("5.70")
                )
        );

        assertThrows(
                InvalidExchangeRateRequestException.class,
                () -> service.findExchangeRatesBetweenTwoValues(
                        "USD",
                        "BRL",
                        30,
                        null,
                        new BigDecimal("5.70")
                )
        );

        verifyNoInteractions(client, mapper);
    }

    @Test
    void shouldReturnInclusiveRangeSortedByBidAndIncludeDuplicates() {
        List<AwesomeApiExchangeRateResponse> externalRates = List.of();
        List<br.beanascigom.binarysearch.model.ExchangeRate> rates = List.of(
                rate("5.80"),
                rate("5.70"),
                rate("5.70"),
                rate("5.90")
        );
        when(client.getDailyRates("USD", "BRL", 30)).thenReturn(externalRates);
        when(mapper.toDomain(externalRates, "USD", "BRL")).thenReturn(rates);

        var result = service.findExchangeRatesBetweenTwoValues(
                "USD",
                "BRL",
                30,
                new BigDecimal("5.70"),
                new BigDecimal("5.80")
        );

        assertEquals(
                List.of(rate("5.70"), rate("5.70"), rate("5.80")),
                result
        );
    }

    @Test
    void shouldReturnEmptyRangeWhenNoBidMatches() {
        List<AwesomeApiExchangeRateResponse> externalRates = List.of();
        List<br.beanascigom.binarysearch.model.ExchangeRate> rates = List.of(rate("5.70"));
        when(client.getDailyRates("USD", "BRL", 30)).thenReturn(externalRates);
        when(mapper.toDomain(externalRates, "USD", "BRL")).thenReturn(rates);

        var result = service.findExchangeRatesBetweenTwoValues(
                "USD",
                "BRL",
                30,
                new BigDecimal("6.00"),
                new BigDecimal("6.10")
        );

        assertEquals(List.of(), result);
    }

    private br.beanascigom.binarysearch.model.ExchangeRate rate(String bid) {
        return new br.beanascigom.binarysearch.model.ExchangeRate(
                "USD",
                "BRL",
                new BigDecimal(bid),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                Instant.EPOCH
        );
    }
}
