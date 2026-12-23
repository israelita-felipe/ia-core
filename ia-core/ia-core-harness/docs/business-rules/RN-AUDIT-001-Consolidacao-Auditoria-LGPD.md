# RN-AUDIT-001-Consolidacao-Auditoria-LGPD

## Visao Geral
Define que toda escrita de auditoria de conformidade LGPD deve passar pela cadeia de handlers de auditoria: o `LgpdAuditHandler` apenas delega ao `LgpdAuditService`, que processa o `AuditContext` e persiste o registro via `save(LgpdAuditAccessDTO)`. A porta `AuditSink`/`AuditRecord` e suas implementacoes nao devem existir. A mesma cadeia cobre leituras (`READ`): `find`/`findAll` de DTOs anotados gravam `LgpdAuditAccess` com `operacao=READ` em transacao propria (`REQUIRES_NEW`), sem trilha tecnica `LogOperation`.

## Referencia
- **CDU**: UC-090 (Consolidacao da Auditoria LGPD na Cadeia de Handlers)
- **Service**: `ia-core-security-service`
- **Modulo**: `ia-core-security-service`, `ia-core-security-service-model`
- **Regra**: AUDIT-001

## Regra

### AUDIT-001 - Consolidacao da escrita de auditoria LGPD na cadeia de handlers
- **Nome**: Consolidacao da escrita de auditoria LGPD na cadeia de handlers
- **Descricao**: Garante que `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig` nao existam mais, e que a persistencia do registro de conformidade LGPD ocorra exclusivamente por `LgpdAuditService.log(AuditContext)` -> `save(LgpdAuditAccessDTO)`, acionada pelo `LgpdAuditHandler` na cadeia de responsabilidade.
- **Severidade**: ALTA
- **Referencia CDU**: UC-090-Consolidacao-Auditoria-LGPD

## Critérios
- `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig` nao existem no codigo
- `LgpdAuditHandler` recebe `LgpdAuditService` no construtor (e nao `LgpdAuditAccessRepository`)
- `LgpdAuditHandler.handle(AuditContext)` delega para `LgpdAuditService.log(context)` e marca o contexto quando ha registro persistido
- `LgpdAuditService.log(AuditContext)` monta `LgpdAuditAccessDTO` e chama `save(dto)` (nunca grava a entidade JPA diretamente)
- `LgpdAuditService.log(AuditContext)` preserva `logOperationId` de correlacao com a trilha tecnica
- Nenhum `*ServiceConfig` declara parametro ou campo `AuditSink`
- `LgpdAuditService.logOperation(...)` nao existe
- As chaves `USER_NAME_PARAMETER`/`USER_CODE_PARAMETER` ficam em `UserDetailsKeys`, e `AuditContext`/`DefaultContextBuilder` nao dependem de `LogOperationService`
- O ROPA e exposto como `RopaReportDTO` (com `toText()` para o formato textual anterior)
- `LgpdAuditAccessRepository.findByLogOperationId` nao existe
- `LgpdAuditService` nao sobrescreve `save`/`find`/`delete` (usa os defaults de `CrudService`)
- `LogOperationService` expoe apenas `log(AuditContext)` como ponto de escrita; `logBefore*`/`logAfter*`, `logInsert`/`logUpdate`/`logDelete`, `setUserDetails`, `setEvaluator`, `addOperationListener`, `LogOperationEnum` e constantes de parametros nao existem
- Operacoes `INSERT`/`CREATE`/`CREATED` sao mapeadas para `OperationEnum.CREATE` na trilha tecnica (nunca rotuladas como `UPDATE`)
- Projeto compila com `mvn -DskipTests compile` e os testes do pacote `lgpd` passam

### AUDIT-001 - Criterios de leitura (READ)
- **Detecta apenas DTOs anotados**: a classe auditavel e resolvida por `AuditContext.resolveAuditClass()` (`newValue`/`oldValue` ou `entityType` via `Class.forName` com cache); DTO nao anotado ou tipo desconhecido nao gera registro
- **Nao grava trilha tecnica**: `LogOperationHandler` retorna `true` para `READ` sem gravar `LogOperation`; a cadeia segue ate o `LgpdAuditHandler`
- **Transacao propria**: a gravacao do READ ocorre em `LgpdReadAuditService.logRead`, anotado `@Transactional(propagation = REQUIRES_NEW, readOnly = false)`, fora da transacao somente leitura da consulta
- **Conteudo**: `userId`, `operacao=READ`, `dataAffected` (`ids=[...] total=N` na listagem, `id=Y` no item, truncado em 2000), `legalBasis` (anotacao ou default), `executionContext` (`<Servico>#find|findAll`), `sourceIp` quando disponivel e `operationTimestamp`
- **Resultado intacto**: a auditoria nunca altera o item nem a pagina retornados
- **Modo de falha**: `LOG` (padrao) registra o erro e mantem a leitura; `FAIL` propaga e interrompe a leitura
- **Guardas**: apenas a leitura mais externa audita (`ReadAuditScope`), leitura repetida na mesma requisicao e deduplicada e os tipos da infraestrutura de auditoria sao excluidos por padrao (`excluded-types`), evitando loop audit-of-audit
- **Privacidade**: `dataAffected` contem apenas ids e contagem, nunca valores de campos do DTO
- **Configuracao**: `ia-core.lgpd.audit.read.enabled` (default `true`), `failure-mode` (`LOG`), `max-ids` (`50`) e `excluded-types`; `enabled=false` restaura o comportamento anterior

## Padrao de implementacao
Cadeia de responsabilidade: `LogOperationHandler` grava a trilha tecnica e produz o `logOperationId`; `LgpdAuditHandler` delega o tratamento de conformidade ao `LgpdAuditService`, que decide se ha dado pessoal (anotacoes `@LgpdPersonalData`/`@LgpdLegalBasis`) e persiste o `LgpdAuditAccessDTO` pelo fluxo padrao do servico. Em leituras, o `LgpdReadAuditSupport` monta o contexto READ e aplica as guardas, o `LogOperationHandler` e ignorado e o `LgpdAuditHandler` delega ao `LgpdReadAuditService`, que abre a transacao propria (`REQUIRES_NEW`) e reusa o `LgpdAuditService.log`.

## Referencias
- Classe: `com.ia.core.security.service.lgpd.LgpdAuditHandler`
- Classe: `com.ia.core.security.service.lgpd.LgpdAuditService`
- Classe: `com.ia.core.security.service.lgpd.LgpdAuditServiceConfig`
- Classe: `com.ia.core.security.service.lgpd.LgpdReadAuditService`
- Classe: `com.ia.core.security.service.lgpd.LgpdReadAuditSupport`
- Classe: `com.ia.core.security.service.lgpd.LgpdReadAuditProperties`
- Classe: `com.ia.core.security.service.lgpd.ReadAuditScope`
- Classe: `com.ia.core.security.service.lgpd.AuditContext`
- Classe: `com.ia.core.security.service.lgpd.AuditHandlerChain`
- Modelo: `com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.1 |
| Modulo | ia-core-security-service, ia-core-security-service-model |
| Linked OpenSpec change | consolidacao-auditoria-lgpd; lgpd-read-access-audit |
