# ADR-204: Padrão de Especificação Dinâmica para Filtros (SearchSpecification)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem padronizada para consultas dinâmicas com múltiplos filtros, ordenação e paginação, separando a lógica de negócio da lógica de consulta.

## Drivers de Decisão

- Consultas dinâmicas com múltiplos filtros
- Suporte a paginação e ordenação
- Separação da lógica de negócio da lógica de consulta
- Reutilização de filtros entre diferentes entidades

## Opções Consideradas

### Opção A: Consultas JPQL nativas

**Prós:** Simples, direto
**Contras:** Difícil de manter, não suporta filtros dinâmicos facilmente

### Opção B: Specification do Spring Data JPA customizada (ESCOLHIDA)

**Prós:** Integração nativa com Spring Data, suporte a filtros dinâmicos, separação de responsabilidades
**Contras:** Requer implementação customizada de Specification

## Resultado da Decisão

Adotar `SearchSpecification<T>` implementando `Specification<T>` do Spring Data JPA, delegando a construção de predicados ao enum `Operator`.

## Consequências

### Positivas

- Consultas dinâmicas com múltiplos filtros
- Suporte a paginação e ordenação
- Separação da lógica de negócio da lógica de consulta
- Cada operador conhece sua própria lógica de construção (encapsulamento)
- Suporte a contexto de segurança via filtros adicionais

### Negativas

- Requer implementação customizada de Specification
- Complexidade adicional para desenvolvedores não familiarizados

## Confirmação de Implementação

- Classe `SearchSpecification<T>` em `ia-core-model/src/main/java/com/ia/core/model/specification/SearchSpecification.java`
- Classe `BaseSpecification` em `ia-core-model/src/main/java/com/ia/core/model/specification/BaseSpecification.java`
- Classe `SpecificationBuilder` em `ia-core-model/src/main/java/com/ia/core/model/specification/SpecificationBuilder.java`
- Enum `Operator` em `ia-core-model/src/main/java/com/ia/core/model/filter/Operator.java`
- Classe `FilterRequest` em `ia-core-model/src/main/java/com/ia/core/model/filter/FilterRequest.java`
- Classe `SearchRequest` em `ia-core-model/src/main/java/com/ia/core/model/filter/SearchRequest.java`
- Paginação padrão: página 0, tamanho 100

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-model`)