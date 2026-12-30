# Proposal: Refatoração de LogOperationService

## Why

Antes do commit `88852f06`, `LogOperationService` tinha 241 linhas e conhecia `AuditContext`, `Gson` de máscara LGPD e mapeamento de operações (`log(AuditContext)` e `logRead(AuditContext)` com ~54 e ~49 linhas). Esse acoplamento concentrava em um único service a construção do DTO, a serialização sensível e a persistência, dificultando a evolução dos handlers por tipo de operação.

## What Changes

- **BREAKING**: `LogOperationService` expõe apenas `log(LogOperationDTO)` e `logRead(LogOperationDTO)`, removendo `log(AuditContext)` e `logRead(AuditContext)`; `logRead` mantém `@TransactionalWriteIndependent`.
- **BREAKING (remoção total de legado)**: remover `LogOperationHandler`, `LgpdAuditHandler`, `handleIfPersonalData`, `LgpdAuditService.log(AuditContext)`, `LgpdAuditService.buildRecord` e `LgpdReadAuditService.logRead(AuditContext)`, sem manter classes ou métodos `@Deprecated` para compatibilidade; atualizar todos os chamadores, injeções em `*ServiceConfig`, testes, Javadoc e documentação AIUP.
- Adicionar `AbstractLogOperationHandler` como classe base dos handlers de `LogOperation`, centralizando `buildLogOperation`, serialização com máscara LGPD (`MASKING_GSON`), `mapOperationType` e persistência.
- Migrar `LogOperationSaveHandler`, `LogOperationDeleteHandler`, `LogOperationReadHandler` e `LogOperationListHandler` para construir `LogOperationDTO` a partir de `AuditContext` e delegar ao service; **remover `LogOperationHandler`** integralmente (sem `@Deprecated`).
- Adicionar `sourceIp` a `LogOperationDTO`, propagado pelos handlers a partir de `AuditContext.getSourceIp()` para exibição na view de auditoria.
- Adicionar `log(LgpdAuditAccessDTO)` a `LgpdAuditService` como único ponto de escrita, **removendo `log(AuditContext)` e `buildRecord(AuditContext)`** do service.
- **Extensão (T-050..T-059)**: aplicar o mesmo padrão a `LgpdAuditHandler` (o componente real de acesso LGPD; não existe `LgpdAccessHandler` no código) — criar `AbstractLgpdAuditHandler` com detecção de anotações, inferência de base legal, mapeamento de operação e construção de `LgpdAuditAccessDTO`; dividir em `LgpdAuditSaveHandler` e `LgpdAuditReadHandler`; limitar `LgpdAuditService` e `LgpdReadAuditService` à persistência do DTO (sem `AuditContext`), **removendo `LgpdAuditHandler`, `handleIfPersonalData` e `logRead(AuditContext)`**, mantendo `REQUIRES_NEW`, métricas e modo de falha `LOG`/`FAIL`.
- Atualizar testes unitários e de integração do pacote `lgpd` e de `LogOperationService` (586 testes de `ia-core-security-service` passando).

## Capabilities

Nenhuma mudança de capacidade observável além da propagação de `sourceIp` no registro de auditoria. Esta é uma change de refatoração interna (sem deltas de spec: `skip_specs: true` em `.openspec.yaml`), reconstruída retroativamente a partir do código já integrado em `88852f06`.

Fora de escopo: o suporte ao tema Aura incluído no mesmo commit (`ViewTheme.AURA`, `AuraThemeStrategy`), que pertence à trilha de tema da camada view.

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service-model` | `LogOperationDTO.sourceIp` |
| `ia-core-security-service` | `LogOperationService` (241 → 96 linhas), `AbstractLogOperationHandler`, 4 handlers, `LgpdAuditService`, `CoreSecurityServiceConfiguration`, testes |
| `ia-core-harness` | Rastreabilidade AIUP (UC-114, RN-LOGOP-REFACTOR-001, TC-LOGOP-REFACTOR-001) e `state.json.change_tracking` |
