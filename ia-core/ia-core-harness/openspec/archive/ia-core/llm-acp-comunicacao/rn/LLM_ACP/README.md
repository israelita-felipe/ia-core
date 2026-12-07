# Regras de Negócio — Módulo LLM / ACP

## Metadados

| Campo | Valor |
|-------|-------|
| Módulo | `ia-core-llm-*` (serviço/modelo) |
| Prefixo | `LLM_ACP` (novas) e `AGENTE_ACP` (existentes) |
| Service | `LlmChatService`, `AcpClient`, `AgenteValidator` |
| Change vinculada | `llm-acp-comunicacao` |
| Linked ADRs | ADR-018 (Business Rule Chain), ADR-019 (Service Validator) |
| Linked CDU | CDU001-ComunicacaoLLMViaACP, CDU003-ValidacaoConfiguracaoACP |

---

## Visão Geral

Este documento especifica as regras de negócio que regem a comunicação LLM via protocolo ACP (Agent Communication Protocol), criada pela change `llm-acp-comunicacao`. Regras existentes `AGENTE_ACP_001/002/003` já estão implementadas no código; as novas `LLM_ACP_004/005/006` devem ser implementadas como parte desta change.

---

## Referências

- **CDU:** `CDU001-ComunicacaoLLMViaACP/README.md`, `CDU003-ValidacaoConfiguracaoACP/README.md`
- **Service:** `LlmChatService`, `AcpClient`, `AcpClientImpl`, `AcpCommunicator`, `AgenteValidator`
- **Módulo:** `ia-core-llm-service`

---

## Regras de Negócio

### LLM_ACP_004 — Endpoint ACP obrigatório para execução

- **Nome:** Endpoint ACP obrigatório para execução via ACP
- **Descrição:** Um agente com comunicação ativa deve ter `acpBaseUrl` preenchido para que a execução via ACP seja permitida. Sem endpoint ACP, o serviço não consegue encaminhar a mensagem ao modelo.
- **Critérios:**
  - Quando `agente.ativo == true` e a execução é solicitada via ACP, `agente.acpBaseUrl` não pode ser nulo nem em branco.
  - Caso contrário, falha com erro de validação.
- **Severidade:** ERRO
- **Referência CDU:** CDU001 (Fluxo Alternativo A)
- **Fluxo Alternativo:** A (Agente sem configuração ACP)
- **Padrão de implementação:** Business Rule Chain / Service Validator (`BusinessRule<AgenteDTO>` com `@ValidatorScope`)

### LLM_ACP_005 — Timeout e retry configuráveis

- **Nome:** Timeout e retry configuráveis na comunicação ACP
- **Descrição:** A comunicação ACP (`AcpClientImpl`) deve respeitar os valores de `timeoutSeconds` e `retryAttempts` definidos em `LlmConfig`, permitindo ajuste de resiliência sem alteração de código.
- **Critérios:**
  - `AcpClientImpl` utiliza `RestClient` com timeout de conexão e leitura a partir de `LlmConfig.timeoutSeconds`.
  - Retry (quando aplicável) respeita `LlmConfig.retryAttempts`.
  - Quando os valores não estão configurados, aplica defaults razoáveis e gera log de aviso.
- **Severidade:** AVISO
- **Referência CDU:** CDU001 (Fluxo Alternativo B)
- **Fluxo Alternativo:** B (Endpoint ACP fora do ar / timeout)
- **Padrão de implementação:** `RestClient` + `LlmConfig`; evitar retry aninhado com `@Resilient` (ADR-018/019, análise Spring AI 2.0.0-M1)

### LLM_ACP_006 — Não expor chave de API

- **Nome:** Não expor chave de API ACP
- **Descrição:** O campo `acpApiKey` é dado sensível. Nunca deve ser retornado em DTOs de resposta, nem logado em texto claro. Em logs e exceções, deve ser mascarado (ex. `***`).
- **Critérios:**
  - `AcpChatResponse` e demais DTOs de resposta não contêm campo de chave de API.
  - `AgenteDTO` de resposta exclui `acpApiKey` (ou retorna máscara).
  - Logs de `AcpClientImpl` não imprimem `acpApiKey` em texto claro.
- **Severidade:** ERRO
- **Referência CDU:** CDU001 (Pós-condição de falha), CDU003 (Fluxo Principal passo 8)
- **Padrão de implementação:** máscara de campo sensível em DTOs e logs

---

### Regras existentes (mantidas, referenciadas)

#### AGENTE_ACP_001 — Chave de API obrigatória quando ACP configurado

- **Nome:** Chave de API obrigatória quando ACP configurado
- **Descrição:** Quando `acpProvider` ou `acpBaseUrl` for informado, o campo `acpApiKey` torna-se obrigatório.
- **Critérios:** `(providerInformed || baseUrlInformed) && !apiKeyInformed` → erro no campo `acpApiKey`.
- **Severidade:** ERRO
- **Referência CDU:** CDU003
- **Implementação existente:** `AgenteChaveApiObrigatoriaAcpRule` (código `AGENTE_ACP_001`)

#### AGENTE_ACP_002 — Base URL válida quando informada

- **Nome:** Base URL válida quando informada
- **Descrição:** Quando `acpBaseUrl` for informado, deve ser uma URI válida.
- **Critérios:** `acpBaseUrl` não vazio → `new URI(baseUrl)` não lança `URISyntaxException`.
- **Severidade:** ERRO
- **Referência CDU:** CDU003
- **Implementação existente:** `AgenteBaseUrlValidaAcpRule` (código `AGENTE_ACP_002`)

#### AGENTE_ACP_003 — Provider e ApiType informados juntos

- **Nome:** Provider e ApiType informados juntos
- **Descrição:** `acpProvider` e `acpApiType` devem ser preenchidos conjuntamente (ambos ou nenhum).
- **Critérios:** `providerInformed != apiTypeInformed` → erro nos campos `acpProvider` e `acpApiType`.
- **Severidade:** ERRO
- **Referência CDU:** CDU003
- **Implementação existente:** `AgenteProviderApiTypeJuntosAcpRule` (código `AGENTE_ACP_003`)

---

## Padrão de Implementação

Todas as regras seguem o padrão estabelecido em ADR-018 (Business Rule Chain) e ADR-019 (Service Validator):

```java
@ValidatorScope
public class XxxRule implements BusinessRule<AgenteDTO> {
    private final Translator translator;

    @Override
    public String getCode() { return "LLM_ACP_004"; } // exemplo

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        // lógica de validação
        result.addError(new ValidationError(...));
    }
}
```

Localização: `src/main/java/com/ia/core/llm/service/agente/rules/`

---

## Rastreabilidade com Test-Cases

| RN | TC vinculado | Test-Case |
|----|--------------|-----------|
| LLM_ACP_004 | TC-001, TC-002, TC-003 | Comunicação via ACP |
| LLM_ACP_005 | TC-001, TC-002 | Timeout/retry |
| LLM_ACP_006 | TC-001, TC-006 | Segurança da chave |
| AGENTE_ACP_001 | TC-005 | Validação campos obrigatórios |
| AGENTE_ACP_002 | TC-005 | Validação URI |
| AGENTE_ACP_003 | TC-005 | Validação provider/apiType |

STATUS: DONE

## SUMMARY: Documento de Regras de Negócio LLM/ACP — regras LLM_ACP_004/005/006 e regras existentes AGENTE_ACP_001/002/003, com critérios, severidade, referência CDU e padrão de implementação.
