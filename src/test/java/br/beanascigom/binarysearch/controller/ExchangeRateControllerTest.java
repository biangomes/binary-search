package br.beanascigom.binarysearch.controller;

import br.beanascigom.binarysearch.exception.GlobalExceptionHandler;
import br.beanascigom.binarysearch.exception.InvalidExchangeRateRequestException;
import br.beanascigom.binarysearch.service.ExchangeRateService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class ExchangeRateControllerTest {

    private final ExchangeRateService service = mock(ExchangeRateService.class);
    private final MockMvc mockMvc = standaloneSetup(new ExchangeRateController(service))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void shouldReturnBadRequestForInvalidLimit() throws Exception {
        doThrow(new InvalidExchangeRateRequestException("invalid limit"))
                .when(service).findExchangeRates("USD", "BRL", 0);

        mockMvc.perform(get("/api/v1/exchange-rates")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestForNonNumericLimit() throws Exception {
        mockMvc.perform(get("/api/v1/exchange-rates")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldSearchByInclusiveBidRange() throws Exception {
        when(service.findExchangeRatesBetweenTwoValues(
                "USD",
                "BRL",
                30,
                new BigDecimal("5.70"),
                new BigDecimal("5.80")
        )).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/exchange-rates/search")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "30")
                        .param("minValue", "5.70")
                        .param("maxValue", "5.80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findExchangeRatesBetweenTwoValues(
                "USD",
                "BRL",
                30,
                new BigDecimal("5.70"),
                new BigDecimal("5.80")
        );
    }

    @Test
    void shouldReturnBadRequestForInvalidSearchDecimal() throws Exception {
        mockMvc.perform(get("/api/v1/exchange-rates/search")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "30")
                        .param("minValue", "invalid")
                        .param("maxValue", "5.80"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturnBadRequestForMissingSearchBound() throws Exception {
        mockMvc.perform(get("/api/v1/exchange-rates/search")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "30")
                        .param("minValue", "5.70"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturnBadRequestForNegativeSearchBound() throws Exception {
        doThrow(new InvalidExchangeRateRequestException("invalid range"))
                .when(service).findExchangeRatesBetweenTwoValues(
                        "USD",
                        "BRL",
                        30,
                        new BigDecimal("-1"),
                        new BigDecimal("5.80")
                );

        mockMvc.perform(get("/api/v1/exchange-rates/search")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "30")
                        .param("minValue", "-1")
                        .param("maxValue", "5.80"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestForInvertedSearchRange() throws Exception {
        doThrow(new InvalidExchangeRateRequestException("invalid range"))
                .when(service).findExchangeRatesBetweenTwoValues(
                        "USD",
                        "BRL",
                        30,
                        new BigDecimal("5.80"),
                        new BigDecimal("5.70")
                );

        mockMvc.perform(get("/api/v1/exchange-rates/search")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "30")
                        .param("minValue", "5.80")
                        .param("maxValue", "5.70"))
                .andExpect(status().isBadRequest());
    }
}
