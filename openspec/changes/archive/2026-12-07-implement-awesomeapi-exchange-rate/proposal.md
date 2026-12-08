# Proposal

## Why

O projeto possui apenas um esqueleto inicial baseado em OpenFeign e JPA, mas a primeira etapa da PoC precisa consultar o histórico de cotações da AwesomeAPI sem persistência. A integração deve estabelecer um contrato HTTP testável e desacoplado, preparando o sistema para futuras comparações entre busca linear e busca binária.

## What Changes

- **BREAKING** Substituir a integração OpenFeign existente por um client baseado em Spring `RestClient`.
- **BREAKING** Remover o modelo `ExchangeRate` como entidade JPA e representá-lo como record de domínio imutável.
- Representar a resposta externa da AwesomeAPI com um record DTO e convertê-la para `ExchangeRate`.
- Consultar pares de moedas e limites configuráveis através de `GET /json/daily/{base}-{quote}/{limit}`.
- Expor `GET /api/v1/exchange-rates` com validação de `baseCurrency`, `quoteCurrency` e `limit`.
- Centralizar o tratamento de parâmetros inválidos, indisponibilidade externa, respostas HTTP inesperadas e payloads inválidos.
- Normalizar timestamps Unix em segundos ou milissegundos e preservar o par solicitado quando registros históricos omitirem os códigos das moedas.
- Configurar URL base e timeouts no `application.yaml`.
- Adicionar testes unitários e testes HTTP isolados, sem dependência da API real.
- Manter fora de escopo persistência, cache, mensageria e algoritmos de busca.

## Capabilities

### New Capabilities

- `exchange-rate-integration`: Consultar cotações históricas de pares de moedas, validar parâmetros, mapear respostas da AwesomeAPI e expor os resultados pela API HTTP da aplicação.

### Modified Capabilities

Nenhuma. O projeto ainda não possui capabilities especificadas.

## Impact

- Afeta o pacote `br.beanascigom.binarysearch` e sua configuração Maven/Spring.
- Remove dependências e configurações de OpenFeign, JPA e PostgreSQL que não são necessárias nesta etapa.
- Introduz camadas de controller, service, client, mapper, configuração e tratamento de exceções.
- Cria o endpoint público `/api/v1/exchange-rates`.
- Exige ambiente de build com Java 17 ou superior; a execução atual do Maven usa JDK 11 e precisa ser corrigida para validar a mudança.
