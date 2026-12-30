# Spec: Padronização de anotações transacionais no ia-core

## Contexto

Refatoração interna (`skip_specs: true`) com rastreabilidade AIUP em `UC-119`, `RN-TX-001` e `TC-TX-001`. O padrão vem de `ADR-207` (anotações personalizadas de transação), complementado por `UC-021`/`RN-AnotacoesTransacionais`. As anotações personalizadas estão em `com.ia.core.service.annotations` (`ia-core-service`); a change elimina o uso direto de `org.springframework.transaction.annotation.Transactional` em métodos de negócio de produção.

## Requisitos de Construção

### R-TX-01 — Métodos de negócio usam apenas anotações personalizadas

Métodos de negócio em `src/main/java` MUST substituir `org.springframework.transaction.annotation.Transactional` por anotação personalizada equivalente (`@TransactionalReadOnly`, `@TransactionalWrite`, `@TransactionalWriteIndependent`, `@TransactionalReadOnlyOptional`, `@TransactionalMandatory`, `@TransactionalNested`, `@NonTransactional`). As 7 meta-anotações nas definições das personalizadas MUST permanecer, assim como `@TransactionalEventListener` e usos de teste/infraestrutura documentados.

#### Scenario: Código de negócio sem `@Transactional` direto
- **GIVEN** os 14 arquivos de produção com 39 usos diretos
- **WHEN** a refatoração é aplicada
- **THEN** nenhum método de negócio mantém `@Transactional` direto
- **AND** apenas as 7 definições de anotações personalizadas, `AbstractQuartzRepositoryIT` e `TransactionalWriteTestCore` permanecem com usos/imports justificados

### R-TX-02 — Mapeamento preserva propagação e leitura/escrita

As substituições MUST preservar atributos equivalentes: `@Transactional(readOnly = true)` → `@TransactionalReadOnly`; `@Transactional` → `@TransactionalWrite`; `@Transactional(propagation = REQUIRES_NEW, readOnly = false)` → `@TransactionalWriteIndependent`. Imports órfãos MUST ser removidos.

#### Scenario: LGPD e JWT convertidos
- **GIVEN** 8 arquivos LGPD (20 anotações) e 4 arquivos JWT (15 anotações) em `ia-core-security-service`
- **WHEN** o mapeamento é aplicado e os testes do módulo são executados
- **THEN** leituras usam `@TransactionalReadOnly`, escritas padrão usam `@TransactionalWrite` e `LgpdReadAuditService.logRead` usa `@TransactionalWriteIndependent`
- **AND** nenhum import órfão de `Transactional`/`Propagation` resta nos arquivos convertidos

### R-TX-03 — Casos especiais preservam comportamento observável

`AttachmentService.delete`/`save` MUST usar `@TransactionalWrite`, com a equivalência de `rollbackFor = Exception.class` justificada pela hierarquia de `ServiceException`/`DomainException`/`RuntimeException` e ausência de exceção verificada escapando. `FlywayExecutionUseCase` MUST deixar de declarar `@Transactional` em `migrate()`/`clean()` e `AbstractFlywayExecutionService` MUST declarar `@TransactionalWrite` nesses overrides, sem inverter dependência entre módulos.

#### Scenario: Attachment e Flyway preservam comportamento e arquitetura
- **GIVEN** `AttachmentService.save`/`delete` e `FlywayExecutionUseCase.migrate()`/`clean()`
- **WHEN** a refatoração é aplicada e os módulos são compilados/testados
- **THEN** `AttachmentService` usa `@TransactionalWrite` e mantém o rollback observável das exceções não verificadas
- **AND** `FlywayExecutionUseCase` não importa `Transactional`, `AbstractFlywayExecutionService` usa `@TransactionalWrite`, e `ia-core-flyway-service-model` não depende de `ia-core-service`

### R-TX-04 — Guardrails, exclusões e validação sem regressão

As 7 anotações personalizadas MUST permanecer sem alteração de atributos; nenhuma anotação nova é criada; `AbstractQuartzRepositoryIT`, `TransactionalWriteTestCore`, `.disabled`, `@TransactionalEventListener`, READMEs/skills e changes ativas MUST permanecer fora do escopo. Compilação e testes dos módulos afetados e `./mvnw -q test` MUST passar.

#### Scenario: Guardrails e suíte completa
- **GIVEN** o diff completo da change e a suíte do reactor `ia-core`
- **WHEN** a auditoria estática e `./mvnw -q test` são executados
- **THEN** nenhuma exclusão foi alterada indevidamente e não há `@Transactional` direto em método de negócio
- **AND** o build do reactor termina sem regressão
