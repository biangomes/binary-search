# Tasks

## 1. Preparação e dependências

- [x] 1.1 Alinhar a execução do Maven com Java 17 ou superior e verificar `./mvnw.cmd -version` reporta o JDK compatível.
- [x] 1.2 Ajustar `pom.xml` e configurações da aplicação para remover OpenFeign, JPA e PostgreSQL sem uso e manter as dependências necessárias para MVC, JSON, validação e testes; verificar que a resolução de dependências conclui sem erro.

## 2. Contratos externo e de domínio

- [x] 2.1 Substituir o DTO externo por `AwesomeApiExchangeRateResponse` como record com os campos do endpoint diário e verificar desserialização de uma lista JSON representativa.
- [x] 2.2 Substituir a entidade JPA por `ExchangeRate` como record contendo moedas, valores monetários e `Instant`, verificando que o modelo não possui anotações ou dependências de persistência.
- [x] 2.3 Implementar `AwesomeApiExchangeRateMapper` com conversão para `BigDecimal`, preenchimento do par solicitado, normalização de timestamps em segundos/milissegundos e rejeição de valores inválidos; verificar os cenários unitários de precisão, campos omitidos e falhas de conversão.

## 3. Cliente HTTP e configuração externa

- [x] 3.1 Configurar `RestClient` com URL base e timeouts no `application.yaml`, removendo a configuração Feign; verificar que a aplicação constrói o client com propriedades configuradas.
- [x] 3.2 Implementar `AwesomeApiClient` para montar `BASE-QUOTE`, enviar o limite no path `/json/daily/{par}/{limit}` e desserializar a lista externa; verificar com servidor HTTP simulado método, path, headers e quantidade solicitada.
- [x] 3.3 Traduzir timeout, falha de conexão, status HTTP externo e payload incompatível em exceções próprias; verificar os casos 4xx/5xx, indisponibilidade e resposta inválida sem acessar a API real.

## 4. Serviço, validação e API HTTP

- [x] 4.1 Implementar `ExchangeRateService` para validar moedas/limite, acionar o client e mapear todos os registros; verificar que entradas inválidas não geram chamadas externas e que consultas válidas retornam a coleção de domínio.
- [x] 4.2 Implementar `ExchangeRateController` em `GET /api/v1/exchange-rates` com os parâmetros definidos; verificar resposta JSON para uma consulta válida e HTTP 400 para parâmetros ausentes ou fora do intervalo.
- [x] 4.3 Implementar `@RestControllerAdvice` para respostas 400, 502 e 503 sem stack traces ou detalhes internos; verificar o status e o formato seguro das respostas para cada exceção.

## 5. Integração e validação final

- [x] 5.1 Atualizar o teste de contexto e adicionar testes de integração da requisição completa com dependências externas simuladas; verificar o fluxo controller-service-client-mapper sem chamada à AwesomeAPI real.
- [x] 5.2 Executar `./mvnw.cmd test` e a validação do OpenSpec, corrigindo falhas até que compilação e testes concluam com sucesso.
- [x] 5.3 Documentar no projeto o fluxo da requisição, exemplos de consulta/resposta e limitações relevantes da AwesomeAPI; verificar que a documentação corresponde ao endpoint implementado.
