# Proposta

## Por que

A aplicação já consulta cotações históricas, mas ainda não oferece uma forma de localizar rapidamente registros cuja cotação de compra (`bid`) esteja dentro de um intervalo. Esta mudança adiciona essa consulta usando busca binária sobre os dados carregados, criando uma base testável para futuras buscas por `ask`, `high` e `low`.

## O que muda

- Adicionar `GET /api/v1/exchange-rates/search` com `baseCurrency`, `quoteCurrency`, `limit`, `minValue` e `maxValue`.
- Retornar somente as cotações cujo `bid` esteja no intervalo inclusivo informado.
- Validar os valores mínimo e máximo como números decimais válidos e rejeitar intervalos invertidos antes de chamar a API externa.
- Ordenar os registros por `bid` para aplicar busca binária e preservar o contrato `ExchangeRate` na resposta.
- Corrigir o mapeamento do novo endpoint para não conflitar com o endpoint existente de consulta histórica.
- Cobrir o fluxo com testes unitários e de controller, incluindo limites do intervalo e entradas inválidas.

## Capacidades

### Novas capacidades

### Capacidades modificadas

- `exchange-rate-integration`: ampliar a consulta de cotações com busca por intervalo inclusivo do campo `bid`, mantendo as validações, o contrato de resposta e o tratamento de erros existentes.

## Impacto

- Afeta `ExchangeRateController` e `ExchangeRateService`, além dos testes correspondentes.
- Não altera a integração externa com a AwesomeAPI nem adiciona dependências.
- Adiciona o contrato HTTP `GET /api/v1/exchange-rates/search`.
