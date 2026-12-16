# Referência arXiv - DesignRepair Design Guideline-Aware Frontend Repair

## Metadados

| Campo | Valor |
|-------|-------|
| Título | DesignRepair: Dual-Stream Design Guideline-Aware Frontend Repair with Large Language Models |
| Autores | Não informado no resumo |
| Ano | 2024 |
| arXiv ID | 2411.01606 |
| DOI | Não informado |
| URL | https://arxiv.org/html/2411.01606 |
| Data de Publicação | 2024-12-12 |

## Resumo

O aumento de LLMs simplificou a criação de interfaces frontend através de ferramentas como Vercel's V0, mas surfou desafios em qualidade de design (acessibilidade e usabilidade). Soluções atuais, frequentemente limitadas por foco, generalização ou dependência de dados, não abordam essas complexidades. Além disso, nenhuma examina a qualidade de UI design gerado por LLM. O artigo introduz DesignRepair, um sistema dual-stream ciente de diretrizes de design para examinar e reparar problemas de qualidade de design UI tanto do aspecto de código quanto da página renderizada. Utiliza Material Design como base de conhecimento para guiar este processo. Constrói uma base de conhecimento abrangente codificando princípios do Material Design em base de conhecimento de componentes de baixo nível e base de conhecimento de design de sistema de alto nível. DesignRepair emprega um LLM para extração de componentes-chave e utiliza Playwright para análise precisa de página, alinhando-as com as bases de conhecimento estabelecidas. Integra Geração Aumentada por Recuperação (RAG) com LLMs de última geração como GPT-4 para refinar e reparar código frontend de forma holística através de uma estratégia de dividir e conquistar.

## Relevância

Relevante para a change de melhorias visuais. Mostra que diretrizes de design (como Material Design) podem ser codificadas como base de conhecimento para guiar a criação e reparo de interfaces. Apoia a abordagem de definir tokens de design e padrões de componentes no projeto (ADR-056, ADR-100). Sugere usar ferramentas de análise de página (Playwright) para validação visual.

## PDF

https://arxiv.org/pdf/2411.01606
