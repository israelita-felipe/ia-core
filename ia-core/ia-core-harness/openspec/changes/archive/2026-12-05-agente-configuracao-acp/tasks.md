# Tasks - Configuração ACP no Cadastro de Agente

## Change
`2026-12-05-agente-configuracao-acp`

## Tarefas de Implementação

1. [x] Adicionar campos `acpProvider`, `acpApiType`, `acpBaseUrl`, `acpApiKey` à entidade `Agente` (`ia-core-llm-model`).
2. [x] Adicionar campos e validações Jakarta ao `AgenteDTO` + atualizar `CAMPOS` (`ia-core-llm-service-model`).
3. [x] Adicionar chaves de validação, help e field names ao `AgenteTranslator` (`ia-core-llm-service-model`).
4. [x] Criar regras de negócio AGENTE_ACP_001, AGENTE_ACP_002, AGENTE_ACP_003 (`ia-core-llm-service`).
5. [x] Adicionar chaves i18n em `translations_llm_service_model_pt_BR.properties`.
6. [x] Expor campos ACP no `AgenteFormView` (`ia-core-llm-view`).
7. [x] Criar migration Flyway `V__add_acp_fields_to_llm_agente.sql`.
8. [x] Criar testes unitários de DTO, regras de negócio e validador (≥ 85% cobertura, ADR-012).
9. [x] Executar `mvn verify jacoco:report -pl <módulo>` e validar cobertura.
10. [x] `openspec-verify-change` e sincronizar CDU/RN/TC para specs consolidados.

## Critério de Conclusão

Todas as tarefas acima concluídas, testes passando e change verificada.
