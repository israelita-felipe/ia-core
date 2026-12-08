# arXiv:2508.17590 — RubikSQL: Lifelong Learning Agentic Knowledge Base as an Industrial NL2SQL System

## Metadados
- **Título**: RubikSQL: Lifelong Learning Agentic Knowledge Base as an Industrial NL2SQL System
- **Autores**: Zui Chen, Han Li, et al.
- **Ano**: 2025
- **arXiv ID**: 2508.17590
- **Link PDF**: https://arxiv.org/abs/2508.17590

## Resumo
Sistema NL2SQL para nível industrial que aborda desafios reais de empresa (intents implícitos, terminologia específica de domínio). Frama NL2SQL como tarefa de aprendizado contínuo (lifelong learning) exigindo manutenção de Knowledge Base (KB) e geração de SQL. KB construída através de database profiling, structured information extraction, agentic rule mining, e CoT-enhanced SQL profiling. Emprega multi-agent workflow para gerar SQLs precisos. SOTA em KaggleDBQA e BIRD Mini-Dev.

## Relevância para ia-core-bi-module
- **Alta**: Fornece padrão para NL2SQL em nível industrial com KB mantida, database profiling, e multi-agent workflow. Relevante para o módulo de análise conversacional e descoberta de padrões da change BI.
- **Impacto na spec**: O módulo de análise conversacional deve incluir database profiling e manutenção contínua de KB de domínio para consultas precisas em dados de negócio.
