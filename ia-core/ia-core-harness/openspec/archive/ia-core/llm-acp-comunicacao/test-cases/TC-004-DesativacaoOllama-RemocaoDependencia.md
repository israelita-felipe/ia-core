# Test-Case TC-004 — Remoção de dependência Ollama (compilação sem starter)

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-004 |
| Nome | Remoção de dependência Ollama (compilação sem starter) |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| CDU vinculado | CDU002-DesativacaoOllama |
| RNs vinculadas | — |
| Tipo de teste | Build / compilação (sem código de teste específico) |

---

## 1. Objetivo

Verificar que os módulos `ia-core-llm-*` compilam e iniciam o contexto Spring sem o starter `spring-ai-starter-model-ollama`, sem o campo `ollamaBaseUrl` e sem nenhum uso de `OllamaChatOptions` em código de produção.

---

## 2. Dados de teste

| Item | Valor esperado |
|------|----------------|
| `spring-ai-starter-model-ollama` nos `pom.xml` | Ausente (removido) |
| Campo `ollamaBaseUrl` em `LlmConfig` | Ausente |
| Imports de `OllamaChatOptions` em código de produção | Ausentes (grep limpo) |
| `mvn compile` nos módulos LLM | Sucesso (exit code 0) |
| `mvn test` nos módulos LLM | Sucesso (sem regressão) |

---

## 3. Fluxo (Flow)

| Passo | Ação | Resultado esperado |
|-------|------|-------------------|
| 1 | Executar `grep -R OllamaChatOptions` em `src/main` dos módulos LLM | Nenhum match |
| 2 | Executar `grep -R ollamaBaseUrl` em `src/main` dos módulos LLM | Nenhum match |
| 3 | Verificar `pom.xml` dos módulos LLM | Sem `spring-ai-starter-model-ollama` |
| 4 | Executar `mvn compile -pl ia-core-llm-service,...` | Compilação bem-sucedida |
| 5 | Executar `mvn test -pl ia-core-llm-service,...` | Testes passam, sem regressão |
| 6 | Iniciar contexto Spring (`ApplicationContext` load) | Sem `NoSuchBeanDefinitionException` |

---

## 4. Validações

| Item | Critério de aceitação |
|------|----------------------|
| Referências a Ollama em produção | Zero |
| Compilação dos módulos LLM | Sucesso |
| Testes dos módulos LLM | Passam (sem regressão) |
| Inicialização do contexto Spring | Sem erro de bean ausente |

---

## 5. Teste executável associado

- Build e teste dos módulos: `mvn test -pl ia-core-llm-model,ia-core-llm-service,ia-core-llm-service-model,ia-core-llm-rest` (ou equivalente).
- Teste de carga do contexto Spring (`LlmConfigTest`, `CoreBaseLLMTest` ou similar) passando.

STATUS: DONE

## SUMMARY: TC-004 — remoção da dependência Ollama; valida ausência de `OllamaChatOptions`/`ollamaBaseUrl`/starter e compilação/testes dos módulos LLM passando.
