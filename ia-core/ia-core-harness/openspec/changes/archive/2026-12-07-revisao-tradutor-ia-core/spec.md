# Spec: Revisão completa do mecanismo de tradução (Translator) do ia-core

## Objetivo

Garantir que todas as strings visíveis ao usuário (UI, mensagens de erro, exceções, notificações, placeholders, textos de botões/diálogos) utilizem o mecanismo Translator (ADR-003) e tenham suporte a internacionalização (pt_BR e en).

## Requisitos Funcionais

- **RF-001 — Inventário de strings hardcoded:** Mapear todas as strings hardcoded de UI, exceções, notificações e mensagens em todos os módulos do ia-core.
- **RF-002 — Substituição por Translator:** Substituir todas as strings hardcoded identificadas por chamadas ao mecanismo Translator (`getTranslator().getTranslation()` / `$(chave)`).
- **RF-003 — Arquivos de propriedades:** Criar/atualizar arquivos `.properties` (pt_BR e en) para todas as novas chaves de tradução.
- **RF-004 — Suporte a múltiplos idiomas:** Adicionar arquivos `_en.properties` para módulos que possuem apenas `pt_BR`.
- **RF-005 — Validação automática:** Implementar validação no build que falhe se houver chave de tradução referenciada no código mas ausente no `.properties`.
- **RF-006 — Testes executáveis:** Criar testes JUnit 5 para validar cobertura de tradução e ausência de strings hardcoded críticas.

## Critérios de Aceite

- Zero strings hardcoded de UI/mensagens críticas nas camadas view e service revisadas
- Todos os módulos possuem arquivo `_en.properties` além de `_pt_BR.properties`
- Validação automática de tradução passa no build
- Cobertura de testes de tradução ≥ 85% (ADR-012)
- Rastreabilidade: cada task referencia CDU/RN/TC AIUP aplicáveis

## Rastreabilidade com módulos

| Módulo | Camada | Responsabilidade |
|--------|--------|------------------|
| ia-core-security-service | service | Exceções e validações de segurança |
| security-service-model | model | Classes Translator e .properties |
| security-view | view | Views Vaadin de segurança |
| service | service | Exceções e validações genéricas |
| service-view | view | Views Vaadin genéricas |
| quartz-view | view | Views Vaadin de agendamento |
| llm-view | view | Views Vaadin de LLM |
| communication-view | view | Views Vaadin de comunicação |
| flyway-view | view | Views Vaadin de migração |

## Artefatos AIUP vinculados

- CDU: UC-061 (Inventário Strings), UC-062 (Substituição Service), UC-063 (Substituição View), UC-064 (Arquivos Properties), UC-065 (Multi-idioma), UC-066 (Validação Automática), UC-067 (Testes de Tradução)
- RN: RN-I18N-001 (Strings Traduzidas), RN-I18N-002 (Multi-idioma), RN-I18N-003 (Validação Build), RN-I18N-004 (Consistência Views), RN-I18N-005 (Testes Tradução)
- TC: TC-CDU061 a TC-CDU067
