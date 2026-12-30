# Proposal: Remoção de LgpdReadAuditSupport

## Why

`LgpdReadAuditSupport` (`com.ia.core.security.service.lgpd`) é um `@Component` do módulo `ia-core-security-service` que monta o `AuditContext` de leitura (READ) e executa a cadeia de auditoria LGPD. O problema: ele resolve o IP de origem via `RequestContextHolder`/`ServletRequestAttributes` (tecnologia REST/servlet) diretamente dentro do módulo service, violando a separação de camadas — o `ia-core-*-service` não deve conhecer tecnologia REST. Além disso, o `AuditContext` (construído por `ContextBuilder`) já é suficiente para carregar todo o contexto de auditoria de leitura, tornando a classe separada redundante.

## What Changes

- **Remover integralmente** `LgpdReadAuditSupport`, `LgpdReadAuditProperties` e `LgpdReadAuditConfiguration` do pacote `com.ia.core.security.service.lgpd` (sem retenção de `@Deprecated`).
- **Mover a lógica de montagem do contexto READ e execução da chain** para os hooks de leitura em `FindSecuredBaseService.find()` e `ListSecuredBaseService.findAll()`, usando `ContextBuilder` (interface já existente) + `ReadAuditScope` (já existente) diretamente, sem a classe intermediária.
- **Remover o campo `lgpdReadAuditSupport`** de `AbstractSecuredBaseService` e o método default `getLgpdReadAuditSupport()` de `BaseSecuredService`.
- **Remover a resolução de IP via `RequestContextHolder`** do módulo service. O `sourceIp` passa a ser preenchido pelo `ContextBuilder` (interface já aceita `sourceIp` como parâmetro); a resolução via `RequestContextHolder` fica a cargo de uma implementação de `ContextBuilder` no módulo rest (fora do escopo desta change, que se limita a remover a dependência do service).
- **Atualizar testes**: remover `LgpdReadAuditSupportTest`; atualizar `LgpdReadAuditIntegrationTest` e `SecuredBaseServiceReadAuditTest` para não depender de `LgpdReadAuditSupport`.
- **Atualizar docs AIUP** (UC-090, RN-AUDIT-001, TC-AUDIT-001) removendo menções a `LgpdReadAuditSupport` e descrevendo apenas a arquitetura resultante (`AuditContext` + `ContextBuilder` + `ReadAuditScope`).

## Capabilities

Nenhuma mudança de capacidade observável. A auditoria de leitura continua sendo gravada por `LgpdAuditReadHandler` → `LgpdReadAuditService.logRead(dto)` em transação própria (`REQUIRES_NEW`), com guardas de profundidade, deduplicação e exclusão de tipos de infraestrutura preservadas via `ReadAuditScope` e `AbstractLgpdAuditHandler`.

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service` | Remoção de `LgpdReadAuditSupport`, `LgpdReadAuditProperties`, `LgpdReadAuditConfiguration`; alteração de `FindSecuredBaseService`, `ListSecuredBaseService`, `AbstractSecuredBaseService`, `BaseSecuredService`; atualização de testes |
| `ia-core-harness` | Nova change OpenSpec, rastreabilidade AIUP, `state.json.change_tracking` |

## Blast Radius

HARD: remove classe pública `@Component`, altera interfaces públicas (`BaseSecuredService.getLgpdReadAuditSupport`), modifica `state.json` e afeta múltiplos chamadores de serviço seguro.
