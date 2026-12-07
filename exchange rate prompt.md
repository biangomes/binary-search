# Implementação de integração com AwesomeAPI – Exchange Rate

## Contexto

Estou desenvolvendo uma PoC em Java 17 com Spring Boot 4 para consumir dados de cotações de moedas utilizando a API pública da AwesomeAPI.

O objetivo do projeto é construir futuramente um mecanismo de pesquisa de cotações, utilizando algoritmos de busca linear e busca binária para comparar desempenho e complexidade.

Nesta primeira etapa, quero implementar exclusivamente a integração HTTP com a AwesomeAPI, mantendo uma arquitetura organizada, testável e preparada para evoluções futuras.

Documentação oficial:
https://docs.awesomeapi.com.br/api-de-moedas

## Objetivo

Implementar um client HTTP responsável por consultar cotações de moedas na AwesomeAPI e converter as respostas externas para objetos utilizados pela aplicação.

Endpoint inicial:

`GET https://economia.awesomeapi.com.br/json/daily/USD-BRL/30`

Os parâmetros devem permitir informar:
- Moeda de origem (ex.: USD).
- Moeda de destino (ex.: BRL).
- Quantidade de registros históricos.

A implementação deve permitir consultar diferentes pares de moedas, não apenas USD-BRL.

## Requisitos técnicos

- Java 17.
- Spring Boot 4.
- Spring Framework RestClient para comunicação HTTP.
- Jackson para desserialização JSON.
- Maven.
- JUnit 5 e Mockito para testes.
- Bean Validation quando aplicável.

## Modelagem

### 1. DTO externo

Criar um Record chamado `AwesomeApiExchangeRateResponse` para representar o contrato de resposta da API.

Mapear os seguintes campos:

- `code`
- `codein`
- `name`
- `high`
- `low`
- `bid`
- `ask`
- `timestamp`
- `create_date`

Os campos numéricos recebidos como String devem ser convertidos adequadamente para os tipos do domínio.

### 2. Modelo de domínio

Criar um Record chamado `ExchangeRate` contendo:

- `baseCurrency`
- `quoteCurrency`
- `bid`
- `ask`
- `high`
- `low`
- `timestamp`

Utilizar:
- `BigDecimal` para valores monetários.
- `Instant` para representar o timestamp.

Não utilizar o Record como entidade JPA.

### 3. Client HTTP

Criar `AwesomeApiClient`, responsável exclusivamente pela comunicação com a API externa.

Requisitos:
- Utilizar `RestClient`.
- Configurar a URL base através de `application.yml`.
- Não deixar URLs hardcoded nas classes de serviço.
- Permitir parametrização do par de moedas e da quantidade de registros.
- Configurar timeout de conexão e resposta.
- Tratar respostas HTTP inesperadas.
- Tratar indisponibilidade da API externa.
- Evitar acoplamento entre o client e o controller.

### 4. Mapper

Criar `AwesomeApiExchangeRateMapper` para converter o DTO externo em `ExchangeRate`.

A conversão deve:
- Converter valores String para BigDecimal.
- Converter timestamp Unix para Instant.
- Mapear corretamente as moedas de origem e destino.
- Tratar valores inválidos de maneira adequada.

### 5. Service

Criar `ExchangeRateService` para orquestrar a consulta.

Responsabilidades:
- Receber os parâmetros da consulta.
- Validar os parâmetros.
- Acionar o client.
- Converter os resultados através do mapper.
- Retornar uma coleção de ExchangeRate.

Não implementar ainda busca binária, busca linear ou persistência.

### 6. Controller

Criar `ExchangeRateController` com o endpoint:

`GET /api/v1/exchange-rates`

Parâmetros:
- `baseCurrency`
- `quoteCurrency`
- `limit`

Exemplo:

`GET /api/v1/exchange-rates?baseCurrency=USD&quoteCurrency=BRL&limit=30`

Retornar os dados em JSON.

### 7. Tratamento de erros

Implementar tratamento centralizado de exceções utilizando `@RestControllerAdvice`.

Considerar:
- Parâmetros inválidos: HTTP 400.
- Erros de comunicação com a AwesomeAPI: HTTP 502 ou 503, conforme a natureza da falha.
- Resposta inválida da API externa: HTTP 502.

Não retornar stack traces ou detalhes internos da aplicação ao consumidor.

## Organização sugerida

```text
src/main/java/com/example/exchangerate/
│
├── controller/
│   └── ExchangeRateController.java
│
├── service/
│   └── ExchangeRateService.java
│
├── client/
│   └── AwesomeApiClient.java
│
├── config/
│   ├── AwesomeApiConfig.java
│   └── RestClientConfig.java
│
├── domain/
│   └── ExchangeRate.java
│
├── dto/
│   └── AwesomeApiExchangeRateResponse.java
│
├── mapper/
│   └── AwesomeApiExchangeRateMapper.java
│
└── exception/
    ├── ExternalApiException.java
    └── GlobalExceptionHandler.java
```

## Testes

Implementar testes unitários e de integração.

### Testes unitários
- Conversão correta de DTO para domínio.
- Conversão de valores monetários.
- Conversão de timestamp Unix.
- Validação dos parâmetros.
- Tratamento de respostas inválidas.

### Testes de integração
Utilizar `MockRestServiceServer` ou uma abordagem compatível com o RestClient utilizado.

Validar:
- Requisição HTTP correta.
- Parâmetros enviados.
- Desserialização da resposta.
- Resposta HTTP 200.
- Resposta HTTP 4xx e 5xx.
- Timeout e indisponibilidade do serviço.

Não depender da API real para executar os testes automatizados.

## Diretrizes de implementação

1. Seguir princípios SOLID e Clean Code.
2. Evitar abstrações desnecessárias.
3. Manter cada classe com responsabilidade bem definida.
4. Não utilizar entidades JPA nesta etapa.
5. Não implementar cache ou mensageria nesta etapa.
6. Não implementar algoritmos de busca nesta etapa.
7. Utilizar injeção de dependência pelo construtor.
8. Preferir imutabilidade quando apropriado.
9. Utilizar nomes expressivos e consistentes.
10. Documentar decisões técnicas relevantes.

## Entregáveis

Ao finalizar:

1. Apresentar todas as classes criadas ou modificadas.
2. Explicar o fluxo da requisição, do controller até a API externa.
3. Explicar as decisões de arquitetura.
4. Apresentar exemplos de requisições e respostas.
5. Apresentar os testes implementados.
6. Informar eventuais limitações da API externa.
7. Garantir que o projeto compile e que os testes sejam executados com sucesso.

**Importante:** antes de implementar, inspecione a estrutura existente do projeto e respeite suas convenções. Não substitua configurações ou dependências existentes sem justificativa técnica.