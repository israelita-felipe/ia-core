# Spec: Ontologia de Governança do Harness ia-core

## Resumo Executivo

Cria `harness-governance.owl` com modelo semântico unificado para todos os módulos ia-core-*, incluindo dependências, versões, contratos, ordem de deploy, multi-tenancy e governança, com validação SHACL e consultas SPARQL.

## Escopo

### Incluído
- Ontologia `harness-governance.owl` com classes de módulo: `Module`, `ServiceModule`, `ViewModule`, `ModelModule`, `RestModule`, `SecurityModule`, `LlmModule`, `QuartzModule`, `FlywayModule`, `HarnessModule`
- Propriedades de dependência: `dependsOn`, `optionalDependency`, `providedBy`, `consumesContract`, `exposesContract`
- Propriedades de versão: `hasVersion`, `minCompatibleVersion`, `maxCompatibleVersion`, `mavenGroupId`, `mavenArtifactId`
- Propriedades de deploy: `startupOrder`, `healthCheckEndpoint`, `startupTimeoutSeconds`, `shutdownTimeoutSeconds`, `isSingleton`, `isStateless`
- Propriedades de multi-tenancy: `supportsMultiTenancy`, `tenantIsolationLevel` (NONE, SCHEMA, NAMED_GRAPH, DATABASE)
- Propriedades de governança: `ownerTeam`, `criticalityLevel`, `deprecationDate`, `removalDate`, `complianceFrameworks`
- Classes de contrato: `Contract`, `AuditContract`, `SecurityContract`, `LlmContract`, `QuartzContract`, `CommunicationContract`
- SHACL shapes: não dependências cíclicas, versão obrigatória, criticality obrigatória, consistência multi-tenancy, equipes conhecidas
- Consultas SPARQL: módulos dependentes, ordem de inicialização, críticos sem health check, multi-tenancy

### Não Incluído
- Validação automática no build Maven (opcional via flag)
- Interface visual de governança

## Arquitetura

```
Module (@dependsOn, @hasVersion, @startupOrder)
    │
    ▼
HarnessGovernanceOntologyLoader → carrega owl no Jena TDB na inicialização
    │
    ▼
ModuleDependencyValidator → SHACL + reasoner valida dependências não cíclicas
    │
    ▼
DeployOrderCalculator → ordem topológica baseada em dependsOn + startupOrder
    │
    ▼
GovernanceSparqlService → expõe consultas SPARQL pré-definidas
    │
    ▼
ModuleRegistry → registro de módulos ativos no runtime
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| GOV-001 | Não há dependências cíclicas entre módulos |
| GOV-002 | Todo módulo deve ter versão definida (hasVersion) |
| GOV-003 | Todo módulo deve ter nível de criticalidade definido |
| GOV-004 | Módulo com multi-tenancy deve definir tenantIsolationLevel |
| GOV-005 | Equipe proprietária deve ser uma das equipes conhecidas |
| GOV-006 | Contratos expostos devem ser implementados pelo módulo |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `HarnessGovernanceOntologyLoader` | Carrega `harness-governance.owl` no Jena TDB na inicialização |
| `ModuleDependencyValidator` | Valida dependências de módulos (SHACL + reasoner) |
| `DeployOrderCalculator` | Calcula ordem de inicialização topológica |
| `GovernanceSparqlService` | Expõe consultas SPARQL pré-definidas de governança |
| `ModuleRegistry` | Registro de módulos ativos no runtime |
| `HarnessGovernanceConfig` | Configuração Spring Boot (`ia-core.harness.governance.*`) |

## Dependências

- Jena TDB Local (armazenamento de triplas)
- OWL API + Openllet Reasoner (OWL 2 DL)
- SHACL (validação de constraints)
- SPARQL 1.1 (consultas semânticas)

## Recursos

- **Arquivo ontologia**: `ia-core-service/src/main/resources/ontology/harness-governance.owl`
- **Pacote Java**: `com.ia.core.service.governance.*`
- **Named graph**: `urn:ia-core:{tenant}:harness:governance`
- **Configuração**: `ia-core.harness.governance.*`

## Referências

- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Openllet** — OWL 2 DL Reasoner

## Notas de refinamento (2026-12-21)

- **Stack faseado:** a Fase 1 usa OWL API + Openllet (já presentes no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é da ontologia OWL 2 DL; SHACL valida dados (ABox) e não substitui o reasoner.
- **Módulo Java:** `ia-core-harness` não tem `src/`; a ontologia e o pacote devem viver em `ia-core-service`.
- **Ordem de deploy:** a ordenação topológica por `dependsOn` prevalece; `startupOrder` apenas desempata e conflitos são reportados.
