# Revisão ia-core-llm-service-model

- Change: `ia-core-clean-code-javadoc-review` (T-052)
- Data: 2026-12-20
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Métodos públicos sem Javadoc | 20 | 0 |
| Imports wildcard | 1 | 0 |
| Imports não utilizados | 12 | 0 |
| Números mágicos | 67 | 67 (exceção) |
| **Total** | **100** | **67** |

## Correções aplicadas

- 12 imports não utilizados removidos (`NotNull`, `HashSet`, `Map`, `ArrayList`, `Collections`).
- `PromptDTO`: `lombok.*` substituído por imports explícitos.
- Javadoc em 20 métodos (`values()` dos `CAMPOS`, `getSearchRequest`, `propertyFilters`).

## Exceções aceitas

- **67 números mágicos**: todos são limites de `@Size`/`@Column` declarativos de validação e schema (100, 200, 500, 1000, 2000, 50000...). São metadados de contrato, não valores algorítmicos.

## Validação

- `./mvnw -pl ia-core-llm-service-model test`: verde.
