# Design

## Context

Conforme `proposal.md`, o projeto atual contém um client Feign incompleto, um DTO mutável Lombok e `ExchangeRate` como entidade JPA. Não existem controller, service, mapper ou tratamento centralizado de erros. A aplicação está configurada com PostgreSQL, embora a primeira etapa não tenha persistência.

O endpoint escolhido da AwesomeAPI é `/json/daily/{par}/{numero_dias}`. Ele retorna uma lista de objetos com valores monetários como strings; registros históricos podem omitir os códigos de moeda. O campo `timestamp` pode aparecer em segundos ou milissegundos, portanto a integração precisa normalizar as duas escalas.

## Goals / Non-Goals

**Goals:**

- Isolar a comunicação externa em um client baseado em `RestClient`.
- Expor um contrato HTTP interno estável usando records e `BigDecimal`/`Instant`.
- Validar entradas antes da chamada externa.
- Traduzir falhas externas em respostas HTTP previsíveis.
- Permitir testes unitários e HTTP determinísticos sem acessar a AwesomeAPI real.

**Non-Goals:**

- Persistir cotações ou manter entidades JPA.
- Implementar busca linear, busca binária, cache ou mensageria.
- Suportar outros endpoints da AwesomeAPI além da consulta diária inicial.
- Adicionar autenticação ou gerenciamento de API key nesta etapa.

## Decisions

### Estrutura de camadas

Usar `ExchangeRateController -> ExchangeRateService -> AwesomeApiClient`, com `AwesomeApiExchangeRateMapper` entre o DTO externo e o domínio. O controller conhece apenas parâmetros HTTP e o contrato de saída; o client não conhece controller nem detalhes de validação HTTP da aplicação.

### Client HTTP

Configurar um `RestClient.Builder` com a URL base de `application.yaml` e timeouts de conexão/resposta. O client monta o par `BASE-QUOTE`, envia o limite como parte do path e desserializa uma lista de DTOs. `RestClient` é preferido ao Feign porque atende ao requisito explícito do prompt e elimina a configuração OpenFeign existente.

### Modelos imutáveis

Usar records para `AwesomeApiExchangeRateResponse` e `ExchangeRate`. O DTO mantém strings nos campos recebidos da API; o mapper é o único ponto responsável por converter valores monetários e timestamps. O domínio não terá anotações JPA.

### Preservação do par solicitado

O serviço/client deve carregar o par solicitado junto da resposta externa, ou o mapper deve receber esse contexto como argumento. Assim, itens que não repetem `code` e `codein` continuam produzindo um `ExchangeRate` completo. Quando os códigos estiverem presentes, eles devem ser validados contra o contexto solicitado ou usados conforme o contrato definido pelo client.

### Normalização do timestamp

Interpretar o timestamp como milissegundos quando sua magnitude indicar milissegundos Unix e como segundos caso contrário, convertendo sempre para `Instant`. Strings vazias, não numéricas ou valores fora do intervalo representável devem gerar erro de payload externo, não um valor padrão.

### Validação e erros

Validar códigos de moeda com três letras e normalizá-los para maiúsculas; validar `limit` no intervalo de 1 a 360. Usar exceções próprias para entrada inválida, indisponibilidade externa e resposta externa inválida. Um `@RestControllerAdvice` produzirá respostas sem stack trace: HTTP 400 para entrada, 503 para timeout/conexão e 502 para status HTTP externo ou payload inválido.

### Testes

Testar o mapper diretamente para valores monetários, timestamp em ambas as escalas, campos ausentes e entradas inválidas. Testar o client com servidor HTTP simulado compatível com `RestClient`, verificando método, path, parâmetros, desserialização e falhas 4xx/5xx. Testar controller/service para validação e tradução das exceções. Nenhum teste deve depender da API real.

## Risks / Trade-offs

- **[Mudança incompatível no modelo]** → Remover entidade JPA altera classes existentes, mas não há persistência funcional exigida nesta etapa; manter records evita acoplamento prematuro.
- **[Heurística de timestamp]** → Escalas Unix podem ser ambíguas em payloads atípicos; validar limites e cobrir segundos/milissegundos em testes.
- **[Campos omitidos pela API]** → Usar o par solicitado como contexto e rejeitar somente campos indispensáveis ausentes ou inválidos.
- **[Dependência do ambiente]** → O Maven atualmente executa com JDK 11 apesar de `java.version=17`; corrigir o toolchain antes da validação final.
- **[Limites da API externa]** → O limite máximo do endpoint diário é 360 e respostas podem ser cacheadas pela API sem chave; documentar isso sem introduzir cache local.

## Migration Plan

1. Ajustar o ambiente de build para Java 17 ou superior.
2. Substituir classes e configurações Feign pelo client, configuração RestClient, DTO record, domínio record, mapper, service, controller e exceptions.
3. Remover dependências/configurações de OpenFeign, JPA e PostgreSQL que não forem usadas por outras partes do projeto.
4. Configurar a URL base e timeouts no `application.yaml`.
5. Executar testes unitários, testes HTTP simulados, testes de contexto e validação Maven.

Como não há dados persistidos nem endpoint público existente, rollback consiste em restaurar o conjunto anterior de classes/configuração; nenhuma migração de dados é necessária.
