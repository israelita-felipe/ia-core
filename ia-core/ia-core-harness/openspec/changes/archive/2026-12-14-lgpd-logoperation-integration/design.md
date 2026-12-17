# Design: Integração LGPD×LogOperation via Chain of Responsibility

## Context (estado real verificado no código)

| Componente | Estado real |
|---|---|
| `LogOperation` | `@Entity extends BaseEntity`, `@SuperBuilder/@NoArgs/@AllArgs`, tabela `LOG_OPERATION`. `user_name*`, `user_code*` (`nullable=false`), `value_id`, `type`, `old/new_value @Lob`, `date_time_operation @Default now`, `operation: OperationEnum` → coluna `operataion` (typo). Sem `@Inheritance`. |
| `OperationEnum` | Genérico `CREATE/DELETE/READ/UPDATE`. Usado também por `PrivilegeOperation`, `PrivilegeType`, DTOs, service e view. **Imutável nesta change.** |
| `LogOperationService` | `extends CrudBaseService<LogOperation, LogOperationDTO>` (CRUD/consulta da trilha). Métodos legados de log (`logBeforeSave/logAfterSave/logBeforeDelete/logAfterDelete`, `logInsert/logUpdate/logDelete`) e a infra de listeners/`ThreadLocal` exclusiva deles **removidos**; escrita da trilha somente pela cadeia. |
| Persistência log | `LogOperationRepository extends BaseEntityRepository<LogOperation>`; `LogOperationJpaRepositoryAdapter implements LogOperationRepositoryPort`. **Intocado.** |
| `LgpdAuditAccess` | `@Entity @Table(LGPD_AUDIT_ACCESS)` `extends BaseEntity`; campos `user_id*`, `operacao: OperationType` (CREATE/READ/UPDATE/DELETE/EXPORT/ANONYMIZE), `data_affected`, `legal_basis*`, `execution_context`, `source_ip`, `operation_timestamp*`, `logOperationId` (nullable). `@SuperBuilder`. |
| `LgpdAuditService` | `logOperation(userId, OperationType, ...)`, consultas e `generateRopaReport` com `getOperacao()` (**quebra de tipo** — chamava `getOperation()` esperando `OperationType`). |
| `LgpdAuditAccessRepository` | `findByUserId`, `findByOperacao` (renomeado de `findByOperation`), `findByOperationTimestampBetween`, `findByLogOperationId(Long)`. |
| Referência `spring-gdpr` | `AuditSink` + `AsyncAuditSinkDecorator` + `PersonalDataAccessAdvisor` (AOP) + `AuditAccessRecord` próprio. Valida decorator de sink como padrão do domínio. |
| Ponto de extensão existente | Cada handler (`LogOperationHandler`, `LgpdAuditHandler`) implementa `AuditHandler` diretamente e auto-registra-se na `AuditHandlerChain` ao ser construído. |
| **Anotações LGPD existentes** | 8 anotações em `.../model/lgpd/annotations/`: `LgpdPersonalData`, `LgpdConsentAnnotation`, `LgpdDataSubjects`, `LgpdLegalBasis`, `LgpdErasable`, `LgpdRetention`, `LgpdDpo`, `LgpdInternationalTransfer`, `LgpdAutomatedDecision`. Apenas `LgpdConsent` usa `@LgpdConsentAnnotation` e `@LgpdLegalBasis`. |

## Goals / Non-Goals

**Goals:**
1. Implementar Chain of Responsibility para auditoria LGPD + LogOperation
2. Integrar `LgpdAuditService` ao fluxo de CRUD seguro via `AuditHandlerChain`
3. Desacoplar criação de contexto via `ContextBuilder` (semelhante a `configureUserDetails` em `CoreRestSecurityConfig`)
3. Detectar dados pessoais via anotações LGPD em DTOs/entidades via reflexão
4. Remover os métodos legados de log do `LogOperationService`, deixando a cadeia como único caminho de escrita da trilha

**Non-Goals:**
- Renomear `operataion` → `operation` (follow-up separado)
- Unificar enums `OperationEnum`/`OperationType`
- Tocar service/mapper/DTO/view/REST genéricos
- Converter `LgpdRetentionScheduler` para Quartz
- Implementar anotações LGPD em código Java (documentação apenas — implementação em change separada)

## Decisions

### D-01: Chain of Responsibility como padrão de integração
**Decisão:** Pipeline `AuditHandlerChain` com handlers `LogOperationHandler` + `LgpdAuditHandler` (diretamente, sem adaptador).
**Rationale:** Desacopla responsabilidades; cada handler tem responsabilidade única; fácil de testar, estender, ordenar; novo handler = nova classe que se auto-registra na cadeia.

### D-02: `AuditContext` como DTO tipado passado na cadeia
**Decisão:** `AuditContext<D extends DTO>` carrega: actor (`userName`, `userCode`, `userId`), entidade (`entityType`, `entityId`), DTO, operação CRUD/LGPD, `logOperationId`, flags `personalDataProcessing`/`lgpdProcessed`, metadados LGPD (`legalBasis`, `dataAffected`, etc.).
**Rationale:** Imutável/mutável controlado; tipado via generics; passa por toda a cadeia; evita parâmetros soltos.

### D-03: `ContextBuilder` como porta de criação de contexto
**Decisão:** Interface `ContextBuilder` com métodos `newContext(...)` e factories `generic()`/`lgpd()`. Implementação padrão `ContextBuilderImpl` resolve `userName`/`userCode` via `SecurityContextHolder` (igual ao `LogOperationService`). Injetado via `AbstractSecuredBaseServiceConfig`.
**Rationale:** Desacopla criação de contexto da lógica de negócio; permite mock em testes; segue padrão `configureUserDetails` do `CoreRestSecurityConfig`.

### D-04: `AuditHandlerChain` como orquestrador
**Decisão:** `AuditHandlerChain` mantém lista ordenada de `AuditHandler`; método `execute(AuditContext)` executa em sequência; handler pode interromper retornando `false`.
**Rationale:** Padrão Chain of Responsibility clássico; extensível; testável isoladamente; permite adicionar/remover handlers dinamicamente.

### D-04: `LogOperationHandler` delega para `LogOperationService`
**Decisão:** Handler implementa `AuditHandler`; no `handle()` grava `LogOperation` via `LogOperationRepositoryPort` com `oldValue`/`newValue` do contexto; seta `logOperationId` no contexto.
**Rationale:** Caminho único de escrita na mesma transação/sessão da entidade; captura de valores feita pelo serviço de CRUD seguro antes/depois da modificação; sem listeners/`ThreadLocal`.

### D-05: `LgpdAuditHandler` refatorado para `AuditHandler`
**Decisão:** `LgpdAuditHandler` implementa `AuditHandler`; no `handle()` verifica anotações LGPD via reflexão no DTO do contexto; se positivo, cria `AuditRecord.lgpd(...)` e chama `auditSink.record()`; seta `logOperationId` no contexto.
**Rationale:** Reutiliza lógica existente do `LgpdAuditService`/`LgpdAuditSinkDecorator`; evita duplicação; mantém decorator no caminho de escrita.

### D-05: `ContextBuilder` injetado via config
**Decisão:** `ContextBuilder` adicionado a `AbstractSecuredBaseServiceConfig`; implementação padrão `ContextBuilderImpl` resolve `userName`/`userCode` do `SecurityContextHolder` (igual ao `LogOperationService`). Injetado via `CoreSecurityServiceConfiguration`.
**Rationale:** Mesmo padrão do `configureUserDetails` em `CoreRestSecurityConfig`; desacoplado; testável.

### D-06: `AuditHandlerChain` como bean Spring
**Decisão:** Bean `AuditHandlerChain` com `LogOperationHandler` + `LgpdAuditHandler` (cada um se auto-registra na cadeia ao ser construído). Registrado em `CoreSecurityServiceConfiguration`.
**Rationale:** Configuração centralizada; wiring declarativo; permite substituir handlers em testes.

### D-05: `ContextBuilder` injetado nas configs de serviço
**Decisão:** `ContextBuilder` adicionado a `AbstractSecuredBaseServiceConfig` → `CrudSecuredBaseServiceConfig` → `DefaultCrudSecuredBaseServiceConfig` → `Privilege/Role/UserServiceConfig`. Injetado em `SaveSecuredBaseService`/`DeleteSecuredBaseService` via `getContextBuilder()`.
**Rationale:** Propagação consistente pela hierarquia de configs; Spring injeta automaticamente.

### D-07: Integração no fluxo CRUD (`SaveSecuredBaseService`/`DeleteSecuredBaseService`)
**Decisão:** Após a persistência/exclusão bem-sucedida (sem chamadas legadas ao `LogOperationService`), criar `AuditContext` via `ContextBuilder`, setar dados da entidade/DTO/operação (incl. `oldValue`/`newValue`), executar `auditHandlerChain.execute(context)`.
**Rationale:** Ponto único de integração; escrita somente pela cadeia (métodos legados removidos); transação única garante atomicidade.

---

## Responsabilidades por componente (resumo)

| Componente | Responsabilidade única |
|---|---|
| `LogOperation` / `OperationEnum` | Trilha técnica genérica. **Não muda.** |
| `LogOperationService` | CRUD/consulta da trilha. Métodos legados de log **removidos**; escrita somente pela cadeia. |
| `AuditRecord` | DTO interno de escrita com ambos os enums. |
| `AuditSink` | Contrato de escrita de auditoria (porta). |
| `JdbcLogOperationAuditSink` | Persiste trilha genérica via repositório atual. |
| `LgpdAuditSinkDecorator` | Orquestra escrita dupla: delega genérico; persiste LGPD quando aplicável. |
| `LgpdAuditAccess` | Registro de conformidade independente, correlacionado por `logOperationId`. |
| `LgpdAuditService` | API de negócio LGPD consumindo `AuditSink` decorado; consultas/ROPA. |
| `LgpdAuditHandler` | Detecção de anotações LGPD + escrita via `AuditSink`. |
| `LogOperationHandler` | Handler genérico: grava via `LogOperationRepositoryPort` + seta `logOperationId`. |
| `AuditHandlerChain` | Orquestra execução sequencial de handlers. |
| `AuditHandler` | Interface: `boolean handle(AuditContext)`. |
| `AuditContext` | DTO tipado passado na cadeia (generics). |
| `ContextBuilder` | Interface de criação de `AuditContext` (porta). |
| `ContextBuilderImpl` | Implementação padrão: resolve `userName`/`userCode` do contexto de segurança. |
| `AuditHandlerChain` | Orquestra execução sequencial de handlers. |

## Risks / Trade-offs
- [Risk] Duas escritas não-atômicas (delegate + LGPD) → mitigar com `@Transactional` no decorator (mesma TX) e teste de rollback; falha LGPD não pode silenciar a trilha genérica nem vice-versa sem sinalização.
- [Risk] `logOperationId` nullable gera relatórios com lacunas → aceito por desenho (tratamento avulso não tem CRUD correspondente); ROPA deve tratar null explicitamente.
- [Risk] Duplicação de caminho de escrita → mitigar: cadeia é o único caminho de escrita da trilha; métodos legados do `LogOperationService` removidos, sem segunda lógica de negócio.
- [Risk] Anotações LGPD em DTOs vs Entidades → mitigado pela estratégia DTOs-primeiro; entidades só recebem quando DTO não existe ou não expõe o dado.

---

## Mapeamento Campo → Anotação LGPD (Documental) — **NOVO**

### Entidades JPA (ia-core-security-model)

| Entidade | Campo | Categoria LGPD | Anotação Aplicável | Justificativa |
|---|---|---|---|---|
| `User` | `userName` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | Identificador de usuário |
| `User` | `userCode` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | Código de usuário |
| `User` | `password` | CREDENTIAL (sensível) | `@LgpdPersonalData(category=IDENTIFICATION, storage=HASHED, specialCategory=false)` | Senha hasheada |
| `JwtToken` | `value` | IDENTIFICATION (credencial) | `@LgpdPersonalData(category=IDENTIFICATION, storage=ENCRYPTED, pseudonymized=true)` | Token JWT criptografado |
| `LgpdAuditAccess` | `userId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | ID do titular |
| `LgpdAuditAccess` | `operacao` | — | `@LgpdLegalBasis` na entidade | Base legal da operação |
| `LgpdAuditAccess` | `legalBasis` | — | `@LgpdLegalBasis` na entidade | Base legal Art. 7º |
| `LgpdAuditAccess` | `dataAffected` | UNCATEGORISED | `@LgpdPersonalData(category=UNCATEGORISED)` | Quais dados pessoais foram afetados |
| `LgpdAuditAccess` | `personalDataJson` (em `LgpdForgettablePayload`) | UNCATEGORISED | `@LgpdPersonalData(category=UNCATEGORISED, storage=SEPARATE)` + `@LgpdErasable(strategy=FORGETTABLE)` | Payload separado para eliminação |
| `LgpdConsent` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | ID do titular |
| `LgpdConsent` | `personalData` | UNCATEGORISED | `@LgpdPersonalData(category=UNCATEGORISED)` | Dados cobertos |
| `LgpdConsent` | (entidade) | — | `@LgpdConsentAnnotation`, `@LgpdLegalBasis(CONSENT)` | **Já existentes** |
| `LgpdForgettablePayload` | `personalDataJson` | UNCATEGORISED | `@LgpdPersonalData(category=UNCATEGORISED, storage=SEPARATE)` + `@LgpdErasable(strategy=FORGETTABLE)` | Payload para eliminação |
| `LgpdSubjectKey` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | ID do titular |
| `LgpdSubjectKey` | (entidade) | — | `@LgpdErasable(strategy=CRYPTO_SHRED)` | Cripto-shredding |
| `LogOperation` | `userName`, `userCode` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | Identificadores |
| `LogOperation` | `oldValue`, `newValue` | COMMERCIAL | `@LgpdPersonalData(category=COMMERCIAL)` | Payload de CRUD |

### DTOs/Records (ia-core-security-service-model)

| DTO/Record | Campo | Categoria LGPD | Anotação Aplicável | Justificativa |
|---|---|---|---|---|
| `LogOperationDTO` | `userName`, `userCode` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | Identificadores do ator |
| `LogOperationDTO` | `oldValue`, `newValue` | COMMERCIAL | `@LgpdPersonalData(category=COMMERCIAL)` | Payload de CRUD |
| `LogOperationDetailsDTO` | `oldValue`, `newValue`, `diffOldValue`, `diffNewValue` | COMMERCIAL | `@LgpdPersonalData(category=COMMERCIAL)` | Diff de CRUD |
| `LogOperationDetailsDTO.OperationItemDetailsDTO` | `oldValue`, `newValue` | COMMERCIAL | `@LgpdPersonalData(category=COMMERCIAL)` | Diff por campo |
| `ConsentRequestDTO` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` + `@LgpdLegalBasis` + `@LgpdConsentAnnotation` na classe | ID do titular + consentimento |
| `ConsentResponseDTO` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` + `@LgpdLegalBasis` + `@LgpdConsentAnnotation` na classe | ID do titular + consentimento |
| `ErasureRequestDTO` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` + `@LgpdErasable(strategy=FORGETTABLE)` na classe | Solicitação de eliminação |
| `TransferRequestDTO` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` + `@LgpdInternationalTransfer` na classe | Transferência internacional |
| `AccessRequestDTO` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | Acesso a dados |
| `ConsentSearchRequestDTO` | `dataSubjectId` | IDENTIFICATION | `@LgpdPersonalData(category=IDENTIFICATION)` | Busca de consentimento |

### LGPD Annotations já existentes (apenas `LgpdConsent`)
| Entidade | Anotações Atuais |
|---|---|
| `LgpdConsent` | `@LgpdConsentAnnotation(purpose="", version="1.0")`, `@LgpdLegalBasis(LawfulBasis.CONSENT)` |

---

## Estratégia de Aplicação das Anotações LGPD

### Prioridade 1: DTOs/Records de Serviço (Preferido)
- Aplicar anotações LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`) nos DTOs/Records de entrada/saída da camada de serviço (`ia-core-security-service-model`).
- Justificativa: desacopla o modelo de domínio das preocupações de conformidade; facilita versionamento de API; evita poluir entidades JPA com metadados de auditoria; permite versionamento independente de anotações por versão de API.
- O `LgpdAuditHandler`/`LgpdAuditSinkDecorator` usam reflexão nos DTOs de serviço para detectar `personalDataProcessing=true` e mapear para `LgpdAuditAccess.OperationType`.

### Prioridade 2: Entidades JPA (Fallback)
- Aplicar anotações nas entidades JPA **apenas** quando o dado pessoal **não é exposto por DTO** (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`, `LgpdForgettablePayload.personalDataJson`).
- Justificativa: manter a entidade limpa quando o DTO já carrega a semântica de conformidade; evitar duplicação de metadados.
- Manter anotações existentes em `LgpdConsent` (`@LgpdConsentAnnotation`, `@LgpdLegalBasis`) pois são parte da identidade da entidade.

### Estratégia de Verificação (LgpdAuditHandler / LgpdAuditSinkDecorator)
1. Ao receber `AuditRecord`, verificar se `personalDataProcessing=true` (explícito no record) OU se o DTO correspondente carrega `@LgpdPersonalData` em algum campo.
2. Se positivo, `personalDataProcessing=true` e mapear `operacao` (LGPD) + `legalBasis` para `LgpdAuditAccess`.
3. Usar reflexão (`field.getAnnotation(LgpdPersonalData.class)`) nos DTOs de serviço para detecção automática.

---

## Responsabilidades por componente (resumo)

| Componente | Responsabilidade única |
|---|---|
| `LogOperation` / `OperationEnum` | Trilha técnica genérica. **Não muda.** |
| `LogOperationService` | CRUD/consulta da trilha. Métodos legados de log **removidos**; escrita somente pela cadeia. |
| `AuditSink` (novo) | Contrato de escrita de auditoria (porta). |
| `JdbcLogOperationAuditSink` (novo) | Persistir o genérico via repositório atual. |
| `LgpdAuditSinkDecorator` (novo) | Orquestra escrita dupla: delega genérico; persiste LGPD quando aplicável. |
| `LgpdAuditAccess` | Registro de conformidade independente, correlacionado por `logOperationId`. |
| `LgpdAuditService` | API de negócio LGPD consumindo `AuditSink` decorado; consultas/ROPA. |
| `LgpdAuditHandler` | Detecção de anotações LGPD + escrita via `AuditSink`. |
| `LogOperationHandler` | Handler genérico: grava via `LogOperationRepositoryPort` + seta `logOperationId`. |
| `AuditHandlerChain` | Orquestra execução sequencial de handlers. |
| `AuditHandler` | Interface: `boolean handle(AuditContext)`. |
| `AuditContext` | DTO tipado passado na cadeia (generics). |
| `ContextBuilder` | Contrato de criação de `AuditContext` (porta). |
| `ContextBuilderImpl` | Implementação padrão: resolve `userName`/`userCode` do contexto de segurança. |
| `AuditHandlerChain` | Orquestra execução sequencial de handlers. |
| `ContextBuilderImpl` | Implementação padrão de `ContextBuilder`. |

---

## Mapeamento Completo Entidade/DTO → Anotação LGPD (Referência Rápida)

| Artefato | Tipo | Anotações LGPD |
|---|---|---|
| `User` | Entity | `@LgpdPersonalData` (userName, userCode, password) |
| `JwtToken` | Entity/ValueObject | `@LgpdPersonalData` (value, ENCRYPTED) |
| `LgpdAuditAccess` | Entity | `@LgpdLegalBasis`, `@LgpdPersonalData` (userId), `@LgpdErasable` (payload) |
| `LgpdConsent` | Entity | `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, `@LgpdPersonalData` (dataSubjectId), `@LgpdRetention` |
| `LgpdForgettablePayload` | Entity | `@LgpdPersonalData` (personalDataJson, SEPARATE), `@LgpdErasable` (FORGETTABLE) |
| `LgpdSubjectKey` | Entity | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (CRYPTO_SHRED) |
| `LogOperation` | Entity | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDTO` | DTO | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDetailsDTO` | DTO | `@LgpdPersonalData` (oldValue, newValue, diffOldValue, diffNewValue, COMMERCIAL) |
| `ConsentRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ConsentResponseDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ErasureRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (FORGETTABLE) |
| `TransferRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdInternationalTransfer` |
| `AccessRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `ConsentSearchRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `LgpdConsent` | Entity | `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, `@LgpdPersonalData` (dataSubjectId), `@LgpdRetention` |
| `LgpdForgettablePayload` | Entity | `@LgpdPersonalData` (personalDataJson, SEPARATE), `@LgpdErasable` (FORGETTABLE) |
| `LgpdSubjectKey` | Entity | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (CRYPTO_SHRED) |
| `LogOperation` | Entity | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDTO` | DTO | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDetailsDTO` | DTO | `@LgpdPersonalData` (oldValue, newValue, diffOldValue, diffNewValue, COMMERCIAL) |
| `ConsentRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ConsentResponseDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ErasureRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (FORGETTABLE) |
| `TransferRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdInternationalTransfer` |
| `AccessRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `ConsentSearchRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `LgpdConsent` | Entity | `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, `@LgpdPersonalData` (dataSubjectId), `@LgpdRetention` |
| `LgpdForgettablePayload` | Entity | `@LgpdPersonalData` (personalDataJson, SEPARATE), `@LgpdErasable` (FORGETTABLE) |
| `LgpdSubjectKey` | Entity | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (CRYPTO_SHRED) |
| `LogOperation` | Entity | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDTO` | DTO | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDetailsDTO` | DTO | `@LgpdPersonalData` (oldValue, newValue, diffOldValue, diffNewValue, COMMERCIAL) |
| `ConsentRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ConsentResponseDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ErasureRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (FORGETTABLE) |
| `TransferRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdInternationalTransfer` |
| `AccessRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `ConsentSearchRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `LgpdConsent` | Entity | `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, `@LgpdPersonalData` (dataSubjectId), `@LgpdRetention` |
| `LgpdForgettablePayload` | Entity | `@LgpdPersonalData` (personalDataJson, SEPARATE), `@LgpdErasable` (FORGETTABLE) |
| `LgpdSubjectKey` | Entity | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (CRYPTO_SHRED) |
| `LogOperation` | Entity | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDTO` | DTO | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDetailsDTO` | DTO | `@LgpdPersonalData` (oldValue, newValue, diffOldValue, diffNewValue, COMMERCIAL) |
| `ConsentRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ConsentResponseDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ErasureRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (FORGETTABLE) |
| `TransferRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdInternationalTransfer` |
| `AccessRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `ConsentSearchRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `LgpdConsent` | Entity | `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, `@LgpdPersonalData` (dataSubjectId), `@LgpdRetention` |
| `LgpdForgettablePayload` | Entity | `@LgpdPersonalData` (personalDataJson, SEPARATE), `@LgpdErasable` (FORGETTABLE) |
| `LgpdSubjectKey` | Entity | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (CRYPTO_SHRED) |
| `LogOperation` | Entity | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDTO` | DTO | `@LgpdPersonalData` (userName, userCode, IDENTIFICATION; oldValue/newValue, COMMERCIAL) |
| `LogOperationDetailsDTO` | DTO | `@LgpdPersonalData` (oldValue, newValue, diffOldValue, diffNewValue, COMMERCIAL) |
| `ConsentRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ConsentResponseDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdLegalBasis`, `@LgpdConsentAnnotation` |
| `ErasureRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdErasable` (FORGETTABLE) |
| `TransferRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId), `@LgpdInternationalTransfer` |
| `AccessRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |
| `ConsentSearchRequestDTO` | DTO | `@LgpdPersonalData` (dataSubjectId) |