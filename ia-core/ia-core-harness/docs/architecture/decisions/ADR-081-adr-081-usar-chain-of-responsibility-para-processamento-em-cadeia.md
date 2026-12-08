---
adr: ADR-081
title: adr-081:-usar-chain-of-responsibility-para-processamento-em-cadeia
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-081
title: "ADR-081: Usar Chain of Responsibility para Processamento em Cadeia"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-081: Usar Chain of Responsibility para Processamento em Cadeia

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa processar requisições através de múltiplos handlers, onde cada handler pode processar a requisição ou passá-la para o próximo. Implementar isso com condicionais aninhados torna o código difícil de manter e estender.

## Decisão

Usar o padrão **Chain of Responsibility** quando precisar processar requisições através de uma cadeia de handlers, permitindo que cada handler decida processar a requisição ou passá-la para o próximo.

## Detalhes

### Definição

Chain of Responsibility evita acoplar o remetente de uma requisição ao seu receptor, dando a mais de um objeto a oportunidade de tratar a requisição. Encadeia os objetos receptores e passa a requisição ao longo da cadeia até que um objeto a trate.

### Quando Usar

- Quando mais de um objeto pode tratar uma requisição e o handler não é conhecido a priori
- Quando você quer emitir uma requisição para um de vários objetos sem especificar o receptor explicitamente
- Quando o conjunto de objetos que pode tratar a requisição deve ser especificado dinamicamente

### Estrutura

```
Handler (interface/abstract)
    - successor: Handler
    + handleRequest(request)

ConcreteHandlerA
    + handleRequest(request)

ConcreteHandlerB
    + handleRequest(request)
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Chain of Responsibility | Flexível, desacoplado | Ordem não garantida |
| Strategy | Algoritmos intercambiáveis | Não para cadeias |
| Command | Encapsula requisições | Não para processamento |
| Condicionais | Simples | Acoplado, difícil manter |

### Critérios de Decisão

1. **Múltiplos Handlers**: Mais de um objeto pode tratar a requisição
2. **Desacoplamento**: Remetente não deve conhecer receptores
3. **Dinamicidade**: Handlers podem ser configurados dinamicamente

## Implementação

### Exemplo Básico

```java
// Handler interface
public interface Handler {
    void setNext(Handler handler);
    void handleRequest(String request);
}

// Abstract Handler
public abstract class AbstractHandler implements Handler {

    private Handler next;

    @Override
    public void setNext(Handler handler) {
        this.next = handler;
    }

    @Override
    public void handleRequest(String request) {
        if (canHandle(request)) {
            processRequest(request);
        } else if (next != null) {
            next.handleRequest(request);
        } else {
            System.out.println("Nenhum handler encontrado para: " + request);
        }
    }

    protected abstract boolean canHandle(String request);
    protected abstract void processRequest(String request);
}

// Concrete Handlers
public class EmailHandler extends AbstractHandler {
    @Override
    protected boolean canHandle(String request) {
        return request.contains("@");
    }

    @Override
    protected void processRequest(String request) {
        System.out.println("Processando email: " + request);
    }
}

public class SmsHandler extends AbstractHandler {
    @Override
    protected boolean canHandle(String request) {
        return request.matches("\\d{10,}");
    }

    @Override
    protected void processRequest(String request) {
        System.out.println("Processando SMS: " + request);
    }
}

public class PushHandler extends AbstractHandler {
    @Override
    protected boolean canHandle(String request) {
        return request.startsWith("PUSH:");
    }

    @Override
    protected void processRequest(String request) {
        System.out.println("Processando Push: " + request);
    }
}
```

### Exemplo com Spring

```java
// Handler interface
public interface ValidationHandler {
    ValidationResult handle(ValidationContext context);
    void setNext(ValidationHandler handler);
}

// Abstract Handler
public abstract class AbstractValidationHandler implements ValidationHandler {

    private ValidationHandler next;

    @Override
    public void setNext(ValidationHandler handler) {
        this.next = handler;
    }

    @Override
    public ValidationResult handle(ValidationContext context) {
        ValidationResult result = validate(context);
        if (result.isValid() && next != null) {
            return next.handle(context);
        }
        return result;
    }

    protected abstract ValidationResult validate(ValidationContext context);
}

// Concrete Handlers
@Component
public class NotNullValidationHandler extends AbstractValidationHandler {
    @Override
    protected ValidationResult validate(ValidationContext context) {
        if (context.getValue() == null) {
            return ValidationResult.invalid("Valor não pode ser nulo");
        }
        return ValidationResult.valid();
    }
}

@Component
public class SizeValidationHandler extends AbstractValidationHandler {
    @Override
    protected ValidationResult validate(ValidationContext context) {
        String value = (String) context.getValue();
        if (value.length() < context.getMin() || value.length() > context.getMax()) {
            return ValidationResult.invalid("Tamanho inválido");
        }
        return ValidationResult.valid();
    }
}

@Component
public class EmailValidationHandler extends AbstractValidationHandler {
    @Override
    protected ValidationResult validate(ValidationContext context) {
        String value = (String) context.getValue();
        if (!value.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return ValidationResult.invalid("Email inválido");
        }
        return ValidationResult.valid();
    }
}

// Chain Builder
@Service
public class ValidationChainBuilder {

    private final List<ValidationHandler> handlers;

    public ValidationChainBuilder(List<ValidationHandler> handlers) {
        this.handlers = handlers;
    }

    public ValidationHandler buildChain(List<Class<? extends ValidationHandler>> handlerClasses) {
        ValidationHandler first = null;
        ValidationHandler current = null;

        for (Class<? extends ValidationHandler> handlerClass : handlerClasses) {
            ValidationHandler handler = handlers.stream()
                .filter(h -> handlerClass.isInstance(h))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Handler não encontrado: " + handlerClass));

            if (first == null) {
                first = handler;
                current = handler;
            } else {
                current.setNext(handler);
                current = handler;
            }
        }

        return first;
    }
}
```

### Exemplo com ADR-018 (Business Rule Chain)

```java
// Business Rule interface
public interface BusinessRule<T> {
    RuleResult evaluate(T context);
    void setNext(BusinessRule<T> next);
}

// Abstract Business Rule
public abstract class AbstractBusinessRule<T> implements BusinessRule<T> {

    private BusinessRule<T> next;

    @Override
    public void setNext(BusinessRule<T> next) {
        this.next = next;
    }

    @Override
    public RuleResult evaluate(T context) {
        RuleResult result = executeRule(context);

        if (result.isStopProcessing()) {
            return result;
        }

        if (next != null) {
            RuleResult nextResult = next.evaluate(context);
            return result.merge(nextResult);
        }

        return result;
    }

    protected abstract RuleResult executeRule(T context);
}

// Concrete Business Rules
@Component
public class PessoaAtivaRule extends AbstractBusinessRule<PessoaContext> {
    @Override
    protected RuleResult executeRule(PessoaContext context) {
        if (context.getPessoa().getStatus() != PessoaStatus.ATIVO) {
            return RuleResult.invalid("PESSOA_INATIVA", "Pessoa deve estar ativa");
        }
        return RuleResult.valid();
    }
}

@Component
public class LimiteCreditoRule extends AbstractBusinessRule<PessoaContext> {
    @Override
    protected RuleResult executeRule(PessoaContext context) {
        if (context.getValor().compareTo(context.getPessoa().getLimiteCredito()) > 0) {
            return RuleResult.invalid("LIMITE_EXCEDIDO", "Valor excede limite de crédito");
        }
        return RuleResult.valid();
    }
}
```

### Exemplo com Logging

```java
// Handler interface
public interface LogHandler {
    void handle(LogEntry entry);
    void setNext(LogHandler handler);
}

// Concrete Handlers
@Component
public class ConsoleLogHandler implements LogHandler {

    private LogHandler next;

    @Override
    public void setNext(LogHandler handler) {
        this.next = handler;
    }

    @Override
    public void handle(LogEntry entry) {
        System.out.println(entry.getMessage());
        if (next != null) {
            next.handle(entry);
        }
    }
}

@Component
public class FileLogHandler implements LogHandler {

    private LogHandler next;

    @Override
    public void setNext(LogHandler handler) {
        this.next = handler;
    }

    @Override
    public void handle(LogEntry entry) {
        // Escreve no arquivo
        if (next != null) {
            next.handle(entry);
        }
    }
}

@Component
public class DatabaseLogHandler implements LogHandler {

    @Override
    public void setNext(LogHandler handler) {
        // Último handler, não tem next
    }

    @Override
    public void handle(LogEntry entry) {
        // Salva no banco de dados
    }
}
```

### Anti-Padrões a Evitar

1. **Chain sem ordem definida**: Ordem deve ser previsível
2. **Chain muito longa**: Limite número de handlers
3. **Chain com handlers que não passam**: Deve sempre passar para o próximo
4. **Chain sem fallback**: Último handler deve tratar caso não processado

## Consequências

### Positivas

- ✅ Desacoplamento entre remetente e receptores
- ✅ Flexibilidade para adicionar/remover handlers
- ✅ Ordem de processamento configurável
- ✅ Código mais limpo e organizado

### Negativas

- ❌ Requisição pode não ser tratada
- ❌ Dificuldade em debugar
- ❌ Performance pode ser afetada
- ❌ Ordem de execução pode não ser óbvia

## Status de Implementação

✅ **COMPLETO**

- Padrão amplamente adotado no projeto
- ADR-018: Business Rule Chain Pattern implementado
- ADR-019: Service Validator Pattern usa chain
- Exemplos em validações e processamento

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Chain of Responsibility

2. **Refactoring Guru - Chain of Responsibility**
   - URL: https://refactoring.guru/design-patterns/chain-of-responsibility
   - Exemplos detalhados em Java

3. **Baeldung - Chain of Responsibility Pattern in Java**
   - URL: https://www.baeldung.com/chain-of-responsibility-pattern
   - Exemplos práticos em Java

4. **Spring Filter Chain**
   - URL: https://docs.spring.io/spring-framework/reference/web/webmvc/filterchain.html
   - Implementação de chain no Spring

5. **ADR-018: Business Rule Chain**
   - ADR complementar sobre validações em cadeia

6. **ADR-019: Service Validator**
   - ADR complementar sobre validação dinâmica
