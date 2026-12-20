# Proposta de Mudança

## Título
Substituicao de tipos de operacao concreto (Operation, CrudOperationType) pela interface comum OperationType

## Descricao
Apos a criacao da interface `OperationType` em `ia-core-model` (change `unificacao-interfaces-enuns-operacao`), ainda existem referencias diretas a `Operation` (ia-core-security-model) e `CrudOperationType` (ia-core-service) em classes de producao. Esta change substitui essas referencias por `OperationType` como tipo de parametro, retorno e variavel local, mantendo `OperationEnum` e `CrudOperationType` como implementacoes da interface para retrocompatibilidade.

## Objetivo
- Substituir `CrudOperationType` por `OperationType` em: CrudBaseService, SaveBaseService, OperationTypeStrategy, SaveSecuredBaseService, CrudSecuredBaseService, DeleteSecuredBaseService
- Substituir `Operation` por `OperationType` em: CoreSecurityAuthorizationManager, PrivilegeType
- Manter `OperationEnum` e `CrudOperationType` como enuns existentes que implementam `OperationType`

## Escopo
- Modulos afetados: ia-core-model, ia-core-service, ia-core-security-model, ia-core-security-service-model, ia-core-security-service
- Apenas codigo de producao (testes serao atualizados como parte da implementacao)
- Nao remove os enuns `OperationEnum` ou `CrudOperationType`

## Artefatos AIUP vinculados
- CDU: UC-087 (docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md)
- RN: RN-OPERACAO-002 (docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md)
- TC: TC-CDU087 (docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md)

## Classificacao de impacto
- Blast radius: AUTO (alteracoes de assinatura de metodo em classes base, impacto limitado a modulos de servico e seguranca)
- Retrocompatibilidade: Mantida (OperationEnum e CrudOperationType continuam implementando OperationType)
