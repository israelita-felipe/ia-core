# Proposal: Anotação LGPD das classes de DTO

## Why

A detecção de dados pessoais na cadeia de auditoria depende exclusivamente das anotações LGPD (`LgpdAnnotationScanner` sobre o valor do `AuditContext`). Hoje a cobertura é parcial e heterogênea: alguns DTOs de serviço já estão anotados, outros que carregam dados pessoais não estão, e não existe um inventário confiável de onde cada anotação foi aplicada. Sem cobertura, operações sobre dados pessoais deixam de gerar `LgpdAuditAccess` e o ROPA fica incompleto.

## What Changes

- **Inventário**: mapear todos os DTOs de `ia-core-*-service-model` que expõem dados pessoais (campos, tipos e anotações aplicáveis).
- **Anotação dos DTOs**: aplicar `@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision` e `@LgpdDpo` nos campos dos DTOs correspondentes.
- **Fallback em entidade**: anotar entidades JPA somente quando o dado pessoal não for exposto por nenhum DTO.
- **Testes**: cobrir o `LgpdAnnotationScanner` com os cenários de campo, tipo e herança usados pelos DTOs anotados.
- **Sem duplicidade**: um mesmo dado não deve ser anotado simultaneamente no DTO e na entidade.

## Impact

- **Módulos**: `ia-core-security-service-model`, `ia-core-security-model`, `ia-core-security-service`, `ia-core-communication-service-model`, `ia-core-quartz-service-model`, `ia-core-llm-service-model`, `ia-core-flyway-service-model`.
- **Comportamento**: mais operações passam a ser reconhecidas como tratamento de dado pessoal, gerando `LgpdAuditAccess` adicional (sem alterar a trilha técnica `LogOperation`).
- **Compatibilidade**: anotações são aditivas; nenhum contrato público de DTO é removido.
- **Risco**: excesso de anotação gera registros LGPD desnecessários; o inventário e a revisão por DTO mitigam.
