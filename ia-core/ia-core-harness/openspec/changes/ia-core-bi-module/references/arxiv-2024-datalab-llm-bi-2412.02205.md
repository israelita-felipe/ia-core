# arXiv:2412.02205 — DataLab: A Unified Platform for LLM-Powered Business Intelligence

## Metadados
- **Título**: DataLab: A Unified Platform for LLM-Powered Business Intelligence
- **Autores**: Luoxuan Weng, Yinghao Tang, et al. (Zhejiang University, Peking University, SUSTech)
- **Ano**: 2024 (revisado 2025)
- **arXiv ID**: 2412.02205
- **Aceito em**: ICDE 2025
- **Link PDF**: https://arxiv.org/abs/2412.02205

## Resumo
Apresenta DataLab, uma plataforma unificada de BI que integra um framework de agentes LLM com interface de notebook computacional aumentado. Suporta tarefas de BI para diferentes papéis de dados (preparação, análise, visualização) combinando assistência LLM com customização do usuário. Principais contribuições: módulo de incorporação de conhecimento de domínio, mecanismo de comunicação entre agentes, e estratégia de gerenciamento de contexto baseado em células. Resultados: até 58.58% de aumento em acurácia e 61.65% de redução de custo de tokens em tarefas de BI empresarial.

## Relevância para ia-core-bi-module
- **Crítica**: A change propõe módulos de pipeline de BI, descoberta de padrões, análise conversacional e orquestração multi-agente. O DataLab valida exatamente essa arquitetura: múltiplos agentes colaborando (NL2SQL, NL2DSCode, NL2VIS, detecção de anomalias, análise causal, previsão de séries temporais) com comunicação inter-agente e gerenciamento de contexto.
- **Impacto na spec**: A arquitetura de orquestração multi-agente (UC-BI-004) deve seguir o padrão de inter-agent communication do DataLab, e a análise conversacional (UC-BI-003) deve incluir gerenciamento de contexto baseado em sessão/notebook.
