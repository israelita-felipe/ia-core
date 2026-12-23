# Revisão ia-core-llm-model

- Change: `ia-core-clean-code-javadoc-review` (T-050)
- Data: 2026-12-20
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Métodos públicos sem Javadoc | 6 | 0 |
| Imports wildcard | 17 | 0 |
| Imports não utilizados | 1 | 0 |
| Números mágicos | 35 | 35 (exceção) |
| **Total** | **59** | **35** |

## Correções aplicadas

- 9 entidades com imports explícitos (`Agente`, `Ferramenta`, `Ontologia`, `Prompt`, `LlmSession`, `Skill`, `Template`, `TemplateParameter`, `Axioma`).
- Javadoc em `Agente.onCreate`, `TipoFerramentaEnum` (getters) e `FinalidadePromptEnum` (getters).
- Import `Slf4j` não usado removido de `Skill`.

## Exceções aceitas

- **35 números mágicos**: todos são `length` de `@Column` declarativos de schema (100, 200, 500, 1000, 2000, 255...). Metadados de mapeamento, não valores algorítmicos.

## Validação

- `./mvnw -pl ia-core-llm-model test`: verde.
