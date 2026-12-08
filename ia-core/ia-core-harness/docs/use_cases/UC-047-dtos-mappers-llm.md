# UC-047 - DTOs e Mappers LLM

## Identificador
UC-047

## Titulo
DTOs e Mappers LLM

## Descricao
Caso de uso para gerenciamento de DTOs e mappers (MapStruct) do modulo ia-core-llm-service-model, incluindo ChatRequest, ChatResponse, AgenteDTO e conversores DTO<->Entidade. Baseado no panorama de codigo extraído (state.json) e na regra RN-MAPPER.

## Rastreabilidade
- Fonte: panorama_codigo do state.json - modulo ia-core-llm-service-model (camada service-model, 65 classes Java)
- Regra de negocio: RN-MAPPER (Mapeamento DTO<->Entidade via MapStruct, componentModel=spring)
- ADR vinculado: ADR-210 (Padrao DTO Mapper), ADR-001 (MapStruct para DTOs)
- Documento AUP: este arquivo

## Atores
- Desenvolvedor ia-core
- Servico LLM (ia-core-llm-service)

## Pré-condições
- Modulo ia-core-llm-service-model compilado e disponível
- Entidades de dominio LLM (Conversation, ChatMessage, Prompt, Agente) definidas em ia-core-llm-model

## Pós-condições
- DTOs LLM disponiveis para consumo pelo serviço e REST
- Mappers MapStruct configurados para conversao DTO<->Entidade
- Conversores registrados no contexto de aplicacao

## Objetivo
Gerenciar DTOs e mappers LLM para suporte à remoção de código legado, garantindo que conversões DTO<->Entidade continuem consistentes após a exclusão de classes obsoletas.

## Fluxo principal
1. Desenvolvedor identifica classes legadas `@Deprecated` em `ia-core-llm-*`.
2. Verifica equivalência funcional com classes unificadas (`LlmChatService`, `LlmSession`, `LlmSessionService`, `LlmAgentService`, `LlmConfig`).
3. Atualiza chamadores e testes para as classes unificadas.
4. Remove classes legadas somente após compilação e testes aprovados.

## Fluxos alternativos
- Nenhum fluxo alternativo específico para esta tarefa de remoção de legado; classes sem equivalente ou com chamadores em runtime permanecem bloqueadas.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra de negocio | RN-MAPPER |
| Caso de teste vinculado | TC-CDU047-dtos-mappers-llm |
| Regra vinculada | docs/business-rules/RN-MapeamentoDTOMapStruct.md |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
