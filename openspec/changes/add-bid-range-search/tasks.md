# Tarefas

## 1. Validação do service e implementação da busca binária

- [x] 1.1 Adicionar conversão e validação com `BigDecimal` para `minValue` e `maxValue`, rejeitando valores ausentes, malformados, negativos ou intervalos invertidos antes de chamar `AwesomeApiClient`; verificar com casos direcionados em `ExchangeRateServiceTest` e verificações de interação do Mockito.
- [x] 1.2 Implementar a busca por intervalo de `bid` em `ExchangeRateService`, ordenando uma cópia das cotações mapeadas, localizando os limites inclusivos com busca binária e retornando o trecho em ordem crescente de `bid`; verificar limites exatos, ausência de resultados e `bid` duplicado com testes unitários.
- [x] 1.3 Preservar o comportamento da consulta histórica existente ao concluir o código compartilhado do service; verificar que os testes de normalização e delegação ao cliente continuam passando.

## 2. Endpoint HTTP e cobertura do controller

- [x] 2.1 Mapear `GET /api/v1/exchange-rates/search` com `baseCurrency`, `quoteCurrency`, `limit`, `minValue` e `maxValue`, sem conflito com `GET /api/v1/exchange-rates`; verificar os dois mapeamentos em `ExchangeRateControllerTest`.
- [x] 2.2 Adicionar testes de controller para intervalo inclusivo válido, resultado vazio, limites decimais inválidos, limites negativos, intervalo invertido e parâmetros malformados ou ausentes; verificar respostas HTTP 200/400 e que entradas rejeitadas não chegam ao service quando a conversão ocorre no controller.

## 3. Documentação e verificação de integração

- [x] 3.1 Documentar no README o novo endpoint de busca e um exemplo de consulta inclusiva por `bid`; verificar que o exemplo corresponde à rota e aos nomes de parâmetros implementados.
- [x] 3.2 Executar os testes direcionados de controller e service e depois `./mvnw.cmd test`; verificar a compilação e a aprovação da suíte completa sem alteração do contrato histórico existente.

## Acompanhamento do fluxo

- Arquivar a mudança após concluir a implementação e a revisão.
