# Spec: Auditoria LGPD Baseada em Ontologia (OWL 2 DL)

## Resumo Executivo

Transforma `LgpdAuditAccess` de armazenamento relacional para persistência ontológica OWL 2 DL, com validação SHACL shapes LGPD, geração automática de ROPA (Art. 30) via SPARQL, sincronização de consentimentos, validação de transferências internacionais e gestão de direitos do titular.

## Escopo

### Incluído
- Ontologia `lgpd-core.owl` com: `LgpdAuditEvent`, `LegalBasis` (CONSENT, EXPLICIT_CONSENT, LEGITIMATE_INTEREST, etc.), `PersonalDataCategory` (com `:SensitiveData`), `Purpose`, `Consent`, `Controller`, `DataSubject`, `InternationalTransfer`, `MechanismAdequacy`, `DataSubjectRight`, `DataSubjectRequest`
- Propriedades: `hasController`, `hasDataSubject`, `hasLegalBasis`, `concernsDataCategory`, `hasPurpose`, `hasConsent`, `hasRetentionPeriod`, `hasInternationalTransfer`, `hasExpiry`, `hasScope`, `isRevoked`, `revokedAt`, `grantedAt`
- SHACL shapes LGPD: base legal válida (Art. 7º), dado sensível requer consentimento explícito (Art. 11), consentimento vigente e não revogado, finalidade declarada, transferência internacional com mecanismo de adequação, minimização de dados
- ROPA automático via SPARQL (Art. 30 LGPD)
- Sincronização `LgpdConsent` → ontologia com vigência/escopo/revogação
- Serviço de direitos do titular (acesso, eliminação, portabilidade, retificação)
- Validador de transferências internacionais com mecanismos de adequação

### Não Incluído
- Substituição completa da tabela relacional `LGPD_AUDIT_ACCESS` (coexistência)
- Interface visual de compliance LGPD

## Arquitetura

```
LgpdAuditAccess / AuditContext (relacional)
    │
    ▼
LgpdOwlGenerator → gera axiomas OWL a partir do contexto LGPD
    │
    ▼
LgpdOwlRepository → SPARQL CRUD + queries LGPD (ROPA, base legal, consentimento)
    │
    ▼
LgpdShaclValidator → validação SHACL shapes LGPD
    │
    ▼
RopaGenerator → relatório ROPA (Art. 30) via SPARQL
    │
    ▼
ConsentOwlSync → sincroniza consentimento → ontologia
    │
    ▼
LgpdDataSubjectRightsService → direitos do titular (acesso, eliminação, portabilidade, retificação)
    │
    ▼
LgpdInternationalTransferValidator → valida transferências internacionais
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| LGPD-001 | Base legal deve ser uma das bases válidas do Art. 7º LGPD |
| LGPD-002 | Dados sensíveis requerem consentimento explícito ou interesse vital (Art. 11) |
| LGPD-003 | Consentimento deve estar vigente e não revogado |
| LGPD-004 | Finalidade deve estar declarada no consentimento/registro |
| LGPD-005 | Transferência internacional deve ter mecanismo de adequação definido |
| LGPD-006 | Dados afetados devem ser descritos explicitamente (minimização de dados) |
| LGPD-007 | Log de auditoria deve ter linhagem com LogOperation via PROV-O |
| LGPD-008 | Solicitação de direito do titular deve ter tipo e status definidos |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LgpdOwlGenerator` | Gera axiomas OWL a partir de `LgpdAuditAccess` / `AuditContext` |
| `LgpdOwlRepository` | SPARQL CRUD + queries LGPD (ROPA, base legal, consentimento) |
| `LgpdOwlSyncService` | Sync assíncrono relacional → ontológico |
| `LgpdShaclValidator` | Validação SHACL shapes LGPD |
| `RopaGenerator` | Gera relatório ROPA (Art. 30) via SPARQL |
| `ConsentOwlSync` | Sincroniza `LgpdConsent` → ontologia |
| `LgpdDataSubjectRightsService` | Gestão de direitos do titular |
| `LgpdInternationalTransferValidator` | Valida transferências internacionais |

## Dependências

- Jena TDB Local (armazenamento de triplas)
- OWL API + Openllet Reasoner (OWL 2 DL)
- SHACL (validação de constraints)
- SPARQL 1.1 (consultas semânticas)
- PROV-O (linhagem)

## Recursos

- **Arquivo ontologia**: `ia-core-security-service/src/main/resources/ontology/lgpd-core.owl`
- **Pacote Java**: `com.ia.core.security.service.lgpd.*`
- **Named graph**: `urn:ia-core:{tenant}:lgpd:events`
- **Configuração**: `ia-core.audit.lgpd.*`
- **Novas tabelas**: `LGPD_AUDIT_OWL_SYNC` (status sincronização)

## Referências

- **LGPD (Lei 13.709/2018)** — Arts. 6, 7, 9, 11, 15-20, 30, 33-34, 37
- **PROV-O** (W3C) — Provenance Ontology
- **SHACL** (W3C) — Shapes Constraint Language
- **OWL 2 DL + Openllet** — Raciocínio semântico
- **SPARQL 1.1** — Queries nativas

## Notas de refinamento (2026-12-21)

- **Stack faseado:** a Fase 1 usa OWL API + Openllet (já presentes no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é da ontologia OWL 2 DL; SHACL valida dados (ABox) e não substitui o reasoner.
- **Pacote existente:** reusar `com.ia.core.security.service.lgpd` (já existe), não criar `audit.lgpd`.
- **Minimização e retenção no triple store:** dados pessoais devem ser pseudonimizados e ter prazo de retenção/expurgo (LGPD arts. 6, 15-16).
- **Sync idempotente:** eventos duplicados não podem gerar triplas duplicadas.
