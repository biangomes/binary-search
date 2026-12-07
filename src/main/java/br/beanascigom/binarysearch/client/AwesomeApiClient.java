package br.beanascigom.binarysearch.client;

import br.beanascigom.binarysearch.dto.AwesomeApiExchangeRateResponse;
import br.beanascigom.binarysearch.exception.ExternalApiResponseException;
import br.beanascigom.binarysearch.exception.ExternalApiUnavailableException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Component
public class AwesomeApiClient {

    private static final ParameterizedTypeReference<List<AwesomeApiExchangeRateResponse>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public AwesomeApiClient(RestClient awesomeApiRestClient) {
        this.restClient = awesomeApiRestClient;
    }

    public List<AwesomeApiExchangeRateResponse> getDailyRates(
            String baseCurrency,
            String quoteCurrency,
            int limit
    ) {
        String pair = baseCurrency + "-" + quoteCurrency;

        try {
            List<AwesomeApiExchangeRateResponse> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/json/daily/{pair}/{limit}")
                            .build(pair, limit))
                    .retrieve()
                    .body(RESPONSE_TYPE);

            if (response == null) {
                throw new ExternalApiResponseException("Resposta externa vazia");
            }
            return response;
        } catch (ExternalApiResponseException exception) {
            throw exception;
        } catch (ResourceAccessException exception) {
            throw new ExternalApiUnavailableException(
                    "AwesomeAPI indisponível",
                    exception
            );
        } catch (RestClientResponseException exception) {
            throw new ExternalApiResponseException(
                    "AwesomeAPI retornou status HTTP inesperado",
                    exception
            );
        } catch (RestClientException exception) {
            throw new ExternalApiResponseException(
                    "Resposta da AwesomeAPI inválida",
                    exception
            );
        }
    }
}
