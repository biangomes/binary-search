package br.beanascigom.binarysearch.controller;

import br.beanascigom.binarysearch.model.ExchangeRate;
import br.beanascigom.binarysearch.service.ExchangeRateService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/exchange-rates")
public class ExchangeRateController {

    private final ExchangeRateService service;

    public ExchangeRateController(ExchangeRateService service) {
        this.service = service;
    }

    @GetMapping
    public List<ExchangeRate> findExchangeRates(
            @RequestParam String baseCurrency,
            @RequestParam String quoteCurrency,
            @RequestParam Integer limit) {
        return service.findExchangeRates(baseCurrency, quoteCurrency, limit);
    }

    @GetMapping("/search")
    public List<ExchangeRate> findExchangeRatesBetweenTwoValues(@RequestParam String baseCurrency,
                                                                @RequestParam String quoteCurrency,
                                                                @RequestParam Integer limit,
                                                                @RequestParam BigDecimal minValue,
                                                                @RequestParam BigDecimal maxValue) {
        return service.findExchangeRatesBetweenTwoValues(
                baseCurrency,
                quoteCurrency,
                limit,
                minValue,
                maxValue
        );
    }
}
