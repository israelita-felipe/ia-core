# Tasks: Padronização de anotações transacionais no ia-core

Tasks atômicas derivadas da análise de 2026-12-30. Nenhum código-fonte Java foi alterado nesta fase de planejamento; a implementação só começa após aprovação humana explícita do blast radius `HARD` registrado em `state.json`.

## Fase 0 — Aprovação, baseline e coordenação

- [ ] T-001 Confirmar aprovação humana explícita do blast radius `HARD` em `state.json.change_tracking.standardize-transaction-annotations.blast_radius_gates.approval`, com `approved=true`, e registrar a decisão antes de qualquer alteração em arquivo Java [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: nenhuma
  - Critério de conclusão: aprovação explícita do usuário registrada em `state.json`; nenhuma edição Java realizada enquanto `approved=false`.
- [ ] T-002 Reproduzir e registrar o baseline (47 usos diretos de `@Transactional` = 7 meta-anotações em definições personalizadas + 39 em 14 arquivos de produção + 1 em `AbstractQuartzRepositoryIT`; 25 arquivos/56 usos das anotações personalizadas; mapeamento 13 ReadOnly, 24 Write, 1 WriteIndependent, 1 rollbackFor) e confirmar por `git status` os arquivos em andamento nas changes ativas `refactor-token-management-controller`, `fix-corrupted-unicode-characters` e `reduce-boilerplate-with-lombok`, congelando as exclusões/sobreposições [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-001
  - Critério de conclusão: baseline reproduzido em evidência e lista de exclusões/arquivos bloqueados por sobreposição confirmada sem alterar arquivos dessas changes.

## Fase 1 — Conversão por lote

- [ ] T-003 Refatorar os 8 arquivos LGPD de `ia-core-security-service` (20 anotações): `LgpdAccessService`, `LgpdAuditService`, `LgpdConsentService`, `LgpdErasureService`, `LgpdReadAuditService`, `LgpdRetentionScheduler`, `LgpdTransferService` e `RevocationPropagationService`; mapear 10 `@Transactional(readOnly = true)` para `@TransactionalReadOnly`, 9 `@Transactional` para `@TransactionalWrite` e 1 `@Transactional(REQUIRES_NEW, readOnly = false)` em `LgpdReadAuditService.logRead` para `@TransactionalWriteIndependent`; remover imports órfãos de `Transactional`/`Propagation` [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-002
  - Critério de conclusão: os 8 arquivos compilam usando apenas anotações personalizadas; `./mvnw -q -pl ia-core-security-service -am test` passa sem regressão LGPD/segurança.
- [ ] T-004 Refatorar os 4 arquivos JWT de `ia-core-security-service` (15 anotações): `JwtTokenRegistryService`, `JwtTokenRevocationService`, `JwtTokenRotationService` e `JwtTokenValidationService`; mapear 3 `@Transactional(readOnly = true)` para `@TransactionalReadOnly` e 12 `@Transactional` para `@TransactionalWrite`; remover imports órfãos e coordenar com `refactor-token-management-controller` sem editar arquivos em andamento [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-002
  - Critério de conclusão: os 4 arquivos compilam usando apenas anotações personalizadas; nenhum arquivo da change ativa JWT é sobrescrito; `./mvnw -q -pl ia-core-security-service -am test` passa sem regressão JWT/segurança.
- [ ] T-005 Refatorar `AttachmentService` em `ia-core-service`: `delete` `@Transactional` → `@TransactionalWrite` e `save` `@Transactional(rollbackFor = Exception.class)` → `@TransactionalWrite`, registrando a justificativa de equivalência de rollback (ServiceException/DomainException são `RuntimeException` e não há exceção verificada escapando); remover import de `Transactional` [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-002
  - Critério de conclusão: `AttachmentService` usa `@TransactionalWrite` nos dois métodos; `./mvnw -q -pl ia-core-service -am test` passa sem regressão de Attachment; se surgir exceção verificada não prevista, a task para e a anotação personalizada é reavaliada antes de prosseguir.
- [ ] T-006 Mover as 2 anotações transacionais do Flyway: remover `@Transactional` e o import de `org.springframework.transaction.annotation.Transactional` de `FlywayExecutionUseCase` (`ia-core-flyway-service-model`) em `migrate()`/`clean()`, e adicionar `@TransactionalWrite` nesses overrides em `AbstractFlywayExecutionService` (`ia-core-flyway-service`); não adicionar dependência de `ia-core-service` ao módulo model [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-002
  - Critério de conclusão: `FlywayExecutionUseCase` sem `Transactional`; `AbstractFlywayExecutionService.migrate/clean` com `@TransactionalWrite`; `ia-core-flyway-service-model` compila sem depender de `ia-core-service`; `./mvnw -q -pl ia-core-flyway-service,ia-core-flyway-service-model -am test` passa.

## Fase 2 — Testes e auditoria

- [ ] T-007 Adicionar/ajustar testes de anotação/regressão para confirmar que os métodos refatorados usam as anotações personalizadas com atributos equivalentes (`@TransactionalReadOnly`: readOnly true/REQUIRED; `@TransactionalWrite`: readOnly false/REQUIRED; `@TransactionalWriteIndependent`: readOnly false/REQUIRES_NEW) e que `AttachmentService.save` mantém rollback observável para exceções não verificadas, preservando `TransactionalWriteTestCore` e os testes existentes [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-003, T-004, T-005, T-006
  - Critério de conclusão: testes adicionados/ajustados passam nos módulos afetados e cobrem os cenários de mapeamento e exceções documentadas.
- [ ] T-008 Auditar todo o código Java: confirmar zero `org.springframework.transaction.annotation.Transactional` em métodos de negócio de `src/main/java` e exatamente 7 meta-anotações em `ia-core-service/src/main/java/com/ia/core/service/annotations/*.java`; confirmar que `AbstractQuartzRepositoryIT`, `TransactionalWriteTestCore`, arquivos `.disabled`, `TokenIssuedEventListener.@TransactionalEventListener`, READMEs/skills e entidades/contratos permanecem intactos; verificar ausência de imports órfãos e de dependência indevida no `ia-core-flyway-service-model` [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-003, T-004, T-005, T-006, T-007
  - Critério de conclusão: auditoria estática sem violações; contagens e exceções conferem com o baseline e o plano.
- [ ] T-009 Executar `./mvnw -q test` no reactor `ia-core` (após os testes dos módulos afetados) e registrar a evidência sem regressão de compilação, testes transacionais, segurança, LGPD, JWT, Flyway ou Attachment [UC-119] [RN-TX-001] [TC-TX-001] docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md docs/business-rules/RN-TX-001.md docs/test_cases/TC-TX-001.md
  - Depende de: T-008
  - Critério de conclusão: build do reactor verde sem regressão; evidência registrada em `state.json` via `scripts/update_change_task.py`; nenhuma alteração em `docs/` ou ADRs fora do escopo.

## Hierarquia de dependência

```
T-001 → T-002 → T-003, T-004, T-005, T-006
{T-003, T-004, T-005, T-006} → T-007 → T-008 → T-009
```
