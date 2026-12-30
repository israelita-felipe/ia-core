# RN-AUDIT-001-Consolidacao-Auditoria-LGPD

## Visao Geral
Define que toda escrita de auditoria de conformidade LGPD deve passar pela cadeia de handlers de auditoria: `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir do `AuditContext` e `LgpdAuditService.log(dto)` persiste via `save(LgpdAuditAccessDTO)`. A porta `AuditSink`/`AuditRecord` e suas implementacoes nao devem existir. Os servicos seguros apenas montam `AuditContext` com `ContextBuilder` fluente (builder novo por contexto) e executam a cadeia; em leituras (`READ`), a cadeia executa duas vezes: um contexto tecnico `LogOperation` com payload e um contexto LGPD sem payload.

## Referencia
- **CDU**: UC-090 (Consolidacao da Auditoria LGPD na Cadeia de Handlers)
- **Service**: `ia-core-security-service`
- **Modulo**: `ia-core-security-service`, `ia-core-security-service-model`
- **Regra**: AUDIT-001

## Regra

### AUDIT-001 - Consolidacao da escrita de auditoria LGPD na cadeia de handlers
- **Nome**: Consolidacao da escrita de auditoria LGPD na cadeia de handlers
- **Descricao**: Garante que `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig` nao existam mais, e que a persistencia do registro de conformidade LGPD ocorra exclusivamente por `LgpdAuditService.log(LgpdAuditAccessDTO)` -> `save(LgpdAuditAccessDTO)`, acionada por `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` na cadeia de responsabilidade.
- **Severidade**: ALTA
- **Referencia CDU**: UC-090-Consolidacao-Auditoria-LGPD

## Critérios
- `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig` nao existem no codigo
- `AbstractLgpdAuditHandler` recebe `LgpdAuditService` no construtor (e nao `LgpdAuditAccessRepository`)
- `AbstractLgpdAuditHandler.handle(AuditContext)` delega a `buildRecord` e ao `persist`, marca o contexto quando ha registro persistido
- `AbstractLgpdAuditHandler.buildRecord` aplica a guarda de anotacoes LGPD (`@LgpdPersonalData`/`@LgpdLegalBasis`): sem anotacao retorna `null` e nada e gravado
- `AbstractLgpdAuditHandler.buildRecord` define `dataAffected = context.getEntityType()` (fallback `getSimpleName()` da classe auditavel) e preserva `logOperationId` de correlacao com a trilha tecnica
- `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` montam `LgpdAuditAccessDTO` e `LgpdAuditService.log(dto)` chama `save(dto)` (nunca grava a entidade JPA diretamente)
- `ContextBuilder` e uma interface fluente generica `<D extends Serializable>` com fabrica `create()`, `copy()` e metodos encadeaveis (`oldValue`, `newValue`, `entityType`, `entityId`, `operation`, `legalBasis`, `executionContext`, `sourceIp`, `build`); nao existem `newContext`, `resolveUserName`, `resolveUserCode`, `readScope`, `affectedIds` nem `dataAffected`
- `DefaultContextBuilder.build()` apenas preenche o `AuditContext` e resolve usuario exclusivamente via `UserDetailsConsumer`; nao aplica guardas de dominio, exclusoes ou deduplicacao
- `DefaultContextBuilder.copy()` devolve builder novo e limpo preservando o `UserDetailsConsumer`; cada contexto usa um builder novo obtido de `BaseSecuredService.newContextBuilder()` (ou `ContextBuilder.create()` quando nao ha builder configurado)
- `AuditContext` nao possui `readScope`, `affectedIds` nem `dataAffected`
- Nenhum `*ServiceConfig` declara parametro ou campo `AuditSink`
- `LgpdAuditService.logOperation(...)` nao existe
- As chaves `USER_NAME_PARAMETER`/`USER_CODE_PARAMETER` ficam em `UserDetailsKeys`, e `AuditContext`/`DefaultContextBuilder` nao dependem de `LogOperationService`
- O ROPA e exposto como `RopaReportDTO` (com `toText()` para o formato textual anterior)
- `LgpdAuditAccessRepository.findByLogOperationId` nao existe
- `LgpdAuditService` nao sobrescreve `save`/`find`/`delete` (usa os defaults de `CrudService`)
- `LogOperationService` expoe apenas `log(LogOperationDTO)` e `logRead(LogOperationDTO)` como pontos de escrita; `logBefore*`/`logAfter*`, `logInsert`/`logUpdate`/`logDelete`, `setUserDetails`, `setEvaluator`, `addOperationListener`, `LogOperationEnum` e constantes de parametros nao existem
- Operacoes `INSERT`/`CREATE`/`CREATED` sao mapeadas para `OperationEnum.CREATE` na trilha tecnica (nunca rotuladas como `UPDATE`)
- Servicos seguros nao contem guarda de anotacao LGPD, escopo de leitura, formatacao de ids/tipos afetados nem deduplicacao
- Projeto compila com `mvn -DskipTests compile` e os testes do pacote `lgpd` passam

### AUDIT-001 - Criterios de leitura (READ)
- **Dois contextos**: `find`/`findAll` executam a cadeia duas vezes com builders novos: (1) contexto tecnico `LogOperation` com `newValue = dto/pagina`, `entityType` = canonical name do DTO, operacao `READ` e `executionContext = getFunctionalityTypeName()`; (2) contexto LGPD com `newValue = null`, `oldValue = null`, mesmo `entityType`, operacao `READ` e `logOperationId` propagado do contexto tecnico
- **Trilha tecnica de READ**: `LogOperationReadHandler`/`LogOperationListHandler` gravam `READ` via `logRead(dto)` somente quando ha payload (`newValue != null`) e o tipo resolvido e compativel; sem payload retornam sem gravar e a cadeia continua
- **Handler LGPD**: `LgpdAuditReadHandler` processa apenas `READ` com `newValue == null` e delega ao `LgpdReadAuditService.logRead(dto)`, anotado com `@Transactional(propagation = REQUIRES_NEW, readOnly = false)`, fora da transacao somente leitura da consulta
- **Detecta apenas DTOs anotados**: a classe auditavel e resolvida por `AuditContext.resolveAuditClass()` (`newValue`/`oldValue` ou `entityType` via `Class.forName` com cache) e a guarda de anotacoes fica em `AbstractLgpdAuditHandler.buildRecord`; DTO nao anotado ou tipo desconhecido nao gera registro LGPD
- **Conteudo**: `userId` (`context.getUserCode()` ou codigo do mapa de detalhes), `operacao=READ`, `dataAffected = context.getEntityType()` (canonical name do DTO retornado ou, em pagina vazia, do tipo generico do servico; fallback `getSimpleName()`), `legalBasis` (contexto ou inferida da anotacao, default `LEGITIMATE_INTEREST`), `executionContext` (valor do contexto; fallback `CrudSecuredBaseService`) e `operationTimestamp`
- **Listagem vazia**: o servico resolve o DTO pelo primeiro item ou pelo argumento generico do servico (`resolveAuditDtoClass(page)`), usando o canonical name tambem quando a pagina esta vazia
- **Resultado intacto**: a auditoria nunca altera o item nem a pagina retornados
- **Modo de falha**: `BaseSecuredService.audit(context)` captura `RuntimeException`, registra log de erro e permite que a leitura/escrita prossiga
- **Sem guardas de escopo**: nao existem escopo de profundidade, deduplicacao, exclusao por tipo ou configuracao de habilitacao da auditoria de leitura
- **Privacidade**: `dataAffected` contem apenas o tipo/canonical name do DTO auditado, nunca valores de campos do DTO

## Padrao de implementacao
Cadeia de responsabilidade: handlers concretos de `LogOperation` gravam a trilha tecnica e produzem o `logOperationId`; `LgpdAuditSaveHandler` processa escritas (`!isRead`) e `LgpdAuditReadHandler` processa leituras (`READ` com `newValue == null`); ambos chamam `AbstractLgpdAuditHandler.buildRecord` (guarda de anotacoes, base legal, `dataAffected`, `executionContext`, `userId`, `logOperationId`) e delegam a `LgpdAuditService.log(dto)`. Em leituras, `FindSecuredBaseService`/`ListSecuredBaseService` montam dois `AuditContext` via `newContextBuilder()` e executam a cadeia: o contexto tecnico grava o payload lido e o contexto LGPD grava o registro de conformidade em transacao propria (`REQUIRES_NEW`).

## Referencias
- Classe: `com.ia.core.security.service.lgpd.ContextBuilder`, `com.ia.core.security.service.lgpd.DefaultContextBuilder`
- Classe: `com.ia.core.security.service.lgpd.AbstractLgpdAuditHandler`, `LgpdAuditSaveHandler`, `LgpdAuditReadHandler`
- Classe: `com.ia.core.security.service.lgpd.LgpdAuditService`
- Classe: `com.ia.core.security.service.lgpd.LgpdAuditServiceConfig`
- Classe: `com.ia.core.security.service.lgpd.LgpdReadAuditService`
- Classe: `com.ia.core.security.service.lgpd.AuditContext`
- Classe: `com.ia.core.security.service.lgpd.AuditHandlerChain`
- Classe: `com.ia.core.security.service.BaseSecuredService`, `FindSecuredBaseService`, `ListSecuredBaseService`
- Modelo: `com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.2 |
| Modulo | ia-core-security-service, ia-core-security-service-model |
| Linked OpenSpec change | consolidacao-auditoria-lgpd; lgpd-read-access-audit; ia-core-auditoria-contexto-fluente |
