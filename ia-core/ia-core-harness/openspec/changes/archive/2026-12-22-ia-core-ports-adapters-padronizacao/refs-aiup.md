# Referências AIUP — ia-core-ports-adapters-padronizacao

Este documento vincula a change OpenSpec aos artefatos canônicos AIUP em `docs/`. A change OpenSpec apenas referencia; não duplica nem move a fonte de verdade.

## CDU / Use Cases

| CDU | Caminho canônico | Relevância para a change |
|-----|-----------------|-------------------------|
| UC-002 | `docs/use_cases/UC-002-manter-agente.md` | AgenteUseCase, AgenteRepositoryPort |
| UC-003 | `docs/use_cases/UC-003-manter-communication.md` | MensagemUseCase, GrupoContatoUseCase, ModeloMensagemUseCase, ContatoMensagemUseCase |
| UC-006 | `docs/use_cases/UC-006-manter-flyway.md` | FlywayExecutionUseCase, FlywayExecutionRepositoryPort |
| UC-009 | `docs/use_cases/UC-009-manter-owl.md` | AxiomaUseCase, AxiomaRepositoryPort |
| UC-010 | `docs/use_cases/UC-010-manter-ontologia.md` | OntologiaSessaoUseCase |
| UC-011 | `docs/use_cases/UC-011-manter-quartz.md` | QuartzJobUseCase, SchedulerUseCase, PeriodicidadeRepositoryPort, SchedulerConfigRepositoryPort |
| UC-012 | `docs/use_cases/UC-012-manter-rest.md` | DefaultBaseController, endpoints REST |
| UC-015 | `docs/use_cases/UC-015-manter-security.md` | UserUseCase, RoleUseCase, PrivilegeUseCase, UserRepositoryPort, RoleRepositoryPort, PrivilegeRepositoryPort, LogOperationRepositoryPort |
| UC-016 | `docs/use_cases/UC-016-manter-skill.md` | SkillUseCase, SkillRepositoryPort |
| UC-018 | `docs/use_cases/UC-018-orquestrar-sessao-agentes.md` | AgentSessionUseCase |
| UC-019 | `docs/use_cases/UC-019-operacoescrudservico.md` | CrudUseCase, ReadOnlyUseCase, DefaultBaseController, service base |

## RN / Business Rules

| RN | Caminho canônico | Relevância para a change |
|----|-----------------|-------------------------|
| RN-PA-001 | `docs/business-rules/RN-PA-001-dependencia-inward.md` | Regra de dependência inward: services não dependem de infraestrutura |
| RN-PA-002 | `docs/business-rules/RN-PA-002-archunit.md` | Testes ArchUnit para enforçar regra de dependência |
| RN-PA-003 | `docs/business-rules/RN-PA-003-port-compliance.md` | RepositoryPorts não importam classes JPA |
| RN-PA-004 | `docs/business-rules/RN-PA-004-view-manager.md` | View Managers consomem UseCase, não implementam |
| RN-SEC-001 a RN-SEC-007 | `docs/business-rules/` | Regras de segurança para User, Role, Privilege, Log, LGPD |
| RN-COM-001 a RN-COM-007 | `docs/business-rules/` | Regras de comunicação para Mensagem, GrupoContato, ModeloMensagem, ContatoMensagem |
| RN-SRV-001, RN-SRV-002 | `docs/business-rules/` | Regras de serviço base (Attachment, Configuracao) |
| RN-LLM-001 a RN-LLM-004 | `docs/business-rules/` | Regras LLM para Skill, Agente, Sessão |
| RN-OWL-001, RN-OWL-002 | `docs/business-rules/` | Regras OWL para Axioma, OntologiaSessao |
| RN-QUARTZ-001, RN-QUARTZ-002 | `docs/business-rules/` | Regras Quartz para SchedulerConfig, Periodicidade |
| RN-FLYWAY-001 | `docs/business-rules/` | Regras Flyway para FlywayExecution |
| RN-LGPD-001 a RN-LGPD-005 | `docs/business-rules/` | Regras LGPD para erasure, access, consent, retention, revocation |
| RN-REST-001 a RN-REST-004 | `docs/business-rules/` | Regras REST para DefaultBaseController e controllers |
| RN-VIEW-001 a RN-VIEW-018 | `docs/business-rules/` | Regras View para Managers e Feign Adapters |

## TC / Test Cases

| TC | Caminho canônico | Relevância para a change |
|----|-----------------|-------------------------|
| TC-PA-001 | `docs/test_cases/TC-PA-001-port-adapter-compliance.md` | Conformidade Ports and Adapters |
| TC-PA-002 | `docs/test_cases/TC-PA-002-archunit.md` | Testes ArchUnit de dependência inward |
| TC-PA-003 | `docs/test_cases/TC-PA-003-port-compliance.md` | Conformidade RepositoryPort |
| TC-PA-004 | `docs/test_cases/TC-PA-004-view-manager.md` | View Manager não implementa UseCase |
| TC-SEC-001 a TC-SEC-007 | `docs/test_cases/` | Testes de segurança para User, Role, Privilege, Log, auth, user-details |
| TC-COM-001 a TC-COM-007 | `docs/test_cases/` | Testes de comunicação para Mensagem, GrupoContato, ModeloMensagem, ContatoMensagem |
| TC-SRV-001, TC-SRV-002 | `docs/test_cases/` | Testes de serviço base |
| TC-LLM-001 a TC-LLM-004 | `docs/test_cases/` | Testes LLM para Skill, Agente, Sessão |
| TC-OWL-001, TC-OWL-002 | `docs/test_cases/` | Testes OWL para Axioma, OntologiaSessao |
| TC-QUARTZ-001, TC-QUARTZ-002 | `docs/test_cases/` | Testes Quartz para Scheduler, Periodicidade |
| TC-FLYWAY-001 | `docs/test_cases/` | Testes Flyway para execução |
| TC-LGPD-001 a TC-LGPD-005 | `docs/test_cases/` | Testes LGPD para erasure, access, consent, retention, revocation |
| TC-REST-001 a TC-REST-004 | `docs/test_cases/` | Testes REST para DefaultBaseController e controllers |
| TC-VIEW-001 a TC-VIEW-018 | `docs/test_cases/` | Testes View para Managers e Feign Adapters |

## Stack

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| Stack técnico | `docs/architecture/stack.md` | Camadas técnicas, módulos, padrões observados |
| ADR-067 | `docs/architecture/decisions/ADR-067-adr-067-adotar-clean-architecture.md` | Clean Architecture, regra de dependência inward |
| ADR-092 | `docs/architecture/decisions/ADR-092-adr-092-usar-data-mapper-para-persistncia-de-dados.md` | Data Mapper para persistência |
| ADR-093 | `docs/architecture/decisions/ADR-093-adr-093-usar-repository-para-abstrao-de-coleo.md` | Repository como abstração de coleção |
| ADR-074 | `docs/architecture/decisions/ADR-074-adr-074-usar-adapter-para-integrao-de-interfaces-incompatveis.md` | Adapter para interfaces incompatíveis |

## Literatura (arXiv)

| Artigo | Caminho | Relevância |
|--------|---------|------------|
| Hexagonal Architecture pattern violation | `docs/references/arxiv-2025-hexagonal-arch-2512.04273.md` | Risco de erosão arquitetural sem linting automatizado |
| Ports and Adapters reusability | `docs/references/arxiv-2025-ports-adapters-monorepo-2512.08657.md` | Ports específicos e agnósticos, adapters finos |
| DDD empirical characterisation | `docs/references/arxiv-2026-ddd-hexagonal-2607.06471.md` | Hexagonal em 11.91% dos repositórios DDD |
