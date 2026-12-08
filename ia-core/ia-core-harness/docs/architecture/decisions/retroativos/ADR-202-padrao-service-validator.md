# ADR-202: Padrão de Validador de Serviço (Service Validator)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma forma padronizada de implementar validações em serviços que permita registro dinâmico de validadores, suporte validações compostas e contextuais, acumule erros de múltiplas fontes e integre com Jakarta Validation e regras de negócio.

## Drivers de Decisão

- Registro dinâmico de validadores
- Validações compostas e contextuais
- Acumulação de erros de múltiplas fontes
- Integração com Jakarta Validation e Business Rule Chain
- Suporte a i18n nas mensagens de erro

## Opções Consideradas

### Opção A: Jakarta Validation apenas

**Prós:** Nativo, declarativo
**Contras:** Limitado para regras complexas de negócio, não suporta validadores dinâmicos

### Opção B: Service Validator Pattern (ESCOLHIDA)

**Prós:** Dinâmico, composável, suporte a i18n, try-with-resources para cleanup, integração com Business Rule Chain
**Contras:** Mais complexidade que validação simples

## Resultado da Decisão

Adotar Service Validator Pattern com interface `IServiceValidator<D>` e `HasValidation<D>` para validações de serviço.

## Consequências

### Positivas

- Validações dinâmicas e removíveis via `registry()` com try-with-resources
- Try-with-resources para cleanup automático
- Integração com Jakarta Validation
- Acumulação de erros estruturado via `ValidationResult`
- Suporte a i18n via `Translator`
- Registros temporários via `ValidatorRegistration`

### Negativas

- Mais complexidade que validação simples
- Requer gerenciamento de ciclo de vida dos validadores

## Confirmação de Implementação

- Interface `IServiceValidator<D>` em `ia-core-service/src/main/java/com/ia/core/service/validators/IServiceValidator.java`
- Interface `HasValidation<D>` em `ia-core-service/src/main/java/com/ia/core/service/validators/HasValidation.java`
- Classe abstrata `ServiceValidator<T>` em `ia-core-service/src/main/java/com/ia/core/service/validators/ServiceValidator.java`
- Classe `JakartaValidator<T>` em `ia-core-service/src/main/java/com/ia/core/service/validators/JakartaValidator.java`
- Anotação `@ValidatorScope` em `ia-core-service/src/main/java/com/ia/core/service/validators/ValidatorScope.java`

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)