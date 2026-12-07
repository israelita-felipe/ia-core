# Spec: Remoção de Código Legado LLM - Fase 2

## Requirements
- Criar `LlmConfigurationProvider implements ConfigurationProvider` seguindo o padrão `*ModuleProperties` + `ConfigProvider` (ex.: `CommunicationConfigurationProvider`).
- Criar `LlmConfig` como classe de configuração central que expõe `LlmConfigurationProvider` (padrão `CoreCommunicationConfig`), sem `@ConfigurationProperties` duplicado.
- Migrar todos os chamadores de `LlmModuleProperties` para `LlmConfigurationProvider`.
- Migrar todos os chamadores de `ContextoConversacao` para `LlmSession` / `LlmSessionService`.
- Remover classes legadas `ContextoConversacao` (model, service, repository, repository port, mapper, DTO).
- Remover `LlmModuleProperties` após migração completa.
- Remover `ChatSession` e `ChatSessionStatus`.
- Atualizar testes das classes afetadas.
- Compilar todos os módulos `ia-core-llm-*` e verificar ausência de referências às classes removidas.

## Acceptance
- Todos os módulos `ia-core-llm-*` compilam.
- Nenhuma referência em tempo de execução a classes removidas permanece (fora de `target/`).
- `LlmModuleProperties` não é mais importado por nenhuma classe fora de `target/`.
- `ContextoConversacao` não é mais importado por nenhuma classe fora de `target/`.
- `ChatSession` / `ChatSessionStatus` não são mais importados por nenhuma classe fora de `target/`.
- `LlmConfigurationProvider` é um bean `@Component` que implementa `ConfigurationProvider`.
- `LlmConfig` expõe `LlmConfigurationProvider` via getter.
- Testes dos módulos afetados passam.
- `tasks.md` e `status.json` sincronizados com evidência por task.
