# CDU001 — Comunicação LLM via ACP

## Metadados

| Campo | Valor |
|-------|-------|
| Nome do CDU | CDU001-ComunicacaoLLMViaACP |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Autor | Kilo (codificador) |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| Linked ADRs | ADR-015 (TSID), ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-001 (DTOs), ADR-003 (Translator) |

---

## 2. Descrição do Caso de Uso

**Descrição breve:** Permite que o sistema envie mensagens para um modelo LLM através do protocolo ACP (Agent Communication Protocol), utilizando o endpoint ACP configurado no agente (`acpBaseUrl`), em vez de depender diretamente do Ollama.

**Objetivos:**
- Enviar mensagem de texto para um agente LLM via endpoint ACP.
- Receber e formatar a resposta do modelo (texto simples ou JSON).
- Manter o contexto de sessão entre mensagens.
- Respeitar configurações de timeout e retry do módulo LLM.

**Escopo:**
- Incluído: envio de requisição chat via ACP, mapeamento de resposta, tratamento de erros de comunicação, validação de configuração ACP.
- Excluído: implementação de provedores ACP específicos (OpenAI, Anthropic), mudanças na camada View, remoção física de classes `@Deprecated` antigas.

---

## 3. Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Usuário / Cliente REST | Envia requisição de chat via endpoint `/api/llm/chat/ask` | Primário |
| Agente LLM | Entidade de domínio com configuração ACP (`acp_*`) | Secundário |
| Endpoint ACP | Serviço remoto que expõe o protocolo ACP (`acpBaseUrl`) | Secundário (externo) |

---

## 4. Pré-condições

- Existe pelo menos um agente cadastrado com comunicação ativa (`ativo = true`).
- O agente possui `acpBaseUrl` preenchido (RN `LLM_ACP_004`).
- Se `acpProvider` ou `acpBaseUrl` estiver informado, `acpApiKey` está preenchido (RN `AGENTE_ACP_001`).
- `acpBaseUrl` é uma URI válida (RN `AGENTE_ACP_002`).
- `acpProvider` e `acpApiType` são preenchidos conjuntamente (RN `AGENTE_ACP_003`).

---

## 5. Pós-condições

**Pós-condição de sucesso:** O sistema retorna `LlmChatResponseDTO` contendo a resposta do modelo LLM, sessionId preservado e tempo de execução.

**Pós-condição de falha:** O sistema retorna erro adequado (400 para validação, 502/504 para falha de comunicação com o endpoint ACP) e não expõe `acpApiKey` (RN `LLM_ACP_006`).

---

## 6. Fluxo Principal (Basic Flow)

**Trigger:** O cliente REST envia uma requisição de chat com texto e sessionId.

1. **Dado** um `LlmChatRequestDTO` válido com texto e sessionId.
2. **Quando** o `LlmChatController` recebe a requisição e delega ao `LlmChatService`.
3. **Então** o `LlmChatService` garante que a sessão exista, criando-a automaticamente se necessário (RN001).
4. **Quando** o serviço resolve o agente associado à sessão e lê a configuração ACP (`acpBaseUrl`, `acpModel`, `acpApiKey`, etc.).
5. **Então** o serviço monta um `AcpChatRequest` com texto, sessionId, modelo, temperatura e maxTokens.
6. **Quando** o `AcpClient` envia a requisição via `RestClient` para o endpoint ACP (`acpBaseUrl`).
7. **Então** o endpoint ACP processa e retorna uma resposta JSON.
8. **Então** o `AcpClientImpl` mapeia a resposta para `AcpChatResponse`.
9. **Então** o `LlmChatService` formata a resposta conforme a finalidade (texto simples ou JSON) — RN002.
10. **Então** o sistema retorna `LlmChatResponseDTO` com status 200 ao cliente.

---

## 7. Fluxos Alternativos

**Fluxo Alternativo A — Agente sem configuração ACP**
1. **Dado** um agente sem `acpBaseUrl` preenchido.
2. **Quando** o serviço tenta executar via ACP.
3. **Então** o sistema retorna erro (RN `LLM_ACP_004` — endpoint ACP obrigatório).

**Fluxo Alternativo B — Endpoint ACP fora do ar / timeout**
1. **Dado** o endpoint ACP inacessível ou lento.
2. **Quando** o `AcpClient` tenta enviar a requisição.
3. **Então** o sistema aplica timeout/retry conforme `LlmConfig` (RN `LLM_ACP_005`) e, persistindo a falha, retorna erro 502/504 com `AcpCommunicationException`.

**Fluxo Alternativo C — Resposta ACP inválida/malformada**
1. **Dado** o endpoint ACP retorna um corpo não-JSON ou com estrutura inesperada.
2. **Quando** o `AcpClientImpl` tenta mapear a resposta.
3. **Então** o sistema retorna erro 502 com detalhe da falha de mapeamento.

---

## 8. Fluxos de Exceção

**Fluxo de Exceção 1 — Texto ou sessionId ausentes**
1. **Dado** uma requisição sem texto ou sem sessionId.
2. **Quando** o `LlmChatService` valida a entrada.
3. **Então** o sistema retorna erro 400 com mensagem de campo obrigatório (ServiceException).

**Fluxo de Exceção 2 — Chave de API ausente quando ACP configurado**
1. **Dado** um agente com `acpProvider` ou `acpBaseUrl` mas sem `acpApiKey`.
2. **Quando** a validação de negócio é executada.
3. **Então** o sistema rejeita a operação (RN `AGENTE_ACP_001`).

---

## 9. Regras de Negócio

| ID | Regra de Negócio | Tipo | Aplicação |
|----|------------------|------|-----------|
| RN001 | Sessão de chat é criada automaticamente se não existir, antes de qualquer processamento. | Validação | `LlmChatService.ensureSessionExists` |
| RN002 | Resposta é formatada conforme a finalidade (texto simples ou JSON). | Formatação | `LlmChatService.formatResponse` |
| LLM_ACP_004 | Endpoint ACP obrigatório para execução via ACP. | Validação | `AcpClientImpl` / `LlmChatService` |
| LLM_ACP_005 | Timeout e retry configuráveis via `LlmConfig`. | Configuração | `AcpClientImpl` |
| LLM_ACP_006 | `acpApiKey` nunca é retornado em DTOs de resposta nem logado. | Segurança | `AcpClientImpl`, DTOs |

---

## 10. Estrutura de Dados

```mermaid
erDiagram
    Agente ||--o{ LlmSession : possui
    Agente {
        String identificador PK
        String acpBaseUrl
        String acpModel
        String acpApiKey (sensível)
        String acpProvider
        String acpApiType
        String acpSessionMode
    }
    LlmSession {
        String sessionId PK
        String usuarioId
        Long agente_id FK
        String status
    }
    AcpChatRequest {
        String texto
        String sessionId
        String modelo
        Double temperatura
        Integer maxTokens
    }
    AcpChatResponse {
        String resposta
        String sessionId
        String modelo
        Long tempoExecucao
    }
```

---

## 11. Contratos de Interface

**Interface REST:**
| Método | Endpoint | Descrição | Parâmetros | Retorno |
|--------|----------|-----------|------------|---------|
| POST | `/api/${api.version}/llm/chat/ask` | Envia mensagem de chat via ACP | `LlmChatRequestDTO` | `LlmChatResponseDTO` |

---

## 12. Requisitos Especiais

- **Segurança:** `acpApiKey` nunca exposto em resposta nem logado (máscara `***`).
- **Performance:** timeout e retry configuráveis; comunicação HTTP síncrona com limite de tempo.
- **Conformidade:** uso de `RestClient` (Spring Boot) sem dependência de starter Ollama.

---

## 13. Pontos de Extensão

- **Extensão 1:** Suportar múltiplos provedores ACP (OpenAI, Anthropic, Azure) via implementações diferentes de `AcpClient` selecionadas por `acpApiType`.
- **Extensão 2:** Adicionar suporte a mensagens com mídia (imagem, áudio) no `AcpChatRequest`.

---

## 14. Referências

- ADR-015: TSID para identidade de entidades
- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern
- ADR-001: MapStruct para DTOs
- ADR-003: Translator para internacionalização
- Change `llm-acp-comunicacao` (proposal.md, design.md, tasks.md)

STATUS: DONE

## SUMMARY: CDU001-ComunicacaoLLMViaACP — caso de uso completo para envio de mensagens LLM via protocolo ACP, com fluxo principal, alternativos, exceções, regras de negócio e contratos de interface.
