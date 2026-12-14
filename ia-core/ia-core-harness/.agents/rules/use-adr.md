---
name: use-adr
description: >
  Regras para uso de ADRs e fluxo de desenvolvimento consistente.
category: governance
when_to_use: Ative ao tomar decisões arquiteturais, criar ou atualizar ADRs, ou seguir o fluxo de desenvolvimento orientado a casos de uso e testes.
tools:
  - Read
  - Grep
  - Glob
  - List
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "use-adr"
  argument-hint: "[decisão arquitetural] | [contexto do ADR]"
  fase: "governanca"
  rede: "ia-core-harness"
  permissions:
    read: allow
    glob: allow
    grep: allow
    list: allow
---

# Regras para Uso de ADRs e Fluxo de Desenvolvimento

## Modelo Híbrido de Harness

O ecossistema utiliza modelo híbrido:
- **ia-core**: Fornece ADRs base/framework em `ia-core/.agents/adr/`
- **Biblia**: Herda de ia-core e complementa com ADRs específicos em `Biblia/.agents/adr/`. **Conteúdo local tem precedência sobre itens herdados via symlink.**
- **Fonte canônica**: Utilize `Biblia/.agents/` como composição centralizada. Adaptadores (`.kilo/`, `.kilocode/`, etc.) delegam para ela.

## ADRs Relevantes

Ao implementar, consulte os ADRs canônicos:

1. Leia primeiro `Biblia/.agents/adr/README.md` (projeto específico) e `ia-core/.agents/adr/README.md` (base/framework)
2. Selecione decisões aplicáveis. Em caso de conflito entre local e herdado, prevalece o conteúdo local
3. Siga a governança de ADRs: consulte ciclo de vida, metadados e critérios ADR vs rules

### Governança de ADRs
- **Ciclo de vida:** Proposed → Accepted/Rejected. Aceitos podem virar Deprecated/Superseded. **Nunca deletar ADRs históricos** - usar Superseded com links cruzados
- **ADR vs rules:** Criar ADR para decisões arquiteturais significativas com trade-offs/impacto em múltiplos módulos. Usar `.agents/rules/` para guias operacionais/constraints/checklists
- **Rastreabilidade:** Quando decisão for no contexto de OpenSpec, adicionar `Linked OpenSpec change: <nome-change>` ao ADR
- **Metadados:** Status, Deciders, Data, Tags, Links (Related ADRs, Supersedes/Superseded-by, Linked OpenSpec change)

## Fluxo de Desenvolvimento Orientado a AIUP e Testes

Para toda mudança de código, siga primeiro `.agents/rules/coding-methodology-governance.md`.
Os artefatos de domínio AIUP em `docs/` (requisitos, CDUs/use cases, RNs/business
rules, test cases e stack) são a fonte de verdade. OpenSpec controla proposal,
spec, design, tasks, verificação e arquivamento da mudança; registre links para
os artefatos AIUP aplicáveis, sem duplicá-los dentro da change.

### Fase 1: Identificação e Criação de Casos de Uso

1. **Analisar requisitos do módulo**
    - Ler README.md do módulo para entender objetivo e contexto
    - Identificar funcionalidades principais e casos de uso

2. **Identificar casos de uso principais**
    - Mapear requisitos funcionais para casos de uso
    - Identificar atores e pré-condições

3. **Consultar/criar CDUs seguindo ADR-053 e a governança AIUP**
    - Localização canônica: `docs/use_cases/`; OpenSpec contém apenas a referência ao CDU aplicável
    - Estrutura: `CDUXXX-NomeDoCasoDeUso/README.md`
    - Seguir estrutura completa do ADR-053 (metadados, descrição, atores, fluxos, regras, etc.)

4. **Documentar fluxos e regras de negócio**
    - Fluxo principal (Given-When-Then)
    - Fluxos alternativos e de exceção
    - Regras de negócio com identificadores (RN001, RN002, etc.)

5. **Consultar/criar RNs seguindo ADR-054 e a governança AIUP**
    - Localização canônica: `docs/business-rules/`; OpenSpec contém apenas a referência à RN aplicável
    - Estrutura: `ModuloFuncionalidade/README.md`
    - Seguir estrutura completa do ADR-054 (visão geral, regras, critérios, severidade, etc.)
    - Mapear regras do CDU para códigos de regra (PREFIXO_001, PREFIXO_002, etc.)

### Fase 2: Varredura de Classes Testáveis

1. **Analisar estrutura do módulo**
    - Identificar classes testáveis em `src/main/java`
    - Verificar métodos públicos e complexidade ciclomática

2. **Identificar classes testáveis**
    - Classes com lógica de negócio
    - Métodos com complexidade ciclomática > 3
    - Validações e regras de negócio
    - Conversões e transformações

3. **Avaliar tipos de testes aplicáveis**
    - Consultar ADR-012 para critérios por tipo de módulo
    - Model: Unitários, Validação, Conversão
    - Service: Unitários, Integração, Transação
    - REST: Unitários, Integração, Segurança
    - View: Unitários, Integração, E2E

4. **Ler README.md do módulo**
    - Entender objetivo e contexto
    - Identificar tipos de testes aplicáveis
    - Verificar ADRs relevantes

### Fase 3: Criação de Casos de Teste AIUP

1. **Criar documentos de casos de teste**
    - Localização canônica: `docs/test_cases/`; OpenSpec contém apenas a referência ao caso de teste aplicável
    - Nomenclatura: `<NomeDaClasse>-<Camada>-<Cenário>.md`
    - Exemplo: `ServiceExecutionContext-Service-layer.md`

2. **Cenários de teste aprovados e executáveis**
    - Cobrir fluxos principais, alternativos, erros e regras aplicáveis
    - Criar/atualizar testes executáveis antes da implementação sempre que possível (Red → Green → Refactor)
    - Registrar e justificar qualquer impedimento técnico ao teste prévio

3. **Mapear cenários do CDU**
    - Referenciar CDU correspondente
    - Mapear fluxos do CDU para casos de teste
    - Documentar gaps de cobertura

4. **Criar feature files Cucumber (opcional para testes BDD)**
    - Localização: `src/test/resources/features`
    - Nomenclatura: `<NomeDoCasoDeUso>.feature`
    - Usar linguagem Gherkin (Given-When-Then)
    - Mapear cenários do CDU para scenarios do Cucumber
    - Exemplo: `gerenciamento-usuarios.feature`

5. **Criar step definitions Cucumber (se feature files existirem)**
    - Localização: `src/test/java/.../cucumber`
    - Nomenclatura: `<NomeDoCasoDeUso>StepDefinitions.java`
    - Estender `BaseCucumberTest` do ia-core-test
    - Implementar steps que correspondem aos scenarios

### Fase 4: Implementação do Caso de Uso

1. **Implementar classes e métodos**
    - Basear-se nos requisitos e artefatos AIUP aprovados e nos testes executáveis
    - Seguir ADRs aplicáveis e a ordem de camadas definida em `docs/architecture/stack.md`
    - Implementar somente o escopo necessário, respeitando dependências e limites de camada

2. **Usar padrões definidos nos ADRs**
    - ADR-010: Padrões de Nomenclatura
    - ADR-011: Padrões de Tratamento de Exceções
    - ADR-018: Business Rule Chain Pattern
    - ADR-019: Service Validator Pattern
    - Outros ADRs relevantes ao contexto

3. **Criar testes simultaneamente com classes**
    - Seguir ADR-012 e Red → Green → Refactor
    - Criar/executar o teste de comportamento antes do código de produção sempre que possível
    - Registrar qualquer impedimento técnico ao teste prévio

### ADR e Rastreabilidade
- **Decisões arquiteturais:** Se a implementação exigir decisão arquitetural significativa com trade-offs, criar/atualizar ADR seguindo a governança de ADRs (Proposed → Accepted/Rejected). Adicionar `Linked OpenSpec change: <nome-change>`. Nunca deletar ADRs históricos - usar `Superseded` com links cruzados.
- **ADR vs rules:** Esclarecimentos, guias operacionais, constraints ou checklists vão para `.agents/rules/`. Decisões arquiteturais significativas vão para `docs/architecture/decisions/`.
- **Fonte canônica:** Consulte `Biblia/.agents/adr/README.md` (projeto) e `ia-core/.agents/adr/README.md` (base). Respeite precedência local > herdado.

### Fase 5: Avaliação de Cobertura e Lacunas de Requisito

1. **Expandir casos de teste**
    - Adicionar cenários de borda
    - Incluir casos de exceção
    - Documentar fluxos alternativos; submeter mudanças de requisito ao workflow AIUP e reaprovar antes de continuar a implementação

2. **Adicionar testes de integração**
    - Quando necessário conforme critérios do ADR-012
    - Testar interação com banco de dados
    - Testar publicação de eventos

3. **Documentar todos os cenários**
    - Garantir cobertura de todos os fluxos do CDU
    - Mapear cada cenário para testes

### Fase 6: Refinamento dos Testes

1. **Implementar testes completos**
    - Basear-se em casos de teste AIUP aprovados; criar cada teste antes de qualquer código adicional que ele valide
    - Usar classes base do ia-core-test
    - Seguir padrões do ADR-012

2. **Garantir cobertura mínima de 85%**
    - Executar testes com JaCoCo
    - Adicionar testes até atingir cobertura mínima
    - Priorizar linhas, branches e condições não cobertas

3. **Executar testes com cobertura por módulo**
    - Para testar um módulo individualmente: `mvn test jacoco:report -pl <nome-do-modulo>`
    - Para testar todos os módulos: `mvn test jacoco:report`
    - Verificar relatório de cobertura em `target/site/jacoco/index.html`
    - Adicionar testes adicionais se cobertura < 85%

4. **Configuração do JaCoCo**
    - O plugin jacoco-maven-plugin já está configurado no pom.xml pai
    - Execução automática na fase `verify` do Maven
    - Relatório gerado em `target/site/jacoco/index.html`
    - Cobertura mínima obrigatória: 85%

## Estrutura AIUP de CDUs

**Localização canônica**: `docs/`, conforme as convenções AIUP vigentes do projeto.
Changes OpenSpec devem referenciar o CDU aplicável, não conter uma cópia.

Use a estrutura/nomenclatura definida pelo AIUP do projeto; não presuma que
pastas `cdu/` dentro de changes OpenSpec sejam a fonte canônica.

**Padrão de Nomenclatura**:
- CDU seguido de número sequencial de 3 dígitos
- Nome descritivo em kebab-case
- Exemplo: CDU001-GerenciamentoUsuarios

## Estrutura AIUP de RNs (Regras de Negócio)

**Localização canônica**: `docs/`, conforme as convenções AIUP vigentes do projeto.
Changes OpenSpec devem referenciar a RN aplicável, não conter uma cópia.

Use a estrutura de documentação definida pelo AIUP; não presuma que `rn/` em
uma change OpenSpec seja a fonte canônica.

**Padrão de Nomenclatura**:
- 3 letras em maiúsculas identificando o módulo (PREFIXO)
- 3 dígitos sequenciais por módulo (001, 002, 003, ...)
- Exemplo: FAM_001, PES_001, FIN_001

**Estrutura do Documento RN**:
- Visão Geral
- Referência (CDU, Service, Módulo)
- Regras de Negócio (Nome, Descrição, Critérios, Severidade, Referência CDU)
- Padrão de Implementação
- Referências

## Integração com README.md dos Módulos

Cada módulo deve ter README.md na raiz explicando:
- Objetivo do módulo
- Principais funcionalidades
- Tipos de testes aplicáveis
- Dependências principais
- ADRs relevantes

## Integração com Skills OpenSpec

Utilize as skills OpenSpec disponíveis quando apropriado:
- Não usar `openspec-create-domain-artifacts` neste projeto: é uma skill legada incompatível com a fonte canônica AIUP em `docs/`.
- **`openspec-apply-change`**: Aplicar implementação seguindo specs da change
- **`openspec-verify-change`**: Verificar conformidade antes de arquivar
- **`openspec-archive-change`**: Arquivar change após validação

## Test-Case e implementação com TDD

- Casos de teste AIUP ficam na localização canônica definida em `docs/`; testes executáveis Java ficam em `src/test/java/`.
- Cada cenário documentado deve guiar um teste executável. Use Red-Green-Refactor e mantenha requisitos AIUP, task OpenSpec, ADR (quando aplicável), teste e implementação rastreáveis.
- Não crie novos documentos de Test-Case em `src/test/resources/test-cases/`.
- Consulte `.agents/skills/implementing-openspec-changes-with-tdd/SKILL.md` para o fluxo detalhado.

## Critérios de Tipos de Testes por Módulo

**Módulos Model (ia-core-*-model)**:
- Testes Unitários: DTOs, Entities, Enums, Interfaces
- Testes de Validação: Jakarta Validation annotations
- Testes de Conversão: Mappers e Converters
- Cobertura Esperada: 85%+

**Módulos Service (ia-core-*-service)**:
- Testes Unitários: Services, Validators, Rules, Business Logic
- Testes de Integração: Repositories, Event Publishing
- Testes de Transação: @Transactional annotations
- Cobertura Esperada: 85%+

**Módulos REST (ia-core-*-rest)**:
- Testes Unitários: Controllers, Filters, Exception Handlers
- Testes de Integração: Endpoints REST com MockMvc
- Testes de Segurança: JWT, Authentication, Authorization
- Cobertura Esperada: 85%+

**Módulos View (ia-core-*-view)**:
- Testes Unitários: Managers, Converters, Validators
- Testes de Integração: Views com SpringUIUnitTest
- Testes E2E: Fluxos críticos com TestBench (ADR-039)
- Cobertura Esperada: 85%+

## ADRs Principais

Consulte sempre os READMEs para a lista atualizada:
- **ia-core:** `.agents/adr/README.md` (padrões framework, design patterns, governança)
- **Biblia:** `.agents/adr/README.md` (decisões específicas do domínio)

Siga a governança vigente em ambos os READMEs (ciclo de vida, metadados, ADR vs rules, rastreabilidade com OpenSpec). Remova referências a listas estáticas - use os READMEs como fonte de verdade.
