# Design: Ontologia de Governança do Harness ia-core

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **Módulos ia-core-*** | 30+ módulos Maven sem modelo semântico unificado |
| **Infraestrutura OWL** | Jena TDB + Openllet + DefaultOwlService em `ia-core-llm-service` |
| **Dependências** | Apenas em pom.xml (não consultáveis semanticamente) |
| **Multi-tenancy** | Implementado ad-hoc por módulo, sem registro centralizado |
| **Deploy order** | Não definido formalmente |
| **Health checks** | Não mapeados em modelo comum |

## Goals / Non-Goals

**Goals:**
1. Ontologia `harness-governance.owl` com classes de módulo, dependências, versões, contratos, deploy, multi-tenancy, governança
2. SHACL shapes para validação de dependências não-cíclicas e versões compatíveis
3. Serviço de carregamento da ontologia no Jena TDB na inicialização
4. Validador de dependências de módulos (executável no build ou runtime)
5. Calculador de ordem de inicialização topológica
6. Serviço SPARQL para consultas de governança pré-definidas
7. Configuração Spring Boot (`ia-core.harness.governance.*`)
8. Registro de todos os módulos existentes como indivíduos OWL

**Non-Goals:**
- Substituir Maven/Gradle para resolução de dependências
- Substituir Spring Boot auto-configuração
- Interface visual de governança (apenas API REST + consultas SPARQL)
- Gerenciamento de versões de artefatos publicado (apenas metadados)

## Decisions

### D-01: URI Base da Ontologia
**Decisão:** `http://ia-core.org/harness/governance#`
**Justificativa:** Segue o padrão já estabelecido por `http://ia-core.org/audit/lgpd#` na change `owl-audit-lgpdaudit`.

### D-02: Named Graph de Governança
**Decisão:** `urn:ia-core:{tenant}:harness:governance`
**Justificativa:** Isola os dados de governança dos dados de auditoria e negócio no mesmo triple store Jena TDB.

### D-03: Indivíduos de Módulo como Instâncias OWL
**Decisão:** Cada módulo é um indivíduo `:ia-core-{nome}-service` tipado como `:ServiceModule` (ou subclasse apropriada).
**Justificativa:** Permite consultas SPARQL como "quais módulos são ServiceModule e dependem de :ia-core-security-service?"

### D-04: SHACL para Validação de Dependências
**Decisão:** Usar SHACL shapes + Openllet reasoner para detectar:
- Dependências cíclicas
- Versões incompatíveis
- Módulos críticos sem health check
- Multi-tenancy inconsistente

**Justificativa:** Reuso da infraestrutura SHACL já existente e validação declarativa (não imperativa).

### D-05: Ordem de Inicialização
**Decisão:** Combinar `startupOrder` (propriedade explícita) com ordenação topológica baseada em `dependsOn`.
**Justificativa:** `startupOrder` permite sobreposições manuais; a ordenação topológica garante que dependências sejam iniciadas primeiro.

### D-06: Configuração Spring Boot
**Decisão:** Propriedades com prefixo `ia-core.harness.governance.*`
- `ia-core.harness.governance.enabled` (default: false)
- `ia-core.harness.governance.ontology-path` (default: classpath:/ontology/harness-governance.owl)
- `ia-core.harness.governance.validate-on-startup` (default: true)
- `ia-core.harness.governance.sparql-endpoint-enabled` (default: true)

### D-07: Multi-tenancy por Módulo
**Decisão:** Cada módulo declara se suporta multi-tenancy e com qual nível de isolamento (`:NONE`, `:SCHEMA`, `:NAMED_GRAPH`, `:DATABASE`).
**Justificativa:** Permite consultas como "quais módulos são isoláveis por named graph?" para planejamento de migração multi-tenant.

## Components

### HarnessGovernanceOntologyLoader
- Carrega `harness-governance.owl` do classpath para Jena TDB
- Executa na inicialização da aplicação (via `@PostConstruct` ou `ApplicationRunner`)
- Cria named graph `urn:ia-core:{tenant}:harness:governance`
- Loga métricas de carregamento (número de indivíduos, axiomas)

### ModuleDependencyValidator
- Executa validação SHACL contra a ontologia carregada
- Detecta dependências cíclicas, versões ausentes, criticalidade ausente
- Retorna `ValidationResult` com lista de violações
- Pode ser executado no build (via plugin Maven) ou runtime (via actuator endpoint)

### DeployOrderCalculator
- Lê `dependsOn` e `startupOrder` da ontologia
- Calcula ordem topológica de inicialização
- Retorna lista ordenada de módulos com ordem de início
- Usado por `HarnessStartupCoordinator` (futuro)

### GovernanceSparqlService
- Expõe consultas SPARQL pré-definidas:
  - `modules-by-dependency`: módulos que dependem de um dado módulo
  - `deploy-order`: ordem de inicialização
  - `critical-modules-without-healthcheck`: módulos CRITICAL sem health check
  - `multi-tenancy-modules`: módulos com suporte a multi-tenancy por nível
  - `contract-providers`: módulos que expõem um dado contrato
  - `deprecated-modules`: módulos deprecated ou com remoção planejada

### ModuleRegistry
- Registro em runtime de módulos ativos
- Sincroniza indivíduos OWL com estado real dos beans Spring
- Permite consulta de quais módulos estão UP/DOWN

### HarnessGovernanceConfig
- `@ConfigurationProperties(prefix = "ia-core.harness.governance")`
- Beans para `OntologyLoader`, `DependencyValidator`, `DeployOrderCalculator`, `SparqlService`

## Ontology Schema (harness-governance.owl)

### Classes Principais

| Classe | Descrição |
|--------|-----------|
| `:Module` | Classe base para qualquer módulo ia-core-* |
| `:ServiceModule` | Módulo de serviço (backend) |
| `:ViewModule` | Módulo de view (frontend Vaadin) |
| `:ModelModule` | Módulo de modelo (entidades JPA) |
| `:RestModule` | Módulo de REST API |
| `:SecurityModule` | Módulo de segurança |
| `:LlmModule` | Módulo de LLM/IA |
| `:QuartzModule` | Módulo de agendamento Quartz |
| `:FlywayModule` | Módulo de migração Flyway |
| `:HarnessModule` | Módulo do harness (orquestração) |
| `:Contract` | Contrato de interface exposto por módulo |
| `:TenantIsolationLevel` | Nível de isolamento de multi-tenancy |
| `:Team` | Equipe proprietária |
| `:CriticalityLevel` | Nível de criticalidade |

### Propriedades Principais

| Propriedade | Domínio | Range | Descrição |
|-------------|---------|-------|-----------|
| `:dependsOn` | `:Module` | `:Module` | Dependência obrigatória |
| `:optionalDependency` | `:Module` | `:Module` | Dependência opcional |
| `:providedBy` | `:Module` | `:Module` | Fornecido por outro módulo |
| `:consumesContract` | `:Module` | `:Contract` | Consome contrato |
| `:exposesContract` | `:Module` | `:Contract` | Expõe contrato |
| `:hasVersion` | `:Module` | `xsd:string` | Versão do módulo |
| `:minCompatibleVersion` | `:Module` | `xsd:string` | Versão mínima compatível |
| `:maxCompatibleVersion` | `:Module` | `xsd:string` | Versão máxima compatível |
| `:mavenGroupId` | `:Module` | `xsd:string` | GroupId Maven |
| `:mavenArtifactId` | `:Module` | `xsd:string` | ArtifactId Maven |
| `:startupOrder` | `:Module` | `xsd:int` | Ordem de inicialização |
| `:healthCheckEndpoint` | `:Module` | `xsd:string` | Endpoint de health check |
| `:startupTimeoutSeconds` | `:Module` | `xsd:int` | Timeout de inicialização |
| `:shutdownTimeoutSeconds` | `:Module` | `xsd:int` | Timeout de shutdown |
| `:isSingleton` | `:Module` | `xsd:boolean` | É singleton |
| `:isStateless` | `:Module` | `xsd:boolean` | É stateless |
| `:supportsMultiTenancy` | `:Module` | `xsd:boolean` | Suporta multi-tenancy |
| `:tenantIsolationLevel` | `:Module` | `:TenantIsolationLevel` | Nível de isolamento |
| `:ownerTeam` | `:Module` | `:Team` | Equipe proprietária |
| `:criticalityLevel` | `:Module` | `:CriticalityLevel` | Nível de criticalidade |
| `:deprecationDate` | `:Module` | `xsd:date` | Data de deprecation |
| `:removalDate` | `:Module` | `xsd:date` | Data planejada de remoção |
| `:complianceFrameworks` | `:Module` | `xsd:string` | Frameworks de compliance |

### SHACL Shapes

| Shape | Target | Descrição |
|-------|--------|-----------|
| `:NoCyclicDependenciesShape` | `:Module` | Não há dependências cíclicas |
| `:ModuleVersionShape` | `:Module` | Versão obrigatória |
| `:ModuleCriticalityShape` | `:Module` | Criticality obrigatória |
| `:MultiTenancyConsistencyShape` | `:Module` | Se multi-tenancy, deve ter nível de isolamento |
| `:KnownTeamShape` | `:Module` | Equipe deve ser conhecida |
| `:CriticalModuleHasHealthCheckShape` | `:Module` | CRITICAL deve ter health check endpoint |

## Consultas SPARQL Pré-definidas

### Q1: Módulos que dependem de um dado módulo
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?dependent ?dependentVersion WHERE {
    ?dependent :dependsOn :ia-core-security-service ;
               :hasVersion ?dependentVersion .
}
ORDER BY ?dependent
```

### Q2: Ordem de inicialização
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?module ?order WHERE {
    ?module a :Module ;
            :startupOrder ?order .
}
ORDER BY ?order
```

### Q3: Módulos CRITICAL sem health check
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?module WHERE {
    ?module a :Module ;
            :criticalityLevel :CRITICAL .
    FILTER NOT EXISTS { ?module :healthCheckEndpoint ?hc }
}
```

### Q4: Módulos com multi-tenancy NAMED_GRAPH
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?module WHERE {
    ?module a :Module ;
            :supportsMultiTenancy true ;
            :tenantIsolationLevel :NAMED_GRAPH .
}
```

### Q5: Módulos deprecated
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?module ?removalDate WHERE {
    ?module a :Module ;
            :deprecationDate ?depDate .
    OPTIONAL { ?module :removalDate ?removalDate }
}
```

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-harness` | Novo pacote `com.ia.core.service.governance` com 6 classes principais |
| `ia-core-llm-service` | Reuso de infraestrutura OWL/Jena existente (sem alterações) |
| `ia-core-security-service` | Indivíduo de módulo registrado na ontologia (dados apenas) |
| `ia-core-service` | Indivíduo de módulo registrado na ontologia (dados apenas) |

### Recursos
- **Arquivo ontologia**: `ia-core-service/src/main/resources/ontology/harness-governance.owl`
- **Pacote Java**: `com.ia.core.service.governance.*`
- **Named graph**: `urn:ia-core:{tenant}:harness:governance`
- **Endpoint actuator**: `/actuator/harness/governance` (opcional, via flag)

### Banco de Dados
- **Triple Store**: Named graph `urn:ia-core:{tenant}:harness:governance` no Jena TDB existente
- **Nenhuma tabela JPA necessária**

## Referências
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner
- **Spring Boot ConfigurationProperties** — Tipagem de propriedades

## Refinamento 2026-12-21 (ontologia)

- **Stack faseado:** Fase 1 usa OWL API + Openllet (já no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é OWL 2 DL; SHACL valida a ABox.
- **Núcleo OWL:** permanece em `ia-core-llm-service` (decisão de 2026-12-21); este módulo de segurança depende dele ou duplica a infraestrutura - risco registrado.
- **Módulo Java:** `ia-core-harness` não tem `src/`; código e recursos ficam em `ia-core-service`.

## Fluxo completo (panorama)

**Entrada:** o conjunto de módulos Maven e seus metadados.
1. **Enumeração** - ler `pom.xml` dos módulos e gerar indivíduos `Module` (artifactId, versão, dependências declaradas).
2. **Carga** - `HarnessGovernanceOntologyLoader` carrega `harness-governance.owl`; reasoner infere tipos (`SecurityModule` etc.).
3. **Validação de dependências** - `ModuleDependencyValidator`: SHACL (ciclos, versão, criticality, tenancy, equipe conhecida) + reasoner (classes insatisfatíveis quando duas criticality incompatíveis).
4. **Ordem de deploy** - `DeployOrderCalculator`: ordenação topológica por `dependsOn`; `startupOrder` só desempata (se `startupOrder` violar a topologia, a topologia vence e o conflito é reportado).
5. **Registro em runtime** - `ModuleRegistry` registra os módulos ativos.
6. **Consultas** - `GovernanceSparqlService` responde dependentes, ordem, críticos sem health check, multi-tenancy.
7. **Relatório CI** - violações geram relatório; falha de build apenas com flag.
**Saída:** ordem de deploy, relatório de violações e catálogo de módulos.
**Pontos a fechar:** onde o código mora (harness não tem `src/`), parsing do Maven model, drift de versão.
