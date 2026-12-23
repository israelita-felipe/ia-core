# Revisão ia-core-service-model

- Change: `ia-core-clean-code-javadoc-review` (T-021)
- Data: 2026-12-19
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Arquivos analisados | 36 | 36 |
| Classes públicas sem Javadoc | 0 | 0 |
| Métodos públicos sem Javadoc | 11 | 0 |
| Métodos com mais de 30 linhas | 2 | 2 (exceção/falso positivo) |
| Números mágicos | 1 | 1 (falso positivo) |
| Imports wildcard | 6 | 0 |
| Imports não utilizados | 0 | 0 |
| Código comentado | 0 | 0 |
| Catches genéricos | 20 | 0 |
| **Total** | **41** | **4** |

## Correções aplicadas

- Imports explícitos em `SearchRequestDTO`, `ValidationResult`, `JsonUtil`, `EnumModule` e `LocalDateTimeModule` (sem wildcard).
- Javadoc em `AttachmentDTO` (setters e `values()`), `AbstractBaseEntityDTO.CAMPOS.values()` e `ServiceException` (`add`, `add`, `getErrors`, `hasErros`).
- Catches específicos:
  - `ServiceException`: `Throwable` → `IllegalStateException | IllegalArgumentException` no `initCause` defensivo.
  - `EnumModule`: `Exception` → `ClassNotFoundException | IllegalArgumentException`.
  - `LocalDateTimeModule`: `Exception` → `DateTimeParseException` (fallback de formato ISO).
  - `JsonUtil`: adaptadores de data → `DateTimeParseException | UnsupportedOperationException`; serialização → `JsonIOException | JsonSyntaxException | IllegalArgumentException`; fallbacks defensivos → `ClassCastException | IllegalArgumentException | NullPointerException`.
  - `OperatorDTO`: reflexão → `ReflectiveOperationException | SecurityException | NullPointerException` (8 ocorrências).
- `SearchRequestDTO`: número mágico `100` extraído para `DEFAULT_PAGE_SIZE`.

## Exceções aceitas

- **`OperatorDTO.build` (36 linhas)**: estratégia por enum com reflexão; dividir exigiria um helper comum aos 8 operadores, com risco de mudança de comportamento.
- **`ValidationError` (record)**: falso positivo do contador de linhas (declaração de record).
- **`DEFAULT_PAGE_SIZE = 100`**: falso positivo — é a constante nomeada que substitui o número mágico.
- **`CoreDTOUnitTest`**: utilitário de teste; método longo aceito.

## Validação

- `./mvnw -pl ia-core-service-model test`: verde.
