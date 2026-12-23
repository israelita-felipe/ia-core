# Referência arXiv: Quantitative Analysis of Technical Debt and Pattern Violation in LLM Architectures

## Metadados
- **Título:** Quantitative Analysis of Technical Debt and Pattern Violation in Large Language Model Architectures
- **Autores:** Não especificados no resumo
- **Ano:** 2025
- **arXiv ID:** 2512.04273
- **URL:** https://arxiv.org/html/2512.04273
- **Data da consulta:** 2026-12-21

## Resumo
Estudo empírico que mede "Architectural Erosion" e acúmulo de Technical Debt em microserviços gerados por LLMs sob restrições de Hexagonal Architecture. Constata que modelos open-weights (ex: Llama 3) apresentam 80% de taxa de violação arquitetural, frequentemente ignorando interface adapters e criando dependências circulares entre Domain e Infrastructure. Modelos proprietários (GPT-5.1) alcançam 0% de violação. Identifica o fenômeno "Implementation Laziness" onde modelos menores geram 60% menos LLOC, omitindo lógica de negócio complexa.

## Relevância para o ia-core
Direta: demonstra o risco de não enforçar Ports and Adapters rigorosamente — sem linting arquitetural, camadas internas (domain/service) podem vazar dependências de infraestrutura, gerando debt técnico. Apoia a necessidade de um ADR dedicado a Ports and Adapters e de verificação automatizada de dependências.

## Trecho relevante sobre Hexagonal Architecture
> Hexagonal Architecture (Ports and Adapters) aims to create loosely coupled application components that can be easily connected to their software environment by means of ports and adapters.
> 
> The core principle is the strict isolation of the Domain Layer (Business Logic) from the Infrastructure Layer (Database, UI, External APIs).
> 
> **Rule of Dependency**: Source code dependencies can only point inward. Nothing in an inner circle (Domain) can know anything about something in an outer circle (Infrastructure).
