# Proposal: Revisão completa do mecanismo de tradução (Translator) do ia-core

## Why

Uma revisão completa do mecanismo de Translator (ADR-003) identificou diversos gaps de internacionalização:
- Strings hardcoded em exceções de serviço (camada service) que são expostas diretamente ao usuário via REST
- Strings hardcoded em notificações Vaadin (camada view) que não passam pelo mecanismo de tradução
- Strings hardcoded em placeholders, mensagens de erro de validação e textos de botões/diálogos
- Falta de arquivos `_en.properties` para suporte a múltiplos idiomas em diversos módulos
- Inconsistência no uso do mecanismo `$(chave)` em algumas views

## What Changes

- Mapear todas as strings hardcoded de UI, mensagens de erro, exceções e notificações em todos os 27 módulos do ia-core
- Substituir strings hardcoded por chamadas ao mecanismo Translator (`getTranslator().getTranslation()` / `$(chave)`)
- Criar/atualizar arquivos `.properties` (pt_BR e en) para todas as novas chaves de tradução
- Adicionar suporte a múltiplos idiomas (`_en.properties`) para módulos que possuem apenas `pt_BR`
- Implementar validação automática de chaves de tradução no build
- Criar testes executáveis para validar cobertura de tradução

## Capabilities

### New Capabilities
- `i18n-validation`: validação automática de chaves de tradução ausentes no build
- `multi-language-support`: suporte a inglês (en) além de português (pt_BR)

## Impact

Afeta múltiplos módulos: security-service, security-view, service, service-view, quartz-view, llm-view, communication-view, flyway-view. Não altera dependências de produção. Testes adicionados para validar tradução.
