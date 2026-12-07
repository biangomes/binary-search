package br.beanascigom.binarysearch.service;

import br.beanascigom.binarysearch.client.AwesomeApiClient;
import br.beanascigom.binarysearch.dto.AwesomeApiExchangeRateResponse;
import br.beanascigom.binarysearch.exception.InvalidExchangeRateRequestException;
import br.beanascigom.binarysearch.mapper.AwesomeApiExchangeRateMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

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
}
