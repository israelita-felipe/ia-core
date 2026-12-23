# Revisão ia-core-security-service

- Change: `ia-core-clean-code-javadoc-review` (T-041)
- Data: 2026-12-19
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Classes públicas sem Javadoc | 7 | 0 |
| Métodos públicos sem Javadoc | 78 | 0 |
| Métodos com mais de 30 linhas | 9 | 9 (exceção) |
| Números mágicos | 13 | 13 (exceção) |
| Imports wildcard | 1 | 0 |
| Imports não utilizados | 21 | 0 |
| Código comentado | 2 | 2 (informativo) |
| Catches genéricos | 11 | 6 (exceção/justificado) |
| **Total** | **142** | **30** |

## Correções aplicadas

- 21 imports não utilizados removidos (`Delete/SaveSecuredBaseService`, `CoreSecurityServiceConfiguration`, `LogOperationHandler`, portas de repositório, `UserCodeUnicoRN001`).
- `UserService`: wildcard `...model.user.*` substituído por imports explícitos.
- Javadoc de classe em `ContextProvider`, `AbstractContextProvider`, `ContextRegistry`, `LogOperationContextProvider`, `PrivilegeContextProvider`, `RoleContextProvider`, `UserContextProvider`.
- `AuditContext`: 32 acessores triviais removidos e gerados por Lombok (`@Getter`/`@Setter`); Javadoc nos métodos custom (`markLgpdProcessed`, `setUserDetails`).
- Regras LGPD: a classe aninhada `ValidationResult`, duplicada em 7 regras, foi extraída para `LgpdRuleValidationResult` documentado.
- Javadoc nos métodos públicos restantes (`JwtCoreManager`, `CoreAuthorizationManager`, `ContextRegistry`, `LgpdAccessService`, `LgpdTransferService`, `SubjectDataProvider`, `PrivilegeService`, `RoleService`, `UserService`).
- `AesGcmEncryptionService`: 5 catches genéricos estreitados para `GeneralSecurityException | IllegalArgumentException | BufferUnderflowException` e `IllegalArgumentException`.

## Exceções aceitas

- **Catches remanescentes**: `Save/DeleteSecuredBaseService` (acúmulo de erros relançado como `ServiceException`), `LogOperationService.log` (rethrow após log), `LgpdAccessService` (resiliência por provedor) e `RevocationPropagationService` (notificação futura a terceiros).
- **Métodos longos**: `AesGcmEncryptionService` (criptografia) e `LgpdAccessService` (montagem de dossiê) concentram fluxo sequencial coeso.
- **13 números mágicos**: constantes de criptografia/limites de domínio já contextuais; extrair não agrega.
- **2 linhas comentadas**: notas históricas sem código executável.

## Validação

- `./mvnw -pl ia-core-security-service test`: verde (inclui o teste de integração H2 da auditoria).
