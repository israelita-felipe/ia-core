# Spec: Ontologia de Raciocínio Temporal para Auditoria

## Resumo Executivo

Cria `temporal-audit.owl` com classes semânticas para intervalos temporais, instantes, eventos, sequências e durações, implementando a Álgebra de Allen (13 relacionamentos temporais) com SHACL e consultas SPARQL para auditoria temporal e compliance.

## Escopo

### Incluído
- Ontologia `temporal-audit.owl` com classes: `IntervaloTemporal`, `InstanteTemporal`, `EventoTemporal`, `SequenciaEventos`, `Duracao`
- Relacionamentos de Allen's Algebra: `antesDe`, `depoisDe`, `encontra`, `encontradoPor`, `sobrepoe`, `sobrepostoPor`, `inicia`, `iniciadoPor`, `termina`, `terminadoPor`, `contem`, `contidoEm`, `igualA`
- Propriedades de tempo: `ocorreEm`, `temInicio`, `temFim`, `temDuracao`, `precede`, `sucedidoPor`, `temIntervalo`
- Tipos de evento: `CRIACAO`, `ATUALIZACAO`, `EXCLUSAO`, `CONSULTA`, `ACESSO_LGPD`, `REVOGACAO_CONSENTIMENTO`, `SOLICITACAO_TITULAR`
- SHACL shapes: intervalo válido (início antes do fim), precedência não cíclica, evento com timestamp
- Consultas SPARQL: eventos em intervalo, sequência de eventos, duração entre operações, antecedentes

### Não Incluído
- Interface visual de linha do tempo
- Persistência JPA de eventos temporais (apenas ontologia)

## Arquitetura

```
LogOperation / LgpdAuditAccess (relacional)
    │
    ▼
TemporalEventGenerator → gera eventos temporais OWL
    │
    ▼
AllenAlgebraReasoner → aplica 13 relacionamentos de Allen
    │
    ▼
TemporalQueryService → SPARQL temporais (intervalo, sequência, duração)
    │
    ▼
TemporalComplianceValidator → valida prazos (ROPA, consentimento, retenção)
    │
    ▼
TimelineGenerator → linha do tempo de eventos por entidade
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| TEMP-001 | Intervalo temporal deve ter início antes do fim |
| TEMP-002 | Precedência entre eventos não deve ser cíclica |
| TEMP-003 | Evento temporal deve ter timestamp de ocorrência |
| TEMP-004 | Duração de intervalo deve ser positiva |
| TEMP-005 | Evento de CRIACAO deve preceder evento de ATUALIZACAO na mesma entidade |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `TemporalAuditOntologyLoader` | Carrega `temporal-audit.owl` no Jena TDB |
| `TemporalEventGenerator` | Gera eventos temporais a partir de `LogOperation` e `LgpdAuditAccess` |
| `AllenAlgebraReasoner` | Aplica relacionamentos de Allen entre eventos |
| `TemporalQueryService` | Consultas SPARQL temporais (intervalo, sequência, duração) |
| `TemporalComplianceValidator` | Valida prazos de compliance (ROPA, consentimento, retenção) |
| `TimelineGenerator` | Gera linha do tempo de eventos para uma entidade |
| `TemporalReasoningConfig` | Configuração Spring Boot (`ia-core.audit.temporal.*`) |

## Dependências

- Jena TDB Local (armazenamento de triplas)
- OWL API + Openllet Reasoner (OWL 2 DL)
- SHACL (validação de constraints)
- SPARQL 1.1 (consultas semânticas)

## Recursos

- **Arquivo ontologia**: `ia-core-security-service/src/main/resources/ontology/temporal-audit.owl`
- **Pacote Java**: `com.ia.core.security.service.audit.temporal.*`
- **Named graph**: `urn:ia-core:{tenant}:audit:temporal`
- **Configuração**: `ia-core.audit.temporal.*`

## Referências

- Allen, J. F. (1983) — "Maintaining knowledge about temporal intervals." Communications of the ACM.
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Openllet** — OWL 2 DL Reasoner

## Notas de refinamento (2026-12-21)

- **Stack faseado:** a Fase 1 usa OWL API + Openllet (já presentes no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é da ontologia OWL 2 DL; SHACL valida dados (ABox) e não substitui o reasoner.
- **Artefato temporal canônico compartilhado:** esta change é a dona de `temporal-audit.owl`; `owl-audit-logoperation` e demais ontologias de auditoria reusam suas classes e relações de Allen (13 relações com inversas, namespace único).
- **Allen é materializado por regras** (SPARQL CONSTRUCT/SWRL); OWL 2 DL não entailed relações temporais nativamente no Openllet.
- **Multi-tenancy:** named graph `urn:ia-core:{tenant}:audit:temporal`.
