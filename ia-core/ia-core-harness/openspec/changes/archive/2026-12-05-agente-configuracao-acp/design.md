# Design - Configuração ACP no Cadastro de Agente

## Change
`2026-12-05-agente-configuracao-acp`

## Visão Geral Técnica

Adição de 4 campos ACP ao modelo de agente, seguindo os padrões do projeto (ADRs): entidade JPA com `@SuperBuilder`, DTO com `@SuperBuilder` e classe `CAMPOS` aninhada (ADR-040), validação Jakarta + Business Rule Chain (ADR-018), Translator (ADR-003), MapStruct (ADR-001), Flyway (ADR-017), View Vaadin (ADR-008).

## Mudanças por Camada

### 1. Entidade `Agente` (`ia-core-llm-model`)
Arquivo: `ia-core-llm-model/src/main/java/com/ia/core/llm/model/agente/Agente.java`

Novos campos:
- `acpProvider` (String, length=100, nullable) — identificador do provedor ACP
- `acpApiType` (String, length=50, nullable) — protocolo LLM (openai, anthropic, azure, vertex, bedrock, other)
- `acpBaseUrl` (String, length=500, nullable) — URL base do endpoint ACP
- `acpApiKey` (String, length=1000, nullable) — chave de API (dado sensível)

Nenhum construtor/método alterado; campos seguem padrão `@Column` + getter/setter do Lombok.

### 2. DTO `AgenteDTO` (`ia-core-llm-service-model`)
Arquivo: `ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/agente/AgenteDTO.java`

Novos campos com validação Jakarta:
- `acpProvider` (@Size max 100)
- `acpApiType` (@Size max 50)
- `acpBaseUrl` (@Size max 500)
- `acpApiKey` (@Size max 1000)

Atualizar `CAMPOS` (ADR-040): adicionar `ACP_PROVIDER`, `ACP_API_TYPE`, `ACP_BASE_URL`, `ACP_API_KEY` e incluí-los em `values()`.
Atualizar `cloneObject()` não é necessário (campos simples, não coleções).

### 3. Translator `AgenteTranslator` (`ia-core-llm-service-model`)
Arquivo: `ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/agente/AgenteTranslator.java`

Adicionar:
- VALIDATION: `ACP_API_KEY_REQUIRED`, `ACP_BASE_URL_INVALID`, `ACP_PROVIDER_AND_API_TYPE_TOGETHER`, `ACP_PROVIDER_SIZE`, `ACP_API_TYPE_SIZE`, `ACP_BASE_URL_SIZE`, `ACP_API_KEY_SIZE`
- HELP: `ACP_PROVIDER`, `ACP_API_TYPE`, `ACP_BASE_URL`, `ACP_API_KEY`
- FIELD NAMES: `ACP_PROVIDER`, `ACP_API_TYPE`, `ACP_BASE_URL`, `ACP_API_KEY`

### 4. Regras de Negócio (`ia-core-llm-service`)
Arquivos em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/`:
- `AgenteChaveApiObrigatoriaAcpRule.java` — código `AGENTE_ACP_001`
- `AgenteBaseUrlValidaAcpRule.java` — código `AGENTE_ACP_002`
- `AgenteProviderApiTypeJuntosAcpRule.java` — código `AGENTE_ACP_003`

Todas anotadas `@ValidatorScope`, implementando `BusinessRule<AgenteDTO>`, injetadas automaticamente no `AgenteValidator`.

### 5. Validador `AgenteValidator`
Nenhuma alteração estrutural necessária (regras `@ValidatorScope` são injetadas automaticamente pelo Spring).

### 6. Mapper `AgenteMapper` (`ia-core-llm-service`)
Nenhuma alteração: MapStruct mapeia campos de mesmo nome automaticamente entre `Agente` e `AgenteDTO`.

### 7. View `AgenteFormView` (`ia-core-llm-view`)
Arquivo: `ia-core-llm-view/src/main/java/com/ia/core/llm/view/agente/form/AgenteFormView.java`

Adicionar métodos `createAcpProvider`, `createAcpApiType`, `createAcpBaseUrl`, `createAcpApiKey` (o último como `TextField` com `setPasswordToggle(true)` ou similar para dado sensível) e `bind()` nos campos correspondentes no `createLayout()`.

### 8. i18n
Arquivo: `ia-core-llm-service-model/src/main/resources/i18n/translations_llm_service_model_pt_BR.properties`

Adicionar chaves de help, validation, error e field name para os campos ACP (em pt_BR).

### 9. Migration Flyway
Arquivo: `src/main/resources/db/migration/V__add_acp_fields_to_llm_agente.sql` (em `ia-core-llm-model` ou módulo que detém a tabela)

```sql
ALTER TABLE llm_AGENTE
  ADD COLUMN acp_provider VARCHAR(100),
  ADD COLUMN acp_api_type VARCHAR(50),
  ADD COLUMN acp_base_url VARCHAR(500),
  ADD COLUMN acp_api_key VARCHAR(1000);
```

Validar prefixo de schema/tabela conforme `Agente.SCHEMA_NAME` e `Agente.TABLE_NAME`.

## Dados Sensíveis

- `acpApiKey` excluído de `AgenteDTO.toString()`.
- Logs de validação não devem imprimir o valor da chave (apenas presença/ausência).

## Rastreabilidade

- CDU: `cdu/CDU-ACP-001-CadastroAgenteComConfiguracaoAcp/README.md`
- RN: `rn/LLM_ConfiguracaoAcpAgente/README.md`
- Test-Case: `test-cases/AgenteDTO-AcpConfiguracao.md`
- Spec: `spec.md`
