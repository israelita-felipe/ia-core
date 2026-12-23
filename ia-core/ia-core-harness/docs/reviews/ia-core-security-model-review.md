# Revisão ia-core-security-model

- Change: `ia-core-clean-code-javadoc-review` (T-040)
- Data: 2026-12-19
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Classes públicas sem Javadoc | 6 | 0 |
| Métodos públicos sem Javadoc | 0 | 0 |
| Métodos com mais de 30 linhas | 1 | 0 |
| Números mágicos | 59 | 59 (exceção) |
| Imports wildcard | 18 | 0 |
| Imports não utilizados | 0 | 0 |
| **Total** | **84** | **59** |

## Correções aplicadas

- 9 entidades com `jakarta.persistence.*`/`lombok.*` trocados por imports explícitos (`Privilege`, `PrivilegeOperation`, `PrivilegeOperationContext`, `Role`, `RolePrivilege`, `User`, `UserPrivilege`, `JwtTokenRecord`, `LogOperation`).
- Javadoc de classe documentado/verificado nas entidades LGPD e JWT (`LgpdAuditAccess`, `LgpdConsent`, `LgpdForgettablePayload`, `LgpdSubjectKey`, `RevocationRecord`, `JwtTokenRecord`).
- `LogOperation.toString()` (45 linhas) reduzido para um helper `addIfPresent` + `String.join`.
- Analisador corrigido para não reportar falso positivo quando a declaração é precedida por anotação multi-linha.

## Exceções aceitas

- **59 números mágicos**: são `length` de `@Column` (255, 500, 100, 20, 2000, ...) e `@Index` declarativos de schema. Extrair constantes por coluna não agrega legibilidade; são metadados de mapeamento, não valores algorítmicos.

## Validação

- `./mvnw -pl ia-core-security-model test`: verde.
