# UC-048 - Endpoints REST LLM

## Identificador
UC-048

## Titulo
Endpoints REST LLM

## Descricao
Caso de uso para exposicao de endpoints REST do modulo ia-core-llm-rest, incluindo endpoints de conversacao, agentes e prompts. Baseado no panorama de codigo extraído (state.json) e nas regras RN-JWT (autenticacao) e RN-FILTER (filtragem dinamica).

## Rastreabilidade
- Fonte: panorama_codigo do state.json - modulo ia-core-llm-rest (camada rest, 5 classes Java)
- Regra de negocio: RN-JWT (Autenticacao stateless JWT), RN-FILTER (Filtragem dinamica via Specification)
- ADR vinculado: ADR-028 (JWT para autenticacao), ADR-208 (Padrao Filtros Dinamicos)
- Documento AUP: este arquivo

## Atores
- Usuario Final (via ChatView)
- Cliente REST externo

## Pré-condições
- Modulo ia-core-llm-service em execucao
- Usuario autenticado via JWT (quando aplicavel)

## Pós-condições
- Endpoints REST LLM expostos e funcionais
- Respostas em formato JSON padronizado
- Autenticacao JWT aplicada quando requerida

## Objetivo
Manter contratos REST LLM consolidados durante a remoção de código legado, sem quebrar endpoints existentes (`LlmAgentController`, `LlmChatController`, `LlmOntologyController`, `LlmPromptController`, `LlmAgentCardController`).

## Fluxo principal
1. Verificar que os 5 controllers REST consolidados estão ativos e sem duplicados legados.
2. Manter contratos REST existentes durante a transição (ADR-102).
3. Remover apenas classes Java/JPA obsoletas após equivalência demonstrada e migração documentada.

## Fluxos alternativos
- Nenhum; se for exigido exatamente 4 controllers, é necessário especificar qual remover e provar cobertura antes de qualquer exclusão.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra de negocio | RN-MANTER-REST |
| Caso de teste vinculado | TC-CDU048-endpoints-rest-llm |
| Regra vinculada | docs/business-rules/RN-Manter-REST.md |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
