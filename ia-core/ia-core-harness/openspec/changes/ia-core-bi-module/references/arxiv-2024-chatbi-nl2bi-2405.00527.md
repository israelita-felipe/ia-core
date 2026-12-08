# arXiv:2405.00527 — ChatBI: Towards Natural Language to Complex Business Intelligence SQL

## Metadados
- **Título**: ChatBI: Towards Natural Language to Complex Business Intelligence SQL
- **Autores**: Jinqing Lian, Xinyi Liu, Yingxia Shao, et al. (Beijing University of Posts and Telecommunications, Baidu Inc.)
- **Ano**: 2024
- **arXiv ID**: 2405.00527
- **Link PDF**: https://arxiv.org/abs/2405.00527

## Resumo
Proposta de ChatBI para NL2BI (Natural Language to Business Intelligence). Aborda desafios de NL2SQL em cenários de BI: tabelas com grande número de colunas (limitação de tokens), colunas ambíguas (dificuldade de schema linking). Solução: decomposição do problema em Single View Selection (seleção de view única para reduzir colunas) seguida de schema linking com modelo menor e mais barato. Process flow em fases diferenciado. Resultados: 74.43% de UEX (Useful Execution Accuracy) no dataset SRD, superior a DIN-SQL (20.92%) e MAC-SQL (52.29%).

## Relevância para ia-core-bi-module
- **Crítica**: O UC-BI-003 propõe análise conversacional em linguagem natural. O ChatBI fornece o padrão para NL2BI: Single View Selection para reduzir escopo de schema, processo em fases, e uso de modelo menor para seleção de view antes do LLM.
- **Impacto na spec**: A análise conversacional deve incluir etapa de seleção de view/contexto antes de gerar consulta, e lidar com ambiguidade de colunas em cenários de BI.
