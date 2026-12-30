# RN-JWT-007

## Visão Geral
O ciclo de vida JWT do login ao logout MUST ser consistente de ponta a ponta: login e refresh MUST persistir os registros de token em transação de escrita antes de entregar tokens ao cliente; a validação MUST consultar o registro persistido via `JwtTokenRecordRepositoryPort`/adapter e exigir assinatura válida, `status=ACTIVE`, `exp` persistido não expirado e `tipo` esperado (`ACCESS` para token de acesso, `REFRESH` para refresh token); token inválido/expirado MUST resultar em HTTP 401 com `x-service-error-invalid-token`; o refresh de access token MUST ser automático e transparente enquanto o refresh token for válido; e a expiração ou falha do refresh token MUST causar logout automático com limpeza completa do estado de autenticação.

## Referência
- **CDU**: UC-120 (Corrigir Fluxo de Login, Refresh e Logout JWT)
- **TC**: TC-JWT-001
- **Módulo**: ia-core-security-service-model, ia-core-security-service, ia-core-security-view, ia-core-view, ia-core-rest
- **Regra**: JWT-007

## Regra

### JWT-007 - Fluxo JWT de login, validação tipada, refresh transparente e logout automático limpo
- **Nome**: Consistência ponta a ponta do ciclo de vida JWT
- **Descrição**: `JwtAuthenticationService.login` e `JwtAuthenticationService.refreshToken` MUST executar em transação de escrita (`@TransactionalWrite`), garantindo que `JwtTokenRegistryService` persista os registros `ACCESS`/`REFRESH` via `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter` antes de retornar os tokens; falha de persistência MUST reverter a transação e impedir a entrega dos tokens. `JwtTokenValidationService` MUST validar o registro persistido com `status=ACTIVE`, `exp` não expirado e `tipo` igual ao esperado, incluindo revalidação de entradas positivas do cache; `JwtCoreManager.validateToken` MUST exigir `tipo=ACCESS` e `validateRefreshToken` MUST exigir `tipo=REFRESH`, rejeitando confusão de tipos (fail-closed). O REST MUST responder HTTP 401 com `x-service-error-invalid-token` para token inválido/expirado/revogado/sem registro, sem `x-error`/`x-service-error` genéricos; o `FeignErrorDecoder` MUST priorizar `x-service-error-invalid-token` e preservar a mensagem/conteúdo sem consumir o body de forma destrutiva. Os handlers Feign de refresh e de token expirado MUST estar ligados por configuração padrão do reactor, não interceptar `/refresh`/`/authenticate`/`/firstuser`, usar o refresh token real armazenado em `AuthenticationDetails` e limitar a renovação a uma retentativa com lock de concorrência. `TokenRefreshManager.startProactiveRefresh()` MUST ser iniciado após autenticação bem-sucedida e o timer MUST ser recriável/reagendável após logout. Quando o refresh falhar ou o refresh token expirar, `handleRefreshFailure` MUST chamar `AuthenticationDetails.clearAuthentication()` (limpando `SecurityContextHolder`, `HttpSession`, tokens e timer), notificar e redirecionar para `/login` quando houver UI, sem lançar exceção fora da thread da UI.
- **Severidade**: CRÍTICA
- **Referência CDU**: UC-120

## Critérios
- `JwtAuthenticationService.login` e `JwtAuthenticationService.refreshToken` usam `@TransactionalWrite`; `TokenIssuedEventListener` registra os tokens de forma síncrona na mesma transação de escrita; em falha de gravação nenhum token é retornado e nenhum registro parcial permanece
- Após login bem-sucedido existem registros `ACCESS` e `REFRESH` com `status=ACTIVE`, `jti`, `sub`, `iat`, `exp` e `tipo` persistidos; após refresh existe registro `ACCESS` novo e o refresh token recebido permanece válido
- `JwtTokenRegistryService` e o caminho de validação usam `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter`; não há consulta direta a `JwtTokenRecordRepository` no caminho de validação
- `JwtCoreManager.validateToken` aceita apenas token com assinatura válida, `jti` presente, registro `ACTIVE`, `exp` persistido não expirado e `tipo=ACCESS`; `validateRefreshToken` aceita apenas `tipo=REFRESH`; tipo divergente é rejeitado (fail-closed)
- O cache positivo de `JwtTokenValidationService` só é aceito após revalidar `status`, `exp` e `tipo` do registro; registro ausente, revogado ou expirado é rejeitado
- No REST, `InvalidTokenException` e `ExpiredJwtException` de token resultam em HTTP 401 com `x-service-error-invalid-token` e sem `x-error`/`x-service-error` de erro interno
- `FeignErrorDecoder` verifica `x-service-error-invalid-token` antes de `x-error`/`x-service-error` (especialmente em 401), produz erro reconhecido como token inválido/`ExpiredJwtException` e preserva o conteúdo do body sem `asInputStream()` destrutivo nem `body().toString()`
- Os handlers `RefreshTokenHandler` e `TokenExpiredHandler` são ligados por configuração padrão do reactor (sem exigir sobrescrita por aplicação), não interceptam `/refresh`, `/authenticate` ou `/firstuser`, usam o refresh token real e executam no máximo uma retentativa
- `TokenRefreshManager.startProactiveRefresh()` é chamado após login/autenticação e após refresh bem-sucedido; o threshold usa o `exp` real do JWT (padrão 5 minutos) e a verificação ocorre a cada 1 minuto; múltiplas requisições 401 concorrentes executam uma única renovação
- `TokenRefreshManager.handleRefreshFailure` limpa o estado via `AuthenticationDetails.clearAuthentication()` (SecurityContext, HttpSession quando disponível, tokens em memória e monitoramento), notifica e redireciona para `/login` quando há UI e não lança exceção fora da thread da UI
- Um novo login após logout reinicia o monitoramento em `TokenRefreshManager` sem `IllegalStateException` de `Timer` cancelado
- Testes unitários/integração dos módulos afetados e `./mvnw -q test` do reactor passam sem regressão

## Padrão de implementação
Implementar por camada (serviço → REST → Feign/view), usando as anotações personalizadas de transação (`@TransactionalWrite`/`@TransactionalReadOnly`) e preservando o trabalho JWT não commitado existente. Cobrir os cenários de `TC-JWT-001` com testes que demonstrem persistência real, rejeição por tipo/expiração, contrato 401/header, refresh proativo/reativo e logout automático limpo. Antes de qualquer edição Java, confirmar a aprovação humana explícita do blast radius `HARD` em `state.json`.

## Referências
- `docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md`
- `docs/test_cases/TC-JWT-001.md`
- `docs/use_cases/UC-102-emitir-token.md`
- `docs/use_cases/UC-056-login-view.md`
- `docs/use_cases/UC-057-logout-view.md`
- `docs/use_cases/UC-058-refresh-token-view.md`
- `docs/business-rules/RN-JWT-001.md`
- `docs/business-rules/RN-JWT-005.md`
- `docs/business-rules/RN-VIEW-SEC-002-refresh-jwt.md`
- `docs/business-rules/RN-VIEW-SEC-003-logout-limpo.md`
- `docs/business-rules/RN-VIEW-SEC-005-fallback-logout.md`
- OpenSpec change: `openspec/changes/fix-jwt-login-logout-flow/`
- Nível de confiança: 🟢 CONFIRMED (regras derivadas dos achados verificados no código em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service-model, ia-core-security-service, ia-core-security-view, ia-core-view, ia-core-rest, ia-core-harness |
| Linked OpenSpec change | fix-jwt-login-logout-flow |
