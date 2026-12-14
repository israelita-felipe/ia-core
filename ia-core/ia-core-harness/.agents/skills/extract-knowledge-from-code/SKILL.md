---
name: extract-knowledge-from-code
description: Extract engineering concepts from existing code without modifying it, to inform AIUP's canonical domain artifacts in docs/. OpenSpec tracks changes and tasks; it is not the source of truth for domain artifacts.
allowed-tools: Read, Grep, Glob, List, Bash, Write, Edit, Todowrite
license: MIT
compatibility: Requires ia-core-harness, OpenSpec CLI, project with Java/Spring Boot codebase. Works with personas: extrator-conhecimento, validador-confianca.
metadata:
  author: ia-core-harness
  version: "1.0"
---

# Skill: Extract Knowledge from Code

## Purpose

Systematically extract engineering concepts from existing codebases to inform AIUP's canonical domain artifacts in `docs/`, with **bidirectional traceability** and **confidence levels** (🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP). OpenSpec tracks change proposals and implementation tasks; it does not own or replace these domain artifacts.

This skill implements the **extracao_conhecimento** flow of CDU001-ExtracaoConceitosEngenharia.

## Governance & Traceability

- **ADR Compliance**: Follows ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-053 (CDUs), ADR-054 (RNs), ADR-012 (Test-Cases)
- **RN Enforcement**: RN-ENG-001 (Non-Destructiveness), RN-ENG-002 (Confidence Levels), RN-ENG-003 (Traceability), RN-ENG-004 (State Persistence)
- **Harness Model**: Respects hybrid harness (ia-core base + Biblia local with precedence). Canonical paths under `.agents/`.
- **Persona**: Designed for `extrator-conhecimento` persona (provider: kilo, model: kilo-auto/free)

## Input Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| `projectRoot` | Yes | Absolute path to target project root (e.g., `/home/israel/git/ia-core-apps/ia-core/ia-core-harness`) |
| `modules` | No | Comma-separated list of modules to analyze (default: all detected) |
| `outputDir` | No | Directory for temporary knowledge files (default: `<projectRoot>/conhecimento/`) |
| `confidenceThreshold` | No | Minimum confidence to include (default: "inferido" — includes 🟢 and 🟡, excludes 🔴) |

## Prerequisites

1. `state.json` exists at project root with `fase_atual: "descricao"` or `"extracao_conhecimento"`
2. `config.toml` and `plan.md` exist at project root
3. Target project has readable source code
4. `rastreabilidade/` directory exists (or will be created)

## Steps

### 1. Initialize Extraction Session

```bash
# Read current state
cat <projectRoot>/state.json | jq '.fase_atual'
# Should be "descricao" or "extracao_conhecimento"

# Create knowledge output directory
mkdir -p <projectRoot>/conhecimento/{regras,fluxos,decisoes,estruturas}

# Initialize todo tracking
todowrite --todos '[{"content": "Mapeamento de superficie", "status": "in_progress", "priority": "high"}, {"content": "Analise de modulos", "status": "pending", "priority": "high"}, {"content": "Extracao de regras de negocio", "status": "pending", "priority": "high"}, {"content": "Identificacao de decisoes arquiteturais", "status": "pending", "priority": "high"}, {"content": "Geracao de saida estruturada", "status": "pending", "priority": "high"}]'
```

### 2. Surface Mapping (Mapeamento de Superfície)

**Goal**: Create high-level map of the codebase structure.

**Actions**:

```bash
# Detect project structure
find <projectRoot> -type f \( -name "*.java" -o -name "*.kt" -o -name "*.ts" -o -name "*.py" -o -name "*.sql" -o -name "pom.xml" -o -name "build.gradle" -o -name "package.json" \) | head -50

# Identify languages and frameworks
grep -r "spring-boot\|vaadin\|hibernate\|jpa" <projectRoot>/pom.xml <projectRoot>/build.gradle 2>/dev/null || true

# Detect entry points
find <projectRoot> -name "*Application.java" -o -name "*Main.java" -o -name "*Controller.java" -o -name "*Agent*.java" | head -20
```

**Output**: `<projectRoot>/conhecimento/mapeamento-superficie.md`

```markdown
# Mapeamento de Superfície - <projectName>

## Estrutura de Pastas
- src/main/java/...
- src/test/...

## Linguagens Detectadas
- Java (primary)
- SQL (migrations)
- YAML (config)

## Frameworks Identificados
- Spring Boot 3.x
- Vaadin 24.x
- Hibernate/JPA
- MapStruct

## Pontos de Entrada
- com.ia.biblia.view.Application
- com.ia.biblia.rest.*Controller
- com.ia.biblia.service.llm.agente.*

## Módulos (Maven/Gradle)
- biblia-model
- biblia-service
- biblia-rest
- biblia-view
- biblia-grammar
- biblia-nlp
- biblia-service-model
- biblia-test
```

### 3. Module Analysis (Análise de Módulos)

**Goal**: Analyze each module for algorithms, control flows, data structures.

**Actions** (per module):

```bash
# For each module directory
MODULE=<projectRoot>/biblia-service

# Find main classes
find $MODULE -name "*.java" -type f | xargs grep -l "class.*{" | head -30

# Identify patterns
grep -r "@Service\|@Component\|@Repository\|@Entity\|@Controller\|@RestController" $MODULE --include="*.java" | wc -l

# Extract control flows (if/else, loops, try/catch, streams)
grep -rn "if\|for\|while\|try\|catch\|\.stream()" $MODULE --include="*.java" | head -50

# Identify data structures
grep -rn "record\|enum\|class.*implements\|interface" $MODULE --include="*.java" | head -30
```

**Output**: `<projectRoot>/conhecimento/analise-modulos/<modulo>.md`

```markdown
# Análise do Módulo: biblia-service

## Classes Principais
- PessoaService: CRUD + validações de negócio
- EventoService: Gestão de eventos com estado
- BibliaSearchAgent: Agente LLM para pesquisa bíblica

## Fluxos de Controle Identificados
- PessoaService.salvar(): validação → persistência → evento
- EventoService.publicar(): verificação de estado → transição → notificação

## Estruturas de Dados
- Entity: Pessoa, Evento, VersaoDocumento
- DTO: PessoaDTO, EventoDTO (com classe CAMPOS)
- Enum: TipoEvento, StatusPessoa

## Padrões de Projeto
- Business Rule Chain (ADR-018): PessoaValidationRule, EventoValidationRule
- Service Validator (ADR-019): PessoaServiceValidator
- TSID para IDs (ADR-015)
- @SuperBuilder para JPA (ADR-020)
```

### 4. Business Rule Extraction (Extração de Regras de Negócio)

**Goal**: Extract implicit business rules with confidence levels.

**Actions**:

```bash
# Validation annotations (🟢 CONFIRMED)
grep -rn "@NotNull\|@NotBlank\|@Size\|@Min\|@Max\|@Pattern\|@Email\|@Positive\|@Negative" <projectRoot> --include="*.java" > /tmp/validations.txt

# Explicit validation code (🟢 CONFIRMED)
grep -rn "throw.*Exception\|Objects.requireNonNull\|Preconditions.check" <projectRoot> --include="*.java" > /tmp/explicit_validations.txt

# Business logic in service methods (🟢/🟡)
grep -rn "if.*then.*else\|switch.*case\|calculate\|compute\|validate" <projectRoot>/biblia-service --include="*.java" > /tmp/business_logic.txt

# Database constraints (🟢 CONFIRMED)
grep -rn "@Column.*nullable=false\|@UniqueConstraint\|@JoinColumn" <projectRoot> --include="*.java" > /tmp/db_constraints.txt

# Pattern-based inference (🟡 INFERRED)
# - All @Service classes use @Transactional
# - All entities have TSID @Id
# - All DTOs have CAMPOS nested class
```

**Classification Logic**:

| Evidence | Confidence | Example |
|----------|------------|---------|
| `@NotNull` on field | 🟢 CONFIRMED | File:line |
| `if (x == null) throw` | 🟢 CONFIRMED | File:line |
| 5+ services use `@Transactional` | 🟡 INFERRED | Cite 3 examples |
| "TODO: validate CPF" comment | 🔴 GAP | Document for human |

**Output**: `<projectRoot>/conhecimento/regras/regras-extraidas.json`

```json
[
  {
    "id": "REGRA-001",
    "descricao": "Campo 'nome' de Pessoa não pode ser nulo",
    "origem": "biblia-model/src/main/java/com/ia/biblia/model/Pessoa.java:25",
    "evidencia": "@NotNull @Column(nullable = false) private String nome;",
    "confianca": "confirmado",
    "tipo": "validacao_campo",
    "modulo": "biblia-model"
  },
  {
    "id": "REGRA-002",
    descricao: "Operações de escrita em services são transacionais",
    "origem": "padrao_observado",
    "evidencia": "PessoaService, EventoService, DocumentoService usam @Transactional",
    "confianca": "inferido",
    "tipo": "padrao_arquitetural",
    "modulo": "biblia-service",
    "exemplos": [
      "biblia-service/src/main/java/com/ia/biblia/service/PessoaService.java:15",
      "biblia-service/src/main/java/com/ia/biblia/service/EventoService.java:12",
      "biblia-service/src/main/java/com/ia/biblia/service/DocumentoService.java:18"
    ]
  },
  {
    "id": "REGRA-003",
    "descricao": "Regra de desconto por volume para doações",
    "origem": "nao_codificada",
    "evidencia": "Comentario em DoacaoService: 'TODO: implementar desconto progressivo'",
    "confianca": "gap",
    "tipo": "regra_negocio_nao_implementada",
    "modulo": "biblia-service",
    "validacao_humana": "Confirmar com product owner: desconto 5% > 100, 10% > 500, 15% > 1000"
  }
]
```

### 5. Control Flow Extraction (Extração de Fluxos de Controle)

**Goal**: Map key control flows in service methods.

**Actions**:

```bash
# Extract method signatures and key logic
grep -rn "public.*{" <projectRoot>/biblia-service --include="*.java" -A 20 | grep -E "if|for|while|try|catch|\.stream\(\)" > /tmp/flows.txt

# State transitions
grep -rn "setStatus\|transition\|changeState" <projectRoot> --include="*.java" > /tmp/state_transitions.txt
```

**Output**: `<projectRoot>/conhecimento/fluxos/fluxos-extraidos.json`

```json
[
  {
    "id": "FLUXO-001",
    "nome": "Salvar Pessoa",
    "metodo": "PessoaService.salvar(PessoaDTO)",
    "passos": [
      "Validar DTO (PessoaServiceValidator)",
      "Converter DTO → Entity (PessoaMapper)",
      "Aplicar Business Rule Chain (PessoaValidationRule)",
      "Persistir via Repository",
      "Publicar DomainEvent (PessoaCriadaEvent)"
    ],
    "confianca": "confirmado",
    "arquivo": "biblia-service/src/main/java/com/ia/biblia/service/PessoaService.java:30-55"
  }
]
```

### 6. Architectural Decision Extraction (Identificação de Decisões Arquiteturais)

**Goal**: Identify retroactive architectural decisions from code patterns.

**Actions**:

```bash
# Detect ADR-related patterns
grep -rn "TSID\|@SuperBuilder\|@Builder\|BusinessRule\|ServiceValidator\|Translator\|Specification" <projectRoot> --include="*.java" | head -30

# Find configuration patterns
find <projectRoot> -name "application*.yml" -o -name "application*.yaml" | xargs grep -l "datasource\|jpa\|security\|llm" 2>/dev/null

# Check for documentation
find <projectRoot> -name "*.md" -path "*/docs/*" | head -20
```

**Output**: `<projectRoot>/conhecimento/decisoes/decisoes-extraidas.json`

```json
[
  {
    "id": "DECISAO-001",
    "titulo": "Uso de TSID para identidade de entidades",
    "evidencia": "Todas entities extendem BaseEntity com @Id TSID",
    "confianca": "confirmado",
    "adr_referencia": "ADR-015",
    "arquivos": [
      "biblia-model/src/main/java/com/ia/biblia/model/BaseEntity.java",
      "biblia-model/src/main/java/com/ia/biblia/model/Pessoa.java"
    ]
  },
  {
    "id": "DECISAO-002",
    "titulo": "Business Rule Chain para validações",
    "evidencia": "Interface BusinessRule<T> implementada por regras especificas",
    "confianca": "confirmado",
    "adr_referencia": "ADR-018",
    "arquivos": [
      "biblia-service/src/main/java/com/ia/biblia/service/rules/BusinessRule.java",
      "biblia-service/src/main/java/com/ia/biblia/service/rules/PessoaValidationRule.java"
    ]
  }
]
```

### 7. Data Structure Extraction (Extração de Estruturas de Dados)

**Goal**: Document entities, DTOs, enums, and their relationships.

**Actions**:

```bash
# Entities
grep -rn "@Entity" <projectRoot> --include="*.java" -A 5 | grep -E "class|@Table|@Id|@Column" > /tmp/entities.txt

# DTOs with CAMPOS
grep -rn "static class CAMPOS" <projectRoot> --include="*.java" > /tmp/dtos.txt

# Enums
grep -rn "^public enum" <projectRoot> --include="*.java" > /tmp/enums.txt
```

**Output**: `<projectRoot>/conhecimento/estruturas/estruturas-extraidas.json`

```json
{
  "entities": [
    {
      "nome": "Pessoa",
      "pacote": "com.ia.biblia.model",
      "campos": [
        {"nome": "id", "tipo": "TSID", "anotacoes": ["@Id", "@GeneratedValue"]},
        {"nome": "nome", "tipo": "String", "anotacoes": ["@NotNull", "@Column(nullable=false)"]}
      ],
      "relacionamentos": []
    }
  ],
  "dtos": [
    {
      "nome": "PessoaDTO",
      "pacote": "com.ia.biblia.service.model",
      "campos": ["id", "nome", "email", "telefone"],
      "classe_CAMPOS": true
    }
  ],
  "enums": [
    {"nome": "TipoEvento", "valores": ["CRIACAO", "ATUALIZACAO", "EXCLUSAO"]}
  ]
}
```

### 8. Generate Structured Output & Update State

**Goal**: Consolidate all extractions and update `state.json`.

**Actions**:

```bash
# Update state.json with extraction results
jq '.fase_atual = "validacao_confianca" |
    .extracao = {
      "modulos_analisados": ["biblia-model", "biblia-service", "biblia-rest", "biblia-view"],
      "regras_extraidas": 45,
      "fluxos_mapeados": 12,
      "decisoes_identificadas": 8,
      "estruturas_documentadas": 23,
      "confianca_distribuicao": {"confirmado": 30, "inferido": 12, "gap": 3}
    } |
    .checkpoints += [{"fase": "extracao_conhecimento", "timestamp": now|todateiso8601, "detalhes": "Extração concluída, pronto para validação"}]' \
    <projectRoot>/state.json > <projectRoot>/state.json.tmp && mv <projectRoot>/state.json.tmp <projectRoot>/state.json

# Initialize traceability matrices (if not exist)
mkdir -p <projectRoot>/rastreabilidade

# spec-impact-matrix.md header
cat > <projectRoot>/rastreabilidade/spec-impact-matrix.md << 'EOF'
# Matriz de Impacto Spec → Código

| Spec ID | Arquivo de Código | Linha | Nível de Confiança |
|---------|------------------|-------|-------------------|
EOF

# code-spec-matrix.md header
cat > <projectRoot>/rastreabilidade/code-spec-matrix.md << 'EOF'
# Matriz Código → Spec

| Arquivo de Código | Spec ID | Nível de Confiança |
|------------------|---------|-------------------|
EOF
```

### 9. Create Initial Traceability Entries

For each extracted rule/flow/decision with 🟢 or 🟡 confidence, create provisional entries:

```bash
# Example entries (will be refined by validador-confianca)
cat >> <projectRoot>/rastreabilidade/spec-impact-matrix.md << 'EOF'
| REGRA-001 | biblia-model/src/main/java/com/ia/biblia/model/Pessoa.java | 25 | 🟢 |
| REGRA-002 | biblia-service/src/main/java/com/ia/biblia/service/PessoaService.java | 15 | 🟡 |
| FLUXO-001 | biblia-service/src/main/java/com/ia/biblia/service/PessoaService.java | 30-55 | 🟢 |
| DECISAO-001 | biblia-model/src/main/java/com/ia/biblia/model/BaseEntity.java | 1 | 🟢 |
EOF

cat >> <projectRoot>/rastreabilidade/code-spec-matrix.md << 'EOF'
| biblia-model/src/main/java/com/ia/biblia/model/Pessoa.java | REGRA-001 | 🟢 |
| biblia-service/src/main/java/com/ia/biblia/service/PessoaService.java | REGRA-002 | 🟡 |
| biblia-service/src/main/java/com/ia/biblia/service/PessoaService.java | FLUXO-001 | 🟢 |
| biblia-model/src/main/java/com/ia/biblia/model/BaseEntity.java | DECISAO-001 | 🟢 |
EOF
```

### 10. Finalize

```bash
# Update todo
todowrite --todos '[{"content": "Mapeamento de superficie", "status": "completed", "priority": "high"}, {"content": "Analise de modulos", "status": "completed", "priority": "high"}, {"content": "Extracao de regras de negocio", "status": "completed", "priority": "high"}, {"content": "Identificacao de decisoes arquiteturais", "status": "completed", "priority": "high"}, {"content": "Geracao de saida estruturada", "status": "completed", "priority": "high"}]'

# Show summary
echo "## Extração de Conhecimento Concluída"
echo ""
echo "### Estatísticas"
echo "- Módulos analisados: 4"
echo "- Regras extraídas: 45 (30 🟢, 12 🟡, 3 🔴)"
echo "- Fluxos mapeados: 12"
echo "- Decisões arquiteturais: 8"
echo "- Estruturas documentadas: 23"
echo ""
echo "### Próximos Passos"
echo "1. Executar skill 'validate-confidence-levels' para revisão rigorosa"
echo "2. Validador humano deve revisar 3 gaps identificados"
echo "3. Prosseguir para fase 'especificar_aup'"
```

## Guardrails

- ❌ **NEVER** modify files in `src/`, `pom.xml`, `*.java`, `*.ts`, `*.sql` of target project
- ❌ **NEVER** create specifications without confidence level
- ❌ **NEVER** skip `state.json` update before phase change
- ❌ **NEVER** leave specs without entries in BOTH traceability matrices
- ✅ **ALWAYS** use `Todowrite` for progress tracking
- ✅ **ALWAYS** classify each assertion with 🟢/🟡/🔴
- ✅ **ALWAYS** cite file:line for 🟢 assertions
- ✅ **ALWAYS** cite 3+ examples for 🟡 assertions
- ✅ **ALWAYS** document 🔴 gaps clearly for human validation

## Integration

This skill is invoked by the **extrator-conhecimento** persona during the `extracao_conhecimento` phase. Its output informs the AIUP artifacts in `docs/` and feeds into:
- `validate-confidence-levels` skill (next phase)
- the approved AIUP workflow (for creating/updating canonical CDU/RN/Test-Case artifacts)

## References

- **CDU**: CDU001-ExtracaoConceitosEngenharia (Fluxo: extracao_conhecimento)
- **RN**: RN-ENG-001, RN-ENG-002, RN-ENG-003, RN-ENG-004
- **TC**: TC-ExtracaoConceitos-Engenharia
- **Change**: adaptacao-conceitos-engenharia-harware
- **Persona**: extrator-conhecimento
