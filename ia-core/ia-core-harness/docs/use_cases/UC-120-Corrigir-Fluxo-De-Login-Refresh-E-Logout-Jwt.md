# UC-120 - Corrigir Fluxo de Login, Refresh e Logout JWT

## Identificador
UC-120

## Título
Corrigir Fluxo de Login, Refresh e Logout JWT

## Objetivo

Garantir que o fluxo de autenticação JWT do `ia-core` funcione de ponta a ponta: persistir os registros de token (`ACCESS` e `REFRESH`) em transação de escrita no login e no refresh, validar assinatura, expiração persistida, status e tipo do token por meio de `JwtTokenRecordRepositoryPort`/adapter, propagar token expirado ou inválido como HTTP 401 com `x-service-error-invalid-token`, renovar o access token de forma automática e transparente enquanto o refresh token estiver válido e executar logout automático limpo quando o access token ou o refresh token expirar ou a renovação falhar.

## Rastreabilidade
- Artefato OpenSpec: change `fix-jwt-login-logout-flow`
- RN vinculado: RN-JWT-007
- TC vinculado: TC-JWT-001
- Relacionados: `UC-102` (Emitir Token), `UC-056` (Login View), `UC-057` (Logout View), `UC-058` (Refresh Token View), `UC-106` (Validar Token Offline), `RN-JWT-001`, `RN-JWT-005`, `RN-VIEW-SEC-002`, `RN-VIEW-SEC-003`, `RN-VIEW-SEC-005`

## Atores
- Usuário Final (realiza login, navega autenticado e encerra a sessão)
- Cliente/View Vaadin (`ia-core-security-view` e `ia-core-view`)
- Serviço de Segurança (`ia-core-security-service` e `ia-core-security-service-model`)
- API REST (`ia-core-rest`)
- Sistema (monitoramento proativo e renovação automática; logout automático em expiração/falha)

## Pré-condições
- A aplicação possui os módulos `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-view`, `ia-core-view` e `ia-core-rest` com o fluxo JWT atual
- A tabela `JWT_TOKEN_RECORD` possui as colunas `jti`, `sub`, `tipo`, `iat`, `exp`, `status` e os registros são gravados pelo `JwtTokenRegistryService`
- O `JwtTokenRecordRepositoryPort` e o `JwtTokenRecordRepositoryAdapter` existem no `ia-core-security-service`
- O endpoint `/authenticate` emite access e refresh token e o endpoint `/refresh` renova o access token
- Aprovação humana explícita do blast radius `HARD` registrada em `state.json.change_tracking.fix-jwt-login-logout-flow.blast_radius_gates.approval`
- Alterações JWT não commitadas já existentes no working tree são preservadas e coordenadas com as changes ativas `refactor-token-management-controller`, `standardize-transaction-annotations` e `reduce-boilerplate-with-lombok`

## Pós-condições
- Após o login bem-sucedido, existem registros `ACCESS` e `REFRESH` com `status=ACTIVE`, `jti`, `sub`, `iat`, `exp` e `tipo` persistidos antes de os tokens serem entregues ao cliente
- Em falha de persistência do registro, a transação de login/refresh é revertida e nenhum token é entregue
- A validação de access token exige assinatura válida, `jti` presente, registro persistido via port/adapter, `status=ACTIVE`, `exp` persistido não expirado e `tipo=ACCESS`
- A validação de refresh token exige as mesmas condições com `tipo=REFRESH`; um access token no corpo de `/refresh` é rejeitado
- Token inválido, expirado, revogado, sem registro ou com tipo divergente resulta em HTTP 401 com `x-service-error-invalid-token` no REST e é reconhecido como token inválido pelo decoder Feign
- Enquanto o refresh token estiver válido, o access token é renovado automaticamente e de forma transparente (proativo no threshold e reativo após 401), sem reentrância no próprio `/refresh`, com lock e retentativa única da requisição original
- Quando o refresh token expirar, for inválido ou a renovação falhar, o sistema executa logout automático limpo: limpa `SecurityContextHolder`, `HttpSession`, `AuthenticationDetails` e tokens, para o monitoramento e redireciona para `/login` (quando houver UI), permitindo novo login e novo agendamento do timer no mesmo processo
- Testes unitários/integração dos módulos afetados e `./mvnw -q test` do reactor passam sem regressão

## Fluxo principal
1. O usuário informa credenciais e o `LoginView` envia `AuthenticationRequest` ao endpoint `/authenticate`
2. `JwtAuthenticationService.login` executa em transação de escrita (`@TransactionalWrite`), valida as credenciais e gera o access token e o refresh token com `jti` e `tipo` correspondentes
3. `TokenIssuedEvent` é tratado de forma síncrona dentro da transação de escrita; `JwtTokenRegistryService` grava os registros `ACCESS` e `REFRESH` via `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter`
4. A resposta com os tokens é retornada somente após o commit; `AuthenticationDetails.setAuthentication` armazena os tokens, popula `SecurityContext`/`HttpSession` e inicia o monitoramento proativo em `TokenRefreshManager`
5. O `JwtRefreshRequestInterceptor` adiciona `Authorization: Bearer <access>` às requisições protegidas; o filtro REST valida o token via `JwtCoreManager.validateToken`, que exige assinatura válida, registro `ACTIVE` não expirado via port/adapter e `tipo=ACCESS`
6. Quando o access token se aproxima da expiração (threshold baseado no `exp` real, padrão 5 minutos, verificação a cada 1 minuto), `TokenRefreshManager` adquire o lock e chama `AuthenticationDetails.refreshAccessToken()` com o refresh token real armazenado
7. `JwtAuthenticationService.refreshToken` executa em transação de escrita, valida o refresh token com `validateRefreshToken` (tipo `REFRESH`), gera e registra o novo access token (`tipo=ACCESS`) e devolve o novo par mantendo o refresh token recebido
8. `AuthenticationDetails` atualiza o access token e o monitoramento continua; a requisição original ou o usuário seguem sem interrupção perceptível
9. Quando o usuário faz logout manual, `SecurityUtils.logout` chama `AuthenticationDetails.clearAuthentication()`, limpando contexto, sessão, tokens e timer

## Fluxos alternativos
- **AF-1 (Access token expirado durante requisição):** o filtro REST rejeita com HTTP 401 + `x-service-error-invalid-token`; o `FeignErrorDecoder` reconhece o header de token inválido antes de headers genéricos; o handler Feign tenta uma única renovação usando o refresh token real e, em sucesso, repete a requisição original uma vez com o novo access token
- **AF-2 (Múltiplas requisições 401 concorrentes):** o lock de `TokenRefreshManager` garante apenas uma renovação; as demais requisições aguardam e reutilizam o novo access token
- **AF-3 (Access token ainda válido no refresh proativo):** `shouldRefreshToken()` retorna false e nenhuma renovação é disparada
- **AF-4 (Refresh token expirado/inválido ou falha de rede no refresh):** o refresh é rejeitado ou falha; o handler de token expirado aciona `TokenRefreshManager.handleRefreshFailure`, que limpa a autenticação via `AuthenticationDetails.clearAuthentication()`, para o timer, exibe notificação amigável quando há UI e redireciona para `/login`
- **AF-5 (Sem refresh token disponível):** `hasRefreshToken()` retorna false; o monitoramento proativo não inicia e o usuário permanece autenticado até o access token expirar, quando o fallback de logout é acionado
- **AF-6 (Novo login após logout):** `TokenRefreshManager.startProactiveRefresh()` recria/reagenda o timer com segurança (sem `IllegalStateException` de timer cancelado) e o ciclo de monitoramento recomeça

## Fluxos de exceção
- **EX-1 (Falha ao persistir registro de token no login/refresh):** a transação de escrita é revertida, exceção é propagada e nenhum token é entregue ao cliente
- **EX-2 (Token com tipo divergente):** access token apresentado em `/refresh` ou refresh token apresentado como token de acesso é rejeitado como inválido (fail-closed), resultando em 401 + `x-service-error-invalid-token`
- **EX-3 (Token sem registro, revogado, com `jti` ausente ou assinatura inválida):** rejeitado como inválido com 401 + `x-service-error-invalid-token`
- **EX-4 (Falha de renovação fora da thread da UI):** `handleRefreshFailure` limpa `SecurityContextHolder` e tokens mesmo sem `UI`/request atual, sem lançar exceção; notificação/redirecionamento ocorrem apenas quando há UI disponível
- **EX-5 (Reentrância da chamada `/refresh`):** o handler de refresh não intercepta a própria chamada de `/refresh` (nem `/authenticate`/`/firstuser`), evitando recursão; a retentativa é limitada a uma única vez
- **EX-6 (Conflito com arquivos de changes ativas/worktree):** arquivos modificados por outras changes não são sobrescritos; a edição é coordenada e incremental, preservando o trabalho não commitado

## Regras de negócio
- RN-JWT-007: Fluxo JWT de login, validação tipada, refresh transparente e logout automático limpo

## Casos de teste
- TC-JWT-001: Fluxo de login, validação tipada, refresh automático e logout automático limpo

## Nível de confiança
🟢 CONFIRMED (achados verificados diretamente no código-fonte em 2026-12-30: `JwtAuthenticationService`, `TokenIssuedEventListener`, `JwtTokenRegistryService`, `JwtTokenValidationService`, `JwtTokenRecordRepositoryPort`/adapter, `JwtCoreManager`, `OncePerRequestAuthenticationFilter`, `CoreJwtAuthenticationFilter`, `FeignErrorDecoder`, `FeignConfig`, handlers Feign, `TokenRefreshManager`, `AuthenticationDetails`, `SecurityTokenExpiredHandler` e `JwtRefreshRequestInterceptor`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service-model, ia-core-security-service, ia-core-security-view, ia-core-view, ia-core-rest, ia-core-harness |
| Linked OpenSpec change | fix-jwt-login-logout-flow |

---
*Este documento segue o padrão AI Unified Process (AIUP).*
