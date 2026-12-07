# Matriz de Impacto Spec → Código

## Visão Geral

Esta matriz documenta qual especificação impacta qual arquivo de código, permitindo rastreabilidade bidirecional conforme **RN-ENG-003** (Rastreabilidade Bidirecional Obrigatória).

## Formato

| Spec ID | Arquivo de Código | Linha | Nível de Confiança |
|---------|------------------|-------|-------------------|

## Níveis de Confiança

Conforme **RN-ENG-002** (Nível de Confiança Obrigatório):

- 🟢 **CONFIRMED** (`confirmado`): Extraída diretamente do código com arquivo e linha
- 🟡 **INFERRED** (`inferido`): Deduzida de padrões, pode estar incorreta
- 🔴 **GAP** (`gap`): Não determinável do código, requer validação humana

## Matriz

| Spec ID | Arquivo de Código | Linha | Nível de Confiança |
|---------|------------------|-------|-------------------|
| RN-CTX_001 | ia-core-service/src/main/java/com/ia/core/service/context/rules/ContextoImutavelAposPersistenciaRule.java | 46 | 🟢 CONFIRMED |
| RN-CTX_002 | ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelamentoImpedePersistenciaRule.java | 46 | 🟢 CONFIRMED |
| RN-CTX_003 | ia-core-service/src/main/java/com/ia/core/service/context/rules/IsUpdateVerificaIDModeloRule.java | 46 | 🟢 CONFIRMED |
| RN-CTX_004 | ia-core-service/src/main/java/com/ia/core/service/context/rules/DadosContextoConsistentesRule.java | 46 | 🟢 CONFIRMED |
| RN-CTX_005 | ia-core-service/src/main/java/com/ia/core/service/context/rules/GetToSaveRetornaDTOOriginalRule.java | 47 | 🟢 CONFIRMED |
| RN-CTX_006 | ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelReasonInformadoRule.java | 46 | 🟢 CONFIRMED |
| RN-BR_001 | ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRule.java | 37 | 🟢 CONFIRMED |
| RN-BR_002 | ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRuleChain.java | 102 | 🟢 CONFIRMED |
| RN-SV_001 | ia-core-service/src/main/java/com/ia/core/service/validators/IServiceValidator.java | 44 | 🟢 CONFIRMED |
| RN-SV_002 | ia-core-service/src/main/java/com/ia/core/service/validators/HasValidation.java | 61 | 🟢 CONFIRMED |
| RN-SV_003 | ia-core-service/src/main/java/com/ia/core/service/validators/JakartaValidator.java | 62 | 🟢 CONFIRMED |
| RN-SV_004 | ia-core-service/src/main/java/com/ia/core/service/validators/ServiceValidator.java | 76 | 🟢 CONFIRMED |
| RN-EX_001 | ia-core-model/src/main/java/com/ia/core/model/exception/DomainException.java | 45 | 🟢 CONFIRMED |
| RN-EX_002 | ia-core-model/src/main/java/com/ia/core/model/exception/BusinessException.java | 46 | 🟢 CONFIRMED |
| RN-EX_003 | ia-core-model/src/main/java/com/ia/core/model/exception/ValidationException.java | 58 | 🟢 CONFIRMED |
| RN-EX_004 | ia-core-model/src/main/java/com/ia/core/model/exception/ResourceNotFoundException.java | 59 | 🟢 CONFIRMED |
| RN-EV_001 | ia-core-service/src/main/java/com/ia/core/service/event/BaseServiceEvent.java | 32 | 🟢 CONFIRMED |
| RN-EV_002 | ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java | 12 | 🟢 CONFIRMED |
| RN-ID_001 | ia-core-model/src/main/java/com/ia/core/model/BaseEntity.java | 87 | 🟢 CONFIRMED |
| RN-ID_002 | ia-core-model/src/main/java/com/ia/core/model/TSID.java | 993 | 🟢 CONFIRMED |
| RN-SP_001 | ia-core-model/src/main/java/com/ia/core/model/specification/SearchSpecification.java | 86 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/agente/AgenteMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/agente/ContextoConversacaoMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/ferramenta/FerramentaMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/skill/SkillMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/template/TemplateMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/template/TemplateParameterMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/prompt/PromptMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/session/LlmSessionMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/chat/ChatSessionMapper.java | 1 | 🟢 CONFIRMED |
| RN-MAPPER | ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/ontologia/OntologiaMapper.java | 1 | 🟢 CONFIRMED |
| TASK-002 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/acp/AcpClient.java | 1 | 🟢 CONFIRMED |
| TASK-002 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/exception/AcpCommunicationException.java | 1 | 🟢 CONFIRMED |
| TASK-004 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/AcpClientConfig.java | 1 | 🟢 CONFIRMED |
| TASK-004 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/chat/AcpCommunicator.java | 1 | 🟢 CONFIRMED |
| TASK-004 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/chat/LlmChatService.java | 1 | 🟢 CONFIRMED |
| TASK-006 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/chat/LlmChatService.java | 1 | 🟢 CONFIRMED |
| LLM_ACP_004 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteEndpointAcpObrigatorioRule.java | 1 | 🟢 CONFIRMED |
| LLM_ACP_005 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteTimeoutRetryAcpConfiguradoRule.java | 1 | 🟢 CONFIRMED |
| LLM_ACP_006 | ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteChaveApiNaoExpostaRule.java | 1 | 🟢 CONFIRMED |

## Regras

1. **Toda especificação deve ter entrada aqui** (RN-ENG-003)
2. **Nível de confiança é obrigatório** (RN-ENG-002)
3. **Atualizada pelo Sincronizador de Rastreabilidade** após cada fase
4. **Referência**: CDU001-ExtracaoConceitosEngenharia, RN_ExtracaoConceitos

## Histórico de Atualizações

| Data | Fase | Responsável | Descrição |
|------|------|-------------|-----------|
| 2026-12-05 | descricao | Orquestrador | Matriz criada (vazia, aguardando extração) |
| 2026-12-05 | extracao_conhecimento | Extrator de Conhecimento | Preenchida com regras de negócio extraídas do código ia-core |
| 2026-12-05 | sincronizar_rastreabilidade | Sincronizador de Rastreabilidade | Adicionados 10 MapStruct mappers (ia-core-llm-service-model) vinculados a RN-MAPPER |
| 2026-12-06 | implementar | Kilo (code-implementer) | Adicionados AcpClient e AcpCommunicationException (TASK-002, change llm-acp-comunicacao) vinculados a CDU001 / RN LLM_ACP_004 / TC-001,TC-002 |
| 2026-12-06 | implementar | Kilo (code-implementer) | Adicionadas regras LLM_ACP_004, LLM_ACP_005, LLM_ACP_006 (TASK-007, change llm-acp-comunicacao) vinculadas a CDU001 / RN LLM_ACP_004/005/006 |