# Spec: Motor de Regras de Negócio Baseado em Description Logic (DL)

## Resumo Executivo

Implementa motor de validação de regras de negócio baseado em Description Logic (OWL 2 DL). Permite cadastrar regras como axiomas OWL, organizar por contexto, e validar DTOs via reasoner (Openllet) detectando inconsistências, insatisfatibilidade e contradições.

## Escopo

### Incluído
- Anotações `@DlClass`, `@DlProperty`, `@DlContext` para mapeamento DTO → OWL
- Entidades JPA `DlContext`, `DlRule`, `DlRuleVersion`, `DlValidationLog` + Flyway migrations
- `DtoToOwlMapper` para geração de TBox a partir de DTOs anotados
- `OntologyContextManager` com named graphs por contexto no Jena TDB
- `OntologyBuilder` para composição de ontologia base + contexto + ABox
- `BusinessRuleRegistry` com CRUD de regras + versionamento automático
- `RuleValidator` com parser Manchester + consistência via reasoner
- `DlValidationService` com pipeline: DTO → ABox → Compose → Reasoner → Resultado
- `ValidationResult`, `ValidationException`, `ValidationContext`, `ValidationContextHolder`
- `DlBusinessRuleValidator` integrando com `IServiceValidator` existente
- `DlAuditHandler` para auditoria na Chain of Responsibility
- Métricas Prometheus (`dl_validation_total`, `dl_validation_duration_seconds`, etc.)
- Feature flag `ia-core.dl.enabled`

### Não Incluído
- Substituição completa de `ServiceValidator` existente (coexistência)
- Interface visual para regras (apenas API REST)
- Reasoning temporal avançado (fase 2)
- SHACL como validação primária

## Arquitetura

```
DTOs (@DlClass/@DlProperty)
    │
    ▼
DtoToOwlMapper → TBox (:Pessoa, :dataNascimento)
    │
    ▼
RuleRegistry (axiomas OWL por contexto)
    │
    ▼
OntologyBuilder: FROM NAMED <context:base> + FROM NAMED <context:ctx> + ABox
    │
    ▼
Openllet Reasoner → isConsistent() + getUnsatisfiableClasses() + explain()
    │
    ▼
ValidationResult (consistent, unsatisfiableClasses, explanations, bindings)
    │
    ▼
ValidationException (se !consistent) ← integracao com IServiceValidator
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| RN-DL-001 | Anotações obrigatórias para DTOs validados via DL |
| RN-DL-002 | Contexto obrigatório para regras |
| RN-DL-003 | Log obrigatório para validações (auditoria) |
| RN-DL-004 | Mapper deve suportar restrições datatype OWL 2 |
| RN-DL-005 | Contextos isolados via named graphs |
| RN-DL-006 | Builder deve injetar :Now antes de validar |
| RN-DL-007 | CRUD de regras deve validar sintaxe + consistência |
| RN-DL-008 | Validação de axioma: parser Manchester + consistency check |
| RN-DL-009 | Contexto de validação via ThreadLocal ou parâmetro explícito |
| RN-DL-010 | Pipeline: DTO → ABox → Compose → Reasoner → Resultado |
| RN-DL-011 | Integração transparente com IServiceValidator existente |
| RN-DL-012 | Log de auditoria assíncrono |
| RN-DL-013 | Cache de ontologia por contexto obrigatório |
| RN-DL-014 | Validação assíncrona opcional |
| RN-DL-015 | Handler de auditoria na chain após LGPD |
| RN-DL-016 | Métricas Prometheus obrigatórias |
| RN-DL-017 | Feature flag para habilitar/desabilitar |
| RN-DL-018 | Documentação de anotações obrigatória |

## Dependências

- Jena 4.10 + Jena TDB Local (armazenamento de ontologias)
- OWL API + OWL API Parsers (Manchester Syntax Parser)
- Openllet 2.6.4 (OWL 2 DL Reasoner)
- Jakarta Validation API
- Guava Cache / Caffeine (cache de ontologia compilada)

## Modelos de Dados

### Tabelas Relacionais (Flyway)

- `dl_context` — contextos de validação
- `dl_rule` — regras de negócio (axiomas Manchester)
- `dl_rule_version` — versionamento de regras
- `dl_validation_log` — log de execuções de validação

### Estrutura de Ontologia (Jena TDB)

- Grafo base: `GRAPH <context:base>` (classes DTO, propriedades)
- Grafos por contexto: `GRAPH <context:cadastro>`, `GRAPH <context:credito>`
- Composição em validação: `FROM NAMED <context:base> FROM NAMED <context:ctx>`

## Referências

- **OWL 2 Manchester Syntax** (W3C)
- **OWL 2 Direct Semantics**
- **Openllet Reasoner** (OWL 2 DL)
- **Jena TDB** (Triple Store)
- **PROV-O** (Provenance Ontology)
- **SHACL** (validação complementar)
