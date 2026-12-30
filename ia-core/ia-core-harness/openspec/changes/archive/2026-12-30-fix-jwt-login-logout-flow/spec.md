# Spec: Correção do fluxo de login, refresh e logout JWT

## Resumo Executivo

Corrige o fluxo JWT de ponta a ponta no reactor `ia-core`: persistência transacional dos registros de token no login e no refresh, validação tipada via `JwtTokenRecordRepositoryPort`/adapter com expiração persistida, propagação de HTTP 401 com `x-service-error-invalid-token` reconhecida pelo Feign, refresh automático e transparente enquanto o refresh token for válido e logout automático limpo quando o token ou refresh token expirar ou a renovação falhar.

## Escopo

### Incluído
- `JwtAuthenticationService.login` e `refreshToken` em transação de escrita com registro síncrono dos tokens `ACCESS`/`REFRESH`
- `JwtTokenRegistryService` e `JwtTokenValidationService` usando `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter`
- Validação de `status=ACTIVE`, `exp` persistido não expirado e tipo esperado (`ACCESS`/`REFRESH`) em `JwtCoreManager`, incluindo revalidação do cache positivo
- Captura de `InvalidTokenException`/`ExpiredJwtException` no filtro REST retornando HTTP 401 + `x-service-error-invalid-token`
- `FeignErrorDecoder` priorizando `x-service-error-invalid-token` e preservando o body
- Configuração padrão dos handlers Feign de refresh e token expirado, sem reentrância em `/refresh`, usando o refresh token real e retentativa única
- Início do refresh proativo após autenticação, threshold baseado no `exp` real, timer recriável após logout e lock de concorrência
- Logout automático limpo em `TokenRefreshManager.handleRefreshFailure` via `AuthenticationDetails.clearAuthentication()`, com notificação/redirecionamento quando há UI
- Testes unitários e de integração dos módulos afetados e do reactor

### Não incluído
- Novas rotas REST, DTOs, tabelas/colunas ou migrações Flyway
- Troca de bibliotecas (JJWT, Caffeine, Vaadin, Feign) ou novas dependências
- Reescrita da tela de login ou do logout manual
- Alteração de contratos de revogação/rotação/consulta de tokens
- Arquivamento da change ou edição Java antes da aprovação humana explícita do blast radius `HARD`

## Rastreabilidade
- UC: `docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md`
- RN: `docs/business-rules/RN-JWT-007.md`
- TC: `docs/test_cases/TC-JWT-001.md`
- Spec delta: `openspec/changes/fix-jwt-login-logout-flow/specs/jwt-login-logout-flow/spec.md`
