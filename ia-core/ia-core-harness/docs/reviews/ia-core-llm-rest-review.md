# Revisão ia-core-llm-rest

- Change: `ia-core-clean-code-javadoc-review` (T-053)
- Data: 2026-12-20
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Imports wildcard | 3 | 0 |
| Números mágicos | 1 | 1 (falso positivo) |
| **Total** | **4** | **1** |

## Correções aplicadas

- `import org.springframework.web.bind.annotation.*;` substituído por imports explícitos em `LlmAgentCardController`, `LlmAgentController`, `LlmChatController`, `LlmOntologyController` e `LlmPromptController`.
- `LlmOntologyController.ExtrairConceitosRequest`: `@Size(max = 50000)` extraído para a constante nomeada `MENSAGEM_MAX_LENGTH`.

## Exceções aceitas

- **1 número mágico**: falso positivo do contador sobre a própria declaração da constante nomeada.

## Validação

- `./mvnw -pl ia-core-llm-rest -am -DskipTests compile`: sucesso.
