# UC-090 - Consolidacao da Auditoria LGPD na Cadeia de Handlers

## Identificador
UC-090

## Titulo
Consolidacao da auditoria LGPD na cadeia de handlers, ContextBuilder fluente e auditoria em dois contextos

## Objetivo
Concentrar o processamento e a persistencia dos registros de conformidade LGPD (`LgpdAuditAccess`) nos handlers da cadeia de responsabilidade de auditoria (`AuditHandlerChain`), com `ContextBuilder` fluente e um builder novo por contexto. Os servicos seguros apenas montam `AuditContext` e executam a cadeia; em leituras (`find`/`findAll`) a cadeia executa duas vezes (trilha tecnica `LogOperation` com payload e conformidade LGPD sem payload). Tambem remove a porta `AuditSink`/`AuditRecord` e suas implementacoes (`JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator`, `AuditSinkConfig`).

## Rastreabilidade
- Fonte: Analise de redundancia entre a cadeia de handlers de auditoria e a porta AuditSink; redesenho do ContextBuilder
- Artefato OpenSpec: changes `consolidacao-auditoria-lgpd`, `lgpd-read-access-audit` e `ia-core-auditoria-contexto-fluente`
- Documento AUP: este arquivo
- RN vinculados: RN-AUDIT-001, RN-READ-AUDIT-EXIBICAO
- TC vinculados: TC-AUDIT-001
- ADRs relacionados: nenhum (decisao registrada nesta change)

## Atores
- Engenheiro de Software (consolida a escrita de auditoria, redesenha o builder e remove a porta redundante)
- Arquiteto (valida a remocao da API publica `AuditSink` e a mudanca do contrato de `ContextBuilder`)

## Pré-condições
- `AuditHandlerChain` com handlers concretos de `LogOperation` e `LgpdAuditSaveHandler`/`LgpdAuditReadHandler`
- `ContextBuilder` fluente com `create()`/`copy()`, `DefaultContextBuilder` e `AuditContext` sem `readScope`/`affectedIds`/`dataAffected`
- `BaseSecuredService` com `newContextBuilder()` (copia o builder configurado) e `audit(AuditContext<?>)`
- `LgpdAuditService` estendendo `AbstractBaseService` e `CrudService` com `LgpdAuditServiceConfig`
- `LgpdAuditAccessRepository`, `LgpdAuditAccessDTO` e `LgpdAuditAccessMapper` existentes

## Pós-condições
- `ContextBuilder.create()` retorna builder fluente novo; `copy()` retorna builder limpo preservando o `UserDetailsConsumer`
- Cada contexto e montado com um builder novo via `BaseSecuredService.newContextBuilder()`; nenhum servico reutiliza o builder configurado diretamente
- `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir do `AuditContext` e delegam a `LgpdAuditService.log(dto)`
- `AbstractLgpdAuditHandler.buildRecord` aplica a guarda de anotacoes LGPD (`@LgpdPersonalData`/`@LgpdLegalBasis`); sem anotacao retorna `null` e nada e gravado
- Leituras (`find`/`findAll`) executam dois contextos: tecnico (`LogOperation`, `newValue` = DTO/pagina) e LGPD (`newValue = null`, `entityType` = canonical name do DTO); o `logOperationId` do tecnico e propagado ao LGPD
- `LgpdAuditReadHandler` processa somente `READ` com `newValue == null` e grava via `LgpdReadAuditService.logRead(dto)` em transacao propria (`REQUIRES_NEW`)
- `dataAffected` do registro LGPD e `context.getEntityType()` (fallback `getSimpleName()` da classe auditavel)
- `executionContext` usa `getFunctionalityTypeName()` montado pelos servicos (fallback `CrudSecuredBaseService` no handler)
- `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig` removidos
- Nenhum `*ServiceConfig` recebe `AuditSink`
- `LgpdAuditService.logOperation(...)` removido
- Chaves do mapa de detalhes do usuário centralizadas em `UserDetailsKeys` (sem dependência de `LogOperationService` em `AuditContext`/`DefaultContextBuilder`)
- ROPA exposto como `RopaReportDTO`; `findByLogOperationId` e as sobrescritas CRUD não usadas removidos
- `LogOperationService` expõe apenas `log(LogOperationDTO)` e `logRead(LogOperationDTO)`; pipeline legado de listeners e APIs com `AuditContext` removidos
- Projeto compila (`mvn -DskipTests compile`) e os testes do pacote `lgpd` passam

## Fluxo principal
1. Servico de CRUD seguro executa save/update/delete e monta o `AuditContext` com um builder novo obtido de `newContextBuilder()`, informando `oldValue`/`newValue`, `entityType` (canonical name do DTO), `entityId`, operacao e `executionContext = getFunctionalityTypeName()`
2. `AuditHandlerChain` executa o handler de `LogOperation` da operacao, que grava a trilha tecnica generica e seta `logOperationId`
3. `LgpdAuditSaveHandler.handle(context)` executa o registro LGPD para operacoes diferentes de `READ`
4. `AbstractLgpdAuditHandler.buildRecord(context)` resolve a classe auditavel via `AuditContext.resolveAuditClass()` e aplica a guarda de anotacoes `@LgpdPersonalData`/`@LgpdLegalBasis`
5. Sem anotacao: retorna `null`, nada e gravado e o contexto permanece nao marcado
6. Com anotacao: resolve `legalBasis` (contexto ou inferida da anotacao, default `LEGITIMATE_INTEREST`), `dataAffected = context.getEntityType()` (fallback `getSimpleName()` da classe auditavel), `executionContext = context.getExecutionContext()` (fallback `CrudSecuredBaseService`), `userId` (`context.getUserCode()` ou mapa de detalhes) e timestamp
7. O handler monta `LgpdAuditAccessDTO` preservando `logOperationId` e chama `LgpdAuditService.log(dto)`
8. `save(dto)` valida, mapeia para `LgpdAuditAccess`, persiste e retorna o DTO salvo na mesma transacao
9. O handler marca o contexto (`personalDataProcessing` e `markLgpdProcessed`)

## Fluxo de auditoria de leitura (READ)

1. `FindSecuredBaseService.find(id)` ou `ListSecuredBaseService.findAll(request)` executa a autorizacao e a consulta em transacao somente leitura
2. O servico resolve o DTO auditavel: no item, a classe do DTO retornado; na listagem, o primeiro item nao nulo ou, em pagina vazia, o argumento generico `D` do servico (`resolveAuditDtoClass(page)`, com fallback para a classe da pagina)
3. O servico monta o **contexto tecnico** com um builder novo (`newContextBuilder()`): `newValue = dto` (find) ou `newValue = page` (findAll), `entityType` = canonical name do DTO, `entityId = id` (find), `operation = READ`, `executionContext = getFunctionalityTypeName()`, e executa a cadeia
4. `LogOperationReadHandler`/`LogOperationListHandler` gravam `LogOperation` com `operation=READ` e payload somente quando `newValue != null`; apos gravar, o `logOperationId` fica no contexto tecnico
5. `LgpdAuditReadHandler` nao processa o contexto tecnico porque recomenda `newValue == null`
6. O servico monta o **contexto LGPD** com outro builder novo: `oldValue = null`, `newValue = null`, mesmo `entityType`, mesmo `entityId`/operacao/executionContext, e propaga `logOperationId` do contexto tecnico
7. Os handlers de `LogOperation` retornam sem gravar (sem payload); `LgpdAuditReadHandler` processa `READ` com `newValue == null`, chama `buildRecord` (com a guarda de anotacoes) e delega ao `LgpdReadAuditService.logRead(dto)`, anotado com `@Transactional(propagation = REQUIRES_NEW, readOnly = false)`, que grava fora da transacao somente leitura da consulta
8. O resultado da leitura (item ou pagina) e retornado inalterado; qualquer excecao na executacao da cadeia e capturada por `BaseSecuredService.audit` (log de erro) e nao interrompe a leitura

## Fluxos alternativos
- AF-1: `legalBasis` ja informada no contexto e usada sem inferencia
- AF-2: `dataAffected` usa o `entityType` do contexto; quando vazio, usa o simple name da classe auditavel
- AF-3: `executionContext` vem de `getFunctionalityTypeName()` montado pelo servico; quando vazio no contexto, o handler usa `CrudSecuredBaseService`
- AF-4: `userId` resolvido por `context.getUserCode()`; quando vazio, pelo mapa de detalhes (`USER_CODE_PARAMETER`)
- AF-5: leitura de DTO nao anotado - o contexto tecnico grava `LogOperation`; o contexto LGPD executa a cadeia mas `buildRecord` retorna `null` e nenhum `LgpdAuditAccess` e gerado
- AF-6: `find` sem resultado (item inexistente) - nenhum contexto de auditoria e executado
- AF-7: `findAll` com pagina nula - nenhum contexto de auditoria e executado; pagina vazia executa os dois contextos e resolve o DTO pelo tipo generico do servico
- AF-8: falha na execucao da cadeia de auditoria (ex.: persistencia do log) - `BaseSecuredService.audit` registra o erro em log e a leitura prossegue (failure-mode LOG)
- AF-9: leitura chamada dentro de outra leitura - cada servico executa seus dois contextos, sem deduplicacao nem escopo de profundidade

## Fluxos de exceção
- EX-1: valor do contexto sem anotacao LGPD - nenhuma escrita, retorno `null`
- EX-2: `AuditContext` nulo em `AbstractLgpdAuditHandler.handle` - `IllegalArgumentException`; em `BaseSecuredService.audit` e ignorado
- EX-3: falha na persistencia em operacao de escrita - a excecao propaga e a transacao (entidade + logs) e desfeita (rollback conjunto)
- EX-4: `entityType` de leitura nao resolvivel em classe - `resolveAuditClass()` retorna `null` (WARN uma vez), nenhum registro LGPD e gerado
- EX-5: falha na auditoria de leitura - capturada por `BaseSecuredService.audit`, registrada em log; a leitura retorna o resultado normalmente

## Regras de negócio
- RN-AUDIT-001: Consolidacao da escrita de auditoria LGPD na cadeia de handlers
- RN-READ-AUDIT-EXIBICAO: Exibicao de operacoes de leitura na pagina de auditoria do usuario

## Casos de teste
- TC-AUDIT-001: Consolidacao da auditoria LGPD na cadeia de handlers

## Nivel de confiança
🟢 CONFIRMED (baseado no codigo implementado e na compilacao do reactor)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.2 |
| Modulo | ia-core-security-service, ia-core-security-service-model, ia-core-communication-service, ia-core-quartz-service, ia-core-flyway-service |
| Linked OpenSpec change | consolidacao-auditoria-lgpd; lgpd-read-access-audit; ia-core-auditoria-contexto-fluente |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
