package br.beanascigom.binarysearch.client;

import br.beanascigom.binarysearch.exception.ExternalApiResponseException;
import br.beanascigom.binarysearch.exception.ExternalApiUnavailableException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;

class AwesomeApiClientTest {

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final RestClient restClient = builder.build();
    private final AwesomeApiClient client = new AwesomeApiClient(restClient);

    @AfterEach
    void verifyRequests() {
        server.verify();
    }

    @Test
    void shouldRequestDailyRatesWithPairAndLimit() {
        server.expect(requestTo("https://example.test/json/daily/USD-BRL/30"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        [{"code":"USD","codein":"BRL","high":"5.7","low":"5.6","bid":"5.65","ask":"5.66","timestamp":"1618315045"}]
                        """, org.springframework.http.MediaType.APPLICATION_JSON));

        assertEquals(1, client.getDailyRates("USD", "BRL", 30).size());
    }

    @Test
    void shouldTranslateHttpErrors() {
        server.expect(requestTo("https://example.test/json/daily/USD-BRL/30"))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        assertThrows(
                ExternalApiResponseException.class,
                () -> client.getDailyRates("USD", "BRL", 30)
        );
    }

    @Test
    void shouldTranslateConnectionFailures() {
        server.expect(requestTo("https://example.test/json/daily/USD-BRL/30"))
                .andRespond(withException(new IOException("connection failed")));

        assertThrows(
                ExternalApiUnavailableException.class,
                () -> client.getDailyRates("USD", "BRL", 30)
        );
    }
}
