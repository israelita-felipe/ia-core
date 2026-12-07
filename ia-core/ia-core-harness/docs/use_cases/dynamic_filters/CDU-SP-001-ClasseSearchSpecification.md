# CDU-SP-001 - Classe SearchSpecification

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-SP-001 |
| Nome | Classe SearchSpecification |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-SP_001 |

## Descrição do Caso de Uso

Implementar Specification do Spring Data JPA para buscas dinâmicas. Delegar a construção de predicados ao enum Operator. Permite criar consultas dinâmicas com múltiplos filtros, suporte a paginação e ordenação, e separar a lógica de negócio da lógica de consulta.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Repositório JPA | Executa consultas dinâmicas com Specification | Primário |
| SearchSpecification | Implementa Specification<T> para consultas dinâmicas | Primário |
| SearchRequest | Contém filtros, ordenação e paginação | Secundário |
| Operator | Constrói predicados para cada filtro | Secundário |

## Pré-condições

1. Um SearchRequest com filtros, ordenação e paginação está disponível
2. O enum Operator está disponível para construir predicados

## Pós-condições

### Sucesso

- Uma Specification<T> é criada para consultas dinâmicas
- Os filtros são aplicados via predicados do Criteria API
- A paginação e ordenação são aplicadas

## Fluxo Principal

**Given**: Um SearchRequest com filtros, ordenação e paginação

**When**: O método toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) é chamado

**Then**:
- Um predicado inicial é criado com disjunção padrão
- Cada filtro é aplicado via operador.build()
- O contexto de segurança é aplicado se presente
- A ordenação é aplicada via query.orderBy()
- O predicado final é retornado

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-SP_001 | Classe SearchSpecification |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| request | SearchRequest | Requisição de busca com filtros, ordenação e paginação |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| SearchSpecification | SearchSpecification(SearchRequest request) |
| toPredicate | Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) |
| getPageable | static Pageable getPageable(Integer page, Integer size) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-SP_001

## Rastreabilidade

- **CDU**: CDU-SP-001
- **RN**: RN-SP_001
- **ADR**: ADR-204-padrao-especificacao-dinamica.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/specification/SearchSpecification.java:86`