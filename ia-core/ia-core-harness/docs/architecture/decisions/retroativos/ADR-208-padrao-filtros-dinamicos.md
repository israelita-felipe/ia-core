# ADR-208: Padrão de Filtros Dinâmicos (FilterRequest/Operator)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma forma padronizada de definir filtros dinâmicos para consultas, permitindo diferentes operadores (IGUAL, LIKE, MAIOR, MENOR, ENTRE, etc.) e tipos de campo (STRING, NUMERO, DATA, BOOLEANO, ENUM).

## Drivers de Decisão

- Consultas dinâmicas com múltiplos filtros
- Suporte a diferentes operadores de comparação
- Suporte a diferentes tipos de campo
- Encapsulamento da lógica de construção de predicados em cada operador

## Opções Consideradas

### Opção A: Map de filtros simples

**Prós:** Simples
**Contras:** Sem tipagem, sem validação, difícil de estender

### Opção B: Classes de filtro com enum de operadores (ESCOLHIDA)

**Prós:** Tipagem, validação, encapsulamento da lógica de construção em cada operador, fácil de estender
**Contras:** Classes adicionais para manter

## Resultado da Decisão

Adotar classes `FilterRequest`, `SearchRequest`, `SortRequest` com enum `Operator` que encapsula a lógica de construção de predicados.

## Consequências

### Positivas

- Tipagem forte para filtros
- Cada operador conhece sua própria lógica de construção (encapsulamento)
- Fácil de estender com novos operadores
- Suporte a diferentes tipos de campo
- Integração com `SearchSpecification` para consultas dinâmicas

### Negativas

- Classes adicionais para manter
- Curva de aprendizado para desenvolvedores

## Confirmação de Implementação

- Classe `FilterRequest` em `ia-core-model/src/main/java/com/ia/core/model/filter/FilterRequest.java`
- Classe `SearchRequest` em `ia-core-model/src/main/java/com/ia/core/model/filter/SearchRequest.java`
- Classe `SortRequest` em `ia-core-model/src/main/java/com/ia/core/model/filter/SortRequest.java`
- Enum `Operator` em `ia-core-model/src/main/java/com/ia/core/model/filter/Operator.java`
- Enum `FieldType` em `ia-core-model/src/main/java/com/ia/core/model/filter/FieldType.java`

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-model`)