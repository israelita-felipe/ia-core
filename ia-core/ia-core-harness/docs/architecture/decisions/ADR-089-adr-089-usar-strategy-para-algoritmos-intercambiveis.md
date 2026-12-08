---
adr: ADR-089
title: adr-089:-usar-strategy-para-algoritmos-intercambiáveis
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-089
title: "ADR-089: Usar Strategy para Algoritmos Intercambiáveis"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-089: Usar Strategy para Algoritmos Intercambiáveis

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa implementar algoritmos que podem variar, como diferentes métodos de pagamento, validação, ou processamento de dados. Implementar isso com condicionais torna o código rígido e difícil de manter.

## Decisão

Usar o padrão **Strategy** quando precisar definir uma família de algoritmos, encapsular cada um e torná-los intercambiáveis, permitindo que o algoritmo varie independentemente dos clientes que o usam.

## Detalhes

### Definição

Strategy define uma família de algoritmos, encapsula cada um e os torna intercambiáveis. O padrão permite que o algoritmo varie independentemente dos clientes que o usam.

### Quando Usar

- Quando você tem múltiplos algoritmos para uma tarefa específica e precisa trocá-los em runtime
- Quando você tem muitas condicionais baseadas no tipo de algoritmo
- Quando você quer isolar a lógica do algoritmo do código que o usa
- Quando você quer eliminar condicionais complexos

### Estrutura

```
Strategy (interface)
    + execute(context)

ConcreteStrategyA
    + execute(context)

ConcreteStrategyB
    + execute(context)

Context
    - strategy: Strategy
    + setStrategy(strategy)
    + executeStrategy()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Strategy | Algoritmos intercambiáveis, extensível | Mais classes |
| State | Comportamento baseado em estado | Não para algoritmos independentes |
| Template Method | Estrutura algoritmos | Menos flexível |
| Condicionais | Simples | Rígido, difícil manter |

### Critérios de Decisão

1. **Variação**: Algoritmos podem variar em runtime
2. **Intercambiabilidade**: Algoritmos devem ser intercambiáveis
3. **Extensibilidade**: Fácil adicionar novos algoritmos

## Implementação

### Exemplo Básico

```java
// Strategy interface
public interface PagamentoStrategy {
    void pagar(BigDecimal valor);
}

// Concrete Strategies
public class CartaoCreditoStrategy implements PagamentoStrategy {

    private String numeroCartao;
    private String cvv;
    private String validade;

    public CartaoCreditoStrategy(String numeroCartao, String cvv, String validade) {
        this.numeroCartao = numeroCartao;
        this.cvv = cvv;
        this.validade = validade;
    }

    @Override
    public void pagar(BigDecimal valor) {
        System.out.println("Pagando " + valor + " com cartão de crédito");
    }
}

public class PayPalStrategy implements PagamentoStrategy {

    private String email;
    private String senha;

    public PayPalStrategy(String email, String senha) {
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void pagar(BigDecimal valor) {
        System.out.println("Pagando " + valor + " via PayPal");
    }
}

public class PixStrategy implements PagamentoStrategy {

    private String chavePix;

    public PixStrategy(String chavePix) {
        this.chavePix = chavePix;
    }

    @Override
    public void pagar(BigDecimal valor) {
        System.out.println("Pagando " + valor + " via Pix");
    }
}

// Context
public class Pedido {

    private PagamentoStrategy strategy;

    public void setPagamentoStrategy(PagamentoStrategy strategy) {
        this.strategy = strategy;
    }

    public void processarPagamento(BigDecimal valor) {
        strategy.pagar(valor);
    }
}
```

### Exemplo com Spring

```java
// Strategy interface
public interface ValidacaoStrategy {
    ValidationResult validar(ValidacaoContext context);
}

// Concrete Strategies
@Component
public class EmailValidacaoStrategy implements ValidacaoStrategy {

    @Override
    public ValidationResult validar(ValidacaoContext context) {
        String email = (String) context.getValor();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return ValidationResult.invalid("Email inválido");
        }
        return ValidationResult.valid();
    }
}

@Component
public class CpfValidacaoStrategy implements ValidacaoStrategy {

    @Override
    public ValidationResult validar(ValidacaoContext context) {
        String cpf = (String) context.getValor();
        if (!cpf.matches("\\d{11}")) {
            return ValidationResult.invalid("CPF inválido");
        }
        return ValidationResult.valid();
    }
}

@Component
public class TelefoneValidacaoStrategy implements ValidacaoStrategy {

    @Override
    public ValidationResult validar(ValidacaoContext context) {
        String telefone = (String) context.getValor();
        if (!telefone.matches("\\d{10,11}")) {
            return ValidationResult.invalid("Telefone inválido");
        }
        return ValidationResult.valid();
    }
}

// Strategy Factory
@Service
public class ValidacaoStrategyFactory {

    private final Map<String, ValidacaoStrategy> strategies;

    public ValidacaoStrategyFactory(List<ValidacaoStrategy> strategyList) {
        this.strategies = strategyList.stream()
            .collect(Collectors.toMap(
                s -> s.getClass().getSimpleName().replace("ValidacaoStrategy", "").toLowerCase(),
                Function.identity()
            ));
    }

    public ValidacaoStrategy getStrategy(String tipo) {
        ValidacaoStrategy strategy = strategies.get(tipo.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Estratégia de validação não encontrada: " + tipo);
        }
        return strategy;
    }
}

// Context
@Service
public class ValidacaoService {

    private final ValidacaoStrategyFactory strategyFactory;

    public ValidacaoService(ValidacaoStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    public ValidationResult validar(String tipo, Object valor) {
        ValidacaoStrategy strategy = strategyFactory.getStrategy(tipo);
        ValidacaoContext context = new ValidacaoContext(valor);
        return strategy.validar(context);
    }
}
```

### Exemplo com Enum

```java
public enum TipoDescontoStrategy {
    PERCENTUAL {
        @Override
        public BigDecimal calcularDesconto(BigDecimal valor, BigDecimal parametro) {
            return valor.multiply(parametro.divide(BigDecimal.valueOf(100)));
        }
    },
    FIXO {
        @Override
        public BigDecimal calcularDesconto(BigDecimal valor, BigDecimal parametro) {
            return parametro.min(valor);
        }
    },
    NENHUM {
        @Override
        public BigDecimal calcularDesconto(BigDecimal valor, BigDecimal parametro) {
            return BigDecimal.ZERO;
        }
    };

    public abstract BigDecimal calcularDesconto(BigDecimal valor, BigDecimal parametro);
}

// Uso
public class Pedido {

    private TipoDescontoStrategy descontoStrategy = TipoDescontoStrategy.NENHUM;

    public void setDescontoStrategy(TipoDescontoStrategy strategy) {
        this.descontoStrategy = strategy;
    }

    public BigDecimal calcularTotalComDesconto(BigDecimal valor, BigDecimal parametro) {
        BigDecimal desconto = descontoStrategy.calcularDesconto(valor, parametro);
        return valor.subtract(desconto);
    }
}
```

### Exemplo com Composição

```java
// Strategy interface
public interface OrdenacaoStrategy {
    List<Pedido> ordenar(List<Pedido> pedidos);
}

// Concrete Strategies
@Component
public class PorDataOrdenacaoStrategy implements OrdenacaoStrategy {

    @Override
    public List<Pedido> ordenar(List<Pedido> pedidos) {
        return pedidos.stream()
            .sorted(Comparator.comparing(Pedido::getDataCriacao))
            .collect(Collectors.toList());
    }
}

@Component
public class PorValorOrdenacaoStrategy implements OrdenacaoStrategy {

    @Override
    public List<Pedido> ordenar(List<Pedido> pedidos) {
        return pedidos.stream()
            .sorted(Comparator.comparing(Pedido::getValor).reversed())
            .collect(Collectors.toList());
    }
}

@Component
public class PorClienteOrdenacaoStrategy implements OrdenacaoStrategy {

    @Override
    public List<Pedido> ordenar(List<Pedido> pedidos) {
        return pedidos.stream()
            .sorted(Comparator.comparing(p -> p.getCliente().getNome()))
            .collect(Collectors.toList());
    }
}

// Context
@Service
public class PedidoService {

    private OrdenacaoStrategy ordenacaoStrategy;

    public void setOrdenacaoStrategy(OrdenacaoStrategy strategy) {
        this.ordenacaoStrategy = strategy;
    }

    public List<Pedido> listarPedidosOrdenados() {
        List<Pedido> pedidos = repository.findAll();
        return ordenacaoStrategy.ordenar(pedidos);
    }
}
```

### Exemplo com Lambda

```java
// Strategy interface
@FunctionalInterface
public interface CalculadoraStrategy {
    BigDecimal calcular(BigDecimal a, BigDecimal b);
}

// Context
public class Calculadora {

    private CalculadoraStrategy strategy;

    public void setStrategy(CalculadoraStrategy strategy) {
        this.strategy = strategy;
    }

    public BigDecimal calcular(BigDecimal a, BigDecimal b) {
        return strategy.calcular(a, b);
    }
}

// Uso com lambdas
Calculadora calculadora = new Calculadora();

// Soma
calculadora.setStrategy((a, b) -> a.add(b));

// Subtração
calculadora.setStrategy((a, b) -> a.subtract(b));

// Multiplicação
calculadora.setStrategy((a, b) -> a.multiply(b));
```

### Anti-Padrões a Evitar

1. **Strategy sem interface comum**: Todas as strategies devem implementar a mesma interface
2. **Strategy que acessa contexto diretamente**: Use parâmetros em vez de acesso direto
3. **Strategy muito complexo**: Divida em strategies menores
4. **Strategy sem factory**: Use factory para criar strategies

## Consequências

### Positivas

- ✅ Algoritmos intercambiáveis
- ✅ Elimina condicionais complexos
- ✅ Fácil adicionar novos algoritmos
- ✅ Separação de responsabilidades

### Negativas

- ❌ Mais classes no projeto
- ❌ Complexidade adicional
- ❌ Cliente deve conhecer strategies
- ❌ Overhead para algoritmos simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em validações e algoritmos

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Strategy

2. **Refactoring Guru - Strategy**
   - URL: https://refactoring.guru/design-patterns/strategy
   - Exemplos detalhados em Java

3. **Baeldung - Strategy Pattern in Java**
   - URL: https://www.baeldung.com/java-strategy-pattern
   - Exemplos práticos em Java

4. **Spring Factory Pattern**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html
   - Factory beans para criar strategies

5. **ADR-088: State**
   - ADR complementar para comportamento baseado em estado
