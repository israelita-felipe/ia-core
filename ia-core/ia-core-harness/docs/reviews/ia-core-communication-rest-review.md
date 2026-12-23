# Revisão ia-core-communication-rest

- Change: `ia-core-clean-code-javadoc-review` (T-063)
- Data: 2026-12-20

## Métricas

| Métrica | Antes | Depois |
|---|---|---|
| Imports wildcard | 2 | 0 |
| Imports não utilizados | 4 | 0 |
| Catches genéricos | 1 | 1 (exceção) |
| **Total** | **7** | **1** |

## Correções

- `org.springframework.web.bind.annotation.*` substituído por imports explícitos em `MensagemController` e `ModeloMensagemController` (com `@Valid` corrigido para `jakarta.validation.Valid`).
- 4 imports mortos removidos (`Resilient`, `ResilienceProfile`).

## Exceção

- **1 catch genérico** em `MensagemController`: converte falhas do serviço em resposta de erro.

## Validação

- `./mvnw -pl ia-core-communication-rest -am -DskipTests compile`: sucesso.
