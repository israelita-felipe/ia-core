# Design: Ontologia de Raciocínio Temporal para Auditoria

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **LogOperation** | Entidade JPA com timestamp, tabela LOG_OPERATION |
| **LgpdAuditAccess** | Entidade JPA com operationTimestamp, tabela LGPD_AUDIT_ACCESS |
| **Ontologias de auditoria** | `audit-core.owl`, `lgpd-core.owl` com eventos de auditoria |
| **PROV-O** | Linhagem via `prov:wasDerivedFrom` |
| **Triple Store** | Jena TDB Local |
| **Raciocínio OWL** | Openllet Reasoner |
| **Gap** | Nenhum modelo temporal para eventos de auditoria |

## Goals / Non-Goals

**Goals:**
1. Ontologia `temporal-audit.owl` com classes de intervalo, instante, evento, sequência, duração, precedência
2. Relacionamentos de Allen's Algebra (13 relacionamentos temporais)
3. Propriedades de tempo (ocorreEm, temInicio, temFim, temDuracao, precede, sucedidoPor)
4. SHACL shapes para validação (intervalo válido, precedência não cíclica, evento com timestamp)
5. `TemporalAuditOntologyLoader` para carregar ontologia no Jena TDB
6. `TemporalEventGenerator` para gerar eventos temporais a partir de LogOperation/LgpdAuditAccess
7. `AllenAlgebraReasoner` para aplicar relacionamentos de Allen
8. `TemporalQueryService` para consultas SPARQL temporais
9. `TemporalComplianceValidator` para validação de prazos de compliance
10. `TimelineGenerator` para geração de linha do tempo
11. Configuração Spring Boot (`ia-core.audit.temporal.*`)

**Non-Goals:**
- Substituir persistência relacional de LogOperation/LgpdAuditAccess (coexistência)
- Substituir PROV-O (complementa linhagem temporal)
- Interface visual de timeline (apenas API + consultas SPARQL)
- Execução automática de compliance (apenas validação e relatórios)

## Decisions

### D-01: URI Base da Ontologia
**Decisão:** `http://ia-core.org/audit/temporal#`
**Justificativa:** Segue o padrão estabelecido por `http://ia-core.org/audit/lgpd#` e `http://ia-core.org/harness/governance#`.

### D-02: Named Graph Temporal
**Decisão:** `urn:ia-core:{tenant}:audit:temporal`
**Justificativa:** Isola dados temporais no triple store Jena TDB.

### D-03: Eventos Temporais como Instantes
**Decisão:** `:EventoTemporal` é subclasse de `:InstanteTemporal`, cada evento tem `:ocorreEm` (xsd:dateTime).
**Justificativa:** Permite consultas temporais padrão (intervalo, antes/depois) usando xsd:dateTime.

### D-04: Allen's Algebra como Propriedades OWL
**Decisão:** Os 13 relacionamentos de Allen são propriedades OWL entre `:EventoTemporal` indivíduos.
**Justificativa:** Permite consultas SPARQL como "quais eventos se sobrepõem a este?" usando `:sobrepoe`.

### D-05: Geração Automática de Eventos Temporais
**Decisão:** `TemporalEventGenerator` escuta eventos de persistência de `LogOperation` e `LgpdAuditAccess` e cria indivíduos `:EventoTemporal` correspondentes.
**Justificativa:** Mantém a ontologia temporal sincronizada com a fonte de verdade relacional.

### D-06: Validação de Compliance Temporal
**Decisão:** `TemporalComplianceValidator` verifica prazos (ROPA a cada 12 meses, consentimento a cada 24 meses, retenção definida).
**Justificativa:** Compliance LGPD requer rastreamento de prazos; a ontologia temporal permite validação declarativa.

### D-07: Configuração Spring Boot
**Decisão:** Propriedades com prefixo `ia-core.audit.temporal.*`:
- `ia-core.audit.temporal.enabled` (default: false)
- `ia-core.audit.temporal.ontology-path` (default: classpath:/ontology/temporal-audit.owl)
- `ia-core.audit.temporal.event-generation-enabled` (default: true)
- `ia-core.audit.temporal.allen-algebra-enabled` (default: true)
- `ia-core.audit.temporal.compliance-validation-enabled` (default: true)

## Components

### TemporalAuditOntologyLoader
- Carrega `temporal-audit.owl` para Jena TDB na inicialização
- Cria named graph `urn:ia-core:{tenant}:audit:temporal`
- Loga métricas de carregamento

### TemporalEventGenerator
- Escuta eventos de persistência de `LogOperation` e `LgpdAuditAccess`
- Cria indivíduos `:EventoTemporal` com `:ocorreEm` e `:temTipo`
- Link via `prov:wasDerivedFrom` para o evento de origem
- Gera relacionamentos de Allen entre eventos relacionados (ex: criação → atualização → exclusão)

### AllenAlgebraReasoner
- Aplica os 13 relacionamentos de Allen entre eventos temporais
- Infere `:antesDe`, `:depoisDe`, `:encontra`, `:sobrepoe`, `:contem`, etc. baseado em timestamps
- Usa `OpenlletReasonerService` para raciocínio

### TemporalQueryService
- Consultas SPARQL pré-definidas:
  - Eventos em intervalo de tempo
  - Sequência de eventos para uma entidade
  - Duração entre criação e exclusão
  - Eventos que precedem/sucedem um dado evento
  - Eventos que se sobrepõem a um intervalo
- Retorna resultados formatados para consumo

### TemporalComplianceValidator
- Valida prazos de compliance:
  - ROPA deve ser gerado a cada 12 meses
  - Consentimento deve ser renovado a cada 24 meses
  - Retenção de dados deve respeitar `:temDuracao` definido
- Retorna `ComplianceReport` com violações e prazos próximos

### TimelineGenerator
- Gera linha do tempo de eventos para uma entidade dada
- Ordena eventos por `:ocorreEm`
- Inclui tipos de evento e relacionamentos de Allen
- Retorna `Timeline` com eventos ordenados

### TemporalReasoningConfig
- `@ConfigurationProperties(prefix = "ia-core.audit.temporal")`
- Beans para todos os componentes acima

## Ontology Schema (temporal-audit.owl)

### Classes Principais

| Classe | Descrição |
|--------|-----------|
| `:IntervaloTemporal` | Intervalo de tempo com início e fim |
| `:InstanteTemporal` | Instante pontual no tempo |
| `:EventoTemporal` | Evento que ocorre em um instante (subclasse de InstanteTemporal) |
| `:SequenciaEventos` | Sequência ordenada de eventos |
| `:Duracao` | Duração entre dois instantes |
| `:TipoEvento` | Classe base para tipos de evento |
| `:CRIACAO` | Tipo: criação de entidade |
| `:ATUALIZACAO` | Tipo: atualização de entidade |
| `:EXCLUSAO` | Tipo: exclusão de entidade |
| `:CONSULTA` | Tipo: consulta de entidade |
| `:ACESSO_LGPD` | Tipo: acesso a dado pessoal LGPD |
| `:REVOGACAO_CONSENTIMENTO` | Tipo: revogação de consentimento |
| `:SOLICITACAO_TITULAR` | Tipo: solicitação de direito do titular |

### Propriedades Principais

| Propriedade | Domínio | Range | Descrição |
|-------------|---------|-------|-----------|
| `:antesDe` | `:EventoTemporal` | `:EventoTemporal` | Allen: before |
| `:depoisDe` | `:EventoTemporal` | `:EventoTemporal` | Allen: after |
| `:encontra` | `:EventoTemporal` | `:EventoTemporal` | Allen: meets |
| `:encontradoPor` | `:EventoTemporal` | `:EventoTemporal` | Allen: met by |
| `:sobrepoe` | `:EventoTemporal` | `:EventoTemporal` | Allen: overlaps |
| `:sobrepostoPor` | `:EventoTemporal` | `:EventoTemporal` | Allen: overlapped by |
| `:inicia` | `:EventoTemporal` | `:EventoTemporal` | Allen: starts |
| `:iniciadoPor` | `:EventoTemporal` | `:EventoTemporal` | Allen: started by |
| `:termina` | `:EventoTemporal` | `:EventoTemporal` | Allen: finishes |
| `:terminadoPor` | `:EventoTemporal` | `:EventoTemporal` | Allen: finished by |
| `:contem` | `:EventoTemporal` | `:EventoTemporal` | Allen: during / contains |
| `:contidoEm` | `:EventoTemporal` | `:EventoTemporal` | Allen: contains |
| `:igualA` | `:EventoTemporal` | `:EventoTemporal` | Allen: equals |
| `:ocorreEm` | `:EventoTemporal` | `xsd:dateTime` | Timestamp de ocorrência |
| `:temInicio` | `:IntervaloTemporal` | `xsd:dateTime` | Início do intervalo |
| `:temFim` | `:IntervaloTemporal` | `xsd:dateTime` | Fim do intervalo |
| `:temDuracao` | `:IntervaloTemporal` | `xsd:duration` | Duração do intervalo |
| `:precede` | `:EventoTemporal` | `:EventoTemporal` | Precede outro evento |
| `:sucedidoPor` | `:EventoTemporal` | `:EventoTemporal` | É sucedido por outro |
| `:temIntervalo` | `:EventoTemporal` | `:IntervaloTemporal` | Evento está em intervalo |
| `:temTipo` | `:EventoTemporal` | `:TipoEvento` | Tipo do evento |

### SHACL Shapes

| Shape | Target | Descrição |
|-------|--------|-----------|
| `:IntervaloValidoShape` | `:IntervaloTemporal` | Início antes do fim, ambos obrigatórios |
| `:PrecedenciaNaoCiclicaShape` | `:EventoTemporal` | Precedência não é cíclica |
| `:EventoTemporalShape` | `:EventoTemporal` | Deve tem `ocorreEm` |

## Consultas SPARQL Pré-definidas

### Q1: Eventos em intervalo de tempo
```sparql
PREFIX : <http://ia-core.org/audit/temporal#>
SELECT ?evento ?ts ?tipo WHERE {
    ?evento a :EventoTemporal ;
            :ocorreEm ?ts ;
            :temTipo ?tipo .
    FILTER(?ts >= "2026-12-01T00:00:00Z"^^xsd:dateTime && ?ts <= "2026-12-31T23:59:59Z"^^xsd:dateTime)
}
ORDER BY ?ts
```

### Q2: Eventos que precedem um dado evento
```sparql
PREFIX : <http://ia-core.org/audit/temporal#>
SELECT ?antecedente ?ts WHERE {
    ?antecedente :precede :LogOp_12345 ;
                 :ocorreEm ?ts .
}
ORDER BY ?ts DESC
```

### Q3: Eventos que se sobrepõem a um intervalo
```sparql
PREFIX : <http://ia-core.org/audit/temporal#>
SELECT ?evento WHERE {
    ?evento :sobrepoe :Intervalo_42 .
}
```

### Q4: Duração entre criação e exclusão de entidade
```sparql
PREFIX : <http://ia-core.org/audit/temporal#>
SELECT ?duracao WHERE {
    :Entidade_42 :temCriacao ?criacao ;
                 :temExclusao ?exclusao .
    BIND(?exclusao - ?criacao AS ?duracao)
}
```

### Q5: Linha do tempo de uma entidade
```sparql
PREFIX : <http://ia-core.org/audit/temporal#>
SELECT ?evento ?ts ?tipo WHERE {
    ?evento :temEntidade :Entidade_42 ;
            :ocorreEm ?ts ;
            :temTipo ?tipo .
}
ORDER BY ?ts
```

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service` | Novo pacote `com.ia.core.security.service.audit.temporal.*` (7 classes) |
| `ia-core-security-model` | Reuso de entidades existentes (dados apenas) |
| `ia-core-harness` | Reuso de ontologias de auditoria existentes (dados apenas) |

### Recursos
- **Arquivo ontologia**: `ia-core-security-service/src/main/resources/ontology/temporal-audit.owl`
- **Pacote Java**: `com.ia.core.security.service.audit.temporal.*`
- **Named graph**: `urn:ia-core:{tenant}:audit:temporal`
- **Configuração**: `ia-core.audit.temporal.*`

### Banco de Dados
- **Triple Store**: Named graph `urn:ia-core:{tenant}:audit:temporal` no Jena TDB existente
- **Nenhuma tabela JPA necessária**

## Referências
- **Allen, J. F. (1983)** — "Maintaining knowledge about temporal intervals." Communications of the ACM.
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner

## Refinamento 2026-12-21 (ontologia)

- **Stack faseado:** Fase 1 usa OWL API + Openllet (já no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é OWL 2 DL; SHACL valida a ABox.
- **Núcleo OWL:** permanece em `ia-core-llm-service` (decisão de 2026-12-21); este módulo de segurança depende dele ou duplica a infraestrutura - risco registrado.
- **Artefato temporal compartilhado:** `temporal-audit.owl` é canônico; as demais ontologias de auditoria reusam suas classes e relações de Allen.

## Fluxo completo (panorama)

**Entrada:** registros persistidos de `LogOperation`/`LgpdAuditAccess` (event-driven).
1. **Geração** - `TemporalEventGenerator` converte cada registro em `EventoTemporal` com `InstanteTemporal`/`IntervaloTemporal`, `temInicio`, `temFim` e tipo (`CRIACAO`, `ATUALIZACAO`, `ACESSO_LGPD`...).
2. **Persistência** - grava no named graph do tenant.
3. **Allen** - `AllenAlgebraReasoner` materializa as 13 relações entre intervalos (regras, não entailment DL).
4. **Consistência** - SHACL: início < fim, precedência acíclica, timestamp obrigatório; reasoner para a TBox.
5. **Consulta** - `TemporalQueryService`: eventos em intervalo, sequência, duração, antecedentes.
6. **Compliance** - `TemporalComplianceValidator`: prazos de ROPA, consentimento e retenção.
7. **Linha do tempo** - `TimelineGenerator` monta a timeline por entidade.
**Saída:** timeline, janelas e alertas de prazo.
**Pontos a fechar:** dono único vs logoperation, retenção/anonymização, volume.
