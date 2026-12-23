# Referência arXiv: Reusability in MLOps - Ports and Adapters for Maritime Microservices

## Metadados
- **Título:** Reusability in MLOps: Leveraging Ports and Adapters to Build a Microservices Architecture for the Maritime Domain
- **Autores:** Não especificados no resumo
- **Ano:** 2025
- **arXiv ID:** 2512.08657
- **URL:** https://arxiv.org/abs/2512.08657
- **DOI:** https://doi.org/10.1109/ICSA-C68850.2026.00018
- **Data da consulta:** 2026-12-21

## Resumo
Experience report sobre reuso de Ports and Adapters para construir múltiplos microserviços a partir de uma única codebase (monorepo) no domínio marítimo (Ocean Guard). A arquitetura divide-se em: Core (business logic via DDD), Ports (contratos de interação com dependências externas) e Adapters (implementação dos contratos). Cada microserviço usa um subconjunto diferente de Ports/Adapters. Lições aprendidas: Ports devem ser específicos e agnósticos; Adapters devem ser distintos e finos (sem lógica de negócio).

## Relevância para o ia-core
Alta: o ia-core é um framework modular com 38 módulos que pode se beneficiar do mesmo princípio de reuso de Ports and Adapters entre módulos. A lição de que "Ports devem ser específicos, fornecendo apenas o necessário" e "Adapters devem ser finos" é diretamente aplicável aos RepositoryPorts genéricos atuais.

## Trecho relevante
> Designing generic Ports and Adapters that fit well in the context of multiple microservices can be hard. Ideally, a Port should be specific, providing only what is necessary to satisfy the functionalities required by the core business logic. Moreover, it should be agnostic, ignoring details of any external dependencies that might implement it.

> Choosing when a snippet of code should be isolated into Ports and Adapters or become part of the Core business logic can be hard. Ideally, an Adapter should be distinct, encapsulating a single external dependency. Moreover, it should be thin, providing no meaningful business logic.
