# Literature Review — Change ia-core-bi-module

## Resumo Executivo

Esta revisão de literatura fundamenta a especificação da change `ia-core-bi-module`, que propõe um módulo de Business Intelligence para o framework ia-core, com camadas model, service, rest, view, incluindo pipeline de BI, descoberta de padrões, análise conversacional (NL2BI) e orquestração multi-agente.

A revisão consolida 6 artigos arXiv (2024-2025) sobre plataformas de BI com LLM, NL2SQL/NL2BI, agentic knowledge bases, redução de custo computacional, e survey sobre LLM-as-Data-Analyst, além de documentação oficial do Spring Boot 4 / Spring Framework 7 / Java 25.

**Conclusão principal**: A change está bem alinhada com o estado da arte em BI baseado em agentes LLM, mas apresenta gaps importantes: (1) falta de mecanismo de seleção seletiva de schema para redução de custo de tokens (Single View Selection do ChatBI), (2) falta de database profiling e KB mantida para NL2SQL industrial (RubikSQL), (3) falta de loop interativo para redução de custo (Datalake Agent), e (4) não especifica isolamento de tenant de forma detalhada para orquestração multi-agente.

## Fontes Consultadas

| Fonte | Tipo | Ano | Relevância |
|-------|------|-----|------------|
| arXiv:2412.02205 | Artigo acadêmico (ICDE 2025) | 2024/2025 | DataLab: plataforma unificada de BI com LLM |
| arXiv:2405.00527 | Artigo acadêmico | 2024 | ChatBI: NL2BI com Single View Selection |
| arXiv:2508.17590 | Artigo acadêmico | 2025 | RubikSQL: NL2SQL industrial com KB mantida |
| arXiv:2510.14808 | Artigo acadêmico | 2025 | Agentic NL2SQL com redução de custo (87% menos tokens) |
| arXiv:2509.23988 | Survey | 2025 | LLM/Agent-as-Data-Analyst: 4 objetivos de design |
| Spring Boot 4 / Spring Framework 7 / Java 25 | Documentação oficial | 2025-2026 | Stack tecnológica do framework |

## Achados Principais

### 1. Plataforma Unificada de BI com LLM — DataLab (arXiv:2412.02205)

DataLab integra um framework de agentes LLM com interface de notebook computacional aumentado. Suporta múltiplas tarefas de BI (preparação, análise, visualização) para diferentes papéis de dados. Principais contribuições: (1) módulo de incorporação de conhecimento de domínio específico da empresa, (2) mecanismo de comunicação entre agentes para compartilhamento de informação, (3) estratégia de gerenciamento de contexto baseado em células de notebook. Resultados: 58.58% de aumento em acurácia e 61.65% de redução de custo de tokens em tarefas de BI empresarial.

**Implicação para a change**: A arquitetura de orquestração multi-agente (UC-BI-004) deve seguir o padrão de inter-agent communication do DataLab. A análise conversacional (UC-BI-003) deve incluir gerenciamento de contexto baseado em sessão. O módulo de pipeline (UC-BI-001) deve incorporar conhecimento de domínio.

### 2. NL2BI com Single View Selection — ChatBI (arXiv:2405.00527)

ChatBI aborda desafios de NL2SQL em cenários de BI: tabelas com grande número de colunas (limitação de tokens do LLM) e colunas ambíguas (dificuldade de schema linking). Solução: decomposição em Single View Selection (seleção de view única para reduzir colunas) seguida de schema linking com modelo menor e mais barato. Process flow em fases. Resultados: 74.43% de UEX no dataset SRD.

**Implicação para a change**: A análise conversacional (UC-BI-003) deve incluir etapa de seleção de view/contexto antes de gerar consulta, e lidar com ambiguidade de colunas em cenários de BI. Atualmente, a spec propõe "NL2SQL ou hybrid RAG" sem especificar o mecanismo de redução de escopo de schema.

### 3. NL2SQL Industrial com KB Mantida — RubikSQL (arXiv:2508.17590)

Sistema NL2SQL para nível industrial que frama a tarefa como aprendizado contínuo (lifelong learning), exigindo manutenção de Knowledge Base (KB) e geração de SQL. KB construída através de database profiling, structured information extraction, agentic rule mining, e CoT-enhanced SQL profiling. Multi-agent workflow para gerar SQLs precisos. SOTA em KaggleDBQA e BIRD Mini-Dev.

**Implicação para a change**: O módulo de análise conversacional deve incluir database profiling e manutenção contínua de KB de domínio para consultas precisas em dados de negócio. Atualmente, a spec não menciona database profiling nem KB.

### 4. Redução de Custo Computacional — Datalake Agent (arXiv:2510.14808)

Sistema agente para NL2SQL que reduz custos computacionais em até 87%. Em vez de chamar o LLM uma vez com toda meta-informação, emprega loop interativo onde o LLM solicita seletivamente apenas a informação necessária.

**Implicação para a change**: A análise conversacional deve incluir mecanismo de seleção seletiva de schema/meta-informação para reduzir custo de tokens e melhorar performance. Específico para ambiente empresarial com muitos dados.

### 5. LLM/Agent-as-Data-Analyst Survey (arXiv:2509.23988)

Revisão que destila quatro objetivos de design para agentes de análise de dados inteligentes: (1) semantic-aware design, (2) autonomous pipelines, (3) tool-augmented workflows, (4) suporte para open-world tasks. Aborda dados estruturados (NL2SQL, NL2GQL, ModelQA), semi-estruturados, não-estruturados e heterogêneos.

**Implicação para a change**: A arquitetura multi-agente (UC-BI-004) deve incorporar esses quatro objetivos de design. Atualmente, a spec menciona apenas "padrão sequencial, paralelo, hierárquico" sem detalhar esses objetivos.

### 6. Stack Tecnológica (Spring Boot 4 / Java 25)

Mesmo que na change lgpd-spec: Spring Boot 4 com modularização, Jackson 3, versionamento de API REST, resilience built-in, JSpecify null safety, suporte a AOT/GraalVM. Java 25 com scoped values, pattern matching improvements, crypto API improvements.

**Implicação para a change**: Os módulos `ia-core-bi-*` devem usar records para DTOs, RestClient para chamadas externas, Flyway para migrações, OpenTelemetry para observabilidade, e seguir os ADRs existentes.

## Gaps Identificados

| Gap | Descrição | Severidade | Artigo Fonte |
|-----|-----------|------------|--------------|
| G-001 | Falta mecanismo de Single View Selection para redução de escopo de schema em NL2BI | Alta | arXiv:2405.00527 |
| G-002 | Falta de database profiling e KB mantida para NL2SQL industrial | Alta | arXiv:2508.17590 |
| G-003 | Falta de loop interativo para redução de custo de tokens | Alta | arXiv:2510.14808 |
| G-004 | Isolamento de tenant não especificado detalhadamente para orquestração multi-agente | Média | arXiv:2509.23988 |
| G-005 | Não especifica incorporação de conhecimento de domínio empresarial | Média | arXiv:2412.02205 |
| G-006 | Não especifica gerenciamento de contexto baseado em sessão/notebook | Média | arXiv:2412.02205 |
| G-007 | Não especifica quatro objetivos de design (semantic-aware, autonomous pipelines, tool-augmented, open-world) | Baixa | arXiv:2509.23988 |

## Recomendações para a Spec

1. **Adicionar módulo de Single View Selection** antes do schema linking na análise conversacional, para reduzir colunas e evitar limitação de tokens.
2. **Adicionar database profiling e manutenção de KB de domínio** para consultas NL2SQL precisas em dados de negócio.
3. **Adicionar loop interativo de seleção seletiva de meta-informação** para redução de custo de tokens (até 87% de redução).
4. **Especificar isolamento de tenant detalhado** para orquestração multi-agente, com tenant_id em todas as consultas e mensagens entre agentes.
5. **Adicionar módulo de incorporação de conhecimento de domínio** específico para tarefas de BI empresarial.
6. **Especificar gerenciamento de contexto baseado em sessão** para análise conversacional, com limites configuráveis e FIFO.
7. **Incorporar os quatro objetivos de design** do survey LLM/Agent-as-Data-Analyst na arquitetura multi-agente.

## Validação contra Código Atual

O código atual não possui nenhum módulo `ia-core-bi-*`. Os seguintes componentes existentes podem ser reaproveitados:

| Componente existente | Localização | Reaproveitamento na ia-core-bi-module |
|---------------------|-------------|---------------------------------------|
| BaseEntity + TSID + @SuperBuilder + @HasVersion | ia-core-model | Padrão de entidade para entidades de BI |
| Business Rule Chain (ADR-018) | Regras de negócio | Validações de pipeline, descoberta, orquestração |
| Service Validator (ADR-019) | Validação de serviços | Validação dinâmica de configuração de pipeline |
| Translator (ADR-003) | Internacionalização | Mensagens bi.* (pt_BR/en_US) |
| CoreRestControllerAdvice | ia-core-rest | Tratamento de erros BI |
| Domain Events (ADR-005) | Eventos de domínio | Notificação de conclusão de pipeline, descoberta |
| ContextRegistry | ia-core-security-service | Contexto de tenant para isolamento |

**Não há conflitos** com o código atual — a change propõe novos módulos que seguem os mesmos padrões estabelecidos. No entanto, não existem componentes de NL2SQL, NL2BI, ou orquestração de agentes LLM no código atual — esses são totalmente novos.
