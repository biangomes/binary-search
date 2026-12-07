# Binary Search Exchange Rate

PoC em Java 17 e Spring Boot 4 para consultar cotações históricas da AwesomeAPI. Esta etapa implementa somente a integração HTTP; persistência, cache e algoritmos de busca permanecem fora do escopo.

## Fluxo

```text
GET /api/v1/exchange-rates
        |
        v
ExchangeRateController
        |
        v
ExchangeRateService
        |
        v
AwesomeApiClient (RestClient)
        |
        v
AwesomeAPI /json/daily/{par}/{limite}
        |
        v
DTO externo -> Mapper -> ExchangeRate
```

## Consulta

```text
GET http://localhost:8080/api/v1/exchange-rates?baseCurrency=USD&quoteCurrency=BRL&limit=30
```

Resposta de exemplo:

```json
[
  {
    "baseCurrency": "USD",
    "quoteCurrency": "BRL",
    "bid": 5.7276,
    "ask": 5.7282,
    "high": 5.734,
    "low": 5.7279,
    "timestamp": "2021-04-13T11:57:25Z"
  }
]
```

Os códigos de moeda devem ter três letras e `limit` deve estar entre 1 e 360. Timestamps Unix em segundos ou milissegundos são convertidos para `Instant` UTC.

## Configuração

Em `src/main/resources/application.yaml`:

```yaml
awesome-api:
  base-url: https://economia.awesomeapi.com.br
  connect-timeout: 5s
  read-timeout: 10s
```

Execute os testes com Java 17 ou superior:

```powershell
./mvnw.cmd test
```

## Limitações da API externa

- O endpoint diário aceita no máximo 360 registros.
- A AwesomeAPI pode omitir os códigos de moeda em registros históricos; a aplicação usa o par solicitado como fallback.
- Requisições sem API key podem sofrer cache externo.
- Falhas de conexão/timeout são expostas como HTTP 503; erros HTTP ou payloads inválidos da AwesomeAPI são expostos como HTTP 502.
