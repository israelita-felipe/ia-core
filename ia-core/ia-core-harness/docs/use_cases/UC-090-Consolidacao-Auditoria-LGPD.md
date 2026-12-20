# UC-090 - Consolidacao da Auditoria LGPD na Cadeia de Handlers

## Identificador
UC-090

## Titulo
Consolidacao da auditoria LGPD na cadeia de handlers e remocao de AuditSink/AuditRecord

## Objetivo
Concentrar o processamento e a persistencia dos registros de conformidade LGPD (`LgpdAuditAccess`) no `LgpdAuditService`, delegado pelo `LgpdAuditHandler` dentro da cadeia de responsabilidade de auditoria (`AuditHandlerChain`), e remover a porta `AuditSink`/`AuditRecord` e suas implementacoes (`JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator`, `AuditSinkConfig`) por se tornarem redundantes.

## Rastreabilidade
- Fonte: Analise de redundancia entre a cadeia de handlers de auditoria e a porta AuditSink
- Artefato OpenSpec: change `consolidacao-auditoria-lgpd`
- Documento AUP: este arquivo
- RN vinculados: RN-AUDIT-001
- TC vinculados: TC-AUDIT-001
- ADRs relacionados: nenhum (decisao registrada nesta change)

## Atores
- Engenheiro de Software (consolida a escrita de auditoria e remove a porta redundante)
- Arquiteto (valida a remocao da API publica `AuditSink`)

## Pré-condições
- `AuditHandlerChain` com `LogOperationHandler` e `LgpdAuditHandler` implementando `AuditHandler`
- `AuditContext` com `oldValue`/`newValue`, `logOperationId` e metadados da operacao
- `LgpdAuditService` estendendo `AbstractBaseService` e `CrudService` com `LgpdAuditServiceConfig`
- `LgpdAuditAccessRepository`, `LgpdAuditAccessDTO` e `LgpdAuditAccessMapper` existentes

## Pós-condições
- `LgpdAuditHandler` injeta `LgpdAuditService` (nao mais `LgpdAuditAccessRepository`) e apenas delega
- `LgpdAuditService.log(AuditContext)` detecta anotacoes LGPD, monta `LgpdAuditAccessDTO` e persiste via `save(dto)`
- `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig` removidos
- Nenhum `*ServiceConfig` recebe `AuditSink`
- `LgpdAuditService.logOperation(...)` removido
- Chaves do mapa de detalhes do usuário centralizadas em `UserDetailsKeys` (sem dependência de `LogOperationService` em `AuditContext`/`DefaultContextBuilder`)
- ROPA exposto como `RopaReportDTO`; `findByLogOperationId` e as sobrescritas CRUD não usadas removidos
- `LogOperationService` expõe apenas `log(AuditContext)` (e `toJson`/`log(LogOperationDTO, BaseEntityDTO)` internos); pipeline legado de listeners removido
- Projeto compila (`mvn -DskipTests compile`) e os testes do pacote `lgpd` passam

## Fluxo principal
1. Servico de CRUD seguro executa save/update/delete e monta o `AuditContext` (oldValue/newValue, operacao, usuario, logOperationId)
2. `AuditHandlerChain` executa `LogOperationHandler`, que grava a trilha tecnica generica e seta `logOperationId`
3. `LgpdAuditHandler.handle(context)` delega para `LgpdAuditService.log(context)`
4. `LgpdAuditService` seleciona `newValue` (ou `oldValue` em exclusao) e verifica anotacoes `@LgpdPersonalData`/`@LgpdLegalBasis`
5. Sem anotacao: retorna `null` e nada e gravado
6. Com anotacao: resolve base legal, dados afetados, contexto de execucao, `userId`, operacao LGPD e timestamp
7. `LgpdAuditService` monta `LgpdAuditAccessDTO` com `logOperationId` e chama `save(dto)`
8. `save(dto)` valida, mapeia para `LgpdAuditAccess`, persiste e retorna o DTO salvo na mesma transacao
9. `LgpdAuditHandler` marca o contexto (`personalDataProcessing` e `markLgpdProcessed`)

## Fluxos alternativos
- AF-1: `legalBasis` ja informada no contexto e usada sem inferencia
- AF-2: `dataAffected` ja informado no contexto e usado sem inferencia
- AF-3: `executionContext` ja informado no contexto e usado sem o default `CrudSecuredBaseService`
- AF-4: `userId` ausente no contexto e resolvido pelo mapa de detalhes (`USER_CODE_PARAMETER`) ou por `userCode`
- AF-5: chamada legada `handleIfPersonalData(...)` monta um `AuditContext` e delega ao mesmo `log(context)`

## Fluxos de exceção
- EX-1: valor do contexto sem anotacao LGPD - nenhuma escrita, retorno `null`
- EX-2: `AuditContext` nulo - `IllegalArgumentException`
- EX-3: falha na persistencia - a excecao propaga e a transacao (entidade + logs) e desfeita (rollback conjunto)

## Regras de negócio
- RN-AUDIT-001: Consolidacao da escrita de auditoria LGPD na cadeia de handlers

## Casos de teste
- TC-AUDIT-001: Consolidacao da auditoria LGPD na cadeia de handlers

## Nivel de confiança
🟢 CONFIRMED (baseado no codigo implementado e na compilacao do reactor)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-service, ia-core-communication-service, ia-core-quartz-service, ia-core-flyway-service |
| Linked OpenSpec change | consolidacao-auditoria-lgpd |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
