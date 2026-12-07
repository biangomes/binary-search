package br.beanascigom.binarysearch.dto;

import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AwesomeApiExchangeRateResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldDeserializeDailyResponseList() throws Exception {
        String json = """
                [{
                  "code": "USD",
                  "codein": "BRL",
                  "name": "Dólar Americano/Real Brasileiro",
                  "high": "5.734",
                  "low": "5.7279",
                  "bid": "5.7276",
                  "ask": "5.7282",
                  "timestamp": "1618315045",
                  "create_date": "2021-04-13 08:57:27"
                }]
                """;

        List<AwesomeApiExchangeRateResponse> responses =
                objectMapper.readValue(json, new TypeReference<>() {});

        assertEquals("USD", responses.get(0).code());
        assertEquals("2021-04-13 08:57:27", responses.get(0).createDate());
    }
}
