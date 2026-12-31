# Proposal: Padronização de anotações transacionais no ia-core

## Why

O reactor `ia-core` já possui sete anotações transacionais personalizadas em `ia-core-service/src/main/java/com/ia/core/service/annotations/` e o `ADR-207` determina seu uso como padrão para expressar a intenção transacional por operação. Ainda assim, a exploração read-only de 2026-12-30 encontrou uso direto de `org.springframework.transaction.annotation.Transactional` em produção:

- **47 ocorrências diretas de `@Transactional`** em fontes Java:
  - **7** são meta-anotações que implementam as próprias anotações personalizadas (`TransactionalReadOnly`, `TransactionalWrite`, `TransactionalWriteIndependent`, `TransactionalReadOnlyOptional`, `TransactionalMandatory`, `TransactionalNested`, `NonTransactional`) — devem permanecer;
  - **39** estão em **14 arquivos de produção**, todos em métodos de negócio;
  - **1** está em `AbstractQuartzRepositoryIT` (transação de teste em nível de classe).
- **39 usos de produção por módulo:** `ia-core-security-service` 35 (12 arquivos: 4 JWT + 8 LGPD), `ia-core-service` 2 (`AttachmentService`) e `ia-core-flyway-service-model` 2 (`FlywayExecutionUseCase`).
- **Mapeamento das 39 ocorrências:** 13 `@Transactional(readOnly = true)` → `@TransactionalReadOnly`; 24 `@Transactional` padrão → `@TransactionalWrite`; 1 `@Transactional(propagation = REQUIRES_NEW, readOnly = false)` em `LgpdReadAuditService.logRead` → `@TransactionalWriteIndependent`; 1 `@Transactional(rollbackFor = Exception.class)` em `AttachmentService.save` sem anotação personalizada equivalente com `rollbackFor`.
- **Adoção atual das personalizadas:** 25 arquivos e 56 usos em `src/main/java` (`@TransactionalReadOnly` 27, `@TransactionalWrite` 28, `@TransactionalWriteIndependent` 1); as demais (`@TransactionalReadOnlyOptional`, `@TransactionalMandatory`, `@TransactionalNested`, `@NonTransactional`) ainda não têm usos.
- **Restrição de módulo:** `ia-core-flyway-service-model` depende de `ia-core-service-model`, e não de `ia-core-service`, onde vivem as anotações personalizadas. Inverter essa dependência violaria a separação model/serviço.

A refatoração alinha o legado ao `ADR-207`, elimina a mistura de duas formas de declarar transação e mantém a fronteira transacional explícita no serviço/implementação.

## What Changes

- **`ia-core-security-service` — LGPD (8 arquivos, 20 anotações):** substituir em `LgpdAccessService`, `LgpdAuditService`, `LgpdConsentService`, `LgpdErasureService`, `LgpdReadAuditService`, `LgpdRetentionScheduler`, `LgpdTransferService` e `RevocationPropagationService`:
  - `@Transactional(readOnly = true)` → `@TransactionalReadOnly`;
  - `@Transactional` → `@TransactionalWrite`;
  - `@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false)` em `LgpdReadAuditService.logRead` → `@TransactionalWriteIndependent`.
- **`ia-core-security-service` — JWT (4 arquivos, 15 anotações):** substituir em `JwtTokenRegistryService`, `JwtTokenRevocationService`, `JwtTokenRotationService` e `JwtTokenValidationService`:
  - `@Transactional(readOnly = true)` → `@TransactionalReadOnly`;
  - `@Transactional` → `@TransactionalWrite`.
- **`ia-core-service` — Attachment (1 arquivo, 2 anotações):** `AttachmentService.delete` e `AttachmentService.save` → `@TransactionalWrite`.
  - `ServiceException` estende `DomainException`, que estende `RuntimeException`; `AttachmentService.save` captura `IOException` e lança `ServiceException`, e não declara exceções verificadas. Assim `rollbackFor = Exception.class` não acrescenta rollback observável para exceções que possam escapar, e a equivalência fica registrada no design.
- **`ia-core-flyway-service-model` / `ia-core-flyway-service`:** remover `@Transactional` de `FlywayExecutionUseCase.migrate()`/`clean()` e aplicar `@TransactionalWrite` nos overrides `migrate()`/`clean()` de `AbstractFlywayExecutionService` (o módulo `ia-core-flyway-service` já depende de `ia-core-service`). Isso evita inverter dependência de módulo e torna o limite transacional efetivo na implementação, coerente com a camada de serviço.
- **Limpeza de imports:** remover `org.springframework.transaction.annotation.Transactional` e imports de `Propagation` que ficarem órfãos nos arquivos convertidos.
- **Exclusões explícitas:**
  - as 7 definições de anotações personalizadas, que precisam manter `@Transactional` como meta-anotação;
  - `AbstractQuartzRepositoryIT` (transação de teste em nível de classe; anotações personalizadas são `@Target(METHOD)`);
  - `TransactionalWriteTestCore` (importa `@Transactional` para inspecionar a meta-anotação de `TransactionalWrite`);
  - arquivos `.disabled`, READMEs, skills e docs que citam `@Transactional` genericamente;
  - `@TransactionalEventListener` em `TokenIssuedEventListener`, que é anotação de evento pós-commit e não fronteira transacional de serviço.
- **Coordenação:** o change é `HARD` (transações em segurança/JWT/LGPD e referência a ADR) e exige aprovação humana explícita antes de qualquer edição Java; arquivos das changes ativas `refactor-token-management-controller`, `fix-corrupted-unicode-characters` e `reduce-boilerplate-with-lombok` devem ser verificados/coordenados antes dos lotes.

## Capabilities

### New Capabilities
- (none)

### Modified Capabilities
- (none — refatoração interna de padronização de anotações, sem alteração de requisito funcional ou contrato externo; `skip_specs: true`)

Rastreabilidade canônica: `docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md`, `docs/business-rules/RN-TX-001.md`, `docs/test_cases/TC-TX-001.md`; `ADR-207`, `UC-021`, `RN-AnotacoesTransacionais`.

## Inventário resumido

| Grupo | Arquivos | Ocorrências diretas | Mapeamento |
|-------|---------:|--------------------:|------------|
| Meta-anotações (definições) | 7 | 7 | manter `@Transactional` como implementação |
| LGPD (`ia-core-security-service`) | 8 | 20 | 10 → `@TransactionalReadOnly`; 9 → `@TransactionalWrite`; 1 → `@TransactionalWriteIndependent` |
| JWT (`ia-core-security-service`) | 4 | 15 | 3 → `@TransactionalReadOnly`; 12 → `@TransactionalWrite` |
| `AttachmentService` (`ia-core-service`) | 1 | 2 | 2 → `@TransactionalWrite` |
| `FlywayExecutionUseCase` (`ia-core-flyway-service-model`) | 1 | 2 | remover da interface; aplicar `@TransactionalWrite` em `AbstractFlywayExecutionService` (`ia-core-flyway-service`) |
| Teste (`AbstractQuartzRepositoryIT`) | 1 | 1 | excluído (transação de teste de classe) |
| **Total bruto** | **15 / 7/1** | **47** | **39 convertidas em produção, 7 meta + 1 teste preservados** |

## Nota de equivalência semântica

- `@Transactional` → `@TransactionalWrite` e `@Transactional(REQUIRES_NEW)` → `@TransactionalWriteIndependent` adotam o `timeout = 30` já definido nas anotações personalizadas (`TransactionalWrite`/`TransactionalWriteIndependent`); o `@Transactional` direto usava timeout padrão `-1`. Essa padronização é intencional e alinhada ao `ADR-207`/`CDU021`/`RN-AnotacoesTransacionais`, que documentam 30s para escrita; deve ser validada nos testes.
- `@Transactional(readOnly = true)` → `@TransactionalReadOnly` mantém `readOnly = true`, `propagation = REQUIRED`, `isolation = DEFAULT`, sem timeout em ambos os casos.
- Nenhuma anotação personalizada nova será criada nesta change; não há anotação personalizada com `rollbackFor`, e a justificativa de equivalência para `AttachmentService.save` está no design.

## Impact

- Código afetado: 14 arquivos de produção convertidos + 1 interface Flyway + 1 implementação Flyway; nenhum contrato REST, assinatura pública, entidade JPA ou configuração de build.
- Build/dependências: nenhuma dependência nova; `ia-core-flyway-service-model` não passa a depender de `ia-core-service`.
- Harness: novos artefatos AIUP `UC-119`, `RN-TX-001`, `TC-TX-001`, change OpenSpec e registros em `state.json`.
- Riscos: diferença de timeout (30s) nas transações de escrita; possível efeito de proxy/rollback em `AttachmentService`; `FlywayExecutionUseCase.migrate/clean` passam a ter anotação na implementação; conflitos com changes ativas em JWT/Lombok/caracteres.
- Mitigação: lotes pequenos por módulo, manutenção de assinaturas, testes de módulo e do reactor, auditoria estática final das exceções justificadas.
- Blast radius esperado: `HARD` (transações/segurança/JWT/LGPD e ADR-207), com aprovação humana explícita pendente em `state.json.change_tracking.standardize-transaction-annotations.blast_radius_gates`.
