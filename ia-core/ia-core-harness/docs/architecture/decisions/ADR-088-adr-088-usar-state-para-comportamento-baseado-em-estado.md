---
adr: ADR-088
title: adr-088:-usar-state-para-comportamento-baseado-em-estado
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-088
title: "ADR-088: Usar State para Comportamento Baseado em Estado"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-088: Usar State para Comportamento Baseado em Estado

## Status

✅ Aceito

## Contexto

O projeto ia-core tem objetos cujo comportamento muda dependendo de seu estado interno. Implementar isso com condicionais (if-else ou switch) torna o código difícil de manter e estender.

## Decisão

Usar o padrão **State** quando o comportamento de um objeto depende de seu estado, permitindo que o objeto altere seu comportamento quando seu estado interno muda.

## Detalhes

### Definição

State permite que um objeto altere seu comportamento quando seu estado interno muda. O objeto parecerá mudar de classe.

### Quando Usar

- Quando o comportamento de um objeto depende de seu estado e deve mudar em runtime
- Quando você tem operações condicionais grandes baseadas no estado do objeto
- Quando o código tem muitos condicionais que controlam o comportamento baseado em estado

### Estrutura

```
State (interface)
    + handle(context)

ConcreteStateA
    + handle(context)

ConcreteStateB
    + handle(context)

Context
    - state: State
    + setState(state)
    + request()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| State | Comportamento encapsulado, extensível | Mais classes |
| Strategy | Algoritmos intercambiáveis | Não para transições de estado |
| Enum com métodos | Simples | Difícil para estados complexos |
| Condicionais | Simples | Difícil manter, não extensível |

### Critérios de Decisão

1. **Comportamento Variável**: Comportamento muda com estado
2. **Transições**: Estado muda em runtime
3. **Extensibilidade**: Fácil adicionar novos estados

## Implementação

### Exemplo Básico

```java
// State interface
public interface OrderState {
    void processar(Order order);
    void cancelar(Order order);
    void entregar(Order order);
}

// Concrete States
public class NovoState implements OrderState {
    @Override
    public void processar(Order order) {
        System.out.println("Processando pedido novo");
        order.setState(new ProcessandoState());
    }

    @Override
    public void cancelar(Order order) {
        System.out.println("Cancelando pedido novo");
        order.setState(new CanceladoState());
    }

    @Override
    public void entregar(Order order) {
        System.out.println("Não é possível entregar pedido novo");
    }
}

public class ProcessandoState implements OrderState {
    @Override
    public void processar(Order order) {
        System.out.println("Pedido já está sendo processado");
    }

    @Override
    public void cancelar(Order order) {
        System.out.println("Cancelando pedido em processamento");
        order.setState(new CanceladoState());
    }

    @Override
    public void entregar(Order order) {
        System.out.println("Entregando pedido");
        order.setState(new EntregueState());
    }
}

public class EntregueState implements OrderState {
    @Override
    public void processar(Order order) {
        System.out.println("Pedido já entregue");
    }

    @Override
    public void cancelar(Order order) {
        System.out.println("Não é possível cancelar pedido entregue");
    }

    @Override
    public void entregar(Order order) {
        System.out.println("Pedido já entregue");
    }
}

public class CanceladoState implements OrderState {
    @Override
    public void processar(Order order) {
        System.out.println("Não é possível processar pedido cancelado");
    }

    @Override
    public void cancelar(Order order) {
        System.out.println("Pedido já cancelado");
    }

    @Override
    public void entregar(Order order) {
        System.out.println("Não é possível entregar pedido cancelado");
    }
}

// Context
public class Order {

    private OrderState state;

    public Order() {
        this.state = new NovoState();
    }

    public void setState(OrderState state) {
        this.state = state;
    }

    public void processar() {
        state.processar(this);
    }

    public void cancelar() {
        state.cancelar(this);
    }

    public void entregar() {
        state.entregar(this);
    }
}
```

### Exemplo com Enum

```java
public enum PedidoStatus {
    NOVO {
        @Override
        public void processar(Pedido pedido) {
            pedido.setStatus(PROCESSANDO);
        }

        @Override
        public void cancelar(Pedido pedido) {
            pedido.setStatus(CANCELADO);
        }

        @Override
        public void entregar(Pedido pedido) {
            throw new IllegalStateException("Não é possível entregar pedido novo");
        }
    },
    PROCESSANDO {
        @Override
        public void processar(Pedido pedido) {
            throw new IllegalStateException("Pedido já está sendo processado");
        }

        @Override
        public void cancelar(Pedido pedido) {
            pedido.setStatus(CANCELADO);
        }

        @Override
        public void entregar(Pedido pedido) {
            pedido.setStatus(ENTREGUE);
        }
    },
    ENTREGUE {
        @Override
        public void processar(Pedido pedido) {
            throw new IllegalStateException("Pedido já entregue");
        }

        @Override
        public void cancelar(Pedido pedido) {
            throw new IllegalStateException("Não é possível cancelar pedido entregue");
        }

        @Override
        public void entregar(Pedido pedido) {
            throw new IllegalStateException("Pedido já entregue");
        }
    },
    CANCELADO {
        @Override
        public void processar(Pedido pedido) {
            throw new IllegalStateException("Não é possível processar pedido cancelado");
        }

        @Override
        public void cancelar(Pedido pedido) {
            throw new IllegalStateException("Pedido já cancelado");
        }

        @Override
        public void entregar(Pedido pedido) {
            throw new IllegalStateException("Não é possível entregar pedido cancelado");
        }
    };

    public abstract void processar(Pedido pedido);
    public abstract void cancelar(Pedido pedido);
    public abstract void entregar(Pedido pedido);
}
```

### Exemplo com Spring

```java
// State interface
public interface WorkflowState {
    void avancar(WorkflowContext context);
    void voltar(WorkflowContext context);
    String getNome();
}

// Concrete States
@Component
public class InicialState implements WorkflowState {

    @Override
    public void avancar(WorkflowContext context) {
        context.setState(emAnaliseState);
    }

    @Override
    public void voltar(WorkflowContext context) {
        throw new IllegalStateException("Não é possível voltar do estado inicial");
    }

    @Override
    public String getNome() {
        return "INICIAL";
    }
}

@Component
public class EmAnaliseState implements WorkflowState {

    @Override
    public void avancar(WorkflowContext context) {
        context.setState(aprovadoState);
    }

    @Override
    public void voltar(WorkflowContext context) {
        context.setState(inicialState);
    }

    @Override
    public String getNome() {
        return "EM_ANALISE";
    }
}

@Component
public class AprovadoState implements WorkflowState {

    @Override
    public void avancar(WorkflowContext context) {
        context.setState(concluidoState);
    }

    @Override
    public void voltar(WorkflowContext context) {
        context.setState(emAnaliseState);
    }

    @Override
    public String getNome() {
        return "APROVADO";
    }
}

// Context
@Service
public class WorkflowService {

    private final Map<String, WorkflowState> states;
    private WorkflowState currentState;

    public WorkflowService(List<WorkflowState> stateList) {
        this.states = stateList.stream()
            .collect(Collectors.toMap(WorkflowState::getNome, Function.identity()));
        this.currentState = states.get("INICIAL");
    }

    public void avancar() {
        currentState.avancar(this);
    }

    public void voltar() {
        currentState.voltar(this);
    }

    public void setState(WorkflowState state) {
        this.currentState = state;
    }

    public String getEstadoAtual() {
        return currentState.getNome();
    }
}
```

### Exemplo com JPA Entities

```java
@Entity
public class Pedido {

    @Id
    private Long id;

    @Enumerated(EnumType.STRING)
    private PedidoStatus status = PedidoStatus.NOVO;

    public void processar() {
        status.processar(this);
    }

    public void cancelar() {
        status.cancelar(this);
    }

    public void entregar() {
        status.entregar(this);
    }

    protected void setStatus(PedidoStatus status) {
        this.status = status;
    }
}

public enum PedidoStatus {
    NOVO {
        @Override
        public void processar(Pedido pedido) {
            pedido.setStatus(PROCESSANDO);
        }

        @Override
        public void cancelar(Pedido pedido) {
            pedido.setStatus(CANCELADO);
        }

        @Override
        public void entregar(Pedido pedido) {
            throw new IllegalStateException("Não é possível entregar pedido novo");
        }
    },
    PROCESSANDO {
        @Override
        public void processar(Pedido pedido) {
            throw new IllegalStateException("Pedido já está sendo processado");
        }

        @Override
        public void cancelar(Pedido pedido) {
            pedido.setStatus(CANCELADO);
        }

        @Override
        public void entregar(Pedido pedido) {
            pedido.setStatus(ENTREGUE);
        }
    },
    ENTREGUE {
        @Override
        public void processar(Pedido pedido) {
            throw new IllegalStateException("Pedido já entregue");
        }

        @Override
        public void cancelar(Pedido pedido) {
            throw new IllegalStateException("Não é possível cancelar pedido entregue");
        }

        @Override
        public void entregar(Pedido pedido) {
            throw new IllegalStateException("Pedido já entregue");
        }
    },
    CANCELADO {
        @Override
        public void processar(Pedido pedido) {
            throw new IllegalStateException("Não é possível processar pedido cancelado");
        }

        @Override
        public void cancelar(Pedido pedido) {
            throw new IllegalStateException("Pedido já cancelado");
        }

        @Override
        public void entregar(Pedido pedido) {
            throw new IllegalStateException("Não é possível entregar pedido cancelado");
        }
    };

    public abstract void processar(Pedido pedido);
    public abstract void cancelar(Pedido pedido);
    public abstract void entregar(Pedido pedido);
}
```

### Anti-Padrões a Evitar

1. **State sem transições claras**: Transições devem ser bem definidas
2. **State com lógica compartilhada**: Use métodos comuns em classe base
3. **State que acessa contexto diretamente**: Use parâmetros em vez de acesso direto
4. **State muito complexo**: Divida em estados menores

## Consequências

### Positivas

- ✅ Comportamento encapsulado por estado
- ✅ Elimina condicionais complexos
- ✅ Fácil adicionar novos estados
- ✅ Transições de estado claras

### Negativas

- ❌ Mais classes no projeto
- ❌ Complexidade adicional
- ❌ Dificuldade em gerenciar transições
- ❌ Overhead para estados simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Enums com métodos usados para estados simples
- Aplicação em workflows e status de entidades

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre State

2. **Refactoring Guru - State**
   - URL: https://refactoring.guru/design-patterns/state
   - Exemplos detalhados em Java

3. **Baeldung - State Pattern in Java**
   - URL: https://www.baeldung.com/java-state-pattern
   - Exemplos práticos em Java

4. **Java Enums**
   - URL: https://docs.oracle.com/javase/tutorial/java/javaOO/enum.html
   - Enums com métodos para estados

5. **ADR-024: Strategy**
   - ADR complementar para algoritmos intercambiáveis
