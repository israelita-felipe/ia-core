# UC-089 - Remocao Interface Operation

## Identificador
UC-089

## Titulo
Remocao da interface Operation consolidando em OperationType

## Objetivo
Remover a interface `Operation` (ia-core-security-model) que declara apenas `String value()`, consolidando todo o contrato de tipo de operacao em `OperationType` (ia-core-model). O metodo `value()` ja existe em `OperationType`, portanto nao ha perda de funcionalidade. `OperationEnum` deixa de implementar `Operation` e passa a depender apenas de `OperationType`.

## Rastreabilidade
- Fonte: Analise de tipos de operacao redundantes apos change remocao-crudoperationtype-evento-type
- Artefato OpenSpec: change `remocao-interface-operation`
- Documento AUP: este arquivo
- RN vinculados: RN-OPERACAO-004
- TC vinculados: TC-CDU089
- ADRs relacionados: ADR-015, ADR-018, ADR-019

## Atores
- Engenheiro de Software (remove interface e atualiza referencias)
- Arquiteto (valida a decisao de consolidacao em OperationType)

## Pré-condições
- Interface `OperationType` existe em `ia-core-model` com metodo `String value()`
- `OperationEnum` implementa `Operation` e `OperationType`
- `Operation` interface existe em `com.ia.core.security.model.functionality` com metodo `String value()`
- Teste `SecurityValueObjectContractTest.deveImplementarOperation` verifica `isInstanceOf(Operation.class)`

## Pós-condições
- Interface `Operation` removida do repositorio
- `OperationEnum` implementa apenas `OperationType` (nao mais `Operation`)
- `SecurityValueObjectContractTest.deveImplementarOperation` atualizado para verificar `isInstanceOf(OperationType.class)`
- Projeto compila e todos os testes passam

## Fluxo principal
1. Engenheiro altera `OperationEnum` para remover `implements Operation`
2. Engenheiro remove o arquivo `Operation.java`
3. Engenheiro atualiza `SecurityValueObjectContractTest` para usar `OperationType.class` em vez de `Operation.class`
4. Projeto compila e todos os testes passam

## Fluxos alternativos
- AF-1: Nenhum

## Fluxos de excecao
- EX-1: Nenhum

## Regras de negocio
- RN-OPERACAO-004: Remocao de interface Operation redundante

## Casos de teste
- TC-CDU089-001: OperationEnum implementa apenas OperationType
- TC-CDU089-002: Interface Operation removida
- TC-CDU089-003: Teste de contrato atualizado para OperationType
- TC-CDU089-004: Projeto compila e testes passam

## Nivel de confianca
🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-model, ia-core-security-service |
| Linked OpenSpec change | remocao-interface-operation |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
