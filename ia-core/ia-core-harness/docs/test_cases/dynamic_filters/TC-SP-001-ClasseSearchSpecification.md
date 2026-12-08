# TC-SP-001 - Classe SearchSpecification

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-SP-001 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-SP-001 |
| RN Referência | RN-SP_001 |
| Status | Aprovado |

## Cenário de Teste

Validar que a especificação dinâmica constrói predicados para consultas JPA com filtros, ordenação e paginação.

## Pré-condições

1. Um SearchRequest com filtros, ordenação e paginação está disponível
2. O enum Operator está disponível para construir predicados

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar um SearchRequest com filtros | Requisição de busca criada |
| 2 | Criar uma SearchSpecification com o request | Especificação criada |
| 3 | Chamar toPredicate(root, query, cb) | Predicado construído com filtros aplicados |
| 4 | Verificar se a paginação é aplicada | Pageable com página e tamanho corretos |
| 5 | Verificar se a ordenação é aplicada | query.orderBy() chamado com ordens |
| 6 | Verificar getPageable(page, size) | Retorna Pageable com valores padrão (página 0, tamanho 100) |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| page | 0 |
| size | 100 |
| filters | Lista de FilterRequest |
| sorts | Lista de SortRequest |

## Resultado Esperado

- O predicado é construído com todos os filtros aplicados
- A paginação usa página 0 e tamanho 100 por padrão
- A ordenação é aplicada à consulta
- A disjunção padrão é usada quando não há filtros

## Rastreabilidade

- **CDU**: CDU-SP-001
- **RN**: RN-SP_001
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/specification/SearchSpecification.java:86`
- **Nível de confiança**: 🟢 CONFIRMED