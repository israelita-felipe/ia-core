# Design: Remoção de Código Legado LLM - Fase 2

## Approach
1. Reconhecimento: varrer `ia-core-llm-*` para identificar `LlmModuleProperties`, `ContextoConversacao`, `ChatSession`, `ChatSessionStatus` e todos os chamadores.
2. Escavação: ler classes alvo e chamadores para extrair invariantes (arquivo + linha).
3. Interpretação: classificar cada item como REMOVER, MIGRAR ou MANTER com evidência.
4. Geração: criar `LlmConfigurationProvider` (implementa `ConfigurationProvider`) e `LlmConfig` (configuração central) seguindo o padrão `*ModuleProperties` + `ConfigProvider`.
5. Migração: atualizar chamadores de `LlmModuleProperties` e `ContextoConversacao` antes de excluir.
6. Remoção: excluir classes fonte apenas após compilação e testes aprovados.
7. Verificação: compile e testes dos módulos afetados; nenhuma referência restante.

## Pattern: ModuleProperties + ConfigProvider
Todo módulo do ia-core segue:
- `*ModuleProperties`: `@ConfigurationProperties(prefix = "ia-core.<modulo>")` com dados de configuração.
- `*ConfigurationProvider implements ConfigurationProvider`: envolve o `*ModuleProperties`, expõe `getConfigurations()`, `validar()`, `aplicar()`.
- `*Config`: classe simples com `@RequiredArgsConstructor` que expõe o provider (ex.: `CoreCommunicationConfig`).

Para o LLM:
- `LlmModuleProperties` é o `*ModuleProperties` (já existe, `@ConfigurationProperties(prefix = "ia-core.llm")`).
- Criar `LlmConfigurationProvider implements ConfigurationProvider` em `com.ia.core.llm.service.config`.
- Criar `LlmConfig` como `*Config` em `com.ia.core.llm.service.config`, sem `@ConfigurationProperties` duplicado.

## Risks
- `LlmModuleProperties` e `LlmConfig` têm o mesmo `@ConfigurationProperties(prefix = "ia-core.llm")`. Remover `@ConfigurationProperties` de `LlmConfig` é necessário antes de criar o provider.
- `ContextoConversacao` tem chamadores em service, repository, adaptador, testes e views. Todos devem ser migrados para `LlmSession`/`LlmSessionService` antes da remoção.
- `ChatSession`/`ChatSessionStatus` são entidades JPA; não há migrations Flyway encontradas para essas tabelas, mas a remoção de entidades ainda pode quebrar testes de persistência se houver.
- Nenhum commit será feito; alterações ficam no working tree.
