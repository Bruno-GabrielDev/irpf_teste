6## Descrição

### Contexto:

O método `calculateBestTaxFormat() calcula o imposto de renda anual de uma pessoa física no Brasil e informa o melhor formato de declaração. O sistema compara as regras da declaração completa e simplificada, e indica aquela que resulta no menor valor de imposto a pagar ou maior valor a restituir (valor negativo). Na declaração simplificada, o imposto total é calculado aplicando uma alíquota de 20% sobre a parte da renda acima da faixa isenta (R$ 27.870,40). Na declaração completa, o imposto é calculado com base em alíquotas progressivas, conforme a tabela a seguir. Nessa modalidade, é possível informar gastos com saúde e educação para dedução do valor total a pagar. Despesas com saúde 
não possuem limite de dedução. Despesas com educação têm dedução limitada a R$ 3.561,50 por contribuinte.

| Faixa de Renda (R$)	        | Alíquota (%) | 
|-----------------------------|--------------| 
| Até 27.870,40	              | Isento       |
| De 27.870,41 até 37.751,55	 | 7,5%         |
| De 37.751,56 até 50.148,25	 | 15%          |
| De 50.148,26 até 64.259,59	 | 22,5%        |
| Acima de 64.259,59	         | 27,5%        |   

### Entradas: 
- `annualIncome`: renda tributável do ano anterior (não negativa);
- `double paidTaxes`: valor dos impostos já recolhidos no ano anterior (não negativo). Obs: Se o contribuinte for isento, o valor precisa ser zero;
- `healthExpenses`: lista de despesas com saúde (valores não negativos, lista não pode ser `null);
- `educationExpenses`: lista de despesas com educação (valores não negativos, lista não pode ser `null`).

### Saídas esperadas: 
- Lançamento de `NullPointerException` se `healthExpenses`, `educationExpenses` ou alguma das deduções for igual a `null`;
- Lançamento de `IllegalArgumentException` se `annualIncome`, `paidTaxes` ou valores de dedução forem negativos;
- Retorno de `Tax(0, TAX_EXEMPT)` se o contribuinte estiver na faixa de isenção;
- Retorno de `Tax(valor*, INDIFFERENT)` se o valor do imposto for o mesmo nas duas modalidades;
- Retorno de `Tax(valor*, COMPLETE)` se o imposto calculado no modelo completo for mais vantajoso (menor valor);
- Retorno de `Tax(valor*, SIMPLIFIED)` se o imposto calculado no modelo simplificado for mais vantajoso (menor valor).

* O valor indicado no retorno é igual ao imposto a pagar (imposto a pagar = imposto devido - imposto pago - deduções aplicáveis)

---

## Questões:

### Questão 1: 

Implemente, em Java, os casos de teste definidos na parte teórica, utilizando as bibliotecas JUnit e AssertJ. Indique com 
comentários no código de teste os identificadores (T#) dos casos de teste.  Agrupade os testes em uma classe aninhada 
utilizando `@Nested` com o nome `@DisplayName("Functional Tets")`. Caso você adicione mais de um caso de teste para a 
mesma classe de equivalência, apenas um teste será considerado válido para pontuação.

### Questão 2:

Adicione casos de teste utilizando a técnica estrutural com o objetivo de alcançar **100% de cobertura de condição/decisão**.
Os novos testes devem ser agrupados em uma classe aninhada utilizando `@Nested` com o nome `@DisplayName("Structural Tests")`.
Não adicione testes que não aumentem a cobertura segundo o critério alvo. Cada teste adicionado desnecessariamente 
anulará a pontuação de um teste válido.

### Questão 3:

Utilize uma ferramenta PIT Mutation Testing para gerar de mutantes do código. Preencha a tabela a seguir listando 
todos os mutantes que não foram mortos pelos testes existentes. Iterativamente, crie novos testes que matem cada mutante 
restante e atualize a tabela conforme necessário. Caso algum mutante seja identificado como equivalente, indique isso 
na tabela e justifique o motivo. Os novos testes devem ser agrupados em uma classe aninhada utilizando `@Nested` com o 
nome `@DisplayName("Mutantion Tests")`. Não adicione testes que não aumentem a cobertura segundo o critério alvo. 
Cada teste adicionado desnecessariamente anulará a pontuação de um teste válido.


| Linha    | ID do mutante | Descrição          | Caso de teste que mata o mutante ou justificativa |
|----------|---------------|--------------------|--------------------------------------------------|
| A (1, 5) | MX (M1, M8)   | replaced equality check with false | T#                                 |

*DICA IMPORTANTE*: Caso algum teste implementado nas questões 1 e 2 esteja falhando, marque-o com `@Disabled`, pois a 
PIT não gera mutantes para suítes de teste indicando falhas no código principal.

### Questão 4:

Aprimore o conjunto de casos de teste a partir de heurísticas para a criação testes com alto potencial de encontrar 
defeitos, aliado à sua intuição como testador. Os novos testes devem ser agrupados em uma classe aninhada utilizando
`@Nested` com o nome `@DisplayName("Expertise Tests")`. Você ganhará pontos adicionais caso encontre defeitos.