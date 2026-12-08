# Tasks: ia-core Business Intelligence Module

## 1. Decisões de arquitetura e ADRs (pré-requisito)

- [ ] 1.1 Revisar ADRs do ia-core aplicáveis: ADR-001, ADR-002, ADR-003, ADR-004, ADR-005, ADR-008, ADR-012, ADR-014, ADR-015, ADR-018, ADR-019, ADR-020, ADR-024, ADR-028, ADR-040, ADR-050, ADR-051
- [ ] 1.2 Definir estrutura de pacotes: `com.ia.core.bi.model`, `com.ia.core.bi.service`, `com.ia.core.bi.rest`, `com.ia.core.bi.view`
- [ ] 1.3 Criar CDUs para capabilities de BI (baseado na spec)
- [ ] 1.4 Criar RNs para regras de negócio de BI (prefixo: BI_)

## 2. Módulo ia-core-bi-model

### 2.1 Estrutura base e entidades
- [ ] 2.1.1 Criar módulo Maven `ia-core-bi-model` com parent POM
- [ ] 2.1.2 Criar `BaseBIEntity` extendendo `BaseEntity` com TSID, @Version, audit fields (@SuperBuilder)
- [ ] 2.1.3 Configurar Flyway migrations para tabelas de BI (prefixo `VBI__`)

### 2.2 Enums (23 enums)
- [ ] 2.2.1 `EvolutionStage` - estágios de evolução de BI
- [ ] 2.2.2 `DataType` - tipos de dados suportados
- [ ] 2.2.3 `AnalyticsCapability` - capacidades analíticas
- [ ] 2.2.4 `LLMIntegrationPattern` - agentic, cognitive, contextual, specialized
- [ ] 2.2.5 `ProcessingStage` - ingestion, validation, profiling, feature_extraction, etc.
- [ ] 2.2.6 `SyntheticDataMethod` - GAN, Diffusion, LLM
- [ ] 2.2.7 `BusinessLogicComponent` - persona, work_scenario, workflow, complexity_level
- [ ] ] 2.2.8 `AgentOrchestrationPattern` - sequential, parallel, hierarchical
- [ ] 2.2.9 `SecurityLayer` - input_validation, query_guards, multi_tenant_isolation, output_validation
- [ ] 2.2.10 `QueryProcessingStrategy` - nl2sql, hybrid_rag, recursive_lm
- [ ] 2.2.11 `EvaluationDimension` - factual_accuracy, relevance, completeness, actionability, language_quality
- [ ] 2.2.12 `DataMiningTechnique` - gpar, barm, mab_arm, rlar, clustering, anomaly_detection
- [ ] 2.2.13 `TaxonomyInferenceMethod` - EmTT, GeTT
- [ ] 2.2.14 `AgentProtocol` - crewai, langgraph, custom
- [ ] 2.2.15 `DataScienceDimension` - axiology, ontology, epistemology, methodology, methods, technology
- [ ] 2.2.16 `BusinessLogicLevel` - level_0, level_1, level_2, level_3, level_4
- [ ] 2.2.17 `SyntheticDataTarget` - text, tabular, graph, sequential, multimodal
- [ ] 2.2.18 `DocumentProcessingType` - text, table, chart, key_value
- [ ] 2.2.19 `RetrievalStrategy` - structured, unstructured, hybrid
- [ ] 2.2.20 `CacheVerificationDimension` - embedding_similarity, entity_overlap, intent_match, polarity_alignment, freshness
- [ ] 2.2.21 `ErrorCorrectionMode` - in_place_repair, full_regeneration
- [ ] 2.2.22 `VisualizationType` - bar, line, pie, scatter, funnel, treemap, sankey
- [ ] 2.2.23 `FineTuningStrategy` - lora, wise_ft, awq_4bit, vllm, logits_processors, ensemble_adapters

### 2.3 Value Objects (4 VOs)
- [ ] 2.3.1 `BusinessLogicHierarchy` - persona, workScenario, workflow, complexityLevel
- [ ] 2.3.2 `CacheVerification` - embeddingSimilarity, entityOverlap, intentMatch, polarityAlignment, freshness
- [ ] 2.3.3 `AgentConfiguration` - agentType, model, temperature, maxTokens, tools, protocol
- [ ] 2.3.4 `ProcessingCost` - tokenCount, estimatedCost, currency, provider

### 2.4 Definições formais e interfaces base
- [ ] 2.4.1 `BiDefinitions` - 5 definições formais como constantes (BI, DataMining, DataScience, AugmentedAnalytics, ConversationalBI)
- [ ] 2.4.2 `BiPipelineService` - interface para pipeline de dados
- [ ] 2.4.3 `BiPatternDiscoveryService` - interface para descoberta de padrões
- [ ] 2.4.4 `BiAnalyticalService` - interface para análises preditivas/prescritivas
- [ ] 2.4.5 `BiConversationalService` - interface para BI conversacional
- [ ] 2.4.6 `BiMultiAgentService` - interface para orquestração multi-agente
- [ ] 2.4.7 `BiSyntheticDataService` - interface para dados sintéticos
- [ ] 2.4.8 `BiEvaluationService` - interface para avaliação LLM-as-Judge
- [ ] 2.4.9 `BiSecurityService` - interface para segurança 4-camadas

### 2.5 Testes e qualidade
- [ ] 2.5.1 Testes unitários para enums (≥90% cobertura)
- [ ] 2.5.2 Testes unitários para VOs (≥90% cobertura)
- [ ] 2.5.3 Testes de compilação e Javadoc (zero doclint errors)
- [ ] 2.5.4 `mvn clean install` passa sem warnings

## 3. Módulo ia-core-bi-service

### 3.1 Pipeline Services (Ingestion, Validation, Profiling, Feature Extraction)
- [ ] 3.1.1 `BiIngestionService` - conectores RDBMS, APIs, documentos
- [ ] 3.1.2 `BiValidationService` - validação qualidade, business rules
- [ ] 3.1.3 `BiProfilingService` - data profiling, metadata extraction
- [ ] 3.1.4 `BiFeatureExtractionService` - autoencoders, enrichment, normalization
- [ ] 3.1.5 `BiTaxonomyInferenceService` - EmTT (BERT), GeTT (GPT-4/DeepSeek)

### 3.2 Pattern Discovery
- [ ] 3.2.1 `BiAssociationRuleService` - GPAR, BARM, MAB-ARM, RLAR
- [ ] 3.2.2 `BiClusteringService` - Louvain, Leiden, K-modes, DBSCAN
- [ ] 3.2.3 `BiClassificationService` - ensemble, gradient boosting, neural networks
- [ ] 3.2.4 `BiAnomalyDetectionService` - statistical, ML-based

### 3.3 Analytical Services
- [ ] 3.3.1 `BiPredictiveService` - modelagem preditiva
- [ ] 3.3.2 `BiPrescriptiveService` - otimização prescritiva
- [ ] 3.3.3 `BiSimulationService` - análise de cenários, simulação
- [ ] 3.3.4 `BiReinforcementLearningService` - RL para otimização

### 3.4 Conversational BI
- [ ] 3.4.1 `BiNluService` - NLU, intent classification, entity extraction
- [ ] 3.4.2 `BiQueryRoutingService` - LoRA router (Qwen-2.5-1.5B), modality decision, complexity assessment
- [ ] 3.4.3 `BiNl2SqlService` - self-correcting NL2SQL agent (LangGraph)
- [ ] 3.4.4 `BiHybridRagService` - hybrid RAG, RRF fusion, 2-stage reranking
- [ ] 3.4.5 `BiRecursiveLmService` - recursive language models para multi-hop
- [ ] 3.4.6 `BiSemanticCacheService` - verified semantic cache (5 dimensões)

### 3.5 Multi-Agent Orchestration (5 agentes sequenciais)
- [ ] 3.5.1 `BiDataRetrievalAgent` - NL→SQL schema-aware, read-only
- [ ] 3.5.2 `BiDataAnalysisAgent` - pattern/trend/anomaly, chart generation via MCP
- [ ] 3.5.3 `BiReportAggregationAgent` - synthesis, markdown, i18n
- [ ] 3.5.4 `BiFollowUpQuestionsAgent` - contextual suggestions
- [ ] 3.5.5 `BiChartConfigAgent` - visualization metadata via MCP
- [ ] 3.5.6 `BiAgentOrchestrator` - LangGraph checkpointer, shared context

### 3.6 Synthetic Data
- [ ] 3.6.1 `BiGanGeneratorService` - GANs para tabular, graph
- [ ] 3.6.2 `BiDiffusionGeneratorService` - Diffusion models
- [ ] 3.6.3 `BiLlmGeneratorService` - LLM-based synthetic data
- [ ] 3.6.4 `BiSyntheticDataEvaluator` - fidelity, diversity, controllability, truthfulness, utility

### 3.7 Evaluation Services
- [ ] 3.7.1 `BiLlmAsJudgeService` - structured rubrics, 5 dimensions
- [ ] 3.7.2 `BiBusinessRealismEvaluator` - >95% target
- [ ] 3.7.3 `BiQuestionSqlAlignmentEvaluator` - >95% target
- [ ] 3.7.4 `BiHallucinationDetector` - >90% hallucination-free rate
- [ ] 3.7.5 `BiFunctionalAccuracyEvaluator` - 95.3% target

### 3.8 Security Services (4 layers)
- [ ] 3.8.1 `BiInputValidationService` - sanitization, SQL injection prevention, length/type validation
- [ ] 3.8.2 `BiQueryGuardService` - block DML/DDL, table-level ACL, read-only enforcement
- [ ] 3.8.3 `BiMultiTenantIsolationService` - service account impersonation, tenant credentials
- [ ] 3.8.4 `BiOutputValidationService` - sensitive data scanning, error sanitization, PII filtering
- [ ] 3.8.5 `BiSecurityAuditService` - audit logging, compliance (GDPR/LGPD)

### 3.9 Business Rules, Validators, Mappers
- [ ] 3.9.1 Business Rule Chains (ADR-018) para cada capability
- [ ] 3.9.2 Service Validators (ADR-019) para validações contextuais
- [ ] 3.9.3 MapStruct mappers (ADR-001) para DTOs
- [ ] 3.9.4 Domain Events (ADR-005) para eventos de analytics

### 3.10 Testes e qualidade
- [ ] 3.10.1 Testes unitários para services (≥85% cobertura)
- [ ] 3.10.2 Testes de integração com Testcontainers
- [ ] 3.10.3 Testes de segurança (40 guardrail tests, 100% pass)
- [ ] 3.10.4 `mvn clean install` passa sem warnings

## 4. Módulo ia-core-bi-rest

### 4.1 REST Controllers
- [ ] 4.1.1 `BiPipelineController` - endpoints para pipeline
- [ ] 4.1.2 `BiPatternDiscoveryController` - endpoints para pattern discovery
- [ ] 4.1.3 `BiAnalyticalController` - endpoints para preditivo/prescritivo
- [ ] 4.1.4 `BiConversationalController` - endpoints para conversacional BI
- [ ] 4.1.5 `BiMultiAgentController` - endpoints para multi-agente
- [ ] 4.1.6 `BiSyntheticDataController` - endpoints para dados sintéticos
- [ ] 4.1.7 `BiEvaluationController` - endpoints para avaliação
- [ ] 4.1.8 `BiSecurityController` - endpoints para segurança

### 4.2 OpenAPI e documentação
- [ ] 4.2.1 springdoc-openapi configuração
- [ ] 4.2.2 OpenAPI annotations em todos endpoints
- [ ] 4.2.3 Versionamento via URL path (ADR-024)
- [ ] 4.2.4 Exception handling global (ADR-011)

### 4.3 DTOs e validação
- [ ] 4.3.1 Request/Response DTOs com classe CAMPOS (ADR-040)
- [ ] 4.3.2 Jakarta Validation annotations
- [ ] 4.3.3 Specification para filtros dinâmicos (ADR-002)
- [ ] 4.3.4 Translator para i18n (ADR-003)

### 4.4 Testes
- [ ] 4.4.1 Testes unitários controllers com MockMvc
- [ ] 4.4.2 Testes de integração endpoints
- [ ] 4.4.3 Testes de segurança (JWT, authorization)
- [ ] 4.4.4 `mvn clean install` passa sem warnings

## 5. Módulo ia-core-bi-view

### 5.1 Dashboard Views
- [ ] 5.1.1 `BiDashboardView` - overview de métricas BI
- [ ] 5.1.2 `BiMetricsView` - visualização de KPIs
- [ ] 5.1.3 `BiDataQualityView` - data quality monitoring

### 5.2 Agent Orchestration UI
- [ ] 5.2.1 `BiAgentOrchestrationView` - monitoramento 5 agentes
- [ ] 5.2.2 `BiAgentExecutionView` - detalhes execução por agente
- [ ] 5.2.3 `BiAgentConfigView` - configuração de agentes

### 5.3 Pipeline Monitor
- [ ] 5.3.1 `BiPipelineMonitorView` - status pipeline 4-camadas
- [ ] 5.3.2 `BiCacheMonitorView` - semantic cache metrics
- [ ] 5.3.3 `BiRoutingMonitorView` - routing accuracy, latency

### 5.4 Conversational BI Interface
- [ ] 5.4.1 `BiConversationalView` - chat interface NL
- [ ] 5.4.2 `BiQueryHistoryView` - histórico consultas
- [ ] 5.4.3 `BiFollowUpView` - sugestões follow-up

### 5.5 Chart Visualization (MCP Integration)
- [ ] 5.5.1 `BiChartView` - integração MCP (Antvis/mcp-server-chart)
- [ ] 5.5.2 `BiChartConfigView` - configuração visualizações
- [ ] 5.5.3 Chart types: bar, line, pie, scatter, funnel, treemap, sankey

### 5.6 MVVM Pattern (ADR-008)
- [ ] 5.6.1 Managers para cada view
- [ ] 5.6.2 Converters, Validators
- [ ] 5.6.3 Binding com CAMPOS constants

### 5.7 Testes
- [ ] 5.7.1 Testes unitários managers/converters
- [ ] 5.7.2 Testes de integração views (SpringUIUnitTest)
- [ ] 5.7.3 Testes E2E críticos (TestBench - ADR-039)
- [ ] 5.7.4 `mvn clean install` passa sem warnings

## 6. Integração com Biblia

### 6.1 Atualização de dependências
- [ ] 6.1.1 Adicionar `ia-core-bi-model`, `ia-core-bi-service`, `ia-core-bi-rest`, `ia-core-bi-view` no `Biblia/pom.xml`
- [ ] 6.1.2 Publicar `ia-core` SNAPSHOT local/remote

### 6.2 Remoção de código BI do Biblia
- [ ] 6.2.1 Remover `biblia-model` BI entities/enums/interfaces
- [ ] 6.2.2 Remover `biblia-service` BI services
- [ ] 6.2.3 Remover `biblia-rest` BI controllers
- [ ] 6.2.4 Remover `biblia-view` BI views

### 6.3 Extensões específicas do Biblia
- [ ] 6.3.1 Estender interfaces base com lógica aplicação
- [ ] 6.3.2 Configurar prefixos/schemas Flyway multi-module
- [ ] 6.3.3 Adapters para integração com módulos existentes

### 6.4 Testes de integração
- [ ] 6.4.1 `mvn clean install` no Biblia com novas dependências
- [ ] 6.4.2 Testes end-to-end BI funcionalidades
- [ ] 6.4.3 Verificar ausência de regressões em testes existentes

## 7. Documentação e finalização

- [ ] 7.1 Atualizar README.md de cada módulo
- [ ] 7.2 Atualizar MODULES.md do ia-core
- [ ] 7.3 Documentar CDUs e RNs criados (ADR-053, ADR-054)
- [ ] 7.4 Verificar cobertura de testes ≥85% em todos módulos
- [ ] 7.5 Verificar Javadoc zero erros
- [ ] 7.6 `mvn clean install` completo (ia-core + Biblia) sem erros
- [ ] 7.7 Arquivar change `ia-core-bi-module`
- [ ] 7.8 **Arquivar change `bi-specification`** (conforme solicitação)

## 8. Critérios de aceite finais

- [ ] 8.1 4 módulos Maven criados e compilando
- [ ] 8.2 23 enums, 4 VOs, 8 interfaces, BaseBIEntity, BiDefinitions implementados
- [ ] 8.3 8 capabilities de BI implementadas como services
- [ ] 8.4 Cobertura ≥85% (enums/VOs/interfaces ≥90%)
- [ ] 8.5 Javadoc completo, zero doclint
- [ ] 8.6 Biblia compila e roda com dependências ia-core-bi-*
- [ ] 8.7 Endpoints REST acessíveis, views renderizam
- [ ] 8.8 Zero regressões em testes existentes ia-core e Biblia

## 9. Melhorias Baseadas em Literatura Review (Gaps G-001 a G-007)

### G-001: Single View Selection para redução de escopo de schema em NL2BI

- [ ] 9.1.1 Criar `BiViewSelectionService` - seleção automática de view única para reduzir colunas antes do schema linking (ChatBI, arXiv:2405.00527)
- [ ] 9.1.2 Criar `BiSchemaLinker` - schema linking com modelo menor e mais barato após seleção de view
- [ ] 9.1.3 Implementar process flow em fases para NL2BI (decomposição de problema antes da resolução)

### G-002: Database profiling e KB mantida para NL2SQL industrial

- [ ] 9.2.1 Criar `BiDatabaseProfilerService` - profiling automático de bancos de dados (estatísticas, cardinalidade, distribuições)
- [ ] 9.2.2 Criar `BiKnowledgeBaseService` - KB unificada para NL2SQL (database profiling, structured information extraction, agentic rule mining)
- [ ] 9.2.3 Criar `BiSqlProfilingService` - CoT-enhanced SQL profiling para refinamento contínuo da KB
- [ ] 9.2.4 Implementar learned rule mining a partir de consultas históricas

### G-003: Loop interativo para redução de custo de tokens

- [ ] 9.3.1 Criar `BiSelectiveSchemaService` - loop interativo onde o LLM solicita seletivamente apenas meta-informação necessária (Datalake Agent, arXiv:2510.14808)
- [ ] 9.3.2 Implementar mecanismo de redução de custo de tokens (meta: até 87% de redução)
- [ ] 9.3.3 Integrar com `BiNl2SqlService` para uso seletivo de schema

### G-004: Isolamento de tenant detalhado para orquestração multi-agente

- [ ] 9.4.1 Especificar tenant_id obrigatório em todas as consultas de agente (RN-BI-004.1)
- [ ] 9.4.2 Implementar `BiTenantContextFilter` - filtro automático de tenant_id em consultas
- [ ] 9.4.3 Implementar `BiAgentCommunicationAudit` - registro de mensagens entre agentes com tenant_id (RN-BI-004.2)
- [ ] 9.4.4 Implementar validação de protocolo de agente aprovado (RN-BI-004.3)
- [ ] 9.4.5 Implementar filtro de resultado consolidado por tenant (RN-BI-004.4)

### G-005: Incorporação de conhecimento de domínio empresarial

- [ ] 9.5.1 Criar `BiDomainKnowledgeService` - módulo de incorporação de conhecimento de domínio específico da empresa (DataLab, arXiv:2412.02205)
- [ ] 9.5.2 Implementar integração com dicionário de dados empresarial e glossário de negócio
- [ ] 9.5.3 Mecanismo de customização de usuário sobre conhecimento de domínio incorporado

### G-006: Gerenciamento de contexto baseado em sessão/notebook

- [ ] 9.6.1 Criar `BiSessionContextService` - gerenciamento de contexto de sessão para análise conversacional (DataLab, arXiv:2412.02205)
- [ ] 9.6.2 Implementar estratégia FIFO para descarte de interações antigas quando limite excedido
- [ ] 9.6.3 Limite configurável de contexto via application.yml (padrão: 10 interações)
- [ ] 9.6.4 Resolução de referências contextuais (pronomes, "e no mês anterior?", etc.)

### G-007: Quatro objetivos de design para agentes de análise de dados

- [ ] 9.7.1 Documentar semantic-aware design na arquitetura multi-agente (arXiv:2509.23988)
- [ ] 9.7.2 Implementar autonomous pipelines (execução autônoma sem intervenção manual)
- [ ] 9.7.3 Implementar tool-augmented workflows (agentes com acesso a ferramentas externas via MCP)
- [ ] 9.7.4 Implementar suporte para open-world tasks (tarefas fora do escopo pré-definido)
