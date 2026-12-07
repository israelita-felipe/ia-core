# Proposta de Mudança — llm-acp-comunicacao

## Metadados

| Campo | Valor |
|-------|-------|
| Nome da change | `llm-acp-comunicacao` |
| Versão | 1.0 |
| Status | Proposta |
| Data | 2026-12-05 |
| Autor | Kilo (codificador) |
| Módulos afetados | `ia-core-llm-model`, `ia-core-llm-service`, `ia-core-llm-service-model`, `ia-core-llm-rest`, `ia-core-llm-view` |
| Linked OpenSpec change | `llm-acp-comunicacao` |
| Linked ADRs | ADR-066 (OpenSpec), ADR-015 (TSID), ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-001 (MapStruct/DTOs), ADR-003 (Translator i18n), ADR-014 (Javadoc) |

---

## 1. Problema

Os módulos `ia-core-llm-*` dependem atualmente do **Ollama** como provedor de comunicação LLM:

- `LlmConfig` expõe `ollamaBaseUrl` (propriedade de configuração específica do Ollama).
- `LLMCommunicator` (pacote `com.ia.core.owl.service`) instancia `OllamaChatOptions.builder().model(...).temperature(0.1).build()` hardcoded, ignorando `LlmConfig`.
- O starter `spring-ai-starter-model-ollama` está implícito na cadeia de dependências do módulo LLM.
- Não há cliente de comunicação genérico baseado em **ACP (Agent Communication Protocol)**, embora a entidade `Agente` já possua campos `acp_*` (`acpModel`, `acpProvider`, `acpApiType`, `acpBaseUrl`, `acpApiKey`, `acpSessionMode`) e regras de negócio `AGENTE_ACP_001/002/003`.

**Impacto:** o módulo fica acoplado a um provedor específico (Ollama), não é possível alternar para outro provedor via ACP sem modificar o código de comunicação, e a configuração ACP da entidade `Agente` não é consumida pelo runtime de LLM.

---

## 2. Solução proposta

Desacoplar a comunicação LLM do Ollama e torná-la baseada em **ACP (Agent Communication Protocol)**:

1. **Remover a dependência do Ollama**: eliminar `ollamaBaseUrl` de `LlmConfig`, remover importes/usos de `OllamaChatOptions` e do starter `spring-ai-starter-model-ollama`.
2. **Implementar cliente ACP**: criar `AcpClient` (interface) e `AcpClientImpl` (implementação com `RestClient` do Spring Boot) que envie mensagens para o endpoint ACP configurado no agente (`acpBaseUrl`), usando `acpModel`, `acpApiKey`, `acpApiType`, `acpSessionMode`.
3. **Substituir `LLMCommunicator`**: adaptar ou substituir por `AcpCommunicator` no pacote `com.ia.core.llm.service.chat`, anotado como `@Component`/`@Service` (corrigindo o gap de não ser bean Spring), injetando `LlmConfig` e usando o cliente ACP.
4. **Manter os campos `acp_*` da entidade `Agente`** como a configuração primária de comunicação, preenchidos via DTO `AgenteDTO` e validados pelas regras existentes `AGENTE_ACP_001/002/003`.
5. **Manter retrocompatibilidade**: classes `@Deprecated` (ex. `LlmModuleProperties`) continuam disponíveis sem remoção forçada nesta change.

---

## 3. Escopo

### Incluído

- Criação da interface `AcpClient` e implementação `AcpClientImpl` (RestClient).
- Criação/adaptação de `AcpCommunicator` (substituto de `LLMCommunicator` para envio via ACP).
- Remoção de `ollamaBaseUrl` de `LlmConfig` e de todos os usos de `OllamaChatOptions`.
- Remoção da dependência `spring-ai-starter-model-ollama` dos `pom.xml` dos módulos LLM.
- Atualização de `LlmChatService` para usar o comunicador ACP.
- DTOs de requisição/resposta ACP (ex. `AcpChatRequest`, `AcpChatResponse`) em `ia-core-llm-service-model`.
- Regras de negócio ACP adicionais (ex. `LLM_ACP_004` — endpoint ACP obrigatório quando agente configurado para ACP).
- Testes unitários para `AcpClientImpl`, `AcpCommunicator`, novas regras.
- Testes de integração REST (MockMvc) para endpoints de chat via ACP.
- Atualização da documentação Javadoc das classes públicas afetadas.

### Excluído (fora do escopo desta change)

- Remoção física das classes `@Deprecated` antigas (`ChatSession`, `ContextoConversacao`, `LlmModuleProperties`) — fica para change própria de limpeza de legado.
- Implementação de provedores ACP específicos (OpenAI, Anthropic, Azure, etc.) além do cliente genérico REST.
- Mudanças na camada View (Vaadin) além de eventuais ajustes de chamada ao service.

---

## 4. Módulos e camadas afetados

| Módulo | Camada | Alteração |
|--------|--------|-----------|
| `ia-core-llm-model` | Modelo | Nenhuma alteração de entidade obrigatória (campos `acp_*` já existem em `Agente`); avaliar remoção de `LLMModel` se não for mais usado |
| `ia-core-llm-service` | Serviço | Substituir `LLMCommunicator` por `AcpCommunicator`; `LlmChatService` usa comunicador ACP; novas regras ACP |
| `ia-core-llm-service-model` | Modelo de serviço | DTOs ACP (`AcpChatRequest`, `AcpChatResponse`, `AcpError`) |
| `ia-core-llm-rest` | REST | `LlmChatController` mantém endpoints; comportamento de comunicação muda para ACP |
| `ia-core-llm-view` | View | Sem alteração obrigatória (chama service diretamente) |

---

## 5. Regras de negócio envolvidas

| Código | Nome | Descrição | Severidade | Referência CDU |
|--------|------|-----------|------------|----------------|
| `AGENTE_ACP_001` | Chave de API obrigatória quando ACP configurado | Quando `acpProvider` ou `acpBaseUrl` informado, `acpApiKey` é obrigatório | ERRO | CDU003 |
| `AGENTE_ACP_002` | Base URL válida quando informada | `acpBaseUrl` deve ser URI válida | ERRO | CDU003 |
| `AGENTE_ACP_003` | Provider e ApiType informados juntos | `acpProvider` e `acpApiType` devem ser preenchidos conjuntamente | ERRO | CDU003 |
| `LLM_ACP_004` | Endpoint ACP obrigatório para execução | Agente com comunicação ativa deve ter `acpBaseUrl` preenchido para executar via ACP | ERRO | CDU001 |
| `LLM_ACP_005` | Timeout e retry configuráveis | Comunicação ACP deve respeitar `timeoutSeconds` e `retryAttempts` de `LlmConfig` | AVISO | CDU001 |
| `LLM_ACP_006` | Não expor chave de API | `acpApiKey` nunca é retornado em DTOs de resposta nem logado | ERRO | CDU001/CDU003 |

---

## 6. Casos de teste associados (TC-XXX)

| TC | Caso de teste | CDU vinculado | RNs vinculadas |
|----|---------------|---------------|----------------|
| TC-001 | Envio de mensagem LLM via ACP com sucesso | CDU001 | LLM_ACP_004, LLM_ACP_005 |
| TC-002 | Falha de conexão com endpoint ACP | CDU001 | LLM_ACP_004 |
| TC-003 | Resposta ACP inválida/malformada | CDU001 | LLM_ACP_004 |
| TC-004 | Remoção de dependência Ollama (compilação sem starter) | CDU002 | — |
| TC-005 | Validação de campos obrigatórios ACP (provider/baseUrl/apiKey) | CDU003 | AGENTE_ACP_001/002/003 |
| TC-006 | Chave de API não exposta em resposta/log | CDU001/CDU003 | LLM_ACP_006 |

---

## 7. Riscos e mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Quebra de compatibilidade com clientes que usam Ollama diretamente | Média | Alto | Manter `LlmConfig` com propriedades genéricas; documentar migração para ACP |
| Endpoint ACP fora do ar em produção | Média | Alto | Implementar retry/timeout via `LlmConfig`; circuit breaker (Resilience4j) |
| `acpApiKey` vazado em logs/exceções | Baixa | Crítico | Máscara de chave em logs; não incluir em DTOs de resposta |
| `LLMCommunicator` não era bean Spring (gap existente) | Alta | Alto | Anotar `AcpCommunicator` como `@Component` e validar startup de contexto |

---

## 8. Critérios de aceitação (Definition of Done)

- [ ] O módulo `ia-core-llm-service` compila e inicia o contexto Spring sem `spring-ai-starter-model-ollama`.
- [ ] Não há imports de `OllamaChatOptions` nem de `ollamaBaseUrl` em código de produção.
- [ ] `AcpClient` envia mensagem para `acpBaseUrl` e retorna resposta mapeada para domínio.
- [ ] `AcpCommunicator` é um bean Spring (`@Component`/`@Service`) injetável.
- [ ] `LlmChatService` delega envio ao comunicador ACP.
- [ ] Regras `AGENTE_ACP_001/002/003` e novas `LLM_ACP_004/005/006` implementadas e testadas.
- [ ] Cada TC-001..TC-006 possui pelo menos um teste executável passando (JUnit 5 + Mockito / MockMvc).
- [ ] Cobertura de teste dos novos componentes ≥ 85% (ADR-012).
- [ ] Javadoc completo em classes públicas novas/modificadas (ADR-014).
- [ ] Nenhum commit é feito por worker (apenas código pronto para revisão).

---

## 9. Referências

- ADR-066: Usar OpenSpec para especificação de mudanças
- ADR-015: TSID para identidade de entidades
- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern
- ADR-001: MapStruct para DTOs
- ADR-003: Translator para internacionalização
- ADR-014: Javadoc completo
- AGENTS.md (ia-core-harness) — stack, convenções, testing

STATUS: DONE

## SUMMARY: Proposta de change OpenSpec `llm-acp-comunicacao` — desacoplar Ollama e adotar ACP como protocolo de comunicação LLM, com escopo, módulos afetados, regras de negócio, TCs, riscos e critérios de aceitação.
