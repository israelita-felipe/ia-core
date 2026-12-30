# Tasks: Correção do fluxo de login, refresh e logout JWT

Tasks atômicas derivadas da auditoria read-only de 2026-12-30. Nenhum código-fonte Java foi alterado nesta fase de planejamento; a implementação só começa após aprovação humana explícita do blast radius `HARD` registrado em `state.json` e coordenação com as changes ativas `refactor-token-management-controller`, `standardize-transaction-annotations` e `reduce-boilerplate-with-lombok`.

## Fase 0 — Aprovação, baseline e coordenação

- [x] T-001 Confirmar aprovação humana explícita do blast radius `HARD` em `state.json.change_tracking.fix-jwt-login-logout-flow.blast_radius_gates.approval`, com `approved=true`, e registrar a decisão antes de qualquer alteração em arquivo Java [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: nenhuma
  - Critério de conclusão: aprovação explícita do usuário registrada em `state.json`; nenhuma edição Java realizada enquanto `approved=false`.
- [x] T-002 Reproduzir e registrar o baseline dos achados (login `@TransactionalReadOnly` com registro por `@EventListener` síncrono; validação sem `JwtTokenRecordRepositoryPort`/adapter e sem tipo; 500 em `InvalidTokenException`; precedência do `FeignErrorDecoder`; `startProactiveRefresh()` sem chamada; `Timer` cancelado não reutilizável; fallback sem `clearAuthentication()`; providers Feign `null`) e confirmar por `git status` os arquivos JWT não commitados e as sobreposições com as changes ativas, congelando as exclusões/coordenação [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-001
  - Critério de conclusão: baseline reproduzido em evidência e lista de arquivos bloqueados/preservados confirmada sem sobrescrever trabalho de outras changes.

## Fase 1 — Serviço (persistência e validação)

- [x] T-003 Corrigir a transação e o registro de tokens no serviço: anotar `JwtAuthenticationService.login` e `JwtAuthenticationService.refreshToken` com `@TransactionalWrite` (removendo `@TransactionalReadOnly` do login), manter `TokenIssuedEventListener` síncrono na mesma transação de escrita e garantir que `JwtTokenRegistryService.register` persista `ACCESS`/`REFRESH` antes do retorno; falha de persistência deve reverter a transação sem entregar tokens [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-002
  - Critério de conclusão: login e refresh geram registros `ACCESS`/`REFRESH` persistidos em transação de escrita; teste de falha de persistência reverte a transação e não retorna tokens.
- [x] T-004 Migrar o caminho de registro/validação para `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter`: injetar o port em `JwtTokenRegistryService` (em vez de `JwtTokenRecordRepository`), ajustar `JwtTokenValidationService.isValid` para exigir `status=ACTIVE`, `exp` persistido não expirado e `tipo` esperado, revalidando entradas positivas do cache antes de aceitá-las [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-003
  - Critério de conclusão: `JwtTokenRegistryService`/validação usam o port/adapter; cache e banco rejeitam registro expirado, revogado ou de tipo divergente; testes de serviço ajustados e verdes.
- [x] T-005 Exigir tipo de token em `JwtCoreManager`: `validateToken` valida apenas `tipo=ACCESS` e `validateRefreshToken` valida apenas `tipo=REFRESH` (fail-closed), mantendo a checagem de assinatura/`jti` e o uso do port/adapter; ajustar chamadas e testes do serviço [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-004
  - Critério de conclusão: access token é rejeitado em `/refresh`, refresh token é rejeitado como token de acesso e a suíte do `ia-core-security-service` passa.

## Fase 2 — REST e Feign

- [x] T-006 Corrigir o contrato REST de token inválido: tratar `InvalidTokenException` (e manter `ExpiredJwtException`/`UserNotFountException`) em `OncePerRequestAuthenticationFilter` antes do catch genérico, respondendo HTTP 401 com `x-service-error-invalid-token` sem `x-error`/`x-service-error: INTERNAL_ERROR`; alinhar `CoreJwtAuthenticationFilter` [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-005
  - Critério de conclusão: testes de filtro REST comprovam 401 + `x-service-error-invalid-token` para token inválido/expirado/revogado/sem registro, sem regressão para `UserNotFountException`.
- [x] T-007 Corrigir `FeignErrorDecoder`: priorizar `x-service-error-invalid-token` (especialmente em 401) sobre `x-service-error`/`x-error`, produzir `ExpiredJwtException`/erro reconhecido como token inválido e preservar o body lido (sem `asInputStream()` destrutivo nem `body().toString()` na mensagem padrão) [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-006
  - Critério de conclusão: testes do decoder cobrem precedência do header, mensagem/body e status 401; suíte do `ia-core-view` passa.
- [x] T-008 Ligar os handlers Feign por configuração padrão do reactor: fornecer configuração/bean (ex.: `SecurityFeignConfig extends FeignConfig` em `ia-core-security-view` ou equivalente) que sobrescreva `refreshTokenHandlerProvider()`/`tokenExpiredHandlerProvider()`, usar `AuthenticationRequest` com o refresh token real (sem request vazio), evitar interceptar `/refresh`, `/authenticate` e `/firstuser` (sem reentrância) e limitar a uma única retentativa da requisição original [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-007
  - Critério de conclusão: handlers ativos sem sobrescrita pela aplicação; teste com stub/mock comprova refresh reativo transparente, retentativa única e ausência de recursão em `/refresh`.

## Fase 3 — View (refresh proativo e logout automático)

- [x] T-009 Implementar refresh proativo e ciclo de vida do timer em `TokenRefreshManager`/`AuthenticationDetails`: iniciar `startProactiveRefresh()` após login/autenticação bem-sucedida e após refresh, de forma idempotente; recriar/reagendar `Timer` a cada início para permitir novo login após logout; manter lock de concorrência, threshold baseado no `exp` real e atualização do token [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-008
  - Critério de conclusão: login inicia monitoramento; token dentro do threshold é renovado proativamente; logout seguido de novo login reagenda sem `IllegalStateException`; testes da view passam.
- [x] T-010 Implementar logout automático limpo no fallback: `TokenRefreshManager.handleRefreshFailure` chama `AuthenticationDetails.clearAuthentication()` via `ObjectProvider` (limpando `SecurityContextHolder`, `HttpSession` quando disponível, tokens e timer), notifica e redireciona para `/login` quando há UI e não lança exceção fora da thread da UI; alinhar Javadoc/comportamento do `JwtRefreshRequestInterceptor` (apenas header `Authorization`) [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-009
  - Critério de conclusão: testes comprovam limpeza de SecurityContext/HttpSession/tokens no fallback, notificação/redirecionamento com UI e limpeza sem exceção sem UI.

## Fase 4 — Testes, evidências e encerramento

- [x] T-011 Adicionar/ajustar testes de serviço e REST para os cenários de persistência transacional, port/adapter, status/`exp` persistido, tipo `ACCESS`/`REFRESH`, cache revalidado, 401 + `x-service-error-invalid-token`, decoder Feign e handlers sem reentrância, preservando os testes existentes e o trabalho JWT não commitado [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-003, T-004, T-005, T-006, T-007, T-008
  - Critério de conclusão: testes adicionados/ajustados passam e cobrem os cenários de TC-JWT-001 nas camadas de serviço/REST/Feign.
- [x] T-012 Adicionar/ajustar testes da view para refresh proativo/reativo transparente, concorrência sob lock, retentativa única, logout automático limpo com e sem UI, reinício do timer após logout e novo login; executar as suítes dos módulos afetados e `./mvnw -q test` no reactor e registrar as evidências via `scripts/update_change_task.py` [UC-120] [RN-JWT-007] [TC-JWT-001] docs/use_cases/UC-120-Corrigir-Fluxo-De-Login-Refresh-E-Logout-Jwt.md docs/business-rules/RN-JWT-007.md docs/test_cases/TC-JWT-001.md
  - Depende de: T-009, T-010, T-011
  - Critério de conclusão: módulos afetados e reactor verdes; evidências registradas em `state.json` para todas as tasks; nenhuma alteração fora do escopo; arquivamento somente após aprovação explícita do usuário.

## Hierarquia de dependência

```
T-001 → T-002 → T-003 → T-004 → T-005 → T-006 → T-007 → T-008
{T-003..T-008} → T-011
T-008 → T-009 → T-010 → T-012
T-011 → T-012
```
