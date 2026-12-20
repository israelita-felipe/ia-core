# Proposta de Mudanca

## Titulo
Remocao da interface Operation consolidando em OperationType

## Descricao
A interface `Operation` (ia-core-security-model) declara apenas `String value()`, que ja existe em `OperationType` (ia-core-model). Esta change remove a interface `Operation` e atualiza `OperationEnum` para depender apenas de `OperationType`, consolidando todo o contrato de tipo de operacao em um unico local.

## Objetivo
- Remover interface `Operation` (ia-core-security-model)
- Atualizar `OperationEnum` para implementar apenas `OperationType`
- Atualizar teste `SecurityValueObjectContractTest` para usar `OperationType.class`

## Escopo
- Modulos afetados: ia-core-security-model, ia-core-security-service
- Apenas codigo de producao e testes
- `value()` ja existe em `OperationType`, nao ha perda de funcionalidade

## Artefatos AIUP vinculados
- CDU: UC-089 (docs/use_cases/UC-089-Remocao-Interface-Operation.md)
- RN: RN-OPERACAO-004 (docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md)
- TC: TC-CDU089 (docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md)

## Classificacao de impacto
- Blast radius: AUTO (remocao de interface redundante apos consolidacao em OperationType)
- Retrocompatibilidade: Mantida (OperationEnum continua com value() via OperationType)
