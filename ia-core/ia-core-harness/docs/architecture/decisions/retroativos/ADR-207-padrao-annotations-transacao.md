# ADR-207: Padrão de Anotações de Transação

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem padronizada para gerenciamento de transações em serviços, permitindo diferentes comportamentos de transação (leitura, escrita, aninhada, independente) conforme a natureza da operação.

## Drivers de Decisão

- Diferentes comportamentos de transação para diferentes operações
- Controle fino sobre transações (read-only, write, nested, mandatory)
- Suporte a operações não transacionais quando necessário
- Clareza na intenção de cada operação de serviço

## Opções Consideradas

### Opção B: Anotações customizadas de transação (ESCOLHIDA)

**Prós:** Controle fino, intenção clara, tipos específicos de transação
**Contras:** Anotações adicionais para manter

## Resultado da Decisão

Adotar anotações customizadas de transação para diferentes comportamentos: `@TransactionalReadOnly`, `@TransactionalWrite`, `@TransactionalReadOnlyOptional`, `@TransactionalWriteIndependent`, `@TransactionalMandatory`, `@TransactionalNested`, `@NonTransactional`.

## Consequências

### Positivas

- Controle fino sobre transações por operação
- Intenção clara de cada operação de serviço
- Suporte a operações não transacionais quando necessário
- Separação clara entre leitura e escrita

### Negativas

- Anotações adicionais para manter
- Necessidade de documentar quando usar cada anotação

## Confirmação de Implementação

- Anotação `@TransactionalReadOnly` em `ia-core-service/src/main/java/com/ia/core/service/annotations/TransactionalReadOnly.java`
- Anotação `@TransactionalWrite` em `ia-core-service/src/main/java/com/ia/core/service/annotations/TransactionalWrite.java`
- Anotação `@TransactionalReadOnlyOptional` em `ia-core-service/src/main/java/com/ia/core/service/annotations/TransactionalReadOnlyOptional.java`
- Anotação `@TransactionalWriteIndependent` em `ia-core-service/src/main/java/com/ia/core/service/annotations/TransactionalWriteIndependent.java`
- Anotação `@TransactionalMandatory` em `ia-core-service/src/main/java/com/ia/core/service/annotations/TransactionalMandatory.java`
- Anotação `@TransactionalNested` em `ia-core-service/src/main/java/com/ia/core/service/annotations/TransactionalNested.java`
- Anotação `@NonTransactional` em `ia-core-service/src/main/java/com/ia/core/service/annotations/NonTransactional.java`

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)