# Design

## Contexto

Consulte `proposal.md` para a motivação e o escopo observável. A aplicação expõe cotações históricas por `ExchangeRateController` e delega a validação, a chamada à AwesomeAPI e o mapeamento de DTO para `ExchangeRateService`. O código atual contém um método de busca por intervalo incompleto e dois métodos do controller com o mesmo mapeamento `GET`; portanto, a nova rota precisa ser explícita sem alterar a rota histórica existente.

## Objetivos / Fora do escopo

**Objetivos:**

- Adicionar uma rota HTTP distinta para buscas inclusivas por intervalo de `bid`.
- Reutilizar a validação existente de moedas e limite, o cliente externo, o mapper, o modelo de domínio e o tratamento de exceções.
- Usar comparações com `BigDecimal` e buscas binárias dos limites inferior e superior em cotações ordenadas por `bid`.
- Impedir que intervalos inválidos alcancem a API externa e cobrir o comportamento com testes direcionados.

**Fora do escopo:**

- Não adicionar persistência, cache, paginação ou uma nova chamada à API externa.
- Não implementar nesta mudança buscas futuras por intervalo de `ask`, `high` ou `low`.
- Não alterar o contrato de resposta do endpoint histórico existente.

## Decisões

1. **Usar o mapeamento dedicado `/api/v1/exchange-rates/search`.** O controller exporá a consulta por intervalo separadamente de `/api/v1/exchange-rates`, evitando mapeamentos ambíguos do Spring e mantendo compatibilidade com o endpoint existente. Adicionar parâmetros opcionais à rota atual foi rejeitado porque misturaria dois contratos e complicaria a validação.

2. **Representar os limites com `BigDecimal`.** Os valores monetários já usam `BigDecimal` em `ExchangeRate`; converter os limites para `Double` poderia perder precisão nas bordas. Limites inválidos, negativos ou invertidos devem lançar a exceção de requisição inválida existente antes da chamada ao cliente.

3. **Buscar em uma cópia ordenada em memória com limites inferior e superior.** Após mapear a resposta externa, criar uma lista ordenada de forma crescente por `bid`. Uma busca binária encontra o primeiro elemento maior ou igual a `minValue` e o primeiro elemento maior que `maxValue`; o trecho inclusivo entre esses índices é retornado. Ordenar uma cópia evita alterar o resultado do mapper e mantém o algoritmo explícito e testável. Uma varredura linear foi rejeitada porque a mudança exige busca binária.

4. **Retornar resultados determinísticos em ordem crescente de `bid`.** A lista ordenada usada na busca também define a ordem da resposta, tornando o resultado previsível e coerente com a estrutura de busca. O endpoint histórico existente continuará retornando sua ordem atual.

5. **Manter validações e falhas externas nas camadas existentes.** A conversão de parâmetros do controller tratará valores inteiros malformados por meio do advice global existente, enquanto o service tratará moedas e limites decimais. O cliente da AwesomeAPI e o mapper continuarão responsáveis por comunicação externa e falhas de normalização.

## Riscos / Compensações

- [Risco] Ordenar cada resposta adiciona custo `O(n log n)` antes da busca binária. → O endpoint externo limita `limit` a 360, então o custo é limitado e a localização dos limites ainda usa `O(log n)`.
- [Risco] A resposta externa pode conter `bid` nulo ou inválido. → Preservar o comportamento atual do mapper e tratar dados de domínio inválidos como resposta externa inválida, sem descartá-los silenciosamente.
- [Risco] A nova rota pode expor o caminho de service atualmente incompleto. → Implementar service e controller em conjunto e verificar requisições válidas e inválidas com testes unitários e de controller.

## Plano de migração

Não é necessária migração de dados nem alteração de configuração. Implantar a aplicação com a nova rota; clientes existentes continuarão usando `/api/v1/exchange-rates`. O rollback consiste em reverter as alterações do controller, service e testes.
