# Specification: ia-core Business Intelligence Module

## Diagrams

### Module Dependency Graph

```mermaid
graph TB
    subgraph ia-core-bi-model
        M1[BaseBIEntity]
        M2[23 Enums]
        M3[4 Value Objects]
        M4[8 Base Interfaces]
        M5[BiDefinitions]
    end

    subgraph ia-core-bi-service
        S1[Pipeline Services]
        S2[Pattern Discovery]
        S3[Analytical Services]
        S4[Conversational Services]
        S5[Multi-Agent Orchestration]
        S6[Synthetic Data Services]
        S7[Evaluation Services]
        S8[Security Services]
    end

    subgraph ia-core-bi-rest
        R1[BI REST Controllers]
        R2[OpenAPI Docs]
        R3[Exception Handlers]
    end

    subgraph ia-core-bi-view
        V1[Dashboard Views]
        V2[Agent Orchestration UI]
        V3[Pipeline Monitor]
        V4[Conversational BI]
        V5[Chart Visualization]
    end

    M1 --> S1
    M2 --> S1
    M3 --> S1
    M4 --> S1
    M4 --> S2
    M4 --> S3
    M4 --> S4
    M5 --> S1

    S1 --> R1
    S2 --> R1
    S3 --> R1
    S4 --> R1
    S5 --> R1
    S6 --> R1
    S7 --> R1
    S8 --> R1

    R1 --> V1
    R1 --> V2
    R1 --> V3
    R1 --> V4
    R1 --> V5

    subgraph External
        LLM[ia-core-llm-service]
        MCP[MCP Chart Server]
        DB[Database]
    end

    S1 --> LLM
    S4 --> LLM
    S5 --> LLM
    S5 --> MCP
    S1 --> DB
    S2 --> DB

### Hybrid 4-Layer Pipeline (COGNI-inspired)

```mermaid
graph LR
    subgraph Offline
        I1[Slide-adaptive Chunking]
        I2[Dual Index FAISS + BM25]
        I3[Entity/Keyword Extraction]
    end
    
    subgraph Online
        R1[LoRA Router Qwen-2.5-1.5B]
        R2[Modality Decision SQL vs Doc]
        R3[Complexity Assessment]
    end
    
    subgraph Retrieval
        RT1[NL2SQL Agent Self-correcting]
        RT2[Hybrid RAG RRF + Reranking]
        RT3[Recursive LMs Multi-hop]
    end
    
    subgraph Cache
        C1[Embedding Similarity]
        C2[Entity Overlap]
        C3[Intent Match]
        C4[Polarity Alignment]
        C5[Freshness Check]
    end
    
    I1 --> I2 --> I3
    R1 --> R2
    R1 --> R3
    R2 --> RT1
    R2 --> RT2
    R3 --> RT3
    RT1 --> C1
    RT2 --> C1
    C1 --> C2 --> C3 --> C4 --> C5
```

### Multi-Agent Architecture (5 Agents Sequential)

```mermaid
graph LR
    A[Data Retrieval NL->SQL, Read-only] --> B[Data Analysis Patterns, Charts]
    B --> C[Report Aggregation Markdown, i18n]
    C --> D[Follow-up Questions Contextual]
    D --> E[Chart Config Viz Metadata]
    
    subgraph Data Layer
        F[Object Storage]
        G[Metadata]
        H[Warehouse]
        I[Cache]
    end
    
    subgraph MCP Layer
        J[Antvis/mcp-server-chart bar,line,pie,scatter funnel,treemap,sankey]
    end
    
    A --> F
    B --> J
    F --> A
    H --> A
    G --> B
```

### Business Logic Hierarchy

```mermaid
graph TD
    P[Persona Job Role] --> WS[Work Scenario Recurring Situation]
    WS --> WF[Workflow Analytical Tasks]
    WF --> CL[Complexity Level 0-4]
    CL --> L0[0/1: Single Metric]
    CL --> L2[2: Comparative]
    CL --> L3[3: Derived Metric]
    CL --> L4[4: Compositional]
```

### Data Science Reference Framework (Brodie 2023)

```mermaid
graph LR
    AX[Axiology Values/Ethics]
    ON[Ontology Entities/Relations]
    EP[Epistemology Knowledge/Validation]
    ME[Methodology Approaches]
    MT[Methods Techniques]
    TC[Technology Tools/Infra]
    
    AX --> ON --> EP --> ME --> MT --> TC
```

---

## Purpose

Definir a especificação completa e formal de Business Intelligence como módulo `ia-core` reutilizável, composta por 4 módulos Maven (model, service, rest, view) que implementam 8 capabilities de BI baseadas na análise rigorosa de 11 artigos científicos do arXiv (2021-2026). Esta especificação consolida definições formais, arquiteturas de referência, módulos, técnicas avançadas, padrões de LLM/multi-agentes, frameworks de avaliação e requisitos de segurança para consumo por múltiplas aplicações.

---

## Requirements

### Requirement: Definições Formais de BI

O sistema MUST fornecer definições formais e consolidadas para:
- Business Intelligence (estratégias, metodologias, tecnologias para análise de dados empresariais)
- Data Mining (processo não trivial de identificar padrões válidos, novos, úteis, compreensíveis)
- Data Science (paradigma de pesquisa, não ciência - Brodie 2023)
- Augmented Analytics (automação, ML, NLP no ciclo de análise)
- Conversational BI (análise em linguagem natural como processamento de consulta heterogêneo)

#### Scenario: Consulta de definição

- **WHEN** um desenvolvedor consulta a especificação
- **THEN** todas as 5 definições MUST estar presentes com fontes citadas
- **AND** cada definição MUST incluir funções/subáreas principais

---

### Requirement: Framework de Referência de Data Science (6 Componentes)

O sistema MUST implementar o framework unificador de 6 dimensões (Brodie 2023):

| Dimensão | Foco | Aplicação em BI |
|----------|------|-----------------|
| Axiologia | Valores e ética | Privacidade, transparência, fairness, governança |
| Ontologia | Entidades, relações, propriedades | Modelagem de domínio, taxonomias, hierarquias |
| Epistemologia | Aquisição e validação de conhecimento | Causalidade vs correlação, inferência estatística |
| Metodologia | Abordagens de pesquisa | Paradigmas, design experimental, metodologias ágeis |
| Métodos | Técnicas analíticas específicas | Estatística, ML, data mining, visualização |
| Tecnologia | Ferramentas e infraestrutura | Plataformas, armazenamento, visualização, cloud |

#### Scenario: Validação de arquitetura

- **WHEN** uma nova capability de BI é proposta
- **THEN** ela MUST mapear para pelo menos 3 das 6 dimensões
- **AND** lacunas em Axiologia ou Epistemologia MUST ser justificadas

---

### Requirement: Arquitetura Híbrida 4-Camadas (Pipeline COGNI)

O sistema MUST implementar pipeline com 4 camadas:

#### Camada 1: Indexing (Offline)

- **Slide-adaptive chunking**: recursivo para texto, hierárquico para estruturado (tabelas, gráficos, key-value)
- **Dual-index**: FAISS (semântico) + BM25 (keyword)
- **Entity/keyword extraction**: enriquecimento de índices
- **Target**: Hybrid RAG 78.3% → 88.3%

#### Camada 2: Routing (Online)

- **Model**: LoRA fine-tuned Qwen-2.5-1.5B-Instruct
- **Dual output**: modality decision (SQL vs Document) + complexity assessment
- **Training**: 2.812 perguntas sintéticas validadas por LLM
- **Target**: 93.8% accuracy, ~7x menor custo vs frontier

#### Camada 3: Retrieval & Execution (Complexity-Adaptive)

**Structured Path (NL2SQL)**:
- Self-correcting NL2SQL agent (LangGraph)
- Stages: Table selection → SQL generation → Validation → Execution
- Two-tier correction: in-place syntax repair + full regeneration with error context
- **Target**: 93.9% G-Eval

**Unstructured Path (Document)**:
- Factual queries → Hybrid RAG + RRF fusion + 2-stage LLM reranking
- Multi-hop synthesis → Recursive Language Models (RLM)
- **Target**: 91.0% on multi-hop

#### Camada 4: Verified Semantic Cache

- **Problem**: Embedding similarity alone → false cache hits
- **Solution**: Multi-dimensional equivalence verification
- **Dimensions** (ALL required):
  1. Embedding similarity (>0.8 threshold)
  2. Entity overlap
  3. Intent match
  4. Polarity alignment
  5. Freshness validation
- **Target**: Zero false cache hits, 8.4x latency reduction

#### Scenario: Consulta heterogênea

- **WHEN** usuário pergunta "Vendas Nordeste último trimestre"
- **THEN** pipeline MUST: normalizar vocabulário → verificar cache → rotear (SQL) → gerar SQL auto-corretivo → executar → analisar → gerar gráfico → responder
- **AND** latência MUST ser <120s

---

### Requirement: Arquitetura Multi-Agente (5 Agentes Sequenciais CrewAI)

O sistema MUST implementar 5 agentes especializados em pipeline sequencial:

| Agente | Responsabilidade | Output |
|--------|-----------------|--------|
| Data Retrieval | NL→SQL schema-aware, read-only enforcement | SQL + cached result set |
| Data Analysis | Pattern/trend/anomaly detection, chart generation via MCP | Patterns, insights, chart objects |
| Report Aggregation | Synthesis, markdown, language detection/translation | Formatted markdown report |
| Follow-up Questions | Contextual suggestions | Follow-up suggestions |
| Chart Configuration | Visualization metadata (types, axes, labels) | UI viz metadata |

#### Scenario: Análise multi-turno

- **WHEN** usuário faz pergunta inicial e follow-up
- **THEN** agentes MUST executar em sequência com contexto compartilhado via LangGraph checkpointer
- **AND** Chart Config agent MUST usar MCP para visualizações

---

### Requirement: 6 Módulos Principais de BI

O sistema MUST implementar 6 módulos com sub-módulos e técnicas definidas:

#### Módulo 1: Ingestão e Validação de Dados

**Sub-módulos**: Conectores (RDBMS, APIs, Documentos), Validação qualidade, Data profiling/metadata, Enrichment/normalização
**Técnicas**: Autoencoders (feature extraction), Business rule validation, Taxonomy inference (EmTT/GeTT)

#### Módulo 2: Descoberta de Padrões

**Sub-módulos**: Association Rule Mining, Clustering/Segmentação, Classificação/Predição, Anomaly Detection, Taxonomia/Ontologia
**Técnicas**: GPAR, BARM, MAB-ARM, RLAR (ARM avançado), EmTT/GeTT (taxonomia), Autoencoders, Louvain/Leiden (clustering)

#### Módulo 3: Analítico (Preditivo/Prescritivo)

**Sub-módulos**: Modelagem preditiva, Otimização prescritiva, Análise de cenários, Simulação
**Técnicas**: Ensemble methods, Gradient boosting, Neural networks, Reinforcement learning

#### Módulo 4: Interface Conversacional

**Sub-módulos**: NLU, Query routing, NL2SQL generation, Response generation, Context management
**Técnicas**: Multi-agent (CrewAI), Self-correcting NL2SQL, Semantic caching, Context-aware routing

#### Módulo 5: Visualização

**Sub-módulos**: Chart generation, Interactive dashboards, Query parameterization, Export/sharing
**Técnicas**: MCP integration, Chart config agents, Parameterized dashboards

#### Módulo 6: Segurança e Governança

**Sub-módulos**: Input validation, Query guardrails, Multi-tenant isolation, Output validation, Audit/logging
**Técnicas**: Defense-in-depth (4 layers), SQL injection prevention, Read-only enforcement, PII detection

---

### Requirement: Técnicas Avançadas de Data Mining

O sistema MUST suportar as seguintes técnicas (categorizadas):

#### Association Rule Mining Avançado (2025)

| Método | Core Technique | Key Innovation |
|--------|---------------|----------------|
| GPAR | Gaussian Process | Uncertainty quantification, generalization to unseen itemsets |
| BARM | Bayesian | Priors, correlation structures, full posterior distributions |
| MAB-ARM | Multi-Armed Bandit (UCB) | Adaptive exploration, MCTS companion |
| RLAR | Deep Q-Network | Generalizable policy, adapts to datasets |

#### Clustering

- Louvain/Leiden: Community detection (no cluster count needed)
- K-modes: Categorical data
- DBSCAN: Density-based

#### Feature Extraction / Dimensionality Reduction

- **Autoencoders**: Encoding-decoding, bottleneck compression
- **Superior to**: PCA, FA, T-SNE, UMAP em reconstruction error, RMSE, data structure retention, generalization

#### Taxonomy Inference

| Method | Approach | Model Type |
|--------|----------|------------|
| EmTT | Embedding + clustering | Encoder-only (BERT) |
| GeTT | Iterative prompting | Decoder-only (GPT-4, DeepSeek) |

**Formal Problem**: Input: Set of tables D → Output: Entity types T + Taxonomy H=(T,E) as DAG with "is-a" edges

---

### Requirement: LLM Integration Patterns e Fine-tuning

O sistema MUST suportar 4 padrões de integração LLM:

| Pattern | Description |
|---------|-------------|
| Agentic | Multi-agent collaboration (CrewAI, LangGraph) |
| Cognitive | Reasoning + acting integration |
| Contextual | Context-aware, multi-turn conversations |
| Specialized | Domain-specific fine-tuning (Qwen2, DeepSeek) |

#### Fine-tuning Strategies (Amazon KDD Cup'24)

- **LoRA**: Low-Rank Adaptation
- **wise-ft**: Distribution shift handling
- **AWQ 4-bit Quantization**: Efficient inference
- **vLLM**: Optimized serving
- **Logits Processors**: Constrained output generation
- **Ensemble Adapters**: Multiple LoRA adapters in single model

---

### Requirement: Business Logic Hierarchy

O sistema MUST representar lógica de negócio em 4 níveis (arXiv:2601.14518):

1. **Personas**: Job roles, responsibilities, goals, pain points
2. **Work Scenarios**: Recurring business situations per persona
3. **Workflows**: Concrete analytical tasks, step-by-step reasoning
4. **Complexity Levels** (reasoning-based, not syntactic):
   - Level 0/1: Single Metric Analysis
   - Level 2: Comparative Metric Analysis
   - Level 3: Derived Metric Analysis
   - Level 4: Compositional Task Analysis

#### Scenario: Geração de dados Text-to-SQL

- **WHEN** gerando dados de treinamento para NL2SQL
- **THEN** pipeline MUST: modelar lógica de negócio → selecionar schema por relevância → gerar SQL com controle de complexidade → refinar por execução → avaliar (LLM-as-Judge)
- **Target**: Business Realism 98.44%, Question-SQL Alignment 98.59%

---

### Requirement: Dados Sintéticos e Privacidade

O sistema MUST suportar 3 categorias de modelos generativos:

| Model | Mechanism | Pros | Cons |
|-------|-----------|------|------|
| GANs | Generator vs Discriminator | High quality, established | Mode collapse, instability |
| Diffusion | Forward noising → Reverse denoising | High diversity, controllable | Slow inference, high compute |
| LLMs | Instruction-tuned text synthesis | Controllability, reasoning, zero-shot | Text-centric |

**Targets por Data Type**:
- Text: Classification, NER, Relation extraction
- Tabular: Privacy-preserving, augmentation, robust learning
- Graph: Knowledge graphs, molecules, proteins
- Sequential: Time series, recommendation
- Multimodal: Text-image, text-audio pairs

**Quality Metrics**: Fidelity, Diversity, Controllability, Truthfulness, Downstream utility

---

### Requirement: Framework de Avaliação LLM-as-Judge

O sistema MUST implementar avaliação estruturada:

**Judge Model**: Claude Sonnet 4.5
**Dimensions** (1-5 Likert):
1. Factual Accuracy
2. Relevance
3. Completeness
4. Actionability
5. Language Quality

**Additional Metrics**:
- Business Realism: >95% (Text-to-SQL synthesis)
- Question-SQL Alignment: >95%
- Hallucination-Free Rate: >90% (cross-reference raw results)
- Functional Accuracy: 95.3% (multi-agent)

**Mitigation**: Structured rubrics, explicit criteria, grounding in real data

---

### Requirement: Segurança Defense-in-Depth (4 Layers)

O sistema MUST implementar 4 camadas de segurança:

| Layer | Controls |
|-------|----------|
| 1. Input Validation | Sanitization, SQL injection prevention, length limits, type validation |
| 2. Query Guards | Block DROP/DELETE/INSERT/ALTER/CREATE/TRUNCATE, table-level ACL, read-only enforcement |
| 3. Multi-tenant Isolation | Service account impersonation, tenant credentials, logical data separation |
| 4. Output Validation | Sensitive data scanning, error message sanitization, PII filtering |

**Security Test Results**: 40 security guardrail tests, 100% pass rate

---

### Requirement: Métricas de Qualidade e Performance

O sistema MUST atingir os seguintes targets:

| Metric | Target | Source |
|--------|--------|--------|
| Functional Accuracy | 95.3% | Multi-agent BI |
| Response Latency | <120s | Target |
| Quality Score | >4.5/5.0 | LLM-as-Judge |
| Hallucination-Free Rate | >90% | Multi-agent BI |
| Business Realism | >95% | Text-to-SQL synthesis |
| Question-SQL Alignment | >95% | Text-to-SQL synthesis |
| Cache Latency Reduction | 8.4x | Verified Semantic Cache |
| Routing Accuracy | 93.8% | LoRA Router |
| NL2SQL G-Eval | 93.9% | Self-correcting agent |
| Multi-hop RAG | 91.0% | Recursive Language Models |

---

## Non-Functional Requirements

- **Java 21**, Spring Boot 3.x, Vaadin 25.x como base tecnológica
- **ia-core** framework patterns: ADR-001 (MapStruct), ADR-002 (Specification), ADR-003 (Translator), ADR-004 (ServiceConfig), ADR-005 (Domain Events), ADR-008 (MVVM), ADR-012 (Testing), ADR-014 (Javadoc), ADR-015 (TSID), ADR-018 (BR Chain), ADR-019 (Service Validator), ADR-020 (SuperBuilder), ADR-040 (CAMPOS)
- **LLM Providers**: Ollama (local), OpenAI (cloud) via ia-core-llm-service
- **Database**: PostgreSQL/MySQL/H2 com Flyway migrations
- **Cobertura de testes**: 85%+ significativa (ADR-012), 90%+ em regras críticas
- **Documentação**: OpenAPI/Swagger (springdoc), Javadoc completo
- **Observabilidade**: Logs estruturados, métricas, tracing
- **Modularidade**: 4 módulos Maven independentes com dependências claras

---

## ADRs Aplicáveis

| ADR | Relation | Application |
|-----|----------|-------------|
| ADR-001 | Guide | MapStruct para DTOs de BI |
| ADR-002 | Guide | Specification para filtros dinâmicos de BI |
| ADR-003 | Guide | Translator para i18n de labels BI |
| ADR-004 | Guide | ServiceConfig para DI de serviços BI |
| ADR-005 | Guide | Domain Events para eventos de analytics |
| ADR-008 | Guide | MVVM para views de BI |
| ADR-012 | Guide | Testing patterns, 85%+ coverage |
| ADR-014 | Guide | Javadoc em todos os elementos públicos |
| ADR-015 | Guide | TSID para identidade de entidades BI |
| ADR-018 | Guide | Business Rule Chain para validações BI |
| ADR-019 | Guide | Service Validator para validações contextuais |
| ADR-020 | Guide | SuperBuilder para entidades JPA de BI |
| ADR-040 | Guide | Classe CAMPOS em DTOs de BI |
| ADR-024 | Guide | Versionamento de API via URL |
| ADR-028 | Guide | JWT para autenticação |
| ADR-050 | Guide | Padronização geral do projeto |
| ADR-051 | Guide | Semântica HTTP RFC 9110 para REST BI |

---

## Acceptance Criteria

- [ ] Spec.md contém todos os diagrams (architecture, pipeline, multi-agent, business logic, data science framework)
- [ ] Spec.md define 12 requirements principais com scenarios Given-When-Then
- [ ] Requirements cobrem: definições, framework DS, arquitetura 4-camadas, multi-agente, 6 módulos, técnicas mining, LLM, business logic, synthetic data, evaluation, security, metrics
- [ ] NFRs documentados com stack tecnológico e ADRs
- [ ] ADRs aplicáveis listados com relação e aplicação
- [ ] Critérios de aceitação mensuráveis e verificáveis
- [ ] Estrutura de 4 módulos Maven definida com dependências
- [ ] Mapeamento de capabilities para módulos documentado

