# Proposal: Consolidação da Auditoria LGPD na Cadeia de Handlers

## Why

A auditoria LGPD tem dois caminhos de escrita concorrentes:

- a **cadeia de handlers** (`AuditHandlerChain`: `LogOperationHandler` → `LgpdAuditHandler`), usada pelo CRUD seguro e que correlaciona a trilha técnica genérica (`LogOperation`) com o registro de conformidade (`LgpdAuditAccess`) pelo `logOperationId`;
- a **porta `AuditSink`/`AuditRecord`** (`JdbcLogOperationAuditSink` + `LgpdAuditSinkDecorator`), usada apenas por `LgpdAuditService.logOperation(...)`, um ponto de entrada avulso sem chamadores no workspace e sem correlação com a trilha técnica.

Com a cadeia de handlers consolidada, a porta `AuditSink` passou a ser redundante: os serviços seguros a recebem por construtor sem nunca a usar, e o caminho avulso duplica a lógica de gravação. A duplicidade amplia a superfície de manutenção e permite escritas LGPD inconsistentes (sem `logOperationId`).

## What Changes

- **`LgpdAuditService`**: novo `log(AuditContext)` que detecta anotações `@LgpdPersonalData`/`@LgpdLegalBasis`, monta `LgpdAuditAccessDTO` e persiste via `save(dto)` (fluxo padrão do serviço), preservando a correlação `logOperationId`; remoção de `logOperation(...)` e `resolveUserName()`.
- **`LgpdAuditHandler`**: passa a injetar `LgpdAuditService` (em vez de `LgpdAuditAccessRepository`) e apenas delega `handle(...)` ao serviço, marcando o contexto quando há registro persistido; `handleIfPersonalData(...)` legado também delega.
- **Remoção da porta e implementações**: `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator`, `AuditSinkConfig` e o teste `LgpdAuditSinkDecoratorTest`.
- **Desligamento da porta dos configs**: `AbstractSecuredBaseService(Config)`, `CrudSecuredBaseService(Config)`, `DefaultCrudSecuredBaseServiceConfig`, `LgpdAuditServiceConfig` e os `*ServiceConfig` de security, communication, quartz e flyway.
- **`LogOperationService`**: removido o pipeline legado de listeners (`logBeforeSave/logAfterSave/logBeforeDelete/logAfterDelete`, `logInsert/logUpdate/logDelete`, `setUserDetails`, `setEvaluator`, `addOperationListener`, `LogOperationEnum` e constantes de parâmetros); permanece apenas `log(AuditContext)` como ponto de escrita.
- **Testes ajustados**: `MensagemServiceConfigTest` deixa de mockar/asserir `AuditSink`; os testes do pacote `lgpd` foram reconciliados com a nova API (`AuditContext`, `LgpdAuditService` no handler e `log(AuditContext)` no `LogOperationService`).

## Impact

- **API pública removida**: `AuditSink`, `AuditRecord`, `AbstractSecuredBaseService.getAuditSink()`, `LgpdAuditService.logOperation(...)` e os parâmetros `AuditSink` dos construtores de config. Breaking change para consumidores externos do framework.
- **Comportamento preservado**: a escrita LGPD do CRUD seguro continua na mesma transação da entidade, com correlação ao log genérico e rollback conjunto.
- **Módulos afetados**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-model`, `ia-core-communication-service`, `ia-core-quartz-service`, `ia-core-flyway-service`.
- **Validação**: `./mvnw -DskipTests compile` verde no reactor completo. Os testes do pacote `lgpd` seguem em reconciliação com a refatoração de `AuditContext`/`ContextBuilder` (task pendente na change).
