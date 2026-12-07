# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.3.0] - 2026-11-25

### Added
- `LlmSession` entidade unificada (substitui ChatSession, AgentSession, ContextoConversacao)
- `LlmChatService` serviço unificado de chat (substitui 6 camadas de serviço)
- `LlmSessionService` serviço unificado de sessão
- `LlmAgentService` serviço unificado de agente (substitui 3 serviços)
- `LlmToolCatalog` catálogo unificado de ferramentas
- `OwlTool` classe genérica para operações OWL (substitui 60+ classes Owl*Tool)
- `OwlToolType` enum de tipos de operação OWL
- `LlmConfig` configuração unificada (substitui 4 classes de configuração)
- 4 Controllers REST consolidados: LlmChatController, LlmAgentController, LlmPromptController, LlmOntologyController
- DTOs: LlmSessionDTO, LlmAgentDTO, LlmChatRequestDTO, LlmChatResponseDTO, LlmToolDTO, ToolInvocationDTO

### Changed
- Migrado `ChatService` → `LlmChatService` em 6 serviços dependentes
- Migrado `ChatSessionService` → `LlmSessionService` em 8 serviços/repositórios dependentes
- Migrado `AgenteService` → `LlmAgentService` em 2 serviços dependentes
- Migrados controllers REST antigos para controllers consolidados
- `LlmConfigurationProvider` → `LlmConfig` (@ConfigurationProperties)

### Removed
- `ChatService`, `ChatApplicationService`, `ChatOrchestrator`, `ChatContextResolver`, `ChatResponseAdapter`
- `ChatSessionCrudService`, `ChatSessionService`, `ChatSessionServiceImpl`
- `AgenteService`, `AgentOrchestratorService`
- `LLMConfiguration`, `LlmConfigurationProvider`, `SpringAiProperties`, `LlmModuleProperties`
- 60+ classes `Owl*Tool` e classes base (`OwlConstructorTool`, `AbstractOwlToolBase`, `OwlToolBase`)
- Teste `ChatServiceTest`

### Deprecated
- Classes antigas mantidas como `@Deprecated` com delegação para novas classes unificadas (retrocompatibilidade)

### Added
- ADR-015: Spring Data Projections para otimização de queries
- EntityProjection interface base para projeções
- SchedulerConfigSummary - Exemplo de projection implementada
- Métodos de projection em SchedulerConfigRepository

### Changed
- Fase 4: Performance - Otimização de queries com projection

## [1.1.0] - 2026-02-17

### Added
- Domain Events para notificação de mudanças
- Implementação de Escala com INVALID status quando Evento alterado
- Unified SchedulerConfigService com métodos QuartzJobUseCase

### Changed
- Fase 3: SRP em Services - Concluída
- Fase A: ApplicationEventPublisher GENERALIZADO

### Removed
- QuartzJobController (unificado no QuartzController)
- QuartzJobService (unificado no SchedulerConfigService)
- QuartzJobServiceConfig (unificado no SchedulerConfigServiceConfig)
- QuartzJobClient (unificado no QuartzClient)

## [1.0.0] - 2024-01-01

### Added
- ia-core-model: Entidades base e modelos de domínio
- ia-core-service: Lógica de negócio com padrão Service
- ia-core-rest: Controllers REST
- ia-core-view: Interface MVVM
- ia-core-llm-*: Módulos de integração com LLMs
- ia-core-quartz-*: Módulos de agendamento
- ia-core-security-*: Módulos de segurança
- Jakarta Validation em todos os DTOs
- i18n completo em todos os módulos

### Changed
- Arquitetura Clean Architecture
- Padrões SOLID implementados
- MVVM pattern para views

### Fixed
- Nomenclatura padronizada (typos corrigidos)
- Dependências circulares eliminadas
