# Design

## Context

A exploração read-only de 2026-12-30 do reactor `ia-core` identificou:

- **47 usos diretos de `org.springframework.transaction.annotation.Transactional`** em Java:
  - 7 meta-anotações nas definições de `com.ia.core.service.annotations`;
  - 39 usos em 14 arquivos de produção;
  - 1 uso em `AbstractQuartzRepositoryIT` (teste).
- **Anotações personalizadas existentes** em `ia-core-service/src/main/java/com/ia/core/service/annotations/`, todas meta-anotadas com `@Transactional`:
  - `@TransactionalReadOnly`: `readOnly = true`, `propagation = REQUIRED`, `isolation = DEFAULT`, sem `timeout`;
  - `@TransactionalWrite`: `readOnly = false`, `propagation = REQUIRED`, `isolation = DEFAULT`, `timeout = 30`;
  - `@TransactionalWriteIndependent`: `readOnly = false`, `propagation = REQUIRES_NEW`, `isolation = DEFAULT`, `timeout = 30`;
  - `@TransactionalReadOnlyOptional`: `readOnly = true`, `propagation = SUPPORTS`, `isolation = DEFAULT`;
  - `@TransactionalMandatory`: `readOnly = false`, `propagation = MANDATORY`, `isolation = DEFAULT`;
  - `@TransactionalNested`: `readOnly = false`, `propagation = NESTED`, `isolation = DEFAULT`, `timeout = 30`;
  - `@NonTransactional`: `propagation = NOT_SUPPORTED` (demais atributos padrão).
- **Adoção atual**: 25 arquivos e 56 usos em `src/main/java`: `@TransactionalReadOnly` 27, `@TransactionalWrite` 28, `@TransactionalWriteIndependent` 1; as demais ainda não são usadas.
- **`ADR-207`** decide adotar anotações personalizadas para controle fino e intenção clara. A change `standardize-transaction-annotations` alinha o legado a esse padrão.
- **Dependências de módulo**: `ia-core-security-service` e `ia-core-flyway-service` dependem de `ia-core-service`; `ia-core-flyway-service-model` depende apenas de `ia-core-service-model`, não de `ia-core-service`. As anotações personalizadas vivem hoje em `ia-core-service`.
- **`ServiceException`** (`ia-core-service-model`) estende `DomainException` (`ia-core-model`), que estende `RuntimeException`.

## Goals / Non-Goals

**Goals:**
- Remover todos os usos diretos de `@Transactional` em métodos de negócio de produção.
- Substituir por anotações personalizadas equivalentes, preservando propagação, leitura/escrita, direção de rollback e comportamento observável.
- Manter meta-anotações e exceções de teste/infraestrutura explicitamente justificadas.
- Não inverter dependências entre módulos para viabilizar a troca.
- Validar com compilação, testes dos módulos e suíte do reactor.

**Non-Goals:**
- Criar novas anotações personalizadas (incluindo uma variante com `rollbackFor`) sem aprovação explícita.
- Alterar os atributos das sete anotações personalizadas existentes (ex.: remover `timeout = 30`).
- Converter `@TransactionalEventListener` (anotação de evento) ou transações de teste de infraestrutura.
- Alterar contratos REST, assinaturas públicas, entidades JPA, migrações ou dependências de módulo.
- Editar READMEs/skills/docs genéricos ou changes ativas concorrentes.

## Decisões

1. **Mapeamento direto por atributo.**
   - `@Transactional(readOnly = true)` → `@TransactionalReadOnly` (equivalência exata: `REQUIRED`, `readOnly = true`, `isolation = DEFAULT`, sem timeout).
   - `@Transactional` sem atributos → `@TransactionalWrite` (`REQUIRED`, `readOnly = false`, `isolation = DEFAULT`).
   - `@Transactional(propagation = REQUIRES_NEW, readOnly = false)` → `@TransactionalWriteIndependent` (`REQUIRES_NEW`, `readOnly = false`, `isolation = DEFAULT`).
   - *Consequência aceita:* `@TransactionalWrite` e `@TransactionalWriteIndependent` adicionam `timeout = 30`, já previsto no ADR-207/CDU021/RN-AnotacoesTransacionais; o timeout efetivo de transações de escrita padrão passa de `-1` para 30s. `@TransactionalReadOnly` não tem timeout e não altera esse aspecto.
2. **`AttachmentService.save` com `rollbackFor = Exception.class`.**
   - *Decisão:* substituir por `@TransactionalWrite`, sem criar nova anotação.
   - *Rationale:* `ServiceException` estende `DomainException`/`RuntimeException`; `save` captura `IOException` e a converte em `ServiceException`, não declara exceções verificadas e todas as saídas de erro observáveis são não verificadas. Assim, o rollback padrão de `RuntimeException`/`Error` cobre o comportamento observável de `rollbackFor = Exception.class`. `AttachmentService.delete` também é `@Transactional` simples e recebe `@TransactionalWrite`.
   - *Alternativa descartada:* criar `@TransactionalWriteChecked` ou similar apenas para um método; aumenta a superfície de anotações sem ganho observável. Se revisão futura identificar exceção verificada que possa escapar de `save`, a task deve ser interrompida e uma anotação específica discutida antes da conversão.
3. **`FlywayExecutionUseCase.migrate()`/`clean()` — mover para a implementação.**
   - *Decisão:* remover `@Transactional` e o import de `ia-core-flyway-service-model/.../FlywayExecutionUseCase.java`; adicionar `@TransactionalWrite` nos overrides `migrate()` e `clean()` em `AbstractFlywayExecutionService` (`ia-core-flyway-service`).
   - *Rationale:* `ia-core-flyway-service-model` não depende de `ia-core-service` e não deve depender; `ia-core-flyway-service` já depende de `ia-core-service`. A fronteira transacional pertence à implementação do serviço. Além disso, com proxies CGLIB do Spring Boot, anotação em método de interface não é garantia de aplicação; mover para o método da implementação torna efetiva a intenção já declarada na interface.
   - *Risco:* o limite transacional pode passar a ser aplicado onde antes podia ser ignorado por proxy; validar `FlywayExecutionService` e seus testes. Não ampliar o escopo para `migrateToVersion`, `repair`, `baseline` ou `validate`, que não tinham `@Transactional` originalmente.
4. **Exclusões explícitas.**
   - Manter as 7 meta-anotações em `ia-core-service/src/main/java/com/ia/core/service/annotations/*.java`; elas são a implementação das anotações personalizadas.
   - Manter `AbstractQuartzRepositoryIT` (`ia-core-quartz-service/src/test/...`): usa `@Transactional` de teste em nível de classe para rollback automático; as personalizadas existentes são `@Target(METHOD)` e alterá-las para `TYPE` ampliaria o contrato sem necessidade.
   - Manter `TransactionalWriteTestCore`: o import de `@Transactional` é usado para ler a meta-anotação via reflexão, não como fronteira de negócio.
   - Manter `@TransactionalEventListener` em `TokenIssuedEventListener`: é anotação de listener pós-commit, sem relação com fronteira transacional de serviço.
   - Não alterar arquivos `.disabled`, READMEs, skills do harness ou documentação genérica.
5. **Limpeza de imports.**
   - Remover `org.springframework.transaction.annotation.Transactional` de todos os arquivos convertidos e `org.springframework.transaction.annotation.Propagation` quando não houver mais uso no arquivo (ex.: `LgpdReadAuditService`).
6. **Coordenação com changes ativas.**
   - `refactor-token-management-controller`: o novo `JwtTokenManagementService` já usa anotações personalizadas; os serviços JWT existentes (`JwtTokenRegistryService`, `JwtTokenRevocationService`, `JwtTokenRotationService`, `JwtTokenValidationService`) são vizinhos e devem ser verificados antes do lote JWT para não conflitar com trabalho em andamento.
   - `reduce-boilerplate-with-lombok`: pode editar logging/construtores/getters nos mesmos módulos e possivelmente nos mesmos arquivos; não editar os mesmos arquivos simultaneamente; alinhar ordem de execução no início da implementação.
   - `fix-corrupted-unicode-characters`: não sobrepõe os 14 arquivos de produção deste change, mas a verificação de `git status` antes de cada lote permanece obrigatória.
   - Se um arquivo estiver em andamento em outra change, ele é excluído temporariamente do lote e registrado como pendência.

## Inventário detalhado do escopo

### LGPD — `ia-core-security-service` (8 arquivos, 20 anotações)

| Arquivo | Total | Mapeamento |
|---------|------:|------------|
| `LgpdAccessService.java` | 2 | 2 `@Transactional(readOnly = true)` → `@TransactionalReadOnly` |
| `LgpdAuditService.java` | 5 | 4 `readOnly = true` → `@TransactionalReadOnly`; 1 `@Transactional` → `@TransactionalWrite` |
| `LgpdConsentService.java` | 5 | 3 `readOnly = true` → `@TransactionalReadOnly`; 2 `@Transactional` → `@TransactionalWrite` |
| `LgpdErasureService.java` | 2 | 2 `@Transactional` → `@TransactionalWrite` |
| `LgpdReadAuditService.java` | 1 | `@Transactional(REQUIRES_NEW, readOnly = false)` → `@TransactionalWriteIndependent`; remover imports `Transactional` e `Propagation` |
| `LgpdRetentionScheduler.java` | 1 | 1 `@Transactional` → `@TransactionalWrite` |
| `LgpdTransferService.java` | 2 | 1 `readOnly = true` → `@TransactionalReadOnly`; 1 `@Transactional` → `@TransactionalWrite` |
| `RevocationPropagationService.java` | 2 | 2 `@Transactional` → `@TransactionalWrite` |
| **Total** | **20** | **10 ReadOnly + 9 Write + 1 WriteIndependent** |

### JWT — `ia-core-security-service` (4 arquivos, 15 anotações)

| Arquivo | Total | Mapeamento |
|---------|------:|------------|
| `JwtTokenRegistryService.java` | 10 | 2 `readOnly = true` → `@TransactionalReadOnly`; 8 `@Transactional` → `@TransactionalWrite` |
| `JwtTokenRevocationService.java` | 2 | 2 `@Transactional` → `@TransactionalWrite` |
| `JwtTokenRotationService.java` | 2 | 2 `@Transactional` → `@TransactionalWrite` |
| `JwtTokenValidationService.java` | 1 | 1 `@Transactional(readOnly = true)` → `@TransactionalReadOnly` |
| **Total** | **15** | **3 ReadOnly + 12 Write** |

### Attachment — `ia-core-service` (1 arquivo, 2 anotações)

| Arquivo | Total | Mapeamento |
|---------|------:|------------|
| `AttachmentService.java` | 2 | `delete` `@Transactional` → `@TransactionalWrite`; `save` `@Transactional(rollbackFor = Exception.class)` → `@TransactionalWrite` (justificativa na Decisão 2) |

### Flyway — `ia-core-flyway-service-model` + `ia-core-flyway-service` (2 anotações movidas)

| Arquivo | Total | Ação |
|---------|------:|------|
| `ia-core-flyway-service-model/.../FlywayExecutionUseCase.java` | 2 | remover `@Transactional` de `migrate()` e `clean()` e o import de `Transactional` |
| `ia-core-flyway-service/.../AbstractFlywayExecutionService.java` | 2 | adicionar `@TransactionalWrite` em `migrate()` e `clean()` (import de `TransactionalWrite`) |

### Exclusões e contagens preservadas

- 7 definições de anotações personalizadas (`ia-core-service/src/main/java/com/ia/core/service/annotations/*.java`) — meta-anotação `@Transactional` mantida.
- `AbstractQuartzRepositoryIT` — `@Transactional` de teste mantido.
- `TransactionalWriteTestCore` — import de `@Transactional` para inspeção de meta-anotação mantido.
- `TokenIssuedEventListener.@TransactionalEventListener` — não alterado.
- Arquivos `.disabled` e documentação/README/skills — fora do escopo.

## Risks / Trade-offs

- [Adoção de `timeout = 30` em escritas] → documentado como padronização intencional do ADR-207; manter e validar testes de transação/negócio; se alguma operação legítima precisar de mais de 30s, revisar em mudança específica em vez de silenciar o timeout.
- [`AttachmentService.save` perder `rollbackFor = Exception.class`] → justificado pela hierarquia `ServiceException`/`DomainException`/`RuntimeException` e ausência de exceção verificada declarada; se uma exceção verificada surgir, interromper e reavaliar.
- [`FlywayExecutionUseCase.migrate/clean` com anotação em interface] → mover para implementação em módulo correto (`ia-core-flyway-service`), sem inverter dependência; validar que `FlywayExecutionService` continua transacional e que o módulo model compila sem `ia-core-service`.
- [Conflitos com changes ativas] → congelar/verificar `git status` e arquivos das changes ativas antes de cada lote.
- [Teste de infraestrutura `AbstractQuartzRepositoryIT` permanecer com `@Transactional`] → exclusão explícita documentada; não alterar `@Target` das anotações personalizadas.
- [Esquecimento de import órfão de `Propagation`] → compilação/auditoria estática por lote e varredura final.

## Migration Plan

1. Confirmar aprovação humana do blast radius `HARD` em `state.json` e reproduzir o baseline (47 diretos = 7 meta + 39 em 14 arquivos de produção + 1 teste; 25 arquivos/56 usos custom).
2. Confirmar `git status` e coordenação com changes ativas; congelar exclusões.
3. Refatorar 8 arquivos LGPD (20 anotações) em `ia-core-security-service`.
4. Refatorar 4 arquivos JWT (15 anotações) em `ia-core-security-service`.
5. Refatorar `AttachmentService` (2 anotações) em `ia-core-service`.
6. Mover 2 anotações Flyway da interface para `AbstractFlywayExecutionService` e remover import da interface.
7. Adicionar/ajustar testes de anotação/regressão para os mapeamentos e exceções documentadas; executar suítes dos módulos.
8. Auditar código-fonte e imports; executar `./mvnw -q test` no reactor; registrar evidências nas tasks.
9. Somente com aprovação explícita do usuário considerar arquivamento da change.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md`
- RN: `docs/business-rules/RN-TX-001.md`
- TC: `docs/test_cases/TC-TX-001.md`
- Relacionados: `ADR-207`, `UC-021`, `RN-AnotacoesTransacionais`, `CDU021-AnotacoesTransacionais`

## Open Questions

- Nenhuma bloqueante. O timeout de 30s das anotações de escrita e a equivalência de `rollbackFor` em `AttachmentService.save` estão registrados como decisões de design; eventual necessidade de anotação personalizada com `rollbackFor` deve ser aprovada antes de criá-la.
