# RN - Configuração ACP do Agente

## Visão Geral

Regras de negócio para validação dos campos de configuração do Agent Communication Protocol (ACP) no cadastro de agente (`AgenteDTO`). Seguem o padrão Business Rule Chain (ADR-018) com códigos rastreáveis `AGENTE_ACP_XXX`.

## Referência
- CDU: CDU-ACP-001 (Cadastro de Agente com Configuração ACP)
- Service: `com.ia.core.llm.service.agente.validators.AgenteValidator`
- Módulo: `ia-core-llm-service` (regras) / `ia-core-llm-service-model` (DTO e Translator)
- Change: 2026-12-05-agente-configuracao-acp
- Versão: 1.0

## Regras de Negócio

### AGENTE_ACP_001 — Chave de API obrigatória com ACP

**Descrição**: Quando `acpProvider` ou `acpBaseUrl` for informado, o campo `acpApiKey` (chave de API) torna-se obrigatório.

**Critérios**:
- Se `acpProvider` != null/vazio OU `acpBaseUrl` != null/vazio → `acpApiKey` != null/vazio.
- Caso contrário, `acpApiKey` permanece opcional.

**Severidade**: ERROR

**Código**: `AGENTE_ACP_001`

**Mensagem i18n**: `agente.validation.acp_api_key_required`

**Campo alvo**: `AgenteDTO.CAMPOS.ACP_API_KEY`

### AGENTE_ACP_002 — Base URL válida

**Descrição**: Quando `acpBaseUrl` for informado, deve ser uma URI válida.

**Critérios**:
- Se `acpBaseUrl` != null/vazio → deve ser parseável como `java.net.URI`.

**Severidade**: ERROR

**Código**: `AGENTE_ACP_002`

**Mensagem i18n**: `agente.validation.acp_base_url_invalid`

**Campo alvo**: `AgenteDTO.CAMPOS.ACP_BASE_URL`

### AGENTE_ACP_003 — Provider e apiType informados juntos

**Descrição**: `acpProvider` e `acpApiType` devem ser preenchidos conjuntamente (ambos ou nenhum).

**Critérios**:
- (`acpProvider` preenchido XOR `acpApiType` preenchido) → inválido.
- Ambos preenchidos ou ambos vazios/nulos → válido.

**Severidade**: ERROR

**Código**: `AGENTE_ACP_003`

**Mensagem i18n**: `agente.validation.acp_provider_and_api_type_together`

**Campos alvo**: `AgenteDTO.CAMPOS.ACP_PROVIDER`, `AgenteDTO.CAMPOS.ACP_API_TYPE`

## Padrão de Implementação

- Cada regra implementa `BusinessRule<AgenteDTO>`.
- Anotada com `@ValidatorScope` para injeção automática no `AgenteValidator`.
- Utiliza `Translator` para mensagens i18n (ADR-003).
- Retorna `ValidationError` com `Severity.ERROR` e campo alvo via `AgenteDTO.CAMPOS`.
- Não logar o valor de `acpApiKey` (dado sensível).

## Referências
- `spec.md`
- `design.md`
- `literature-review.md`
- `references/acp-spec-official.md` (campos providerId, apiType, baseUrl, headers/API key)
