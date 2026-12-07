# ADR-203: Padrão de Exceções de Domínio (DomainException Hierarquia)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem padronizada para tratamento de erros no domínio, permitindo identificação programática do tipo de erro, mensagens descritivas e integração com handlers globais de exceção.

## Drivers de Decisão

- Tratamento de erros padronizado em toda a camada de domínio
- Identificação programática do tipo de erro via código
- Integração com handlers globais de exceção (ControllerAdvice)
- Diferenciação entre erros de validação e regras de negócio

## Opções Consideradas

### Opção A: Exceções genéricas do Java (IllegalArgumentException, etc.)

**Prós:** Sem código adicional
**Contras:** Sem identificação programática, sem mensagens padronizadas

### Opção B: Hierarquia de exceções de domínio (ESCOLHIDA)

**Prós:** Padronização, identificação via código de erro, integração com handlers globais
**Contras:** Código adicional para manter a hierarquia

## Resultado da Decisão

Adotar hierarquia de exceções de domínio com classe base abstrata `DomainException` e subclasses específicas: `BusinessException`, `ValidationException`, `ResourceNotFoundException`.

## Consequências

### Positivas

- Padronização do tratamento de erros em toda a camada de domínio
- Identificação programática via `errorCode`
- Integração com handlers globais de exceção
- Diferenciação clara entre tipos de erro (validação vs negócio vs recurso não encontrado)
- Suporte a encadeamento de exceções (causa original)

### Negativas

- Código adicional para manter a hierarquia de exceções
- Necessidade de documentar os códigos de erro

## Confirmação de Implementação

- Classe abstrata `DomainException` em `ia-core-model/src/main/java/com/ia/core/model/exception/DomainException.java`
- Classe `BusinessException` em `ia-core-model/src/main/java/com/ia/core/model/exception/BusinessException.java`
- Classe `ValidationException` em `ia-core-model/src/main/java/com/ia/core/model/exception/ValidationException.java`
- Classe `ResourceNotFoundException` em `ia-core-model/src/main/java/com/ia/core/model/exception/ResourceNotFoundException.java`
- Geração automática de errorCode via conversão CamelCase para SNAKE_CASE

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-model`)