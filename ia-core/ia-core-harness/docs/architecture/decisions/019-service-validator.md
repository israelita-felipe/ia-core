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

# ADR-019: Usar Service Validator Pattern para Validações de Serviço

## Status

✅ Aceito

## Contexto e Problema

O harness ia-core-harness precisa de uma forma padronizada de implementar validações em serviços que permita registro dinâmico de validadores, suporte validações compostas e contextuais, acumule erros de múltiplas fontes e integre com Jakarta Validation e regras de negócio.

## Drivers de Decisão

- Registro dinâmico de validadores
- Validações compostas e contextuais
- Acumulação de erros de múltiplas fontes
- Integração com Jakarta Validation e Business Rule Chain

## Opções Consideradas

### Opção A: Jakarta Validation apenas

**Prós:** Nativo, declarativo

**Contras:** Limitado para regras complexas de negócio

### Opção B: Service Validator Pattern

**Prós:** Dinâmico, composável, suporte a i18n, try-with-resources para cleanup

**Contras:** Mais complexidade que validação simples

## Resultado da Decisão

Adotar **Service Validator Pattern** com interface `IServiceValidator<D>` e `HasValidation<D>` para validações de serviço.

### Interface IServiceValidator

```java
public interface IServiceValidator<D extends Serializable> {

  Set<HasValidation<D>> getHasValidation();
  Translator getTranslator();

  default ValidatorRegistration registry(HasValidation<D> hasValidator) {
    getHasValidation().add(hasValidator);
    return () -> getHasValidation().remove(hasValidator);
  }

  default void validate(D object) throws ValidationException { ... }
  void validate(D object, ValidationResult result);
}
```

### ValidatorRegistration

```java
@FunctionalInterface
interface ValidatorRegistration extends AutoCloseable {
  void remove();
  @Override default void close() { remove(); }
}
```

## Consequências

### Positivas

- Validações dinâmicas e removíveis
- Try-with-resources para cleanup automático
- Integração com Jakarta Validation
- Acumulação de erros estruturada
- Suporte a i18n via Translator

### Negativas

- Mais complexidade que validação simples
- Requer gerenciamento de ciclo de vida

## Confirmação de Implementação

- O `code-implementer` deve implementar Service Validator seguindo este ADR
- Integrado com Business Rule Chain (ADR-018) para validações de negócio

## Referências

1. Jakarta Bean Validation: https://jakarta.ee/specifications/bean-validation/3.0/
2. ADR-018: Business Rule Chain Pattern
3. ADR-054: RN para Regras de Negócio