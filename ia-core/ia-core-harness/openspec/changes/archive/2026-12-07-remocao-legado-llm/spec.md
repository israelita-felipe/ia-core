# Spec: Remoção de Código Legado LLM (revisada)

## Requirements
- Remover apenas classes fontes marcadas `@Deprecated` com zero chamadores em tempo de execução fora de testes, após demonstrar equivalente funcional.
- Manter apenas classes unificadas: `LlmChatService`, `LlmSession`, `LlmSessionService`, `LlmAgentService`, `LlmConfig`.
- Manter contratos REST existentes (ADR-102): `LlmAgentCardController`, `LlmAgentController`, `LlmChatController`, `LlmOntologyController`, `LlmPromptController`.
- Manter `OwlTool` + `OwlToolType`; não há classes `Owl*Tool` individuais no código-fonte atual.
- Não remover `LlmModuleProperties` enquanto `LlmConfig` não expor equivalentes para `agent`, `ferramenta`, `audit` e `http` e os chamadores forem migrados.
- Não remover entidades JPA (`ChatSession`, `ContextoConversacao`) sem migração Flyway, backfill e teste de persistência.

## Acceptance
- Todos os módulos `ia-core-llm-*` compilam.
- Nenhuma referência em tempo de execução a classes removidas permanece (fora de `target/`).
- Testes dos módulos afetados passam.
- `tasks.md` e `status.json` sincronizados com evidência por task.
