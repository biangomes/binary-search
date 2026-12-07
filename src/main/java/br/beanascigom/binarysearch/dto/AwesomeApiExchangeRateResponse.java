package br.beanascigom.binarysearch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AwesomeApiExchangeRateResponse(
        String code,
        String codein,
        String name,
        String high,
        String low,
        String bid,
        String ask,
        String timestamp,
        @JsonProperty("create_date") String createDate
) {
}
