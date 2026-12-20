# Design: Consolidação da Auditoria LGPD na Cadeia de Handlers

## Contexto

A change `lgpd-logoperation-integration`/`reconciliacao-lgpd-logoperation` criou dois caminhos de escrita de auditoria LGPD:

1. **Cadeia de handlers** (`AuditHandlerChain`) para o CRUD seguro, com `LogOperationHandler` gravando a trilha técnica e produzindo `logOperationId`, seguido de `LgpdAuditHandler` gravando o registro de conformidade correlacionado.
2. **Porta `AuditSink`** (`JdbcLogOperationAuditSink` + decorator `LgpdAuditSinkDecorator`) para escritas avulsas do `LgpdAuditService.logOperation(...)`.

A porta foi propagada por construtor a todos os serviços seguros (`AbstractSecuredBaseServiceConfig`), mas nenhum serviço a consome além do próprio `LgpdAuditService`. O método avulso não tem chamadores e não correla com a trilha técnica.

## Decisões

### D-01: O `LgpdAuditService` é o único ponto de processamento LGPD da cadeia

`LgpdAuditHandler` injeta `LgpdAuditService` e delega `handle(AuditContext)`; o serviço é quem:

- seleciona `newValue` (ou `oldValue` em exclusão);
- detecta `@LgpdPersonalData`/`@LgpdLegalBasis`;
- resolve base legal, dados afetados, contexto de execução, `userId`, operação LGPD e timestamp;
- monta `LgpdAuditAccessDTO` com o `logOperationId` de correlação;
- persiste via `save(dto)` (validação + mapper + repositório + pós-processamento do serviço).

### D-02: Persistir por `save(dto)`, não pela entidade JPA

O fluxo padrão do serviço (`SaveBaseService.save`) garante validação pelos `IServiceValidator` configurados, conversão pelo `LgpdAuditAccessMapper`, persistência pelo `LgpdAuditAccessRepository` e publicação de eventos quando houver `ApplicationEventPublisher`. O retorno é o `LgpdAuditAccessDTO` salvo.

### D-03: Remover a porta `AuditSink` em vez de mantê-la como API legada

Sem o `logOperation(...)`, a porta não tem consumidor no framework. Mantê-la apenas propagaria uma dependência morta por todos os `*ServiceConfig`. A remoção é um breaking change de API, aceito explicitamente nesta change (documentado no proposal).

### D-04: Preservar a semântica do contexto

O handler continua com a mesma ordem (`HIGHEST_PRECEDENCE + 1`), executa após o `LogOperationHandler` e marca `personalDataProcessing`/`lgpdProcessed` somente quando um registro é persistido. A escrita permanece na transação do CRUD seguro (rollback conjunto).

### D-05: O `LogOperationService` mantém apenas a escrita via `AuditContext`

O pipeline legado de listeners (`logBefore*`/`logAfter*`, `logInsert`/`logUpdate`/`logDelete`, `setUserDetails`, `setEvaluator`, `addOperationListener`, `LogOperationEnum` e as constantes de parâmetros) foi removido: seus únicos chamadores eram os próprios métodos legados, já substituídos pela cadeia de handlers. Permanecem `log(AuditContext)`, `toJson(Serializable)` e `log(LogOperationDTO, BaseEntityDTO)` (este último usado por `log(AuditContext)`).

## Alternativas rejeitadas

- **Manter `AuditSink` como fachada fina sobre a cadeia**: adicionaria indireção sem ganho; a cadeia já é o ponto de extensão.
- **Reimplementar `logOperation(...)` sobre o `AuditHandlerChain`**: criaria ciclo (`LgpdAuditService` → `AuditHandlerChain` → `LgpdAuditHandler` → `LgpdAuditService`).
- **Manter `handleIfPersonalData(...)` gravando direto no repositório**: duplicaria a lógica; o método legado agora monta `AuditContext` e delega ao serviço.

## Riscos e mitigação

| Risco | Mitigação |
|-------|-----------|
| Breaking change para consumidores externos de `AuditSink`/`getAuditSink()` | Documentado no proposal; sem consumidores no workspace |
| Regressão na gravação LGPD do CRUD seguro | Cenários do TC-AUDIT-001 cobrem correlação, ausência de anotação, base legal, userId e rollback |
| Testes do pacote `lgpd` desatualizados | Reconciliados nas tasks T-006/T-009; `test-compile` do reactor e testes do pacote `lgpd` verdes |
