# Spec Delta

## Purpose

Ontologia OWL 2 DL de governança do harness ia-core: representa todos os módulos ia-core-* como indivíduos com dependências, versões, contratos de interface, ordem de deploy, níveis de multi-tenancy e metadados de governança, permitindo validação SHACL e consultas SPARQL sobre o ecossistema.

## ADDED Requirements

### Requirement: Ontologia de governança carregada no triple store
A change MUST criar `harness-governance.owl` (URI base `http://ia-core.org/harness/governance#`) modelando `Module` e suas subclasses, contratos, níveis de isolamento, equipes e criticalidade com as propriedades de dependência, versão, deploy, multi-tenancy e governança, e o `HarnessGovernanceOntologyLoader` MUST carregá-la no named graph `<http://ia-core.org/harness/governance>` do Jena TDB na inicialização.

#### Scenario: Carga e registro dos módulos
- **WHEN** a aplicação inicia com `ia-core.harness.governance.enabled=true`
- **THEN** `harness-governance.owl` é carregada no named graph `<http://ia-core.org/harness/governance>`
- **AND** cada módulo ia-core-* é registrado como indivíduo da subclasse de `:Module` correspondente

#### Scenario: Vocabulário disponível após a carga
- **WHEN** a ontologia é carregada
- **THEN** as classes `:ServiceModule`, `:ViewModule`, `:ModelModule`, `:RestModule`, `:SecurityModule`, `:LlmModule`, `:QuartzModule`, `:FlywayModule` e `:HarnessModule` são subclasses de `:Module`
- **AND** as propriedades `:dependsOn`, `:hasVersion`, `:startupOrder`, `:tenantIsolationLevel` e `:criticalityLevel` estão disponíveis para consulta

### Requirement: Sem dependências cíclicas entre módulos
O grafo de dependências entre módulos MUST ser acíclico (GOV-001), conforme a SHACL shape `:NoCyclicDependenciesShape`; o `ModuleDependencyValidator` MUST detectar ciclos pela relação `dependsOn`.

#### Scenario: Ciclo detectado
- **WHEN** o módulo A depende de B e B depende de A
- **THEN** a validação SHACL reporta violação de dependência cíclica
- **AND** a ordem de deploy não é calculada

#### Scenario: Dependências acíclicas
- **WHEN** o grafo de dependências não possui ciclos
- **THEN** a validação SHACL conclui sem violações

### Requirement: Todo módulo tem versão e criticalidade
Todo módulo MUST declarar `hasVersion` (GOV-002) e `criticalityLevel` (GOV-003), conforme as shapes `:ModuleVersionShape` e `:ModuleCriticalityShape`; módulo com criticalidade CRITICAL MUST declarar `healthCheckEndpoint`, conforme `:CriticalModuleHasHealthCheckShape`.

#### Scenario: Módulo sem versão
- **WHEN** um módulo não possui `:hasVersion`
- **THEN** a validação SHACL reporta violação

#### Scenario: Módulo crítico sem health check
- **WHEN** um módulo tem `:criticalityLevel :CRITICAL` e não possui `:healthCheckEndpoint`
- **THEN** a validação SHACL reporta violação

### Requirement: Multi-tenancy consistente
Módulo com `supportsMultiTenancy=true` MUST declarar `tenantIsolationLevel` entre `NONE`, `SCHEMA`, `NAMED_GRAPH` e `DATABASE` (GOV-004), conforme a shape `:MultiTenancyConsistencyShape`.

#### Scenario: Multi-tenancy sem nível de isolamento
- **WHEN** um módulo declara suporte a multi-tenancy sem `:tenantIsolationLevel`
- **THEN** a validação SHACL reporta violação

#### Scenario: Consulta por nível de isolamento
- **WHEN** a consulta Q4 de módulos com isolamento `NAMED_GRAPH` é executada
- **THEN** são retornados apenas módulos com `:tenantIsolationLevel :NAMED_GRAPH`

### Requirement: Governança de equipes e contratos
A `ownerTeam` de todo módulo MUST ser uma `:Team` conhecida (GOV-005), conforme `:KnownTeamShape`, e todo contrato exposto via `exposesContract` MUST ser implementado pelo módulo (GOV-006).

#### Scenario: Equipe desconhecida
- **WHEN** um módulo declara `:ownerTeam` para uma equipe não registrada
- **THEN** a validação SHACL reporta violação

#### Scenario: Contrato exposto sem implementação
- **WHEN** um módulo expõe um contrato que não implementa
- **THEN** a validação de governança reporta violação

### Requirement: Ordem de deploy e consultas de governança
O `DeployOrderCalculator` MUST calcular a ordem de inicialização combinando `startupOrder` com ordenação topológica de `dependsOn`, e o `GovernanceSparqlService` MUST expor as consultas de governança pré-definidas, configuráveis por `HarnessGovernanceConfig` sob `ia-core.harness.governance.*`.

#### Scenario: Cálculo da ordem topológica
- **WHEN** `dependsOn` e `startupOrder` são lidos da ontologia
- **THEN** a lista ordenada retorna dependências antes de seus dependentes, respeitando `startupOrder` quando informado

#### Scenario: Módulos deprecated
- **WHEN** a consulta Q5 de módulos deprecated é executada
- **THEN** são retornados módulos com `:deprecationDate` e, quando existente, `:removalDate`

#### Scenario: Consultas de governança disponíveis
- **WHEN** o `GovernanceSparqlService` é consultado
- **THEN** estão disponíveis as consultas de módulos dependentes, ordem de deploy, críticos sem health check, multi-tenancy, provedores de contrato e módulos deprecated

#### Scenario: Configuração da governança
- **WHEN** `ia-core.harness.governance.enabled=true` é configurado
- **THEN** `validate-on-startup=true` e `sparql-endpoint-enabled=true` por padrão
- **AND** o `ModuleRegistry` sincroniza os indivíduos OWL com o estado dos beans Spring
