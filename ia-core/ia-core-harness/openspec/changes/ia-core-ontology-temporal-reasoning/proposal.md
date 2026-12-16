# Proposal: Ontologia de Raciocínio Temporal para Auditoria

## Why

### Problema Atual
Os eventos de auditoria (`LogOperation` e `LgpdAuditAccess`) são persistidos em tabelas relacionais com timestamps, mas não há:
- **Modelo semântico de tempo**: não existe representação OWL de intervalos temporais, sequência, duração ou precedência
- **Consultas temporais complexas**: não é possível perguntar "quais eventos ocorreram entre X e Y?" ou "qual evento precedeu a operação Z?" de forma declarativa
- **Álgebra de Allen**: não há representação dos 13 relacionamentos temporais de Allen (before, after, meets, met by, overlaps, overlapped by, starts, started by, finishes, finished by, during, contains, equals)
- **Linhagem temporal**: não há rastreamento de quanto tempo passou entre operações relacionadas (ex: entre criação e atualização de uma entidade)
- **Padrões temporais de compliance**: não há detecção automática de violações de prazos (ex: ROPA deve ser gerado a cada 12 meses, consentimento deve ser renovado a cada 24 meses)

### Oportunidade
O `ia-core` já possui:
- `LogOperation` com timestamp de ocorrência
- `LgpdAuditAccess` com `operationTimestamp`
- `audit-core.owl` e `lgpd-core.owl` com eventos de auditoria
- PROV-O para linhagem (`prov:wasDerivedFrom`)
- Jena TDB + Openllet para raciocínio OWL 2 DL
- SPARQL 1.1 para consultas semânticas

### Solução: Ontologia de Raciocínio Temporal

Criar `temporal-audit.owl` com:

1. **Classes temporais**: `IntervaloTemporal`, `InstanteTemporal`, `EventoTemporal`, `SequenciaEventos`, `Duracao`, `Precedencia`
2. **Relacionamentos de Allen's Algebra**: `antesDe`, `depoisDe`, `encontra`, `encontradoPor`, `sobrepoe`, `sobrepostoPor`, `inicia`, `iniciadoPor`, `termina`, `terminadoPor`, `contem`, `contidoEm`, `igualA`
3. **Propriedades de tempo**: `ocorreEm`, `temInicio`, `temFim`, `temDuracao`, `precede`, `sucedidoPor`, `temIntervalo`
4. **SHACL shapes** para validar: intervalo tem início antes do fim, precedência não cíclica, duração positiva
5. **Consultas SPARQL temporais**: eventos em intervalo, sequência de eventos, duração entre operações

Exemplo de evento temporal:

```turtle
:LogOp_12345 a :EventoTemporal ;
    :ocorreEm "2026-12-14T10:30:00Z"^^xsd:dateTime ;
    :temTipo :CRIACAO ;
    :precede :LogOp_12346 ;
    :sucedidoPor :LogOp_12344 .
```

Exemplo de intervalo:

```turtle
:Intervalo_CRUD_42 a :IntervaloTemporal ;
    :temInicio "2026-12-14T10:30:00Z"^^xsd:dateTime ;
    :temFim "2026-12-14T10:45:00Z"^^xsd:dateTime ;
    :temDuracao "PT15M"^^xsd:duration ;
    :contem :LogOp_12345, :LogOp_12346, :LogOp_12347 .
```

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `TemporalAuditOntologyLoader` | Carrega `temporal-audit.owl` no Jena TDB |
| `TemporalEventGenerator` | Gera eventos temporais a partir de `LogOperation` e `LgpdAuditAccess` |
| `AllenAlgebraReasoner` | Aplica relacionamentos de Allen entre eventos |
| `TemporalQueryService` | Consultas SPARQL temporais (intervalo, sequência, duração) |
| `TemporalComplianceValidator` | Valida prazos de compliance (ROPA, consentimento, retenção) |
| `TimelineGenerator` | Gera linha do tempo de eventos para uma entidade |
| `TemporalReasoningConfig` | Configuração Spring Boot (`ia-core.audit.temporal.*`) |

### Ontologia (`temporal-audit.owl`)

```turtle
@prefix : <http://ia-core.org/audit/temporal#> .
@prefix prov: <http://www.w3.org/ns/prov#> .
@prefix sh: <http://www.w3.org/ns/shacl#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
@prefix owl: <http://www.w3.org/2002/07/owl#> .
@prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .

# Classes temporais
:IntervaloTemporal a owl:Class .
:InstanteTemporal a owl:Class .
:EventoTemporal a owl:Class ;
    rdfs:subClassOf :InstanteTemporal .
:SequenciaEventos a owl:Class .
:Duracao a owl:Class .

# Relacionamentos de Allen's Algebra
:antesDe a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:depoisDe a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:encontra a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:encontradoPor a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:sobrepoe a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:sobrepostoPor a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:inicia a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:iniciadoPor a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:termina a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:terminadoPor a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:contem a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:contidoEm a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:igualA a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .

# Propriedades de tempo
:ocorreEm a owl:DatatypeProperty ; rdfs:domain :EventoTemporal ; rdfs:range xsd:dateTime .
:temInicio a owl:DatatypeProperty ; rdfs:domain :IntervaloTemporal ; rdfs:range xsd:dateTime .
:temFim a owl:DatatypeProperty ; rdfs:domain :IntervaloTemporal ; rdfs:range xsd:dateTime .
:temDuracao a owl:DatatypeProperty ; rdfs:domain :IntervaloTemporal ; rdfs:range xsd:duration .
:precede a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:sucedidoPor a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :EventoTemporal .
:temIntervalo a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :IntervaloTemporal .

# Tipos de evento
:TipoEvento a owl:Class .
:CRIACAO a :TipoEvento .
:ATUALIZACAO a :TipoEvento .
:EXCLUSAO a :TipoEvento .
:CONSULTA a :TipoEvento .
:ACESSO_LGPD a :TipoEvento .
:REVOGACAO_CONSENTIMENTO a :TipoEvento .
:SOLICITACAO_TITULAR a :TipoEvento .

# Propriedade de tipo
:temTipo a owl:ObjectProperty ; rdfs:domain :EventoTemporal ; rdfs:range :TipoEvento .

# SHACL Shapes

# Intervalo: início antes do fim
:IntervaloValidoShape a sh:NodeShape ;
    sh:targetClass :IntervaloTemporal ;
    sh:property [
        sh:path :temInicio ;
        sh:minCount 1 ;
        sh:message "Intervalo deve ter início" ;
    ] ;
    sh:property [
        sh:path :temFim ;
        sh:minCount 1 ;
        sh:message "Intervalo deve ter fim" ;
    ] ;
    sh:rule [
        sh:condition [
            sh:path :temInicio ;
            sh:minCount 1 ;
        ] ;
        sh:condition [
            sh:path :temFim ;
            sh:minCount 1 ;
        ] ;
    ] .

# Precedência não cíclica
:PrecedenciaNaoCiclicaShape a sh:NodeShape ;
    sh:targetClass :EventoTemporal ;
    sh:rule [
        sh:condition [
            sh:path :precede ;
            sh:minCount 1 ;
        ] ;
        sh:not [
            sh:path [:inversePath :precede] ;
            sh:hasValue :this ;
        ] ;
    ] .

# Evento deve ter timestamp
:EventoTemporalShape a sh:NodeShape ;
    sh:targetClass :EventoTemporal ;
    sh:property [
        sh:path :ocorreEm ;
        sh:minCount 1 ;
        sh:message "Evento temporal deve ter timestamp de ocorrência" ;
    ] .

# Consultas SPARQL pré-definidas

# Q1: Eventos em intervalo de tempo
# SELECT ?evento WHERE {
#     ?evento a :EventoTemporal ;
#             :ocorreEm ?ts .
#     FILTER(?ts >= "2026-12-01T00:00:00Z"^^xsd:dateTime && ?ts <= "2026-12-31T23:59:59Z"^^xsd:dateTime)
# }

# Q2: Sequência de eventos para uma entidade
# SELECT ?evento ?ordem WHERE {
#     ?evento a :EventoTemporal ;
#             :precede* ?proximo .
#     BIND(... AS ?ordem)
# }

# Q3: Duração entre criação e exclusão
# SELECT ?duracao WHERE {
#     :Entidade_42 :temCriacao ?criacao ;
#                  :temExclusao ?exclusao .
#     BIND(?exclusao - ?criacao AS ?duracao)
# }

# Q4: Eventos que precedem um dado evento
# SELECT ?antecedente WHERE {
#     ?antecedente :precede :LogOp_12345 .
# }
```

## Capabilities Novas

| Capability | Descrição |
|------------|-----------|
| `audit/temporal-ontology` | Ontologia de raciocínio temporal para auditoria |
| `audit/allen-algebra` | Relacionamentos temporais de Allen entre eventos |
| `audit/temporal-queries` | Consultas SPARQL temporais (intervalo, sequência, duração) |
| `audit/compliance-temporal` | Validação de prazos de compliance (ROPA, consentimento) |
| `audit/timeline` | Geração de linha do tempo de eventos |

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service` | Novo pacote `com.ia.core.security.service.audit.temporal` com 7 classes |
| `ia-core-security-model` | Reuso de entidades existentes (dados apenas) |
| `ia-core-harness` | Reuso de ontologias de auditoria existentes |

### Recursos
- **Arquivo ontologia**: `ia-core-security-service/src/main/resources/ontology/temporal-audit.owl`
- **Pacote Java**: `com.ia.core.security.service.audit.temporal.*`
- **Named graph**: `<http://ia-core.org/audit/temporal>`
- **Configuração**: `ia-core.audit.temporal.*`

### Banco de Dados
- **Triple Store**: Named graph `<http://ia-core.org/audit/temporal>` no Jena TDB
- **Nenhuma tabela JPA necessária**

## Referências
- **Allen, J. F. (1983)** — "Maintaining knowledge about temporal intervals." Communications of the ACM.
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner
