# Design

## Context

Auditoria read-only de 2026-12-30 do fluxo JWT/autenticação no reactor `ia-core`:

- **Emissão e registro:** `JwtAuthenticationService` (interface com métodos `default`) declara `login` com `@TransactionalReadOnly`; `generateToken` gera access token via `JwtCoreManager.generateToken` e refresh token via `JwtCoreManager.generateRefreshToken`. Cada geração publica um `TokenIssuedEvent` com `TokenType` (`ACCESS`/`REFRESH`), `jti`, `sub`, `iat` e `exp`. No working tree atual, `TokenIssuedEventListener.handle` é `@EventListener` síncrono e chama `JwtTokenRegistry.register`, anotado com `@Transactional` (REQUIRED). `JwtTokenRegistryService` injeta `JwtTokenRecordRepository` diretamente.
- **Validação:** `JwtCoreManager.validateToken` valida assinatura/expiração via `JwtUtil.validateSignature`, extrai `jti` (falha se ausente) e chama `JwtTokenValidationService.isValid(jti)`. O serviço usa cache Caffeine `jwtTokenRecordCache`; em miss consulta `JwtTokenRegistry.findByJti(jti)` e verifica `record.getStatus() == ACTIVE` e `exp` não anterior a `Instant.now()`. `validateRefreshToken` apenas delega a `validateToken`. O registro (`JwtTokenRecord`) possui o campo `tipo` (`ACCESS`/`REFRESH`).
- **Port/adapter:** `JwtTokenRecordRepositoryPort` expõe `findByJti` e herda `RepositoryPort`; `JwtTokenRecordRepositoryAdapter` adapta o `JwtTokenRecordRepository` Spring Data. Nenhum dos dois é usado por `JwtTokenRegistryService`/validação.
- **REST:** `CoreJwtAuthenticationFilter.getAuthentication` chama `validateToken` e lança `InvalidTokenException` quando falso. `OncePerRequestAuthenticationFilter.doFilterInternal` tem catches específicos para `UserNotFountException` e `ExpiredJwtException` (ambos retornam 401 + `x-service-error-invalid-token`), mas `InvalidTokenException` extends `SecurityException` e cai no catch genérico, que retorna 500 + `x-error: INTERNAL_ERROR`.
- **Feign (view):** `FeignErrorDecoder` verifica `x-service-error`/`x-error` primeiro e devolve `ServiceException`; só retorna `ExpiredJwtException` quando `x-service-error-invalid-token` está presente e os headers anteriores não estão. Também abre `response.body().asInputStream()` para log e usa `response.body().toString()` na mensagem padrão. `FeignConfig` retorna `null` em `refreshTokenHandlerProvider()`/`tokenExpiredHandlerProvider()` e não há subclasse no repositório. `RefreshTokenFeignInvocationHandler` captura `ExpiredJwtException`/mensagem com `"invalid token"`, cria `new AuthenticationRequest("")` e retenta uma vez; `RefreshTokenFeignInvocationHandlerFactory`/`ExpiredTokenFeignInvocationHandlerFactory` só são instaladas se os providers existirem. `JwtRefreshRequestInterceptor` apenas adiciona `Authorization: Bearer <access>`.
- **View/sessão:** `TokenRefreshManager` é singleton, tem `Timer` final criado no construtor, `startProactiveRefresh()` sem chamadas em produção, `shouldRefreshToken()` baseado em `JwtUtil.extractExpiration`, `refreshAccessTokenWithLock()` com `ReentrantLock`, e `handleRefreshFailure(UI, mensagem)` que para o timer (`refreshTimer.cancel()`), limpa `accessTokenExpirationMillis`, notifica e redireciona para `login`, sem chamar `AuthenticationDetails.clearAuthentication()`. `SecurityTokenExpiredHandler` chama `handleRefreshFailure`. `AuthenticationDetails.clearAuthentication()` limpa `SecurityContextHolder`, invalida `HttpSession`, zera `authentication`, remove `CURRENT` e chama `tokenRefreshManager.clearTokens()`. `AuthenticationDetails.setAuthentication()` é quem atualiza tokens/contexto/sessão após login e refresh.
- **State/worktree:** já existem modificações locais em `TokenIssuedEventListener.java` (`@TransactionalEventListener` → `@EventListener`), `CoreSecurityServiceConfiguration.java`, `JwtTokenRotationService.java` e teste correspondente, além de arquivos/diretórios JWT não rastreados de trabalho anterior. Nenhum Java será alterado antes da aprovação humana do blast radius `HARD`.

## Goals / Non-Goals

**Goals:**
- Garantir que o login e o refresh gerem e persistam os registros de token (`ACCESS`/`REFRESH`, `ACTIVE`, `jti`, `sub`, `iat`, `exp`) em transação de escrita antes de retornar ao cliente.
- Garantir que a validação de access e refresh tokens use o `JwtTokenRecordRepositoryPort`/adapter, verifique `exp` persistido, `status` e o tipo esperado, rejeitando confusão de tipos.
- Garantir que token expirado/inválido/revogado/sem registro resulte em 401 com `x-service-error-invalid-token` no REST e seja reconhecido pelo decoder/cliente Feign sem virar erro genérico 500.
- Garantir refresh automático e transparente: proativo após login e reativo após 401, enquanto o refresh token estiver válido, com lock, retry único e sem reentrância.
- Garantir logout automático limpo quando o refresh token expirar/for inválido ou a renovação falhar: limpar `SecurityContext`, `HttpSession`, `AuthenticationDetails` e monitoramento, notificar e redirecionar para `/login`, permitindo novo login no mesmo processo.
- Cobrir o comportamento com testes unitários e de integração e manter o build do reactor verde.

**Non-Goals:**
- Alterar rotas, DTOs ou contratos externos de `/authenticate`, `/refresh`, revogação/rotação/consulta de tokens.
- Criar novas tabelas/colunas/migrações Flyway (schema atual já tem `tipo`, `exp`, `status` em `JWT_TOKEN_RECORD`).
- Trocar JJWT/Caffeine/Vaadin/Feign ou adicionar dependências.
- Reimplementar a tela de login (`LoginView`) ou o layout de logout manual (`SecurityUtils`).
- Alterar RN-JWT-001/005 ou RN-VIEW-SEC-* existentes; a decisão sobre a semântica de publicação de `TokenIssuedEvent` fica registrada neste design e pode ser refletida em documentação futura.
- Reverter ou descartar o trabalho JWT não commitado já presente no worktree.
- Implementar antes da aprovação humana explícita do blast radius `HARD`.

## Decisões

1. **Transação de escrita no login e no refresh.**
   - `JwtAuthenticationService.login` (atualmente `@TransactionalReadOnly`) e `JwtAuthenticationService.refreshToken` (atualmente sem anotação) passam a ser `@TransactionalWrite`.
   - `TokenIssuedEventListener.handle` permanece síncrono (`@EventListener`) e executa `registry.register(...)` dentro da transação de escrita do login/refresh. Assim, os dois `JwtTokenRecord` (um `ACCESS` e um `REFRESH`) são incluídos na mesma unidade transacional da resposta; falha de persistência lança exceção, reverte a transação e nenhum token é retornado.
   - *Rationale:* `login` lê o usuário e grava registros de token; não é uma operação read-only. O uso de `@TransactionalWrite` evita `FlushMode.MANUAL` de transação read-only e alinha a operação ao ADR-207/padrão de anotações personalizadas.
   - *Trade-off:* a transação de login/refresh passa a ter `timeout = 30` (padrão de `@TransactionalWrite`) e mantém o registro na mesma transação; a gravação é pequena (dois inserts), sem impacto esperado.
   - *Nota de alinhamento:* `RN-JWT-001` menciona publicação de `TokenIssuedEvent` após commit; na implementação atual o evento é o gatilho síncrono do registro (publicado dentro de `generateToken`, antes do retorno). A decisão deste change garante que o registro esteja persistido antes da entrega; se for necessário notificar consumidores externos após commit, isso deve usar outro evento/listener pós-commit em mudança futura, sem alterar o registro obrigatório.
2. **Registro síncrono como parte da emissão; `refreshToken` mantém o refresh original.**
   - `generateToken`/`generateRefreshToken` continuam gerando `jti` e publicando `TokenIssuedEvent`; o listener registra `ACCESS`/`REFRESH` com o `tipo` do evento. `refreshToken` valida o refresh token (tipo `REFRESH`), carrega o usuário, gera novo access token (novo `jti`, tipo `ACCESS`) e o registra na mesma transação, devolvendo o refresh token recebido.
   - *Rationale:* evita reintroduzir consultas ou fluxos paralelos de registro; mantém o contrato de resposta atual.
3. **Validação via `JwtTokenRecordRepositoryPort` com tipo e expiração persistida.**
   - `JwtTokenRegistryService` passa a receber `JwtTokenRecordRepositoryPort` (em vez de `JwtTokenRecordRepository`), e `JwtTokenRecordRepositoryAdapter` já existente passa a ser o adaptador usado também pela validação/registro.
   - `JwtTokenValidationService` recebe o tipo esperado (ou expõe métodos `isValidAccess(jti)`/`isValidRefresh(jti)`/`isValid(jti, tipoEsperado)`), valida `status == ACTIVE`, `exp` persistido não expirado e `tipo` normalizado (`ACCESS`/`REFRESH`) igual ao esperado. Não armazena em cache resultado positivo que não satisfaça tipo/expiração; cada leitura do cache revalida status/exp/tipo.
   - `JwtCoreManager.validateToken` exige `ACCESS`; `validateRefreshToken` exige `REFRESH`. Tokens sem `jti`, sem registro, revogados, expirados, com assinatura inválida ou tipo divergente retornam `false` (fail-closed). `CoreJwtAuthenticationFilter` continua rejeitando com `InvalidTokenException`; o endpoint `/refresh` rejeita access token no corpo via `validateRefreshToken`.
   - *Rationale:* atende ao requisito de consultar a expiração persistida via repository/port/adapter e elimina a aceitação cruzada de tokens.
   - *Alternativa descartada:* manter injeção direta de `JwtTokenRecordRepository` e apenas adicionar checagem de tipo; viola o padrão port/adapter e não atende ao requisito.
4. **Contrato de erro REST → Feign.**
   - `OncePerRequestAuthenticationFilter` adiciona catch para `InvalidTokenException` (e mantém `ExpiredJwtException`/`UserNotFountException`) antes do catch genérico, respondendo `401` com apenas o header `x-service-error-invalid-token` (sem `x-error`/`x-service-error`).
   - `FeignErrorDecoder` verifica `x-service-error-invalid-token` antes de `x-service-error`/`x-error` (especialmente para status 401), devolve `ExpiredJwtException` com mensagem que contenha `"invalid token"`/dados do header e não perde a resposta ao ler o body para log (ler uma única vez ou usar `response.body()` de forma segura; na mensagem padrão, usar o conteúdo lido, não `body().toString()`).
   - *Rationale:* o contrato REST atual já define `x-service-error-invalid-token` para 401; a precedência atual mascara esse header e o erro 500 quebra o refresh reativo. Corrigir os dois lados garante que a view detecte expiração/invalidez e tente refresh.
5. **Handlers Feign ligados por padrão e refresh sem reentrância.**
   - Fornecer configuração padrão no reactor (por exemplo, `SecurityFeignConfig extends FeignConfig` em `ia-core-security-view`, ou bean equivalente registrado para os clientes) que injete `ObjectProvider<RefreshTokenHandler>`/`ObjectProvider<TokenExpiredHandler>` e sobrescreva `refreshTokenHandlerProvider()`/`tokenExpiredHandlerProvider()`; `SecurityRefreshTokenHandler` e `SecurityTokenExpiredHandler` já são `@Component`. A configuração deve ser utilizada pelos clientes Feign que trafegam tokens (incluindo `AuthenticationBaseClient` e clientes de recursos).
   - Ordem dos handlers: `ExpiredTokenFeignInvocationHandler` externo delega ao `RefreshTokenFeignInvocationHandler`; o refresh acontece primeiro e, se falhar, a exceção sobe e o handler externo aciona o logout limpo.
   - `RefreshTokenFeignInvocationHandler` deve evitar interceptar a própria chamada de `/refresh` (e/ou a invocação de `AuthenticationBaseClient.refreshToken`), evitar `new AuthenticationRequest("")` usando o refresh token real de `AuthenticationDetails` (ou encapsular a chamada em cliente/configuração sem o handler), e limitar a uma retentativa.
   - `SecurityRefreshTokenHandler.refreshAccessToken(request)` usa o refresh token do request quando presente e, em ausência, o refresh token armazenado; `AuthenticationDetails.refreshAccessToken()` continua enviando o refresh token real.
   - *Rationale:* sem providers os handlers não existem; sem guarda de reentrância o `/refresh` pode chamar a si mesmo; request vazio é frágil e pode causar `RefreshToken não informado`.
   - *Alternativa descartada:* exigir que cada aplicação sobrescreva `FeignConfig`; mantém o produto quebrado por default e não é testável no reactor.
6. **Início do refresh proativo e ciclo de vida do timer.**
   - `TokenRefreshManager.startProactiveRefresh()` é chamado após autenticação bem-sucedida (login/primeiro usuário) e após refresh, em `AuthenticationDetails.setAuthentication(...)` ou no fluxo equivalente da view, de forma idempotente (não criar múltiplos timers/tarefas para a mesma sessão).
   - `TokenRefreshManager` deixa de manter um `Timer` permanente cancelável sem retorno: cria um novo `Timer` (`new Timer("TokenRefreshTimer", true)`) a cada início ou usa agendador recreável/equivalente; `stopProactiveRefresh()` cancela e limpa a referência, permitindo novo agendamento em login posterior sem `IllegalStateException`.
   - *Rationale:* o timer atual nunca é iniciado em produção e, se iniciado e parado no logout, fica inutilizável; a sessão deixa de renovar proativamente.
   - *Trade-off:* recriar `Timer` a cada login é simples e seguro para o volume de sessões; deve ser idempotente para não duplicar tarefas no mesmo login.
7. **Logout automático limpo.**
   - `TokenRefreshManager.handleRefreshFailure(UI, String)` chama `AuthenticationDetails.clearAuthentication()` via `ObjectProvider<AuthenticationDetails>` (resolvido antes/depois de parar o timer, tratando ausência de bean/UI fora da thread Vaadin sem lançar exceção), garantindo limpeza de `SecurityContextHolder`, invalidação da `HttpSession` quando houver request atual, remoção de tokens e parada do monitoramento; em seguida exibe notificação e redireciona para `login` (ou apenas limpa/loga quando UI nula).
   - `SecurityTokenExpiredHandler` continua delegando para `handleRefreshFailure`; `ExpiredTokenFeignInvocationHandler` aciona `TokenExpiredHandler` quando o refresh falha/está expirado; `AuthenticationDetails.clearAuthentication()` permanece a fonte única de limpeza e `SecurityUtils.logout` continua usando-a no logout manual.
   - *Rationale:* hoje o fallback apenas redireciona e para o timer, deixando `SecurityContext`/`HttpSession` válidos; a limpeza completa cumpre RN-VIEW-SEC-003/005 e evita sessão zumbi.
   - *Risco:* `handleRefreshFailure` pode ser chamado de thread de requisição Feign sem `VaadinServletRequest`/UI; a limpeza de `SecurityContextHolder` e tokens deve ocorrer mesmo assim, e a notificação/redirecionamento só quando houver UI/request. Testes cobrirão ambos os caminhos.
8. **Alinhamento do `JwtRefreshRequestInterceptor`.**
   - O interceptor continua adicionando `Authorization: Bearer <access>`; o Javadoc será corrigido para não prometer detecção de 401 se a responsabilidade ficar com os invocation handlers Feign. Não se adiciona lógica de refresh no `RequestInterceptor`, pois ele não tem acesso à resposta HTTP.
9. **Coordenação com changes ativas e worktree.**
   - `standardize-transaction-annotations` altera anotações em `JwtTokenRegistryService`, `JwtTokenValidationService` etc.; este change usará as anotações personalizadas (`@TransactionalWrite`/`@TransactionalReadOnly`) para não conflitar.
   - `reduce-boilerplate-with-lombok` pode tocar os mesmos arquivos (logging/construtores/getters); coordenar antes de editar e não sobrescrever alterações não commitadas.
   - `refactor-token-management-controller` já introduziu `JwtTokenRecordRepositoryPort`, adapter, mapper e service; este change reutiliza essas classes sem refazer o trabalho.
   - Arquivos atualmente modificados (`TokenIssuedEventListener.java`, `CoreSecurityServiceConfiguration.java`, `JwtTokenRotationService.java` e teste) devem ser preservados; qualquer edição neles deve ser incremental sobre o estado atual e justificada na task.

## Inventário de pontos de correção

| Camada | Arquivo/classe | Situação | Ação planejada |
|--------|----------------|----------|----------------|
| Serviço | `JwtAuthenticationService` | `login` read-only; `refreshToken` sem transação | `@TransactionalWrite` em ambos; registrar access/refresh na transação |
| Serviço | `TokenIssuedEventListener` | `@EventListener` síncrono (worktree); registro pode falhar em read-only | manter síncrono na transação de escrita; garantir registro antes do retorno |
| Serviço | `JwtTokenRegistryService` | injeta `JwtTokenRecordRepository` direto | injetar `JwtTokenRecordRepositoryPort` (adapter existente) |
| Serviço | `JwtTokenValidationService` | valida status/exp sem tipo; cache por jti | validar `tipo` esperado + `status` + `exp` persistido; revalidar cache |
| Serviço | `JwtCoreManager` | `validateRefreshToken` delega sem tipo | exigir `ACCESS` em `validateToken` e `REFRESH` em `validateRefreshToken` |
| REST | `OncePerRequestAuthenticationFilter` / `CoreJwtAuthenticationFilter` | `InvalidTokenException` vira 500 | tratar `InvalidTokenException` como 401 + `x-service-error-invalid-token` |
| View/Feign | `FeignErrorDecoder` | headers `x-error`/`x-service-error` mascaram invalid-token; body lido/`toString` | priorizar `x-service-error-invalid-token`; mensagem/conteúdo correto |
| View/Feign | `FeignConfig` + handlers | providers `null`; sem subclasse; `/refresh` pode reentrar; request vazio | configuração padrão com providers; guarda de reentrância; refresh token real |
| View | `TokenRefreshManager` | `startProactiveRefresh` não chamado; `Timer` cancelado inreutilizável; fallback não limpa sessão | iniciar no login/refresh; timer recreável; `clearAuthentication()` no fallback |
| View | `AuthenticationDetails` | `clearAuthentication()` existe e limpa estado | usar no fallback; iniciar monitoramento em `setAuthentication` |
| View | `JwtRefreshRequestInterceptor` | Javadoc promete 401, código só adiciona header | alinhar documentação; manter header |
| Testes | módulos afetados | lacunas de cobertura dos fluxos | cenários de TC-JWT-001 |

## Risks / Trade-offs

- [Transação de escrita no login/refresh] → pode introduzir rollback de login em falha de persistência de token (comportamento desejado) e timeout de 30s; validar que a geração/gravação é rápida e que credenciais inválidas continuam retornando o erro atual.
- [Registro síncrono via evento] → se o listener lançar exceção, a transação de login reverte; garantir que o `TokenIssuedEvent` não seja publicado em duplicidade e que o `jti` único evite registros duplicados.
- [Checagem de tipo] → tokens legados com `tipo` nulo ou registros antigos passam a ser rejeitados; alinhado ao fail-closed de RN-JWT-005/OQ-JWT-008, mas pode exigir reemissão em bases existentes; registrar nos testes e na operação.
- [Validação via port/adapter] → mudança de construtor de `JwtTokenRegistryService` pode afetar testes que instanciam com `JwtTokenRecordRepository`; ajustar testes sem enfraquecer o contrato.
- [401 + header] → clientes que esperavam 500 precisam ser ajustados; o objetivo é justamente o contrato 401 de RN-jwt e o refresh reativo.
- [Handlers Feign padrão] → pode ativar interceptação em clientes que antes não tinham; limitar a clientes autenticados e evitar interceptar `/authenticate`, `/firstuser`, `/refresh`; testar com mocks/stubs sem chamar servidor real.
- [Reentrância no refresh] → sem guarda, um 401 no `/refresh` pode recursar; usar cliente/flag sem handler de refresh para a chamada de refresh e retentativa única.
- [Timer recreável] → garantir sincronização/idempotência para não criar múltiplas tarefas; testar logout → login → nova renovação.
- [Limpeza fora da UI thread] → `clearAuthentication` depende de `VaadinServletRequest.getCurrent()`; tratar nulo para limpar ao menos `SecurityContextHolder`/tokens e não lançar exceção.
- [Sobreposição com changes ativas] → `standardize-transaction-annotations`, `reduce-boilerplate-with-lombok` e arquivos JWT não commitados; congelar/verificar `git status` antes de cada lote e não reverter trabalho existente.

## Migration Plan

1. Confirmar aprovação humana explícita do blast radius `HARD` em `state.json.change_tracking.fix-jwt-login-logout-flow.blast_radius_gates.approval` e coordenar com changes ativas/worktree.
2. Reproduzir o baseline read-only: login em transação read-only, `validateRefreshToken` sem tipo, 500 em `InvalidTokenException`, decoder mascarando header, `startProactiveRefresh` sem chamada, fallback sem `clearAuthentication`, Timer cancelado.
3. Implementar no serviço: transações de escrita em login/refresh, registro síncrono, validação via `JwtTokenRecordRepositoryPort`, tipo `ACCESS`/`REFRESH` e `exp` persistido; ajustar testes de serviço.
4. Implementar no REST: captura de `InvalidTokenException` e contrato 401 + `x-service-error-invalid-token`; testes de filtro.
5. Implementar no Feign/view: precedência do decoder, wiring padrão dos handlers, guarda de reentrância/refresh token real, início do refresh proativo, Timer recreável e logout limpo com `clearAuthentication`; testes unitários/integração da view.
6. Executar suítes dos módulos afetados e `./mvnw -q test` no reactor; registrar evidências nas tasks via `scripts/update_change_task.py`.
7. Somente com aprovação explícita do usuário após validação final, considerar arquivamento da change; nunca arquivar sem aprovação.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md`
- RN: `docs/business-rules/RN-JWT-007.md`
- TC: `docs/test_cases/TC-JWT-001.md`
- Relacionados: `UC-102`, `UC-056`, `UC-057`, `UC-058`, `UC-106`, `RN-JWT-001`, `RN-JWT-005`, `RN-VIEW-SEC-002`, `RN-VIEW-SEC-003`, `RN-VIEW-SEC-005`, `ADR-014`, `ADR-015`, `ADR-207`.
- Spec delta: `openspec/changes/fix-jwt-login-logout-flow/specs/jwt-login-logout-flow/spec.md`.

## Open Questions

- Nenhuma bloqueante para iniciar a implementação após aprovação. A semântica de publicação de `TokenIssuedEvent` (gatilho síncrono do registro vs. notificação pós-commit citada em RN-JWT-001) está registrada como decisão de design; eventual necessidade de notificação pós-commit de consumidores externos será tratada em change específica.
- A estratégia concreta de guarda de reentrância no Feign (marcador de thread vs. cliente dedicado sem handler) fica a critério da implementação, desde que cubra `/refresh` e não intercepte `/authenticate`/`/firstuser`.
