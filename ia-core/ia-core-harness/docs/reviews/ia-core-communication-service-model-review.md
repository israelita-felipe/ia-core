# Revisão ia-core-communication-service-model

- Change: `ia-core-clean-code-javadoc-review` (T-062)
- Data: 2026-12-20

## Métricas

| Métrica | Antes | Depois |
|---|---|---|
| Métodos públicos sem Javadoc | 7 | 0 |
| Imports wildcard | 1 | 0 |
| Imports não utilizados | 2 | 0 |
| Números mágicos | 11 | 11 (exceção) |
| **Total** | **21** | **11** |

## Correções

- `EnvioMensagemRequestDTO` sem wildcard Lombok; 2 imports mortos removidos.
- Javadoc em `values()` (3), `cloneObject`, fábricas de `EnvioMensagemResponseDTO` (`sucesso`, `parcial`, `comFalhas`).

## Exceção

- **11 números mágicos**: limites de `@Size`/`@Column`.

## Validação

- `./mvnw -pl ia-core-communication-service-model -am -DskipTests compile`: sucesso.
