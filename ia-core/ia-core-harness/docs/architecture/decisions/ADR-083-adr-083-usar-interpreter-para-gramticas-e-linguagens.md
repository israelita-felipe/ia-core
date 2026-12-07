---
adr: ADR-083
title: adr-083:-usar-interpreter-para-gramáticas-e-linguagens
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-083
title: "ADR-083: Usar Interpreter para Gramáticas e Linguagens"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-083: Usar Interpreter para Gramáticas e Linguagens

## Status

✅ Aceito

## Contexto

O projeto ia-core ocasionalmente precisa interpretar linguagens específicas de domínio (DSL), expressões matemáticas, ou gramáticas complexas. Implementar parsers manualmente é difícil e propenso a erros.

## Decisão

Usar o padrão **Interpreter** quando precisar interpretar sentenças de uma linguagem, representando a gramática da linguagem como uma classe e interpretando sentenças dessa linguagem.

## Detalhes

### Definição

Interpreter define uma representação para a gramática de uma linguagem e um interpretador que usa essa representação para interpretar sentenças na linguagem.

### Quando Usar

- Quando a gramática é simples
- Quando a eficiência não é crítica
- Quando você tem uma gramática bem definida e pode ser representada como uma árvore de sintaxe abstrata
- Quando você precisa interpretar expressões ou sentenças de uma linguagem

### Estrutura

```
AbstractExpression (interface/abstract)
    + interpret(context)

TerminalExpression
    + interpret(context)

NonterminalExpression
    - expressions: List<Expression>
    + interpret(context)

Context
    - data: Map
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Interpreter | Gramática clara, extensível | Complexo, performance baixa |
| Parser Generator | Performance alta | Curva de aprendizado |
| Regex | Simples para padrões | Limitado para gramáticas complexas |
| ANTLR | Completo, poderoso | Complexo para casos simples |

### Critérios de Decisão

1. **Gramática**: Gramática bem definida e relativamente simples
2. **Extensibilidade**: Precisa adicionar novas regras frequentemente
3. **Performance**: Performance não é crítica

## Implementação

### Exemplo Básico - Calculadora

```java
// Expression interface
public interface Expression {
    int interpret();
}

// Terminal Expressions
public class NumberExpression implements Expression {

    private final int number;

    public NumberExpression(int number) {
        this.number = number;
    }

    @Override
    public int interpret() {
        return number;
    }
}

// Non-terminal Expressions
public class AddExpression implements Expression {

    private final Expression left;
    private final Expression right;

    public AddExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret() {
        return left.interpret() + right.interpret();
    }
}

public class SubtractExpression implements Expression {

    private final Expression left;
    private final Expression right;

    public SubtractExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret() {
        return left.interpret() - right.interpret();
    }
}

public class MultiplyExpression implements Expression {

    private final Expression left;
    private final Expression right;

    public MultiplyExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret() {
        return left.interpret() * right.interpret();
    }
}

// Parser
public class ExpressionParser {

    public Expression parse(String expression) {
        // Implementação simplificada
        String[] tokens = expression.split(" ");

        Expression left = new NumberExpression(Integer.parseInt(tokens[0]));
        String operator = tokens[1];
        Expression right = new NumberExpression(Integer.parseInt(tokens[2]));

        switch (operator) {
            case "+":
                return new AddExpression(left, right);
            case "-":
                return new SubtractExpression(left, right);
            case "*":
                return new MultiplyExpression(left, right);
            default:
                throw new IllegalArgumentException("Operador desconhecido: " + operator);
        }
    }
}
```

### Exemplo - DSL de Filtros

```java
// Expression interface
public interface FilterExpression {
    boolean evaluate(Map<String, Object> context);
}

// Terminal Expressions
public class EqualsExpression implements FilterExpression {

    private final String field;
    private final Object value;

    public EqualsExpression(String field, Object value) {
        this.field = field;
        this.value = value;
    }

    @Override
    public boolean evaluate(Map<String, Object> context) {
        return Objects.equals(context.get(field), value);
    }
}

public class GreaterThanExpression implements FilterExpression {

    private final String field;
    private final Comparable value;

    public GreaterThanExpression(String field, Comparable value) {
        this.field = field;
        this.value = value;
    }

    @Override
    public boolean evaluate(Map<String, Object> context) {
        Comparable fieldValue = (Comparable) context.get(field);
        return fieldValue != null && fieldValue.compareTo(value) > 0;
    }
}

// Non-terminal Expressions
public class AndExpression implements FilterExpression {

    private final List<FilterExpression> expressions;

    public AndExpression(List<FilterExpression> expressions) {
        this.expressions = expressions;
    }

    @Override
    public boolean evaluate(Map<String, Object> context) {
        return expressions.stream().allMatch(expr -> expr.evaluate(context));
    }
}

public class OrExpression implements FilterExpression {

    private final List<FilterExpression> expressions;

    public OrExpression(List<FilterExpression> expressions) {
        this.expressions = expressions;
    }

    @Override
    public boolean evaluate(Map<String, Object> context) {
        return expressions.stream().anyMatch(expr -> expr.evaluate(context));
    }
}

// Parser
@Service
public class FilterParser {

    public FilterExpression parse(String filterString) {
        // Exemplo: "status=ATIVO AND idade>18"
        String[] parts = filterString.split(" AND ");

        List<FilterExpression> expressions = new ArrayList<>();
        for (String part : parts) {
            expressions.add(parseExpression(part.trim()));
        }

        return new AndExpression(expressions);
    }

    private FilterExpression parseExpression(String expression) {
        if (expression.contains("=")) {
            String[] parts = expression.split("=");
            return new EqualsExpression(parts[0].trim(), parts[1].trim());
        } else if (expression.contains(">")) {
            String[] parts = expression.split(">");
            return new GreaterThanExpression(parts[0].trim(), Integer.parseInt(parts[1].trim()));
        }
        throw new IllegalArgumentException("Expressão inválida: " + expression);
    }
}
```

### Exemplo com ANTLR

```java
// Grammar file (Filter.g4)
grammar Filter;

expression: logicalExpression;

logicalExpression: logicalExpression AND logicalExpression
                | logicalExpression OR logicalExpression
                | comparisonExpression;

comparisonExpression: field EQUALS value
                     | field GREATER_THAN value;

field: IDENTIFIER;
value: STRING | NUMBER;

AND: 'AND';
OR: 'OR';
EQUALS: '=';
GREATER_THAN: '>';

IDENTIFIER: [a-zA-Z_][a-zA-Z0-9_]*;
STRING: '\'' .*? '\'';
NUMBER: [0-9]+;

WS: [ \t\r\n]+ -> skip;
```

```java
// Visitor
public class FilterVisitor extends FilterBaseVisitor<FilterExpression> {

    @Override
    public FilterExpression visitExpression(FilterParser.ExpressionContext ctx) {
        return visit(ctx.logicalExpression());
    }

    @Override
    public FilterExpression visitLogicalExpression(FilterParser.LogicalExpressionContext ctx) {
        if (ctx.AND() != null) {
            FilterExpression left = visit(ctx.logicalExpression(0));
            FilterExpression right = visit(ctx.logicalExpression(1));
            return new AndExpression(Arrays.asList(left, right));
        } else if (ctx.OR() != null) {
            FilterExpression left = visit(ctx.logicalExpression(0));
            FilterExpression right = visit(ctx.logicalExpression(1));
            return new OrExpression(Arrays.asList(left, right));
        }
        return visit(ctx.comparisonExpression());
    }

    @Override
    public FilterExpression visitComparisonExpression(FilterParser.ComparisonExpressionContext ctx) {
        String field = ctx.field().getText();
        String value = ctx.value().getText();

        if (ctx.EQUALS() != null) {
            return new EqualsExpression(field, value);
        } else if (ctx.GREATER_THAN() != null) {
            return new GreaterThanExpression(field, Integer.parseInt(value));
        }
        throw new IllegalArgumentException("Operador desconhecido");
    }
}
```

### Anti-Padrões a Evitar

1. **Interpreter para gramáticas complexas**: Use ANTLR ou parser generators
2. **Interpreter sem performance**: Se performance é crítica, use outra abordagem
3. **Interpreter com muitas regras**: Divida em múltiplos interpretadores
4. **Interpreter sem otimização**: Cache resultados quando possível

## Consequências

### Positivas

- ✅ Gramática clara e extensível
- ✅ Fácil adicionar novas regras
- ✅ Separação entre gramática e interpretação
- ✅ Reutilização de expressões

### Negativas

- ❌ Complexidade alta
- ❌ Performance baixa para gramáticas complexas
- ❌ Difícil manter para gramáticas grandes
- ❌ Curva de aprendizado

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com ANTLR documentada
- Aplicação em DSLs e filtros

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Interpreter

2. **Refactoring Guru - Interpreter**
   - URL: https://refactoring.guru/design-patterns/interpreter
   - Exemplos detalhados em Java

3. **Baeldung - Interpreter Pattern in Java**
   - URL: https://www.baeldung.com/java-interpreter-pattern
   - Exemplos práticos em Java

4. **ANTLR**
   - URL: https://www.antlr.org/
   - Parser generator poderoso

5. **ADR-002: Specification**
   - ADR complementar para filtros dinâmicos
