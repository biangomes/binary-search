package br.beanascigom.binarysearch.controller;

import br.beanascigom.binarysearch.exception.GlobalExceptionHandler;
import br.beanascigom.binarysearch.exception.InvalidExchangeRateRequestException;
import br.beanascigom.binarysearch.service.ExchangeRateService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
