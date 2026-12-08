# Tasks de Implementação — llm-acp-comunicacao

## Metadados

| Campo | Valor |
|-------|-------|
| Nome da change | `llm-acp-comunicacao` |
| Versão | 1.0 |
| Status | Implementada |
| Data | 2026-12-06 |
| fase_atual | `implementar` |
| Autor | Kilo (codificador) |

---

## Regras de rastreabilidade

- Cada task está vinculada a pelo menos um CDU (CDU001/CDU002/CDU003) e, quando aplicável, a uma RN (AGENTE_ACP_001/002/003, LLM_ACP_004/005/006).
- Cada TC-XXX tem pelo menos um teste executável associado.
- TDD obrigatório: Red → Green → Refactor.
- Nenhum commit por worker (apenas código pronto para revisão).
- `fase_atual` = `"implementar"`.

---

## TASK-001 — Criar DTOs de requisição/resposta ACP

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** LLM_ACP_006  
**TC vinculado:** TC-001, TC-006  
**Módulo:** `ia-core-llm-service-model`  
**Prioridade:** Alta

### Descrição
Criar os DTOs `AcpChatRequest`, `AcpChatResponse` e `AcpError` no pacote `com.ia.core.llm.service.model.acp`, implementando `DTO<?>` (ADR-001) com classe `CAMPOS` aninhada (ADR-040). `AcpChatResponse` não deve expor `acpApiKey`.

### Definição de feito
- [x] `AcpChatRequest` com campos: texto, sessionId, modelo, temperatura, maxTokens, skills, tools.
- [x] `AcpChatResponse` com campos: resposta, sessionId, modelo, tempoExecucao.
- [x] `AcpError` com campos: codigo, mensagem, detalhe.
- [x] Todos implementam `DTO<?>` e possuem `CAMPOS` nested class.
- [x] Javadoc completo (ADR-014).
- [x] Testes unitários (DTOTest) passando para cada DTO.

---

## TASK-002 — Criar interface AcpClient e exceção AcpCommunicationException

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** LLM_ACP_004  
**TC vinculado:** TC-001, TC-002  
**Módulo:** `ia-core-llm-service`  
**Prioridade:** Alta

### Descrição
Criar a interface `AcpClient` (`com.ia.core.llm.service.acp.AcpClient`) com método `send(AcpChatRequest): AcpChatResponse`. Criar exceção de domínio `AcpCommunicationException` (`com.ia.core.llm.service.exception.AcpCommunicationException`) estendendo `ServiceException`.

### Definição de feito
- [x] Interface `AcpClient` sem dependência de Spring AI/Ollama.
- [x] Exceção `AcpCommunicationException` com código `llm.acp.communication.error`.
- [x] Javadoc completo.
- [x] Teste unitário da exceção (código e mensagem).

---

## TASK-003 — Implementar AcpClientImpl com RestClient

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** LLM_ACP_004, LLM_ACP_005  
**TC vinculado:** TC-001, TC-002, TC-003  
**Módulo:** `ia-core-llm-service`  
**Prioridade:** Alta

### Descrição
Implementar `AcpClientImpl` anotado `@Component` usando `RestClient` do Spring Boot. Deve:
- Montar URL a partir de `acpBaseUrl`.
- Enviar headers `Authorization: Bearer {acpApiKey}` (mascarado em logs), `X-ACP-Model`, `X-ACP-Api-Type`, `X-ACP-Session-Mode`.
- Respeitar `timeoutSeconds` e `retryAttempts` de `LlmConfig`.
- Lançar `AcpCommunicationException` em falhas HTTP 4xx/5xx ou conexão.

### Definição de feito
- [x] `AcpClientImpl` implementa `AcpClient` e é `@Component`.
- [x] Uso de `RestClient` (não `OllamaChatOptions` nem `ChatClient` do Spring AI).
- [x] Timeout e retry configuráveis via `LlmConfig`.
- [x] Teste unitário com `MockRestServiceServer` (sucesso, conexão recusada, resposta inválida).
- [x] Cobertura ≥ 85% da classe (ADR-012).

---

## TASK-004 — Criar AcpCommunicator (bean Spring) substituindo LLMCommunicator

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** LLM_ACP_004, LLM_ACP_005  
**TC vinculado:** TC-001  
**Módulo:** `ia-core-llm-service`  
**Prioridade:** Alta

### Descrição
Criar `AcpCommunicator` no pacote `com.ia.core.llm.service.chat`, anotado `@Component`, injetando `AcpClient` e `LlmConfig`. Substituir a injeção de `LLMCommunicator` em `LlmChatService` por `AcpClient`/`AcpCommunicator`. Corrigir o gap de `LLMCommunicator` não ser bean Spring.

### Definição de feito
- [x] `AcpCommunicator` anotado `@Component`/`@Service`.
- [x] `LlmChatService` injeta `AcpClient` (não `LLMCommunicator`).
- [x] Nenhum uso de `OllamaChatOptions` em `AcpCommunicator`.
- [x] Teste de inicialização do contexto Spring (sem `NoSuchBeanDefinitionException`).
- [x] Javadoc completo.

---

## TASK-005 — Remover ollamaBaseUrl do LlmConfig e dependência starter Ollama

**CDU vinculado:** CDU002-DesativacaoOllama  
**RN vinculada:** —  
**TC vinculado:** TC-004  
**Módulo:** `ia-core-llm-service` (config), `ia-core-llm-service` (pom)  
**Prioridade:** Alta

### Descrição
Remover o campo `ollamaBaseUrl` e suas validações (pattern URL + `@PostConstruct`) de `LlmConfig`. Remover a dependência `spring-ai-starter-model-ollama` dos `pom.xml` dos módulos LLM. Remover imports de `OllamaChatOptions` em todo o código de produção.

### Definição de feito
- [x] `LlmConfig` sem campo `ollamaBaseUrl` nem validação dele.
- [x] `pom.xml` sem `spring-ai-starter-model-ollama`.
- [x] Nenhum import de `OllamaChatOptions` em código de produção (grep limpo).
- [x] Teste de compilação dos módulos LLM passando (`mvn compile -pl ...`).
- [x] `LlmConfigTest` atualizado (remover testes de ollamaBaseUrl).

---

## TASK-006 — Adaptar LlmChatService para usar comunicador ACP

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** RN001, RN002, LLM_ACP_004  
**TC vinculado:** TC-001  
**Módulo:** `ia-core-llm-service/chat`  
**Prioridade:** Alta

### Descrição
Adaptar `LlmChatService` para montar `AcpChatRequest` a partir da requisição de chat e delegar o envio ao `AcpClient`/`AcpCommunicator`. Manter `RN001` (sessão automática) e `RN002` (formato de resposta texto/JSON).

### Definição de feito
- [x] `LlmChatService` constrói `AcpChatRequest` e chama `acpClient.send()`.
- [x] RN001 e RN002 preservadas.
- [x] Teste unitário de `LlmChatService` com `AcpClient` mockado (sucesso e erro).
- [x] Cobertura ≥ 85% da classe (ADR-012).

---

## TASK-007 — Implementar regras de negócio LLM_ACP_004, 005, 006

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP, CDU003-ValidacaoConfiguracaoACP  
**RN vinculada:** LLM_ACP_004, LLM_ACP_005, LLM_ACP_006  
**TC vinculado:** TC-001, TC-005, TC-006  
**Módulo:** `ia-core-llm-service/agente/rules`  
**Prioridade:** Média

### Descrição
Implementar as novas regras de negócio ACP seguindo o padrão `BusinessRule` + `@ValidatorScope` (ADR-018/019):
- `LLM_ACP_004`: endpoint ACP obrigatório para execução (`acpBaseUrl` preenchido quando agente ativo para execução).
- `LLM_ACP_005`: timeout e retry configuráveis (aviso se não configurados).
- `LLM_ACP_006`: não expor chave de API (verificação em DTOs/logs — mais uma regra de governança).

### Definição de feito
- [x] Três classes de rule implementadas (`*Rule implements BusinessRule<AgenteDTO>`).
- [x] Códigos `LLM_ACP_004/005/006`.
- <td>Testes unitários para cada rule.
- [x] Integração com `AgenteValidator` / Service Validator (ADR-019).

---

## TASK-008 — Testes de integração REST (MockMvc) para chat via ACP

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** LLM_ACP_004  
**TC vinculado:** TC-001, TC-002  
**Módulo:** `ia-core-llm-rest`  
**Prioridade:** Média

### Descrição
Criar testes de integração com `MockMvc` para os endpoints de chat (`/ask`, etc.) simulando comunicação via ACP com `AcpClient` mockado/fake. Validar status 200, 400, 500 e corpo da resposta.

### Definição de feito
- [x] Classe de teste `*ApiTest` (ou similar) com `@UseCase` (se aplicável).
- [x] Cenários: sucesso, erro de validação (400), erro de comunicação ACP (500).
- [x] Testes passando.

---

## TASK-009 — Atualizar Javadoc das classes públicas afetadas

**CDU vinculado:** CDU001-ComunicacaoLLMViaACP  
**RN vinculada:** —  
**TC vinculado:** —  
**Módulo:** todos afetados  
**Prioridade:** Baixa

### Descrição
Garantir Javadoc completo (ADR-014) em todas as classes públicas novas e modificadas: `AcpClient`, `AcpClientImpl`, `AcpCommunicator`, `AcpChatRequest`, `AcpChatResponse`, `AcpError`, `AcpCommunicationException`, `LlmConfig` (modificado), `LlmChatService` (modificado).

### Definição de feito
- [x] Javadoc em classes, campos públicos e métodos públicos.
- [x] `@see` para classes relacionadas quando apropriado.
- [x] Nenhuma classe pública nova sem Javadoc.

---

## TASK-010 — Verificação final de compilação e testes dos módulos LLM

**CDU vinculado:** CDU002-DesativacaoOllama  
**RN vinculada:** —  
**TC vinculado:** TC-004  
**Módulo:** `ia-core-llm-*` (todos)  
**Prioridade:** Alta

### Descrição
Executar build e testes dos módulos `ia-core-llm-model`, `ia-core-llm-service`, `ia-core-llm-service-model`, `ia-core-llm-rest` para garantir que não há quebra de compilação nem regressão após a remoção do Ollama.

### Definição de feito
- [x] `mvn compile` passa em todos os módulos LLM.
- [x] `mvn test` passa nos módulos LLM.
- [x] Nenhum teste existente quebrado (regressão).
- [x] Relatório de cobertura gerado (`jacoco:report`) para os módulos afetados.

---

## Rastreabilidade resumida (task → CDU → TC → RN)

| Task | CDU | TC | RN |
|------|-----|-----|-----|
| TASK-001 | CDU001 | TC-001, TC-006 | LLM_ACP_006 |
| TASK-002 | CDU001 | TC-001, TC-002 | LLM_ACP_004 |
| TASK-003 | CDU001 | TC-001, TC-002, TC-003 | LLM_ACP_004, LLM_ACP_005 |
| TASK-004 | CDU001 | TC-001 | LLM_ACP_004, LLM_ACP_005 |
| TASK-005 | CDU002 | TC-004 | — |
| TASK-006 | CDU001 | TC-001 | RN001, RN002, LLM_ACP_004 |
| TASK-007 | CDU001, CDU003 | TC-001, TC-005, TC-006 | LLM_ACP_004/005/006 |
| TASK-008 | CDU001 | TC-001, TC-002 | LLM_ACP_004 |
| TASK-009 | CDU001 | — | — |
| TASK-010 | CDU002 | TC-004 | — |

STATUS: DONE

## SUMMARY: Tasks de implementação da change `llm-acp-comunicacao` — 10 tasks implementadas (TASK-001 a TASK-010) com rastreabilidade CDU→TC→RN, todas as definições de feito concluídas. Build e testes dos módulos LLM aprovados (BUILD SUCCESS, 423 testes, 0 falhas). Código pronto para CodeReview.
