# Proposta de Mudanca

## Titulo
Remocao de CrudOperationType e EventType, mantendo apenas OperationEnum e OperationType

## Descricao
Apos a consolidacao da interface `OperationType` em `ia-core-model`, ainda existem tipos redundantes: `CrudOperationType` (enum em ia-core-service) e `EventType` (interface em ia-core-service). Esta change remove esses tipos, consolidando tudo em `OperationType` como interface unificada e `OperationEnum` como a unica implementacao de enum para valores de operacao de seguranca.

## Objetivo
- Remover enum `CrudOperationType` (ia-core-service.event)
- Remover interface `EventType` (ia-core-service.event)
- Atualizar `CrudBaseService.afterDelete` para usar `OperationEnum.DELETE`
- Atualizar todos os testes que usavam `CrudOperationType` para `OperationEnum`
- Remover testes `CrudOperationTypeTest` e `EventTypeTest`

## Escopo
- Modulos afetados: ia-core-service, ia-core-security-model
- Apenas codigo de producao e testes
- `OperationEnum` continua existindo e implementando `OperationType`

## Artefatos AIUP vinculados
- CDU: UC-088 (docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md)
- RN: RN-OPERACAO-003 (docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md)
- TC: TC-CDU088 (docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md)

## Classificacao de impacto
- Blast radius: AUTO (remocao de tipos nao utilizados apos consolidacao em OperationType)
- Retrocompatibilidade: Mantida (OperationEnum continua disponivel)
