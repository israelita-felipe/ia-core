# Change: Remoção de Código Legado LLM - Fase 2

## Why
A change anterior (`2026-12-07-remocao-legado-llm`) foi arquivada sem remover classes fonte porque faltavam artefatos AIUP aprovados e escopo claro. Agora todos os artefatos AIUP (UC/RN/TC) estão aprovados e rastreáveis. Além disso, o padrão de projeto exige que todo módulo utilize `*ModuleProperties` + `ConfigProvider` para capturar propriedades do YAML e exibi-las na view, mesmo que readonly. O módulo `ia-core-llm-service` atualmente tem `LlmModuleProperties` (`@Deprecated`) e `LlmConfig` duplicados, ambos com `@ConfigurationProperties(prefix = "ia-core.llm")`, o que viola o padrão e gera conflito de beans. Classes legadas `ContextoConversacao` e `ChatSession` continuam presentes sem chamadores em runtime (exceto testes) e precisam ser removidas.

## What Changes
1. Criar `LlmConfigurationProvider implements ConfigurationProvider` em `ia-core-llm-service`, seguindo o padrão de `CommunicationConfigurationProvider` / `SecurityConfigurationProvider`.
2. Criar `LlmConfig` como classe de configuração central que expõe `LlmConfigurationProvider` (padrão `CoreCommunicationConfig`), removendo `@ConfigurationProperties` duplicado.
3. Migrar chamadores de `LlmModuleProperties` (`AgentOrchestratorService`, `ContextoConversacaoService`, `FerramentaDiscoveryService`) para `LlmConfigurationProvider`.
4. Migrar chamadores de `ContextoConversacao` para `LlmSession` / `LlmSessionService` (service, repository, adaptador, testes, views).
5. Remover classes legadas `ContextoConversacao` (model, service, repository, repository port, mapper, DTO).
6. Remover `LlmModuleProperties` após migração completa dos chamadores.
7. Remover `ChatSession` e `ChatSessionStatus` (sem migrations Flyway encontradas para essas tabelas).
8. Atualizar testes das classes afetadas.
9. Compilar todos os módulos `ia-core-llm-*` e verificar ausência de referências às classes removidas.

## Linked OpenSpec change
Nenhuma (nova change).
