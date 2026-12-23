# Revisão ia-core-security-service-model

- Change: `ia-core-clean-code-javadoc-review` (T-042)
- Data: 2026-12-20
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Classes públicas sem Javadoc | 1 | 0 |
| Métodos públicos sem Javadoc | 13 | 0 |
| Métodos com mais de 30 linhas | 2 | 2 (exceção) |
| Números mágicos | 30 | 30 (exceção) |
| Imports wildcard | 4 | 0 |
| Imports não utilizados | 5 | 0 |
| Código comentado | 6 | 6 (informativo) |
| Catches genéricos | 8 | 0 |
| **Total** | **69** | **38** |

## Correções aplicadas

- Imports explícitos em `LgpdAuditAccessDTO`, `LogOperationDTO`, `LogOperationDetailsDTO` e `UserDTO`; imports não usados removidos de `JwtManager` e `JwtUtil`.
- Javadoc de classe em `ContextDefinition` e nos métodos públicos restantes (`ContextDefinition`, `RoleDTO`, `UserDTO`, `UserRoleDTO`, `UserPasswordResetDTO`, `UserPrivilegeDTO`, `CryptUtils`).
- `JwtUtil`: 4 catches genéricos → `JwtException | IllegalArgumentException`.
- `CryptUtils`: 4 catches genéricos → `GeneralSecurityException | IllegalArgumentException`; `encryptGcm` passou a declarar `GeneralSecurityException` em vez de `Exception`.

## Exceções aceitas

- **30 números mágicos**: tamanhos de coluna/limites de criptografia e constantes de domínio já contextuais.
- **2 métodos longos**: derivados de manipulação criptográfica sequencial.
- **6 linhas comentadas**: anotações históricas sem código executável.

## Validação

- `./mvnw -pl ia-core-security-service-model test`: verde.
