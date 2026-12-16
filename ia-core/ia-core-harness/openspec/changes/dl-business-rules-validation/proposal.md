# Proposal: Motor de Regras de Negócio Baseado em Description Logic (DL)

## Why

### Problema Atual
- Regras de negócio espalhadas em código Java (ServiceValidator, anotações, if/else)
- Difícil manutenção, auditoria e evolução de regras complexas
- Impossível detectar contradições entre regras (ex: regra A exige X, regra B proíbe X)
- Falta de explicabilidade: por que uma validação falhou?
- Regras não versionadas, não testáveis isoladamente, não reutilizáveis entre contextos

### Oportunidade
O ia-core já possui infraestrutura completa para ontologias:
- **Jena 4.10** + **OWL API** + **Openllet Reasoner** (OWL 2 DL completo)
- **Jena TDB Local** (arquivo) para armazenamento
- **OwlAxiomToFatoradoMapper** para representação matricial
- **DefaultOwlService** para CRUD de axiomas e validação
- **Chain of Responsibility** para auditoria (extensível)

### Solução: Motor de Regras Baseado em DL
Transformar regras de negócio em **axiomas OWL 2 DL**, organizados por **contexto**, validados via **reasoner (Openllet)**.

| Conceito Atual | Representação DL |
|----------------|------------------|
| DTO (Pessoa) | Classe `:Pessoa` + propriedades (`:dataNascimento`, `:nome`) |
| Regra "menor 18 = erro" | Classe `:MenorDeIdade ≡ Pessoa ⊓ ∃dataNascimento.(> now() - 18 anos)` |
| Validação | Consistência + Insatisfiabilidade (`:PessoaValida ≡ ¬MenorDeIdade`) |
| Contexto | Named Graph / Ontologia modular (`context:cadastro`, `context:credito`) |
| Exceção de negócio | Insatisfiabilidade detectada → `ValidationException` com explicação |

## What Changes

### Novos Módulos/Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `DtoToOwlMapper` | Reflection → Classe OWL + DataProperty/ObjectProperty (anotações `@DlClass`, `@DlProperty`) |
| `BusinessRuleRegistry` | CRUD de regras: `Rule { id, context, axiomDL, priority, active, version }` |
| `OntologyContextManager` | Named graphs por contexto (`context:cadastro`, `context:credito`) |
| `DlValidationService` | Orquestra: DTO + Contexto → Ontologia (TBox+ABox) → Reasoner → Resultado |
| `ValidationException` | Exceção rica: `unsatisfiableClasses`, `contradictions`, `explanations`, `bindings` |
| `RuleValidator` | Valida sintaxe do axioma (parser Manchester) antes de persistir |

### APIs REST (CRUD de Regras)

| Endpoint | Descrição |
|----------|-----------|
| `POST /dl-rules` | Cria regra (valida sintaxe + consistência com regras existentes do contexto) |
| `GET /dl-rules/{id}` | Busca regra por ID |
| `PUT /dl-rules/{id}` | Atualiza regra (revalida) |
| `DELETE /dl-rules/{id}` | Remove regra (soft delete) |
| `GET /dl-rules?context={ctx}` | Lista regras por contexto |
| `POST /dl-rules/validate` | Valida axioma sem persistir (teste) |
| `POST /dl-rules/{id}/test` | Testa regra contra DTO de exemplo |

### Validação de DTOs

```java
// Em ServiceValidator ou SaveSecuredBaseService
dlValidationService.validate("cadastro", pessoaDTO, Pessoa.class);
// Lança ValidationException se inconsistente:
// - unsatisfiableClasses: { :PessoaValida }
// - explanations: ["Pessoa nascida em 2010 é MenorDeIdade, viola PessoaValida"]
// - bindings: { "dataNascimento": "2010-01-01", "idade": 14 }
```

### Integração com ServiceValidator Existente

```java
@Component
class DlBusinessRuleValidator implements IServiceValidator<PessoaDTO> {
    
    @Override
    public void validate(PessoaDTO dto) {
        dlValidationService.validate("cadastro", dto, Pessoa.class);
    }
}
```

## Capabilities

### New Capabilities
- `validation/dl-business-rules`: Motor de validação DL para regras de negócio
- `validation/dl-rule-registry`: CRUD de regras com versionamento e contexto
- `validation/dl-validator`: Validador de sintaxe e consistência de axiomas
- `mapping/dto-to-owl`: Conversão automática DTO → Ontologia (TBox + ABox)

### Modified Capabilities
- `validation/service-validator`: Integração opcional via `IServiceValidator`
- `audit/chain-of-responsibility`: Novo `DlAuditHandler` para auditoria de validações DL

## Impact

### Módulos Afetados
| Módulo | Impacto |
|--------|---------|
| `ia-core-service` | Novos services, validators, DTOs, exceptions |
| `ia-core-llm-service` | Reuso: Jena, Openllet, TDB, OwlService, RuleRegistry |
| `ia-core-harness` | Documentação OpenSpec, ADRs, OpenAPI |

### Banco de Dados
- **Novas tabelas**: `DL_RULE`, `DL_RULE_VERSION`, `DL_CONTEXT`, `DL_VALIDATION_LOG`
- **Triple Store**: TDB Local (arquivo) para ontologias compostas por contexto
- **Migração**: Flyway scripts para schema relacional

### Riscos
| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Performance Reasoner | Média | Alto | Cache de ontologia por contexto; async validation; incremental reasoning |
| Sintaxe de axioma inválida | Alta | Médio | Validação prévia via parser Manchester (OWL API) |
| Conflito entre regras | Média | Alto | Detecção de inconsistência no CRUD (testa consistência antes de salvar) |
| Curva de aprendizado Manchester | Alta | Baixo | Templates, exemplos, validação em tempo real no CRUD |
| Evolução de ontologia | Média | Médio | Versionamento por contexto; migração via SPARQL UPDATE |

## Referências
- **OWL 2 Manchester Syntax** (W3C) — sintaxe legível para axiomas
- **OWL 2 Direct Semantics** — semântica formal para reasoner
- **Openllet Reasoner** — OWL 2 DL reasoner nativo Java
- **Jena TDB** — Triple store nativo Jena (arquivo local)
- **PROV-O** — Provenance Ontology (linhagem de validações)
- **SHACL** — Shapes Constraint Language (validação alternativa/complementar)

---

## Exemplo Completo: Regra "Menor de 18 Anos"

### 1. DTO Anotado
```java
@DlClass(iri = "ex:Pessoa")
class PessoaDTO {
    @DlProperty(iri = "ex:dataNascimento", type = "xsd:dateTime")
    private LocalDateTime dataNascimento;
    
    @DlProperty(iri = "ex:nome", type = "xsd:string")
    private String nome;
}
```

### 2. Regra Cadastrada (CRUD)
```json
POST /dl-rules
{
  "id": "pessoa-menor-18",
  "context": "cadastro",
  "name": "Impede menor de 18 anos",
  "description": "Pessoa com idade < 18 anos não pode ser cadastrada",
  "axiom": """
    Class: ex:MenorDeIdade
      EquivalentTo: ex:Pessoa 
        and ex:dataNascimento some xsd:dateTime[> :now - "P18Y"^^xsd:duration]
    
    Class: ex:PessoaValida
      EquivalentTo: not ex:MenorDeIdade
  """,
  "priority": 10,
  "active": true
}
```

### 3. Validação em Runtime
```java
// DTO: { "dataNascimento": "2010-01-01" }
dlValidationService.validate("cadastro", dto, PessoaDTO.class);

// Resultado:
ValidationException {
  consistent: false,
  unsatisfiableClasses: ["ex:PessoaValida"],
  explanations: [
    "Indivíduo ex:pessoa_123 instância de ex:MenorDeIdade (nascido 2010-01-01, 14 anos)",
    "ex:PessoaValida ≡ ¬ex:MenorDeIdade → contradição"
  ],
  bindings: { "dataNascimento": "2010-01-01", "idade": 14 }
}
```