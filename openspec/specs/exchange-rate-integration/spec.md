# Exchange Rate Integration Specification

## Purpose

Permite consultar cotações históricas de pares de moedas por meio da aplicação, oferecendo uma resposta estável e independente do formato específico da AwesomeAPI.

## Requirements

### Requirement: Consultar cotações históricas por par e limite

A aplicação SHALL oferecer `GET /api/v1/exchange-rates` aceitando `baseCurrency`, `quoteCurrency` e `limit`, e SHALL retornar uma coleção de cotações históricas do par solicitado.

#### Scenario: Consulta válida

- **WHEN** o consumidor informa `baseCurrency=USD`, `quoteCurrency=BRL` e `limit=30`
- **THEN** a aplicação consulta o histórico do par USD-BRL e retorna as cotações disponíveis em JSON

#### Scenario: Limite menor que o máximo permitido

- **WHEN** o consumidor informa um limite válido menor ou igual a 360
- **THEN** a aplicação solicita e retorna no máximo a quantidade de registros indicada

### Requirement: Validar parâmetros da consulta

A aplicação SHALL rejeitar parâmetros ausentes ou inválidos antes de chamar a API externa e SHALL responder HTTP 400 sem expor detalhes internos.

#### Scenario: Moeda inválida

- **WHEN** `baseCurrency` ou `quoteCurrency` não possui um código de moeda válido com três letras
- **THEN** a aplicação responde HTTP 400

#### Scenario: Limite fora do intervalo

- **WHEN** `limit` é menor que 1, maior que 360 ou não é numérico
- **THEN** a aplicação responde HTTP 400

### Requirement: Retornar um contrato de domínio estável

Cada cotação retornada SHALL conter as moedas de origem e destino, valores `bid`, `ask`, `high` e `low`, além do instante da cotação, sem expor campos específicos desnecessários do contrato externo.

#### Scenario: Resposta externa completa

- **WHEN** a AwesomeAPI retorna todos os valores monetários e o timestamp de um registro
- **THEN** a aplicação retorna esses valores no contrato da cotação sem alterar sua precisão monetária

#### Scenario: Registro histórico sem códigos de moeda

- **WHEN** um registro da AwesomeAPI omite os códigos de origem e destino
- **THEN** a aplicação utiliza o par solicitado na consulta para preencher as moedas do registro

### Requirement: Normalizar valores e timestamps externos

A aplicação SHALL converter valores monetários válidos para representação decimal e SHALL converter timestamps Unix expressos em segundos ou milissegundos para um instante UTC.

#### Scenario: Timestamp em segundos

- **WHEN** a resposta externa contém timestamp Unix em segundos
- **THEN** a aplicação retorna o instante UTC correspondente

#### Scenario: Timestamp em milissegundos

- **WHEN** a resposta externa contém timestamp Unix em milissegundos
- **THEN** a aplicação retorna o instante UTC correspondente sem tratá-lo como segundos

#### Scenario: Valor externo inválido

- **WHEN** um valor monetário ou timestamp não pode ser convertido
- **THEN** a consulta falha como resposta inválida da API externa e a aplicação responde HTTP 502

### Requirement: Traduzir falhas da API externa

A aplicação SHALL ocultar detalhes internos e traduzir falhas de comunicação ou respostas externas inesperadas para códigos HTTP apropriados.

#### Scenario: API externa indisponível

- **WHEN** ocorre timeout, falha de conexão ou indisponibilidade da AwesomeAPI
- **THEN** a aplicação responde HTTP 503 sem stack trace ou detalhes internos

#### Scenario: API externa retorna erro ou payload incompatível

- **WHEN** a AwesomeAPI retorna HTTP 4xx/5xx ou um payload que não atende ao contrato esperado
- **THEN** a aplicação responde HTTP 502 sem stack trace ou detalhes internos
