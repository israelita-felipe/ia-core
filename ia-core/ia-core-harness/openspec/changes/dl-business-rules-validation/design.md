# Design: Motor de Regras de Negócio Baseado em Description Logic (DL)

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **Jena 4.10** | Disponível em `ia-core-llm-service` |
| **OWL API** | Disponível via Jena |
| **Openllet Reasoner** | Implementa `OWLReasoningService` |
| **Jena TDB Local** | Configurado como storage padrão (`ia-core.owl.storage.type=tdb`) |
| **DefaultOwlService** | CRUD axiomas, parsing Manchester, validação |
| **OwlAxiomToFatoradoMapper** | DL → Matricial (`Node[g,a,t,c]`) |
| **Chain of Responsibility** | `AuditHandlerChain` com `LogOperationHandler`, `LgpdAuditHandler` |
| **ServiceValidator** | Interface `IServiceValidator<T>` para validações customizadas |

## Goals / Non-Goals

**Goals:**
1. CRUD de regras de negócio como axiomas OWL 2 DL (Manchester Syntax)
2. Organização por contexto (named graphs)
3. Validação de DTOs via reasoner (consistência + insatisfiabilidade)
3. Integração com `IServiceValidator` existente
4. Validação de sintaxe/consistência no CRUD de regras
5. Explicabilidade: insatisfiabilidade → explicação legível

**Non-Goals:**
- Substituir todas as validações existentes (coexistência com `ServiceValidator`)
- SHACL como validação primária (complementar apenas)
- Interface visual para regras (apenas API REST + futuramente UI)
- Reasoning temporal avançado (fase 2)

## Decisions

### D-01: Sintaxe dos Axiomas — **Manchester Syntax**
**Decisão:** Usar **OWL 2 Manchester Syntax** como formato padrão para entrada/saída de axiomas.

**Rationale:**
| Critério | Manchester | Functional | Turtle/RDF |
|----------|------------|------------|------------|
| Legibilidade humana | ⭐⭐⭐ | ⭐ | ⭐⭐ |
| Escrita manual | ⭐⭐⭐ | ⭐ | ⭐ |
| Parser OWL API | ✅ Nativo | ✅ Nativo | ✅ Nativo |
| Expressividade OWL 2 DL | ✅ Completa | ✅ Completa | ✅ Completa |
| Ferramentas (Protégé) | ✅ Nativo | Parcial | ✅ |

**Exemplo Manchester:**
```manchester
Class: ex:MenorDeIdade
  EquivalentTo: ex:Pessoa 
    and ex:dataNascimento some xsd:dateTime[> :now - "P18Y"^^xsd:duration]

Class: ex:PessoaValida
  EquivalentTo: not ex:MenorDeIdade
```

### D-02: Validação de Axioma no CRUD — **Parser Manchester + Consistency Check**
**Decisão:** Dupla validação no CRUD de regras:
1. **Sintaxe:** Parser Manchester (OWL API) → falha se malformado
2. **Consistência:** Adiciona axioma à ontologia do contexto + `reasoner.isConsistent()` → falha se contradiz regras existentes

**Fluxo:**
```
POST /dl-rules
    │
    ▼
1. Parse Manchester → OWLAxiom (falha 400 se erro sintaxe)
    │
    ▼
2. Cria ontologia temporária = ontologia_contexto + novo_axioma
    │
    ▼
3. reasoner.refreshReasoner(tempOntology)
    │
    ▼
4. reasoner.isConsistent() ? 
    ├─ false → 409 Conflict: "Regra contradiz regras existentes do contexto"
    └─ true  → Persiste regra + atualiza ontologia do contexto
```

### D-03: Contexto — **Named Graphs + ServiceValidator Integration**
**Decisão:** Contexto = **Named Graph** no triple store + **ServiceValidator** para injeção.

| Abordagem | Escolha | Rationale |
|-----------|---------|-----------|
| **Isolamento** | Named Graph por contexto (`context:cadastro`, `context:credito`) | SPARQL `FROM NAMED`, isolamento nativo, merge fácil |
| **Injeção** | `ServiceValidator` recebe `context` via `ValidationContext` | Reutiliza infraestrutura existente, não quebra chain |
| **Resolução** | `ValidationContextHolder` (ThreadLocal) ou parâmetro explícito | Flexível para sync/async |

**Estrutura no Triple Store:**
```turtle
# Grafo base (TBox compartilhada)
GRAPH <context:base> { ... classes DTO, propriedades ... }

# Grafo por contexto (regras específicas)
GRAPH <context:cadastro> { ... regras de cadastro ... }
GRAPH <context:credito>  { ... regras de crédito ... }

# Composição em tempo de validação
# FROM NAMED <context:base>
# FROM NAMED <context:cadastro>
```

### D-04: Sintaxe Temporal — **OWL 2 Datatype Restrictions + Indivíduo :Now**
**Decisão:** Usar **OWL 2 Datatype Restrictions** nativas + indivíduo `:Now` injetado.

**OWL 2 Datatype Restriction (suportado nativamente):**
```manchester
xsd:dateTime[> "2006-12-14"^^xsd:dateTime]  # maior que data fixa
xsd:dateTime[>= "2006-12-14"^^xsd:dateTime] # maior ou igual
```

**Para "agora - 18 anos" (dinâmico):**
```manchester
# Opção 1: Injetar :Now como indivíduo com :currentTime
Class: ex:MenorDeIdade
  EquivalentTo: ex:Pessoa 
    and ex:dataNascimento some xsd:dateTime[< :now]

# :Now a :CurrentTime ; :currentTime "2026-12-14T10:30:00"^^xsd:dateTime .
```

**Implementação:** Injetar `:Now` na ABox antes de cada validação.

### D-05: Validação de Sintaxe — **OWL API Manchester Parser**
**Decisão:** Usar `ManchesterOWLSyntaxParser` (OWL API) para validar antes de persistir.

```java
public class ManchesterSyntaxValidator {
    
    public ValidationResult validate(String axiom, Set<OWLAxiom> existingAxioms) {
        try {
            OWLOntology temp = ontologyFactory.createOntology();
            ManchesterOWLSyntaxParser parser = new ManchesterOWLSyntaxParser(
                temp.getOWLOntologyManager().getOWLDataFactory(),
                new ByteArrayInputStream(axiom.getBytes(StandardCharsets.UTF_8))
            );
            parser.parse(); // Lança ParseException se inválido
            
            // Testa consistência com axiomas existentes
            OWLOntology combined = mergeOntologies(existingAxioms, temp.getAxioms());
            return reasoner.checkConsistency(combined);
            
        } catch (ParseException e) {
            return ValidationResult.invalid("Sintaxe Manchester inválida: " + e.getMessage());
        }
    }
}
```

### D-06: Integração com ServiceValidator — **ValidationContext + ThreadLocal**
**Decisão:** `ValidationContext` passado explicitamente ou via `ValidationContextHolder`.

```java
// Contexto de validação
record ValidationContext(
    String context,           // "cadastro", "credito"
    String operation,         // "CREATE", "UPDATE", "DELETE"
    Map<String, Object> metadata // dados extras (user, requestId, etc)
) {}

// Holder para async/thread-local
class ValidationContextHolder {
    private static final ThreadLocal<ValidationContext> holder = new ThreadLocal<>();
    
    static void set(ValidationContext ctx) { holder.set(ctx); }
    static ValidationContext get() { return holder.get(); }
    static void clear() { holder.remove(); }
}

// Uso no ServiceValidator
@Component
class DlBusinessRuleValidator implements IServiceValidator<PessoaDTO> {
    
    @Override
    public void validate(PessoaDTO dto) {
        ValidationContext ctx = ValidationContextHolder.get();
        if (ctx != null) {
            dlValidationService.validate(ctx.context(), dto, PessoaDTO.class);
        }
    }
}

// Uso no Controller/Service
@PostMapping("/pessoas")
public Pessoa salvar(@Valid @RequestBody PessoaDTO dto) {
    ValidationContextHolder.set(new ValidationContext("cadastro", "CREATE", ...));
    try {
        return service.salvar(dto);
    } finally {
        ValidationContextHolder.clear();
    }
}
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
                        DL BUSINESS RULES LAYER
└─────────────────────────────────────────────────────────────────┘

┌──────────────┐    ┌──────────────────┐    ┌──────────────────────┐
│   DTOs       │───▶│ DtoToOwlMapper   │───▶│ TBox (classes DTO)   │
│ @DlClass     │    │ (reflection +    │    │ :Pessoa, :dataNasc   │
│ @DlProperty  │    │  annotations)    │    └──────────┬───────────┘
└──────────────┘    └──────────────────┘                 │
                                                         │
┌──────────────────┐    ┌──────────────────┐            │
│ RuleRegistry     │───▶│ OntologyBuilder  │◀───────────┘
│ (CRUD regras)    │    │ (merge TBox+ABox)│
└──────────────────┘    └────────┬─────────┘
                                 │
                    ┌────────────▼────────────┐
                    │   Ontologia Composta    │
                    │ FROM NAMED <context:base>│
                    │ FROM NAMED <context:ctx> │
                    └───────────┬─────────────┘
                                 │
                                 ▼
                    ┌──────────────────────┐
                    │   Openllet Reasoner   │
                    │  - isConsistent()     │
                    │  - getUnsatisfiable() │
                    │  - explain()          │
                    └───────────┬──────────┘
                                 │
                    ┌────────────▼────────────┐
                    │   ValidationResult      │
                    │ - consistent: boolean   │
                    │ - unsatisfiableClasses  │
                    │ - explanations          │
                    │ - bindings              │
                    └───────────┬─────────────┘
                                 │
                    ┌────────────▼────────────┐
                    │ ValidationException     │
                    │ (lançada se !consistent)│
                    └─────────────────────────┘
```

---

## Data Model

### Entidades Relacionais (Flyway)

```sql
-- Tabela de contextos
CREATE TABLE dl_context (
    id VARCHAR(100) PRIMARY KEY,        -- "cadastro", "credito"
    name VARCHAR(200) NOT NULL,
    description TEXT,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Tabela de regras
CREATE TABLE dl_rule (
    id VARCHAR(100) PRIMARY KEY,        -- "pessoa-menor-18"
    context_id VARCHAR(100) NOT NULL REFERENCES dl_context(id),
    name VARCHAR(200) NOT NULL,
    description TEXT,
    axiom_text TEXT NOT NULL,           -- Manchester Syntax
    priority INTEGER DEFAULT 0,
    active BOOLEAN DEFAULT true,
    version INTEGER DEFAULT 1,
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Versionamento de regras
CREATE TABLE dl_rule_version (
    id BIGSERIAL PRIMARY KEY,
    rule_id VARCHAR(100) NOT NULL REFERENCES dl_rule(id),
    axiom_text TEXT NOT NULL,
    version INTEGER NOT NULL,
    changed_by VARCHAR(100),
    changed_at TIMESTAMP DEFAULT NOW(),
    change_reason TEXT
);

-- Log de validações
CREATE TABLE dl_validation_log (
    id BIGSERIAL PRIMARY KEY,
    context_id VARCHAR(100) NOT NULL REFERENCES dl_context(id),
    dto_type VARCHAR(200) NOT NULL,     -- "com.ex.PessoaDTO"
    dto_json JSONB NOT NULL,            -- snapshot do DTO validado
    consistent BOOLEAN NOT NULL,
    unsatisfiable_classes TEXT[],       -- classes insatisfatíveis
    explanations TEXT[],                -- explicações legíveis
    bindings JSONB,                     -- valores que causaram violação
    execution_time_ms INTEGER,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Índices
CREATE INDEX idx_dl_rule_context ON dl_rule(context_id);
CREATE INDEX idx_dl_validation_log_context ON dl_validation_log(context_id);
CREATE INDEX idx_dl_validation_log_created ON dl_validation_log(created_at);
```

---

## API REST (OpenAPI)

### Contexto
```yaml
# POST /dl-contexts
# GET /dl-contexts
# GET /dl-contexts/{id}
# PUT /dl-contexts/{id}
# DELETE /dl-contexts/{id}
```

### Regras
```yaml
# POST /dl-rules
# Body:
{
  "id": "pessoa-menor-18",
  "contextId": "cadastro",
  "name": "Impede menor de 18 anos",
  "description": "Pessoa com idade < 18 anos não pode ser cadastrada",
  "axiom": "Class: ex:MenorDeIdade\n  EquivalentTo: ex:Pessoa and ex:dataNascimento some xsd:dateTime[> :now - \"P18Y\"^^xsd:duration]\n\nClass: ex:PessoaValida\n  EquivalentTo: not ex:MenorDeIdade",
  "priority": 10,
  "active": true
}

# GET /dl-rules?contextId=cadastro
# GET /dl-rules/{id}
# PUT /dl-rules/{id}
# DELETE /dl-rules/{id}

# POST /dl-rules/validate
# Body: { "axiom": "...", "contextId": "cadastro" }
# Response: { "valid": true, "errors": [] } ou { "valid": false, "errors": ["..."] }

# POST /dl-rules/{id}/test
# Body: { "dto": { "dataNascimento": "2010-01-01" }, "dtoType": "PessoaDTO" }
# Response: { "consistent": false, "explanations": [...], "bindings": {...} }
```

---

## Dependencies

### Maven (ia-core-service)
```xml
<dependencies>
    <!-- Jena + OWL API (já em ia-core-llm-service) -->
    <dependency>
        <groupId>org.apache.jena</groupId>
        <artifactId>jena-arq</artifactId>
    </dependency>
    <dependency>
        <groupId>org.apache.jena</groupId>
        <artifactId>jena-tdb</artifactId>
    </dependency>
    
    <!-- Openllet Reasoner (já em ia-core-llm-service) -->
    <dependency>
        <groupId>com.github.openllet</groupId>
        <artifactId>openllet-owlapi</artifactId>
        <version>2.6.4</version>
    </dependency>
    
    <!-- Manchester Parser (parte do OWL API) -->
    <dependency>
        <groupId>net.sourceforge.owlapi</groupId>
        <artifactId>owlapi-parsers</artifactId>
        <version>5.1.22</version>
    </dependency>
    
    <!-- Validation (jakarta) -->
    <dependency>
        <groupId>jakarta.validation</groupId>
        <artifactId>jakarta.validation-api</artifactId>
    </dependency>
</dependencies>
```

---

## Module Structure

```
ia-core-service/
├── src/main/java/com/ia/core/security/service/dl/
│   ├── annotation/
│   │   ├── DlClass.java
│   │   ├── DlProperty.java
│   │   └── DlContext.java
│   ├── mapper/
│   │   └── DtoToOwlMapper.java
│   ├── rule/
│   │   ├── BusinessRuleRegistry.java
│   │   ├── Rule.java
│   │   ├── RuleRepository.java
│   │   ├── RuleService.java
│   │   ├── RuleValidator.java
│   │   └── RuleController.java
│   ├── context/
│   │   ├── DlContext.java
│   │   ├── OntologyContextManager.java
│   │   └── ValidationContext.java
│   ├── validation/
│   │   ├── DlValidationService.java
│   │   ├── DlValidationException.java
│   │   ├── ValidationResult.java
│   │   └── DlValidationServiceImpl.java
│   ├── validator/
│   │   └── DlBusinessRuleValidator.java
│   └── config/
│       └── DlBusinessRulesConfiguration.java
└── src/main/resources/db/migration/
    ├── V20261214001__create_dl_context_table.sql
    ├── V20261214002__create_dl_rule_table.sql
    ├── V20261214003__create_dl_rule_version_table.sql
    └── V20261214004__create_dl_validation_log_table.sql
```

---

## Tasks (Resumo)

| Fase | Tasks |
|------|-------|
| **1. Model & Annotations** | T-010: Anotações `@DlClass`, `@DlProperty`, `@DlContext`<br>T-011: Entidades JPA `DlContext`, `DlRule`, `DlRuleVersion`, `DlValidationLog`<br>T-012: Flyway migrations (4 scripts) |
| **2. Mapper & Ontology** | T-020: `DtoToOwlMapper` (reflection + anotações → TBox)<br>T-021: `OntologyContextManager` (named graphs por contexto)<br>T-022: `OntologyBuilder` (merge TBox + ABox + contexto) |
| **3. Rule Registry** | T-030: `BusinessRuleRegistry` (CRUD + versionamento)<br>T-031: `RuleValidator` (Manchester parser + consistency check)<br>T-032: REST Controller (CRUD + validate + test endpoints) |
| **4. Validation Engine** | T-040: `DlValidationService` (orchestration)<br>T-041: `ValidationResult` + `ValidationException`<br>T-042: Integração `OpenlletReasoner` (consistency + unsatisfiable + explain) |
| **5. Integration** | T-050: `DlBusinessRuleValidator` (implementa `IServiceValidator`)<br>T-051: `ValidationContextHolder` (ThreadLocal)<br>T-052: Configuração condicional `@ConditionalOnProperty(ia-core.dl.enabled)` |
| **5. Observability** | T-060: Métricas Prometheus (validações, tempo, erros)<br>T-061: Log estruturado de validações (auditoria) |
| **6. Tests** | T-070: Unit tests (mapper, validator, parser)<br>T-071: Integration tests (validação completa DTO → reasoner)<br>T-072: Testes de performance (cache, async) |

---

## Riscos e Mitigação (Resumo)

| Risco | Mitigação |
|-------|-----------|
| **Reasoner lento** | Cache de ontologia compilada por contexto; `@Async` validation; incremental reasoning |
| **Axioma inválido** | Parser Manchester valida no CRUD; teste de consistência antes de persistir |
| **Conflito regras** | Consistency check no CRUD (testa nova regra + regras existentes do contexto) |
| **Performance** | Cache de ontologia compilada por contexto; TDB local rápido; `@Async` para validação não-bloqueante |
| **Aprendizado Manchester** | Templates no CRUD; validação em tempo real; exemplos na documentação |