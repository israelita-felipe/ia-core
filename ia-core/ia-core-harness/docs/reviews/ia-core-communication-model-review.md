# Revisão ia-core-communication-model

- Change: `ia-core-clean-code-javadoc-review` (T-060)
- Data: 2026-12-20

## Métricas

| Métrica | Antes | Depois |
|---|---|---|
| Imports wildcard | 4 | 0 |
| Números mágicos | 10 | 10 (exceção) |
| **Total** | **14** | **10** |

## Correções

- 4 entidades com `jakarta.persistence.*` substituído por imports explícitos (`ContatoMensagem`, `GrupoContato`, `Mensagem`, `ModeloMensagem`).

## Exceção

- **10 números mágicos**: `length` de `@Column` declarativos de schema.

## Validação

- `./mvnw -pl ia-core-communication-model -am -DskipTests compile`: sucesso.
