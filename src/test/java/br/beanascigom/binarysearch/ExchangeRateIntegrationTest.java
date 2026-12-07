package br.beanascigom.binarysearch;

import br.beanascigom.binarysearch.client.AwesomeApiClient;
import br.beanascigom.binarysearch.controller.ExchangeRateController;
import br.beanascigom.binarysearch.exception.GlobalExceptionHandler;
import br.beanascigom.binarysearch.mapper.AwesomeApiExchangeRateMapper;
import br.beanascigom.binarysearch.service.ExchangeRateService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class ExchangeRateIntegrationTest {

    @Test
    void shouldServeMappedRatesThroughControllerWithoutRealApi() throws Exception {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();

        server.expect(requestTo("https://example.test/json/daily/USD-BRL/2"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        [
                          {
                            "code": "USD",
                            "codein": "BRL",
                            "high": "5.734",
                            "low": "5.7279",
                            "bid": "5.7276",
                            "ask": "5.7282",
                            "timestamp": "1618315045"
                          },
                          {
                            "high": "5.734",
                            "low": "5.7279",
                            "bid": "5.7270",
                            "ask": "5.7280",
                            "timestamp": "1618315045000"
                          }
                        ]
                        """, MediaType.APPLICATION_JSON));

        ExchangeRateService service = new ExchangeRateService(
                new AwesomeApiClient(restClient),
                new AwesomeApiExchangeRateMapper()
        );
        MockMvc mockMvc = standaloneSetup(new ExchangeRateController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/v1/exchange-rates")
                        .param("baseCurrency", "USD")
                        .param("quoteCurrency", "BRL")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].baseCurrency").value("USD"))
                .andExpect(jsonPath("$[0].quoteCurrency").value("BRL"))
                .andExpect(jsonPath("$[0].bid").value(5.7276))
                .andExpect(jsonPath("$[1].timestamp").value("2021-04-13T11:57:25Z"));

        server.verify();
    }
}
