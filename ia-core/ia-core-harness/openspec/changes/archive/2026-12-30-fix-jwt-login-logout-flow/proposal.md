# Proposal: Correção do fluxo de login, refresh e logout JWT

## Why

A verificação do fluxo JWT/autenticação em 2026-12-30, feita sobre o working tree atual sem alterar código-fonte Java, confirmou que o caminho de login, renovação e logout não atende de forma confiável aos requisitos de sessão:

- **Login gera, mas não garante persistir os tokens.** `JwtAuthenticationService.login` está anotado com `@TransactionalReadOnly` e chama `generateToken`, que gera access e refresh tokens e publica `TokenIssuedEvent` para cada um. No working tree atual, `TokenIssuedEventListener.handle` está como `@EventListener` síncrono e chama `JwtTokenRegistry.register`, que usa `@Transactional`. Ao participar de uma transação read-only, o flush pode ser suprimido (Hibernate `FlushMode.MANUAL`), de modo que os registros `ACCESS` e `REFRESH` podem não ser persistidos; a validação fail-closed rejeita então o token recém-emitido.
- **Validação ignora o port/adapter e não diferencia o tipo do token.** `JwtTokenValidationService.isValid` consulta o cache Caffeine e, em miss, `JwtTokenRegistry.findByJti`; verifica `status == ACTIVE` e `exp` persistido. Porém `JwtTokenRegistryService` injeta `JwtTokenRecordRepository` diretamente, sem passar por `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter`. Além disso, `JwtCoreManager.validateRefreshToken` apenas delega a `validateToken` sem exigir o tipo `REFRESH`; um access token válido é aceito em `/refresh` e um refresh token pode ser aceito como token de acesso no filtro REST.
- **Erro de token expirado/inválido no REST vira 500.** `CoreJwtAuthenticationFilter` lança `InvalidTokenException` quando `validateToken` retorna `false`, mas `OncePerRequestAuthenticationFilter` só trata `UserNotFountException` e `ExpiredJwtException`; o catch genérico devolve HTTP 500 com `x-error: INTERNAL_ERROR` em vez de 401 com `x-service-error-invalid-token`. O `FeignErrorDecoder` ainda dá precedência a `x-service-error`/`x-error` sobre `x-service-error-invalid-token`, impedindo que o refresh automático reconheça o token expirado/inválido. O decoder também consome o body via `asInputStream()` apenas para log e usa `response.body().toString()` na mensagem padrão.
- **Refresh proativo nunca é iniciado.** `TokenRefreshManager.startProactiveRefresh()` não é chamado em nenhum código de produção (apenas em testes). O `Timer` do `TokenRefreshManager` é um singleton de campo final; após `stopProactiveRefresh()` executar `refreshTimer.cancel()`, um novo login não consegue reagendar o monitoramento no mesmo `Timer` (`IllegalStateException`).
- **Handlers Feign de refresh/logout não são ligados por padrão.** `FeignConfig` retorna `null` em `refreshTokenHandlerProvider()` e `tokenExpiredHandlerProvider()`, e não há subclasse de `FeignConfig` no repositório que os forneça. O `RefreshTokenFeignInvocationHandler` monta `new AuthenticationRequest("")` e pode reentrar no próprio handler ao chamar `/refresh`.
- **Logout automático não limpa a sessão.** `SecurityTokenExpiredHandler` chama `TokenRefreshManager.handleRefreshFailure`, que apenas para o timer, limpa tokens em memória e redireciona para `"login"`; não chama `AuthenticationDetails.clearAuthentication()`, deixando `SecurityContext`/`HttpSession` autenticados. O `JwtRefreshRequestInterceptor` também promete no Javadoc detectar 401, mas o código apenas adiciona o header `Authorization`.

O resultado é que a promessa do fluxo — refresh automático e transparente enquanto o refresh token estiver válido e logout automático quando o access/refresh token expirar — não é cumprida de ponta a ponta. A correção é necessária para evitar sessões zumbis, negar acesso legítimo logo após o login e aceitar tokens do tipo errado.

## What Changes

- **Persistência de tokens no login e no refresh (`ia-core-security-service`):**
  - `JwtAuthenticationService.login` e `JwtAuthenticationService.refreshToken` passam a executar em transação de escrita (`@TransactionalWrite`), garantindo que `JwtTokenRegistry.register` persista os registros `ACCESS` e `REFRESH` (status `ACTIVE`, `jti`, `sub`, `tipo`, `iat`, `exp`) antes de retornar os tokens ao cliente.
  - `TokenIssuedEventListener` executará de forma síncrona dentro da transação de escrita (mantendo `@EventListener`), de modo que falha de gravação reverta a operação e nenhum token seja entregue; o `TokenIssuedEvent` permanece como gatilho interno do registro.
  - Em `refreshToken`, a validação do refresh token, a geração do novo access token e o registro do novo access token ocorrem na mesma transação de escrita; o refresh token original é mantido na resposta.
- **Validação tipada e via port/adapter (`ia-core-security-service`):**
  - `JwtTokenRegistryService` (e o caminho de validação) passa a depender de `JwtTokenRecordRepositoryPort`; `JwtTokenRecordRepositoryAdapter` já existe e será efetivamente usado no caminho de leitura/gravação.
  - A validação exige: assinatura válida, `jti` presente, registro persistido `ACTIVE`, `exp` persistido não expirado e `tipo` igual ao esperado (`ACCESS` para `validateToken`; `REFRESH` para `validateRefreshToken`). Tokens sem registro ou com tipo divergente são rejeitados (fail-closed).
  - O cache positivo só é aceito se o registro em cache continuar `ACTIVE`, não expirado e do tipo esperado.
- **Propagação correta de 401 e erro Feign (`ia-core-rest` / `ia-core-view`):**
  - `OncePerRequestAuthenticationFilter` trata `InvalidTokenException` (e `ExpiredJwtException`) antes do catch genérico, retornando HTTP 401 com `x-service-error-invalid-token` e sem `x-error`/`x-service-error: INTERNAL_ERROR`.
  - `FeignErrorDecoder` prioriza `x-service-error-invalid-token` (especialmente em 401) sobre `x-error`/`x-service-error`, preserva a leitura do body quando necessário e produz `ExpiredJwtException`/erro reconhecido como token inválido para acionar o refresh.
- **Refresh automático e transparente na view (`ia-core-security-view` / `ia-core-view`):**
  - `TokenRefreshManager.startProactiveRefresh()` é iniciado após login/primeiro usuário/refresh bem-sucedido; o `Timer` passa a ser recriado/reagendado com segurança a cada início, permitindo novo login após logout.
  - O refresh proativo (threshold baseado no `exp` real, padrão 5 min, verificação a cada 1 min) e o reativo (após 401) usam o refresh token real armazenado em `AuthenticationDetails`, com lock de concorrência e retentativa única da requisição original.
  - A chamada de `/refresh` não é interceptada pelo próprio handler de refresh (sem reentrância/recursão), e o `JwtRefreshRequestInterceptor` mantém apenas a adição do `Authorization` ou é alinhado ao mecanismo reativo real.
  - Os handlers `RefreshTokenHandler` e `TokenExpiredHandler` são efetivamente ligados ao Feign por configuração padrão no reactor (subclasse/bean de `FeignConfig` ou configuração equivalente), sem exigir que cada aplicação consumidora sobrescreva os métodos.
- **Logout automático e limpo (`ia-core-security-view`):**
  - `TokenRefreshManager.handleRefreshFailure` (acionado por `SecurityTokenExpiredHandler` e pelo handler Feign de token expirado) executa `AuthenticationDetails.clearAuthentication()` via `ObjectProvider`, limpando `SecurityContextHolder`, invalidando `HttpSession`, removendo os tokens e parando o monitoramento, antes de notificar e redirecionar para `/login`; sem UI, a limpeza de estado ocorre mesmo assim.
  - Após logout, um novo login reinicia o monitoramento sem `IllegalStateException`.
- **Testes e evidências:** cobrir login/refresh com persistência real, validação via port/adapter com tipo e `exp`, 401 + header, decoder Feign, refresh proativo/reativo transparente, logout automático limpo, reinício do timer e conflito de tipo; executar suítes dos módulos afetados e `./mvnw -q test`.
- **Fora de escopo:** alterar contratos de rotação/revogação/consulta de tokens, criar novas tabelas/colunas, trocar a biblioteca JWT ou reescrever o fluxo de login visual. O worktree atual tem arquivos JWT modificados/não rastreados de trabalho anterior; eles serão preservados e coordenados, não revertidos.

## Capabilities

### New Capabilities
- `jwt-login-logout-flow`: ciclo de vida JWT de login, validação tipada via port/adapter, propagação de erro de token inválido, refresh automático/transparente e logout automático limpo.

### Modified Capabilities
- `jwt-token-registry`: reforça que o registro `ACCESS`/`REFRESH` ocorre em transação de escrita antes da entrega e que o login/refresh não retornam tokens se a persistência falhar.
- `jwt-token-validation`: validação consulta o port/adapter, aceita apenas registro `ACTIVE` não expirado e do tipo esperado (`ACCESS`/`REFRESH`), rejeitando confusão de tipos.
- `jwt-token-revocation` e `jwt-token-rotation`: permanecem com o comportamento atual; apenas compartilham o registry via port e a validação tipada (sem alteração de contrato).

Rastreabilidade canônica: `docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md`, `docs/business-rules/RN-JWT-007.md`, `docs/test_cases/TC-JWT-001.md`; relacionados `UC-102`, `UC-056`, `UC-057`, `UC-058`, `UC-106`, `RN-JWT-001`, `RN-JWT-005`, `RN-VIEW-SEC-002`, `RN-VIEW-SEC-003`, `RN-VIEW-SEC-005`.

## Achados consolidados

| Requisito | Situação antes da change | Evidência principal |
|-----------|--------------------------|---------------------|
| Gera token no login | Implementado, com risco de não persistir o registro | `JwtAuthenticationService.login` (`@TransactionalReadOnly`) + `TokenIssuedEventListener` (`@EventListener`) + `JwtTokenRegistryService.register` (`@Transactional`) |
| Persiste access e refresh no login | Incompleto/arriscado | transação read-only do login pode suprimir flush de escrita |
| Valida expiração persistida | Implementado parcialmente | `JwtTokenValidationService.isValid` verifica `status` e `exp`, mas via repositório direto |
| Consulta via port/adapter | Ausente no caminho de validação | `JwtTokenRegistryService` injeta `JwtTokenRecordRepository`; port/adapter existem sem uso efetivo |
| Valida tipo `ACCESS`/`REFRESH` | Ausente | `JwtCoreManager.validateRefreshToken` delega a `validateToken`; registro tem `tipo` sem checagem |
| Erro de token expirado/inválido no REST | Quebrado | `InvalidTokenException` cai no catch genérico e retorna 500 + `x-error: INTERNAL_ERROR` |
| Decoder Feign reconhece token inválido | Quebrado por precedência | `FeignErrorDecoder` verifica `x-service-error`/`x-error` antes de `x-service-error-invalid-token` |
| Refresh proativo | Não iniciado | `startProactiveRefresh()` sem chamada em produção |
| Refresh reativo | Parcial e frágil | handlers dependem de `FeignConfig` sem providers; request `AuthenticationRequest("")`; risco de reentrância |
| Logout ao expirar token | Incompleto | `handleRefreshFailure` não chama `clearAuthentication()`; `Timer` cancelado não é reutilizável |

## Impact

- **Código afetado (previsão):** `ia-core-security-service` (`JwtAuthenticationService`, `JwtTokenRegistryService`, `JwtTokenValidationService`, `JwtCoreManager`, `TokenIssuedEventListener`), `ia-core-security-view` (`TokenRefreshManager`, `AuthenticationDetails`, `SecurityTokenExpiredHandler`, `SecurityRefreshTokenHandler`, `JwtRefreshRequestInterceptor`, configuração de handlers Feign), `ia-core-view` (`FeignConfig`/`FeignErrorDecoder`, handlers Feign), `ia-core-rest` (`CoreJwtAuthenticationFilter`/`OncePerRequestAuthenticationFilter`), além de testes dos módulos e `ia-core-security-service-model` se necessário para claims/expiração.
- **APIs REST:** sem novas rotas; o endpoint `/refresh` mantém o contrato atual, mas passa a rejeitar access token no corpo e a devolver 401 com `x-service-error-invalid-token` quando o token estiver expirado/inválido/revogado/sem registro.
- **Banco/schema:** nenhuma nova migração prevista; a tabela `JWT_TOKEN_RECORD` e colunas existentes (`jti`, `tipo`, `exp`, `status`, etc.) são suficientes.
- **Dependências/build:** nenhuma nova dependência; compilação/testes dos 5 módulos afetados e do reactor.
- **Harness:** novos artefatos AIUP `UC-120`, `RN-JWT-007`, `TC-JWT-001`, change OpenSpec, spec delta `jwt-login-logout-flow` e registro em `state.json`.
- **Riscos:** alteração de transação no login/refresh (timeout/rollback); cache de validação com tipo; impacto em aplicações consumidoras que não configuravam handlers Feign; limpeza de `SecurityContext` fora da thread da UI; sobreposição com `standardize-transaction-annotations`, `reduce-boilerplate-with-lombok` e arquivos JWT já modificados no working tree.
- **Mitigação:** implementar por camada (serviço → REST/Feign → view), com testes de integração para persistência e 401, preservar o worktree existente e coordenar as changes ativas; sem edição Java enquanto o blast radius `HARD` não tiver aprovação humana explícita.
- **Blast radius esperado:** `HARD` (JWT/autenticação/`SecurityContext`/`clearAuthentication`/`refreshAccessToken`/`ADRs`/`state.json`), com aprovação humana pendente em `state.json.change_tracking.fix-jwt-login-logout-flow.blast_radius_gates.approval`.
