# arXiv:2510.14808 — Agentic NL2SQL to Reduce Computational Costs

## Metadados
- **Título**: Agentic NL2SQL to Reduce Computational Costs
- **Autores**: Dominik Jehle, Lennart Purucker, Frank Hutter
- **Ano**: 2025
- **arXiv ID**: 2510.14808
- **Link PDF**: https://arxiv.org/abs/2510.14808

## Resumo
Apresenta Datalake Agent, um sistema agente para NL2SQL que reduz custos computacionais. Em vez de chamar o LLM uma vez com toda meta-informação, emprega um loop interativo onde o LLM solicita seletivamente apenas a informação necessária para resolver a tarefa. Reduz tokens usados pelo LLM em até 87% mantendo performance competitiva em 23 bancos de dados com 100 tarefas de question answering sobre tabelas.

## Relevância para ia-core-bi-module
- **Alta**: Aborda otimização de custo de tokens em NL2SQL, relevante para análise conversacional de BI que pode gerar muitos tokens com schema completo.
- **Impacto na spec**: A análise conversacional deve incluir mecanismo de seleção seletiva de schema/meta-informação para reduzir custo de tokens e melhorar performance.
