# Design (v4 — Composição + Decorator + Anotações LGPD): Reconciliação LGPD com LogOperation

## Context (estado real verificado no código)

| Componente | Estado real |
|---|---|
| `LogOperation` (security-model `.../log/operation`) | `@Entity extends BaseEntity`, `@SuperBuilder/@NoArgs/@AllArgs`, tabela `LOG_OPERATION`. `user_name*`, `user_code*` (`nullable=false`), `value_id`, `type`, `old/new_value @Lob`, `date_time_operation @Default now`, `operation: OperationEnum` → coluna `operataion` (typo). Sem `@Inheritance`. |
| `OperationEnum` (`.../functionality`) | Genérico `CREATE/DELETE/READ/UPDATE`. Usado também por `PrivilegeOperation`, `PrivilegeType`, DTOs, service e view. **Imutável nesta change.** |
| `LogOperationService` | `extends CrudBaseService<LogOperation, LogOperationDTO>`; listeners `LogOperationEnum`, contexto `ThreadLocal`, `logInsert/logUpdate/logDelete` via DTO builder. **Intocado.** |
| Persistência log | `LogOperationRepository extends BaseEntityRepository<LogOperation>`; `LogOperationJpaRepositoryAdapter implements LogOperationRepositoryPort`. **Intocado.** |
| `LgpdAuditAccess` (security-model `.../lgpd`) | Hoje `extends LogOperation`, `@Table(LGBP_AUDIT_ACCESS)` (typo), `user_id*`, `operacao: OperationType` (CREATE/READ/UPDATE/DELETE/EXPORT/ANONYMIZE), `data_affected`, `legal_basis*`, `execution_context`, `source_ip`, `operation_timestamp*`. Dois construtores explícitos sem `userName/userCode` da pai. |
| `LgpdAuditService` | `logOperation(userId, OperationType, ...)`, consultas e `generateRopaReport` com `getOperation()` (**quebra de tipo**). |
| `LgpdAuditAccessRepository` | `findByUserId`, `findByOperation(OperationType)` (**inválida**, atributo é `operacao`), `findByOperationTimestampBetween`. |
| Referência `spring-gdpr` (change arquivada `lgpd-spec`) | `AuditSink` + `AsyncAuditSinkDecorator` + `PersonalDataAccessAdvisor` (AOP) + `AuditAccessRecord` próprio. Valida decorator de sink como padrão do domínio. |
| Ponto de extensão existente | `HasLogOperation.getLogOperationService()` + `LogOperationService.addOperationListener(...)`: encaixe alternativo (listener) sem tocar o núcleo. |
| **Anotações LGPD existentes** | 8 anotações em `.../model/lgpd/annotations/`: `LgpdPersonalData`, `LgpdConsentAnnotation`, `LgpdDataSubjects`, `LgpdLegalBasis`, `LgpdErasable`, `LgpdRetention`, `LgpdDpo`, `LgpdInternationalTransfer`, `LgpdAutomatedDecision`. Apenas `LgpdConsent` usa `@LgpdConsentAnnotation` e `@LgpdLegalBasis`. |

## Goals / Non-Goals

**Goals:**
1. `LgpdAuditAccess` compilável e persistível como agregado independente
2. Escrita LGPD+genérica coordenada por um único decorator
3. Correção das queries/ROPA
4. **Zero** alteração de contrato na stack genérica
5. **Documentar estratégia de anotações LGPD** (DTOs primeiro, entidades fallback) e mapeamento campo → anotação

**Non-Goals:**
- Renomear `operataion`
- Unificar enums
- Tocar service/mapper/DTO/view/REST genéricos
- Quartz para retenção
- Decorator na entidade
- Expor novo endpoint
- **Implementar anotações em código Java** (apenas documentar estratégia)

## Decisions

### D-01: Composição no modelo — `LgpdAuditAccess extends BaseEntity`
A filha deixa de estender `LogOperation`. Tabela própria `LGPD_AUDIT_ACCESS` (typo `LGBP` corrigido), PK própria de `BaseEntity`, correlação fraca `logOperationId` (nullable).
- *Rationale:* finalidades distintas (seção Why); retenção e constraints desacoplados; os cinco pontos de quebra somem por construção.
- *Alternativas rejeitadas:* JOINED/SINGLE_TABLE/@MappedSuperclass (acopla schema e ciclo de vida); composição via `@OneToOne` JPA com `LogOperation` (reintroduz acoplamento; FK lógica simples basta para correlação de auditoria — joins são responsabilidade de consulta/relatório, não de escrita).

### D-02: Porta `AuditSink` + DTO interno `AuditRecord`
Nova interface no service (`com.ia.core.security.service.log.operation`):
```java
public interface AuditSink {
    /** Persiste a trilha correspondente ao registro; retorna o id do log genérico quando aplicável. */
    Long record(AuditRecord record);
}
```
`AuditRecord` = DTO interno de escrita (actor `userName/userCode/userId`, `OperationEnum operation` genérica, `OperationType operacao` LGPD nullable, `type`, `valueId`, `old/newValue`, `legalBasis`, `dataAffected`, `executionContext`, `sourceIp`, `timestamp`, flag `personalDataProcessing`).
- *Rationale:* desacopla escritores do agregado concreto; decorator e testes usam a porta, não a entidade.

### D-03: Decorator LGPD sobre o sink genérico
`JdbcLogOperationAuditSink implements AuditSink` persiste `LogOperation` via `LogOperationRepository` (comportamento atual preservado).
`LgpdAuditSinkDecorator implements AuditSink` envolve o sink genérico (construtor com `delegate`): sempre delega; se `personalDataProcessing`, persiste também `LgpdAuditAccess` (com `logOperationId` = id retornado pelo delegate) via `LgpdAuditAccessRepository`.
- Registro do decorator: bean único `AuditSink` (decorado) quando LGPD habilitado; fallback = sink genérico puro. Reversível por configuração.
- *Alternativa aceitável (menor risco imediato):* listener no `LogOperationService` executando a mesma lógica. Preferir a porta por cobrir fluxos não-CRUD (EXPORT/ANONYMIZE avulsos). Se a porta for adiada, o listener é o plano B com o mesmo contrato de dados.

### D-04: Enums separados por domínio
`OperationEnum` (pai genérica, intocado) e `OperationType` (filha LGPD) independentes. `AuditRecord` carrega cada enum de forma independente e nullable conforme o tipo de escrita. `LgpdAuditAccess.operacao` mantém nome/coluna nesta change.

### D-05: Repository sobre o agregado próprio
`findByOperacao(OperationType)` (renomeado de `findByOperation`), `findByUserId`, `findByOperationTimestampBetween` e nova `findByLogOperationId(Long)` para correlação. ROPA usa `getOperacao()`.

### D-06: Typo `operataion` adiado
Dívida registrada; follow-up com `RENAME COLUMN` + inventário de SQL/JPQL. Nenhuma migration sobre `LOG_OPERATION` nesta change.

### D-07: Estratégia de Anotações LGPD (DTOs primeiro, entidades fallback) — **NOVA**
**Prioridade 1: DTOs/Records de Serviço (Preferido)**
- Aplicar anotações LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdDataSubjects`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdConsentAnnotation`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`) nos DTOs/Records de entrada/saída da camada de serviço (`ia-core-security-service-model`).
- Justificativa: desacopla o modelo de domínio das preocupações de conformidade; facilita versionamento de API; evita poluir entidades JPA com metadados de auditoria; permite versionamento independente de anotações por versão de API.
- O `LgpdAuditHandler`/`LgpdAuditSinkDecorator` usam reflexão nos DTOs de serviço para detectar `personalDataProcessing=true` e mapear para `LgpdAuditAccess.OperationType`.

**Prioridade 2: Entidades JPA (Fallback)**
- Aplicar anotações nas entidades JPA **apenas** quando o dado pessoal **não é exposto por DTO** (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`, `LgpdForgettablePayload.personalDataJson`).
- Justificativa: manter a entidade limpa quando o DTO já carrega a semântica de conformidade; evitar duplicação de metadados.
- Manter anotações existentes em `LgpdConsent` (`@LgpdConsentAnnotation`, `@LgpdLegalBasis`) pois são parte da identidade da entidade.

**Estratégia de Verificação (LgpdAuditHandler / LgpdAuditSinkDecorator):**
1. Ao receber `AuditRecord`, verificar se `personalDataProcessing=true` (explícito no record) OU se o DTO correspondente carrega `@LgpdPersonalData` em algum campo.
2. Se positivo, `personalDataProcessing=true` e mapear `operacao` (LGPD) + `legalBasis` para `LgpdAuditAccess`.
3. Usar reflexão (`field.getAnnotation(LgpdPersonalData.class)`) nos DTOs de serviço para detecção automática.

### D-08: Mapeamento Campo → Anotação LGPD (Documental) — **NOVA**
Ver seção "Mapeamento Campo → Anotação LGPD" abaixo.

## Responsabilidades por componente (resumo)

| Componente | Responsabilidade única |
|---|---|
| `LogOperation` / `OperationEnum` | Trilha técnica genérica. **Não muda.** |
| `LogOperationService` | CRUD seguro + listeners + contexto. **Não muda** (plano B: hospeda listener LGPD). |
| `AuditSink` (novo) | Contrato de escrita de auditoria (porta). |
| `JdbcLogOperationAuditSink` (novo) | Persistir trilha genérica via repositório atual. |
| `LgpdAuditSinkDecorator` (novo) | Orquestrar escrita dupla: delega genérico; persiste LGPD quando aplicável. |
| `LgpdAuditAccess` | Registro de conformidade independente, correlacionado por `logOperationId`. |
| `LgpdAuditService` | API de negócio LGPD consumindo `AuditSink` decorado; consultas/ROPA. |
| `LgpdAuditAccessRepository` | Persistência/consulta do agregado LGPD. |
| `LgpdAuditHandler` (futuro) | Detecção automática de `personalDataProcessing` via anotações LGPD em DTOs. |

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
| `LgpdAuditAccess` | `dataAffected` | UNCATEGORISED | `@LgpdPersonalData(category=UNCATEGORISED)` | Dados afetados |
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

## Estratégia de Verificação (LgpdAuditHandler / LgpdAuditSinkDecorator)

1. Ao receber `AuditRecord`, verificar se `personalDataProcessing=true` (explícito no record) **OU** se o DTO correspondente carrega `@LgpdPersonalData` em algum campo.
2. Se positivo, `personalDataProcessing=true` e mapear `operacao` (LGPD) + `legalBasis` para `LgpdAuditAccess`.
3. Usar reflexão (`field.getAnnotation(LgpdPersonalData.class)`) nos DTOs de serviço para detecção automática.

## Fluxo de Verificação (Pseudo-código)

```java
// Em LgpdAuditSinkDecorator.record(AuditRecord record)
boolean personalDataProcessing = record.personalDataProcessing();

if (!personalDataProcessing) {
    // Tentar detectar via anotações LGPD no DTO correspondente
    Class<?> dtoClass = resolveDtoClass(record.type());
    personalDataProcessing = hasLgpdPersonalDataAnnotation(dtoClass);
}

if (personalDataProcessing) {
    // Mapear para LgpdAuditAccess
    LgpdAuditAccess lgpdRecord = buildLgpdRecord(record, genId);
    lgpdAuditAccessRepository.save(lgpdRecord);
}

// Helper para detecção via reflexão
boolean hasLgpdPersonalDataAnnotation(Class<?> dtoClass) {
    return Arrays.stream(dtoClass.getDeclaredFields())
        .anyMatch(f -> f.isAnnotationPresent(LgpdPersonalData.class));
}
```

## Responsabilidades por componente (resumo)

| Componente | Responsabilidade única |
|---|---|
| `LogOperation` / `OperationEnum` | Trilha técnica genérica. **Não muda.** |
| `LogOperationService` | CRUD seguro + listeners + contexto. **Não muda** (plano B: hospeda listener LGPD). |
| `AuditSink` (novo) | Contrato de escrita de auditoria (porta). |
| `JdbcLogOperationAuditSink` (novo) | Persistir trilha genérica via repositório atual. |
| `LgpdAuditSinkDecorator` (novo) | Orquestrar escrita dupla: delega genérico; persiste LGPD quando aplicável. |
| `LgpdAuditAccess` | Registro de conformidade independente, correlacionado por `logOperationId`. |
| `LgpdAuditService` | API de negócio LGPD consumindo `AuditSink` decorado; consultas/ROPA. |
| `LgpdAuditAccessRepository` | Persistência/consulta do agregado LGPD. |
| `LgpdAuditHandler` (futuro) | Detecção automática de `personalDataProcessing` via anotações LGPD em DTOs. |

## Risks / Trade-offs

- [Risk] Duas escritas não-atômicas (delegate + LGPD) → mitigar com `@Transactional` no decorator (mesma TX) e teste de rollback; falha LGPD não pode silenciar a trilha genérica nem vice-versa sem sinalização.
- [Risk] `logOperationId` nullable gera relatórios com lacunas → aceito por desenho (tratamento avulso não tem CRUD correspondente); ROPA deve tratar null explicitamente.
- [Risk] Introduzir `AuditSink` ao lado do `LogOperationService` duplica caminho de escrita → mitigar: sink genérico delega para o mesmo `LogOperationRepository`/serviço, sem segunda lógica de negócio; migração de chamadores é gradual (decorator primeiro, chamadores depois).
- [Risk] Anotações LGPD em DTOs vs Entidades → mitigado pela estratégia DTOs-primeiro; entidades só recebem quando DTO não existe ou não expõe o dado.

## Migration Plan

1. Entidade independente + repository corrigido → compila isolado.
2. Flyway aditivo `LGPD_AUDIT_ACCESS` (sem FK obrigatória para `LOG_OPERATION`; índice em `log_operation_id`, `user_id`, `operation`, `operation_timestamp`).
3. Porta+sink genérico (comportamento idêntico) → paridade provada por teste de caracterização contra `LOG_OPERATION` atual.
4. Decorator LGPD + troca de wiring do `LgpdAuditService` → paridade LGPD provada por teste com `logOperationId`.
5. Suítes `LogOperation*` e `Lgpd*` verdes; `git diff` auditado (nenhum arquivo genérico tocado).
6. **Documentar estratégia de anotações LGPD** nesta change (sem implementação em código).
7. Implementação das anotações em código Java: change(s) separada(s) posterior(es).

## Open Questions

- Transacionalidade: decorator em TX única ou `REQUIRES_NEW` no ramo LGPD? (Recomendado: única TX com rollback sinalizado; decidir no teste de caracterização.)
- `AuditSink` deve retornar `Long` (id genérico) ou `AuditResult`? (Recomendado começar com `Long` nullable; evoluir se métricas entrarem.)
- Detecção automática via reflexão: performance aceitável? (Cache de metadados de anotação recomendado.)
- `LgpdAuditHandler` como bean separado ou integrado no decorator? (Recomendado bean separado para reuso em validações de entrada.)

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
