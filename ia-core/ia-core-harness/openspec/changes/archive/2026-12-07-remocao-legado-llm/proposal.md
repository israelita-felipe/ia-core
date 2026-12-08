# Change: Remoção de Código Legado LLM (revisada)

## Summary
Remover apenas classes fontes do módulo ia-core-llm* que estejam obsoletas e sem chamadores em tempo de execução, após a simplificação `ia-core-llm-simplification`. Manter classes unificadas (`LlmChatService`, `LlmSession`, `LlmSessionService`, `LlmAgentService`, `LlmConfig`) e contratos REST existentes (ADR-102: preservar REST durante a transição; remover Java/JPA apenas com equivalência demonstrada, dependências mapeadas e migração documentada).

## Motivation
A change `ia-core-llm-simplification` consolidou classes duplicadas, mas manteve algumas classes antigas como `@Deprecated` para retrocompatibilidade. A varredura do código atual mostra que nem todas as classes citadas na proposta original estão presentes ou são chamadas; algumas são parte dos canais unificados atuais (DTOs/mappers UC-047, controllers UC-048) e não devem ser removidas sem avaliação de equivalência.

## Legacy to Remove (candidatos após revisão de código)
- `ChatSession` e `ChatSessionStatus` (model): `@Deprecated`, sem chamadores em tempo de execução fora de testes. Remoção exige migração Flyway da tabela `CHAT_SESSION` e backfill/teste porque `LlmSession` já é a entidade unificada.
- `ContextoConversacao` (model + service/repositorio/mapper/DTO): `@Deprecated`, mas ainda referenciado por `ContextoConversacaoService`, `ContextoConversacaoRepository`, adaptador, testes e views de agente conversacional. Bloqueado até substituir por `LlmSession`/`LlmSessionService` ou demonstrar equivalência.
- `LlmModuleProperties`: `@Deprecated`, referenciado por `AgentOrchestratorService`, `ContextoConversacaoService`, `FerramentaDiscoveryService`. `LlmConfig` não expõe equivalentes para `agent`, `ferramenta`, `audit` e `http`. Bloqueado até adicionar equivalência em `LlmConfig` ou migrar chamadores.
- Constantes `@Deprecated` em `PromptTranslator`: manter (não é classe obsoleta; apenas constantes antigas `COMANDO`).

## Não remover (evidência de código atual)
- DTOs/mappers `ChatSession*`, `AgentSession*`, `ContextConversacaoDTO`: parte de UC-047 e referenciados por testes de camada modelo; não são `@Deprecated` em fonte.
- Controllers REST: `LlmAgentCardController`, `LlmAgentController`, `LlmChatController`, `LlmOntologyController`, `LlmPromptController` são consolidados e ativos (UC-048). Não há controllers legados duplicados no código-fonte.
- Views `AgentSessionClient`, `AgentSessionManager`, `ChatClient`, `ChatManager`: referenciadas na UI atual; não são classes de serviço obsoletas.

## Scope
- `ia-core-llm-model`, `ia-core-llm-service`, `ia-core-llm-service-model` apenas para candidatos comprovados.
- Atualizar callers antes de excluir.
- Não quebrar contratos REST; não remover entidades JPA sem Flyway + migração/backfill documentada.
- Atualizar `tasks.md` e `status.json` somente após aprovação do escopo revisado.
