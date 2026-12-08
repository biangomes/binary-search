# Spec Delta

## MODIFIED Requirements

### Requirement: Consultar cotações históricas por par e limite

A aplicação SHALL oferecer `GET /api/v1/exchange-rates` aceitando `baseCurrency`, `quoteCurrency` e `limit`, e SHALL retornar uma coleção de cotações históricas do par solicitado. A aplicação SHALL também oferecer `GET /api/v1/exchange-rates/search` com os mesmos parâmetros e `minValue` e `maxValue`, retornando somente as cotações cujo `bid` esteja no intervalo informado.

#### Scenario: Consulta válida

- **WHEN** o consumidor informa `baseCurrency=USD`, `quoteCurrency=BRL` e `limit=30`
- **THEN** a aplicação consulta o histórico do par USD-BRL e retorna as cotações disponíveis em JSON

#### Scenario: Limite menor que o máximo permitido

- **WHEN** o consumidor informa um limite válido menor ou igual a 360
- **THEN** a aplicação solicita e retorna no máximo a quantidade de registros indicada

#### Scenario: Busca por intervalo de bid

- **WHEN** o consumidor informa `baseCurrency=USD`, `quoteCurrency=BRL`, `limit=30`, `minValue=5.70` e `maxValue=5.80` no endpoint de busca
- **THEN** a aplicação retorna somente as cotações cujo `bid` esteja entre 5.70 e 5.80, incluindo os limites

#### Scenario: Bid no limite do intervalo

- **WHEN** uma cotação possui `bid` exatamente igual a `minValue` ou `maxValue`
- **THEN** a aplicação inclui essa cotação no resultado

## ADDED Requirements

### Requirement: Validar intervalo de busca por bid

A aplicação SHALL rejeitar `minValue` ou `maxValue` ausentes, não numéricos ou negativos, e SHALL rejeitar intervalos em que `minValue` seja maior que `maxValue`, respondendo HTTP 400 sem chamar a API externa.

#### Scenario: Valor de intervalo inválido

- **WHEN** `minValue` ou `maxValue` não pode ser convertido em número decimal
- **THEN** a aplicação responde HTTP 400

#### Scenario: Intervalo invertido

- **WHEN** `minValue` é maior que `maxValue`
- **THEN** a aplicação responde HTTP 400

#### Scenario: Limite inferior negativo

- **WHEN** `minValue` ou `maxValue` é menor que zero
- **THEN** a aplicação responde HTTP 400

### Requirement: Retornar resultado vazio quando nenhum bid estiver no intervalo

A aplicação SHALL responder HTTP 200 com uma coleção vazia quando nenhuma cotação histórica possuir `bid` dentro do intervalo válido solicitado.

#### Scenario: Nenhuma cotação correspondente

- **WHEN** todas as cotações possuem `bid` fora do intervalo informado
- **THEN** a aplicação retorna HTTP 200 e uma lista vazia
