# CDU002 — Desativação do Ollama

## Metadados

| Campo | Valor |
|-------|-------|
| Nome do CDU | CDU002-DesativacaoOllama |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Autor | Kilo (codificador) |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| Linked ADRs | ADR-066 (OpenSpec), ADR-014 (Javadoc) |

---

## 2. Descrição do Caso de Uso

**Descrição breve:** Remove a dependência do Ollama dos módulos `ia-core-llm-*`, eliminando o starter `spring-ai-starter-model-ollama`, o campo `ollamaBaseUrl` do `LlmConfig` e todos os usos de `OllamaChatOptions`, de forma que a comunicação LLM não esteja mais acoplada a esse provedor específico.

**Objetivos:**
- Remover a dependência direta do Ollama do código de produção.
- Garantir que os módulos LLM compilem e iniciem sem o starter Ollama.
- Manter o comportamento de comunicação via ACP (conforme CDU001).

**Escopo:**
- Incluído: remoção de `ollamaBaseUrl` do `LlmConfig`, remoção de imports `OllamaChatOptions`, remoção da dependência Maven.
- Excluído: remoção física de classes `@Deprecated` antigas (`ChatSession`, `ContextoConversacao`, `LlmModuleProperties`).

---

## 3. Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Desenvolvedor / Mantenedor | Executa o build e valida a remoção | Primário |
| Servidor de build (CI) | Compila e testa os módulos LLM | Secundário |

---

## 4. Pré-condições

- A change `llm-acp-comunicacao` está aprovada.
- O cliente ACP (`AcpClient`/`AcpClientImpl`) e o `AcpCommunicator` estão implementados (CDU001).
- O `LlmChatService` foi adaptado para usar o comunicador ACP (não depende mais de `LLMCommunicator` com Ollama).

---

## 5. Pós-condições

**Pós-condição de sucesso:** Os módulos `ia-core-llm-model`, `ia-core-llm-service`, `ia-core-llm-service-model`, `ia-core-llm-rest` compilam e os testes passam sem `spring-ai-starter-model-ollama` e sem `ollamaBaseUrl`.

**Pós-condição de falha:** Build falha se houver referência residual a `OllamaChatOptions`, `ollamaBaseUrl` ou starter Ollama.

---

## 6. Fluxo Principal (Basic Flow)

**Trigger:** O desenvolvedor inicia a tarefa de remoção do Ollama.

1. **Dado** o código-fonte dos módulos LLM com dependência do Ollama.
2. **Quando** o desenvolvedor remove `ollamaBaseUrl` de `LlmConfig` e suas validações.
3. **Então** `LlmConfig` não expõe mais propriedade específica do Ollama.
4. **Quando** o desenvolvedor remove todos os imports de `OllamaChatOptions` e o uso da classe.
5. **Então** nenhum código de produção referencia o Ollama diretamente.
6. **Quando** o desenvolvedor remove `spring-ai-starter-model-ollama` dos `pom.xml`.
7. **Então** o build (`mvn compile`) passa nos módulos LLM.
8. **Quando** os testes são executados (`mvn test`).
9. **Então** todos os testes dos módulos LLM passam (sem regressão).

---

## 7. Fluxos Alternativos

**Fluxo Alternativo A — Referência residual encontrada**
1. **Dado** um grep por `ollama` ou `OllamaChatOptions` encontra match em código de produção.
2. **Quando** o desenvolvedor identifica o arquivo e linha.
3. **Então** o desenvolvedor corrige a referência antes de prosseguir.

---

## 8. Fluxos de Exceção

**Fluxo de Exceção 1 — Quebra de compilação após remoção**
1. **Dado** alguma classe ainda depende de `OllamaChatOptions` ou `LLMCommunicator` com Ollama.
2. **Quando** `mvn compile` é executado.
3. **Então** a compilação falha; o desenvolvedor deve adaptar a classe para usar `AcpClient`/`AcpCommunicator`.

---

## 9. Regras de Negócio

| ID | Regra de Negócio | Tipo | Aplicação |
|----|------------------|------|-----------|
| — | Nenhuma regra de negócio específica; trata-se de refatoração técnica de dependência. | — | — |

---

## 10. Estrutura de Dados

Não aplica (mudança de dependência/configuração, não de entidade).

---

## 11. Contratos de Interface

Não aplica (não há alteração de endpoints REST; apenas mudança interna de dependência).

---

## 12. Requisitos Especiais

- **Conformidade:** zero referências a `OllamaChatOptions` ou `ollamaBaseUrl` em código de produção após a mudança.
- **Compatibilidade:** o comportamento externo dos endpoints REST permanece inalterado para o cliente.

---

## 13. Pontos de Extensão

- **Extensão 1:** No futuro, adicionar starter de outro provedor (ex. OpenAI) como alternativa ao ACP genérico, se necessário.

---

## 14. Referências

- ADR-066: Usar OpenSpec para especificação de mudanças
- Change `llm-acp-comunicacao` (proposal.md, design.md, tasks.md — TASK-005, TASK-010)

STATUS: DONE

## SUMMARY: CDU002-DesativacaoOllama — caso de uso para remoção da dependência Ollama dos módulos LLM, com fluxo de remoção, pré/post-condições e critérios de build.
