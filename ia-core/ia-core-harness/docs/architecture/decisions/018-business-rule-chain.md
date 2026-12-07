---
status: accepted
date: 2026-12-05
decision-makers:
  - Equipe de Arquitetura
consulted:
  - Time de Desenvolvimento
informed:
  - Todos os desenvolvedores do harness
---

# ADR-018: Usar Business Rule Chain para Validações de Negócio

## Status

✅ Aceito

## Contexto e Problema

O harness ia-core-harness precisa de uma forma flexível e composável de implementar regras de negócio que possam ser combinadas em cadeias de validação, permitam execução sequencial com parada condicional, acumulem erros de múltiplas regras, sejam reutilizáveis e tenham identificação única para rastreabilidade.

## Drivers de Decisão

- Regras de negócio composáveis e reutilizáveis
- Execução sequencial com parada condicional
- Acumulação de erros de múltiplas regras
- Identificação única para rastreabilidade (códigos PREFIXO_001)

## Opções Consideradas

### Opção A: Validação inline

**Prós:** Simples

**Contras:** Não reutilizável, difícil de manter

### Opção B: Jakarta Validation

**Prós:** Nativo, declarativo

**Contras:** Limitado para regras complexas de negócio

### Opção C: Business Rule Chain

**Prós:** Composável, rastreável, suporte a i18n

**Contras:** Mais boilerplate que validação inline

## Resultado da Decisão

Adotar **Business Rule Chain Pattern** com interface `BusinessRule<T>` e classe `BusinessRuleChain<T>` para composição de validações.

### Interface BusinessRule

```java
public interface BusinessRule<T extends Serializable> extends Serializable {

  String getCode();           // Código único: [DOMÍNIO]_001 (ex: USR_001, CTE_001)
  String getName();           // Nome para exibição
  String getDescription();    // Descrição detalhada
  Translator getTranslator(); // Tradutor para i18n
  default boolean isApplicable(T object) { return true; }
  void validate(T object, ValidationResult result);
}
```

### BusinessRuleChain

```java
public class BusinessRuleChain<T extends Serializable> {
  private final List<BusinessRule<? super T>> rules = new ArrayList<>();
  private Function<T, Boolean> stopCondition;

  public BusinessRuleChain<T> addRule(BusinessRule<? super T> rule) { ... }
  public BusinessRuleChain<T> stopWhen(Function<T, Boolean> stopCondition) { ... }
  public void validate(T object) throws ValidationException { ... }
}
```

## Consequências

### Positivas

- Regras reutilizáveis entre serviços
- Composição flexível de validações
- Código único para rastreabilidade
- Condição de parada configurável
- Acumulação de múltiplos erros
- Suporte a i18n via Translator

### Negativas

- Mais boilerplate que validação inline
- Cadeias longas podem ser difíceis de debugar

## Confirmação de Implementação

- O `code-implementer` deve implementar Business Rule Chain seguindo este ADR
- O `bug-finder` deve investigar falhas de validação usando este padrão

## Referências

1. Chain of Responsibility Pattern: https://refactoring.guru/design-patterns/chain-of-responsibility
2. ADR-054: RN para Regras de Negócio
3. ADR-019: Service Validator Pattern