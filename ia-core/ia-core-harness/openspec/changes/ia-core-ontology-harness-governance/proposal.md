# Proposal: Ontologia de Governança do Harness ia-core

## Why

### Problema Atual
O ecossistema `ia-core-*` cresceu organicamente com mais de 30 módulos Maven, mas não existe:
- Um modelo semântico unificado que descreva **quais módulos existem**, **quais dependências eles têm** e **quais contratos expõem**
- Uma fonte de verdade para **versões, matriz de compatibilidade e SLAs** entre módulos
- Um mecanismo de **validação automática** de dependências antes do build (detectar ciclos, versões incompatíveis, módulos órfãos)
- Um registro de **políticas de deploy** (ordem de inicialização, health checks, timeouts)
- Uma forma de **consultar governança** via SPARQL (ex: "quais módulos dependem de `ia-core-security-service`?", "qual é a versão mínima suportada de `ia-core-llm-service`?")
- Uma camada de **multi-tenancy por módulo** (quais módulos são isoláveis por tenant, quais são compartilhados)

### Oportunidade
O `ia-core-llm-service` já possui infraestrutura ontológica madura:
- **Jena TDB Local** para armazenamento de triplas
- **OWL 2 DL** + **Openllet Reasoner** para raciocínio
- **SPARQL 1.1** para queries semânticas nativas
- **SHACL** para validação de constraints
- **PROV-O** para linhagem
- `DefaultOwlService`, `OpenlletReasonerService`, `OwlAxiomToFatoradoMapper` já implementados

### Solução: Ontologia de Governança do Harness

Criar `harness-governance.owl` com:

1. **Classes de módulo**: `Module`, `ServiceModule`, `ViewModule`, `ModelModule`, `RestModule`, `SecurityModule`, `LlmModule`, `QuartzModule`, `FlywayModule`, `HarnessModule`
2. **Propriedades de dependência**: `dependsOn`, `optionalDependency`, `providedBy`, `consumesContract`, `exposesContract`
3. **Propriedades de versão**: `hasVersion`, `minCompatibleVersion`, `maxCompatibleVersion`, `mavenGroupId`, `mavenArtifactId`
4. **Propriedades de deploy**: `startupOrder`, `healthCheckEndpoint`, `startupTimeoutSeconds`, `shutdownTimeoutSeconds`, `isSingleton`, `isStateless`
5. **Propriedades de multi-tenancy**: `supportsMultiTenancy`, `tenantIsolationLevel` (NONE, SCHEMA, NAMED_GRAPH, DATABASE)
6. **Propriedades de governança**: `ownerTeam`, `criticalityLevel` (LOW, MEDIUM, HIGH, CRITICAL), `deprecationDate`, `removalDate`, `complianceFrameworks`
7. **SHACL shapes** para validar: dependências não cíclicas, versões compatíveis, contratos expostos/implementados

Exemplo de indivíduo de módulo:

```turtle
:ia-core-security-service a :ServiceModule ;
    :mavenGroupId "com.ia.core" ;
    :mavenArtifactId "ia-core-security-service" ;
    :hasVersion "0.0.1-SNAPSHOT" ;
    :dependsOn :ia-core-security-model, :ia-core-service ;
    :exposesContract :AuditContract, :SecurityContract ;
    :startupOrder 10 ;
    :supportsMultiTenancy true ;
    :tenantIsolationLevel :NAMED_GRAPH ;
    :criticalityLevel :CRITICAL ;
    :ownerTeam :SecurityTeam ;
    :healthCheckEndpoint "/actuator/health" ;
    :startupTimeoutSeconds 60 .
```

### Capabilities Novas

| Capability | Descrição |
|------------|-----------|
| `governance/module-catalog` | Catálogo semântico de todos os módulos ia-core-* |
| `governance/dependency-validation` | Validação SHACL de dependências (não cíclicas, versões compatíveis) |
| `governance/deploy-order` | Cálculo automático da ordem de inicialização via reasoner |
| `governance/tenant-isolation` | Consulta SPARQL de quais módulos suportam multi-tenancy e com qual nível |
| `governance/compliance-check` | Verificação de compliance com frameworks (LGPD, SOX, etc.) |
| `governance/sparql-query` | Interface SPARQL para consultas de governança |

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `HarnessGovernanceOntologyLoader` | Carrega `harness-governance.owl` no Jena TDB na inicialização |
| `ModuleDependencyValidator` | Valida dependências de módulos contra a ontologia (SHACL + reasoner) |
| `DeployOrderCalculator` | Calcula ordem de inicialização topológica baseada em `dependsOn` + `startupOrder` |
| `GovernanceSparqlService` | Expõe consultas SPARQL pré-definidas de governança |
| `ModuleRegistry` | Registro de módulos ativos no runtime com metadados da ontologia |
| `HarnessGovernanceConfig` | Configuração Spring Boot (`ia-core.harness.governance.*`) |

### Ontologia (`harness-governance.owl`)

```turtle
@prefix : <http://ia-core.org/harness/governance#> .
@prefix prov: <http://www.w3.org/ns/prov#> .
@prefix sh: <http://www.w3.org/ns/shacl#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
@prefix owl: <http://www.w3.org/2002/07/owl#> .
@prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .

# Classes de módulo
:Module a owl:Class .
:ServiceModule a owl:Class ; rdfs:subClassOf :Module .
:ViewModule a owl:Class ; rdfs:subClassOf :Module .
:ModelModule a owl:Class ; rdfs:subClassOf :Module .
:RestModule a owl:Class ; rdfs:subClassOf :Module .
:SecurityModule a owl:Class ; rdfs:subClassOf :Module .
:LlmModule a owl:Class ; rdfs:subClassOf :Module .
:QuartzModule a owl:Class ; rdfs:subClassOf :Module .
:FlywayModule a owl:Class ; rdfs:subClassOf :Module .
:HarnessModule a owl:Class ; rdfs:subClassOf :Module .

# Propriedades de dependência
:dependsOn a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :Module .
:optionalDependency a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :Module .
:providedBy a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :Module .
:consumesContract a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :Contract .
:exposesContract a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :Contract .

# Propriedades de versão
:hasVersion a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .
:minCompatibleVersion a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .
:maxCompatibleVersion a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .
:mavenGroupId a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .
:mavenArtifactId a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .

# Propriedades de deploy
:startupOrder a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:int .
:healthCheckEndpoint a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .
:startupTimeoutSeconds a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:int .
:shutdownTimeoutSeconds a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:int .
:isSingleton a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:boolean .
:isStateless a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:boolean .

# Propriedades de multi-tenancy
:supportsMultiTenancy a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:boolean .
:tenantIsolationLevel a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :TenantIsolationLevel .

# Níveis de isolamento de tenant
:TenantIsolationLevel a owl:Class .
:NONE a :TenantIsolationLevel .
:SCHEMA a :TenantIsolationLevel .
:NAMED_GRAPH a :TenantIsolationLevel .
:DATABASE a :TenantIsolationLevel .

# Propriedades de governança
:ownerTeam a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :Team .
:criticalityLevel a owl:ObjectProperty ; rdfs:domain :Module ; rdfs:range :CriticalityLevel .
:deprecationDate a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:date .
:removalDate a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:date .
:complianceFrameworks a owl:DatatypeProperty ; rdfs:domain :Module ; rdfs:range xsd:string .

:Team a owl:Class .
:SecurityTeam a :Team .
:PlatformTeam a :Team .
:DataTeam a :Team .

:CriticalityLevel a owl:Class .
:LOW a :CriticalityLevel .
:MEDIUM a :CriticalityLevel .
:HIGH a :CriticalityLevel .
:CRITICAL a :CriticalityLevel .

# Contratos
:Contract a owl:Class .
:AuditContract a :Contract .
:SecurityContract a :Contract .
:LlmContract a :Contract .
:QuartzContract a :Contract .
:CommunicationContract a :Contract .

# SHACL Shapes

# Não há dependências cíclicas
:NoCyclicDependenciesShape a sh:NodeShape ;
    sh:targetClass :Module ;
    sh:rule [
        sh:condition [
            sh:path :dependsOn ;
            sh:minCount 1 ;
        ] ;
        sh:not [
            sh:path [:inversePath :dependsOn] ;
            sh:hasValue :this ;
        ] ;
    ] .

# Versão obrigatória
:ModuleVersionShape a sh:NodeShape ;
    sh:targetClass :Module ;
    sh:property [
        sh:path :hasVersion ;
        sh:minCount 1 ;
        sh:message "Módulo deve ter versão definida" ;
    ] .

# Criticality obrigatória
:ModuleCriticalityShape a sh:NodeShape ;
    sh:targetClass :Module ;
    sh:property [
        sh:path :criticalityLevel ;
        sh:minCount 1 ;
        sh:message "Módulo deve ter nível de criticalidade definido" ;
    ] .

# Multi-tenancy: se suporta, deve ter nível de isolamento
:MultiTenancyConsistencyShape a sh:NodeShape ;
    sh:targetClass :Module ;
    sh:property [
        sh:path :supportsMultiTenancy ;
        sh:hasValue true ;
    ] ;
    sh:property [
        sh:path :tenantIsolationLevel ;
        sh:minCount 1 ;
        sh:message "Se suporta multi-tenancy, deve definir tenantIsolationLevel" ;
    ] .

# Equipes conhecidas
:KnownTeamShape a sh:NodeShape ;
    sh:targetClass :Module ;
    sh:property [
        sh:path :ownerTeam ;
        sh:minCount 1 ;
        sh:in (:SecurityTeam :PlatformTeam :DataTeam) ;
        sh:message "Equipe proprietária deve ser uma das equipes conhecidas" ;
    ] .

# Consultas SPARQL pré-definidas

# Quais módulos dependem de um dado módulo?
# SELECT ?dependent WHERE { ?dependent :dependsOn :ia-core-security-service }

# Ordem de inicialização
# SELECT ?module ?order WHERE { ?module a :Module ; :startupOrder ?order } ORDER BY ?order

# Módulos críticos sem health check
# SELECT ?module WHERE { ?module a :Module ; :criticalityLevel :CRITICAL . FILTER NOT EXISTS { ?module :healthCheckEndpoint ?hc } }

# Módulos com multi-tenancy por named graph
# SELECT ?module WHERE { ?module a :Module ; :supportsMultiTenancy true ; :tenantIsolationLevel :NAMED_GRAPH }

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-harness` | Novo serviço de governança, carregador de ontologia, validador SHACL |
| `ia-core-llm-service` | Reuso de infraestrutura OWL/Jena existente |
| `ia-core-security-service` | Indivíduo de módulo registrado na ontologia |
| `ia-core-service` | Indivíduo de módulo registrado na ontologia |

### Banco de Dados
- **Triple Store**: Named graph `<http://ia-core.org/harness/governance>`
- **Nenhuma tabela JPA necessária** (governança é apenas ontológica)

### Migração
- Script inicial: carga de todos os módulos existentes como indivíduos OWL
- Script de validação: execução SHACL no build (opcional via flag)

## Referências
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner
