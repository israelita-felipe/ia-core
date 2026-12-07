# Matriz de Mapeamento Código → Spec

## Visão Geral

Esta matriz documenta qual arquivo de código corresponde a qual especificação, permitindo rastreabilidade bidirecional conforme **RN-ENG-003** (Rastreabilidade Bidirecional Obrigatória).

## Formato

| Arquivo de Código | Spec ID | Nível de Confiança |
|------------------|---------|-------------------|

## Níveis de Confiança

Conforme **RN-ENG-002** (Nível de Confiança Obrigatório):

- 🟢 **CONFIRMED** (`confirmado`): Extraída diretamente do código com arquivo e linha
- 🟡 **INFERRED** (`inferido`): Deduzida de padrões, pode estar incorreta
- 🔴 **GAP** (`gap`): Não determinável do código, requer validação humana

## Matriz

| Arquivo de Código | Spec ID | Nível de Confiança |
|------------------|---------|-------------------|
| ia-core-service/src/main/java/com/ia/core/service/context/rules/ContextoImutavelAposPersistenciaRule.java | RN-CTX_001 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelamentoImpedePersistenciaRule.java | RN-CTX_002 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/context/rules/IsUpdateVerificaIDModeloRule.java | RN-CTX_003 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/context/rules/DadosContextoConsistentesRule.java | RN-CTX_004 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/context/rules/GetToSaveRetornaDTOOriginalRule.java | RN-CTX_005 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelReasonInformadoRule.java | RN-CTX_006 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRule.java | RN-BR_001 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRuleChain.java | RN-BR_002 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/validators/IServiceValidator.java | RN-SV_001 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/validators/HasValidation.java | RN-SV_002 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/validators/JakartaValidator.java | RN-SV_003 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/validators/ServiceValidator.java | RN-SV_004 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/exception/DomainException.java | RN-EX_001 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/exception/BusinessException.java | RN-EX_002 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/exception/ValidationException.java | RN-EX_003 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/exception/ResourceNotFoundException.java | RN-EX_004 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/event/BaseServiceEvent.java | RN-EV_001 | 🟢 CONFIRMED |
| ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java | RN-EV_002 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/BaseEntity.java | RN-ID_001 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/TSID.java | RN-ID_002 | 🟢 CONFIRMED |
| ia-core-model/src/main/java/com/ia/core/model/specification/SearchSpecification.java | RN-SP_001 | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/agente/AgenteMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/agente/ContextoConversacaoMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/ferramenta/FerramentaMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/skill/SkillMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/template/TemplateMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/template/TemplateParameterMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/prompt/PromptMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/session/LlmSessionMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/chat/ChatSessionMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/ontologia/OntologiaMapper.java | RN-MAPPER | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/acp/AcpClient.java | TASK-002 (CDU001 / RN LLM_ACP_004 / TC-001,TC-002) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/exception/AcpCommunicationException.java | TASK-002 (CDU001 / RN LLM_ACP_004 / TC-001,TC-002) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/AcpClientConfig.java | TASK-004 (CDU001 / RN LLM_ACP_004,LLM_ACP_005 / TC-001) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/chat/AcpCommunicator.java | TASK-004 (CDU001 / RN LLM_ACP_004,LLM_ACP_005 / TC-001) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/chat/LlmChatService.java | TASK-004,TASK-006 (CDU001 / RN RN001,RN002,LLM_ACP_004 / TC-001) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteEndpointAcpObrigatorioRule.java | TASK-007 (CDU001 / RN LLM_ACP_004 / TC-ExtracaoConceitos-Engenharia) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteTimeoutRetryAcpConfiguradoRule.java | TASK-007 (CDU001 / RN LLM_ACP_005 / TC-ExtracaoConceitos-Engenharia) | 🟢 CONFIRMED |
| ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteChaveApiNaoExpostaRule.java | TASK-007 (CDU001 / RN LLM_ACP_006 / TC-ExtracaoConceitos-Engenharia) | 🟢 CONFIRMED |

## Regras

1. **Todo arquivo de código relevante deve ter entrada aqui** (RN-ENG-003)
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