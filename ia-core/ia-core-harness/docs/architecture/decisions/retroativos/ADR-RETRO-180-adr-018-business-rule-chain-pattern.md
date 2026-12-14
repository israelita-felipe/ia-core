---
name: ADR-RETRO-180
description: >
  Uso de Business Rule Chain para validações de negócio
category: governance
when_to_use: Quando a decisão arquitetural implícita identificada no código existente precisa ser documentada.
tools:
  - Read
  - Grep
  - Glob
  - List
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "adr-researcher"
  argument-hint: "[decisão arquitetural] | [contexto do ADR]"
  fase: "governanca"
  rede: "ia-core-harness"
---

# ADR-018: Business Rule Chain Pattern

## Contexto

Decisão arquitetural implícita identificada no código existente em /home/israel/git/ia-core-apps/ia-core/ia-core-security-service/src/main/java/com/ia/core/security/service/user/rules/validation/SenhaMinimaCaracteresRN003.java (linha 26).

Código fonte:
```java
public class SenhaMinimaCaracteresRN003 implements BusinessRule<UserDTO> {
```

## Decisão

Uso de Business Rule Chain para validações de negócio

## Consequências

Esta decisão arquitetural foi identificada através de análise reversa do código existente. Deve ser revisada e validada pela equipe de arquitetura antes de ser aceita oficialmente.

## Rastreabilidade

- Fonte: Análise reversa de código existente
- Arquivo: /home/israel/git/ia-core-apps/ia-core/ia-core-security-service/src/main/java/com/ia/core/security/service/user/rules/validation/SenhaMinimaCaracteresRN003.java
- Linha: 26
- Linked OpenSpec change: 2026-12-07-melhorias-rastreabilidade-governanca-sdd

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Versão | 1.0 |
| Data | 2026-12-07 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
