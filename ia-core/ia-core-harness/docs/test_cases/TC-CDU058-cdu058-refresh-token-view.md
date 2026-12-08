# TC-CDU058 - CDU033-Refresh-Token-View

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-058-Refresh-Token-View

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-058-Refresh-Token-View |
| Módulo | ia-core-security-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-VIEW-SEC-002, RN-VIEW-SEC-005 |

## Cenários de Teste

### TC-CDU058-001: Fluxo Principal Proativo - Renovação antes da expiração

**Cenário:** Access token renovado proativamente dentro do threshold

**Dado** que o usuário está autenticado com access token prestes a expirar (dentro de 5 minutos)
**E** o `TokenRefreshManager` tem monitoramento ativo

**Quando** o `TokenRefreshManager` executa verificação a cada 1 minuto
**E** `shouldRefreshToken()` detecta que o token está dentro do threshold (claim `exp` próximo)
**E** o sistema chama `AuthenticationDetails.refreshAccessToken()`
**E** o serviço renova o access token

**Então** o novo access token é obtido antes da expiração do antigo
**E** o usuário não percebe interrupção
**E** `shouldRefreshToken()` usa a expiração real do JWT (não tempo fixo)

**Pré-condições:**
- Usuário autenticado com access token prestes a expirar (dentro de 5 minutos)
- `TokenRefreshManager` com monitoramento ativo

**Passos:**
1. `TokenRefreshManager` executa verificação a cada 1 minuto.
2. `shouldRefreshToken()` detecta que o token está dentro do threshold.
3. Sistema chama `AuthenticationDetails.refreshAccessToken()`.
4. Serviço renova o access token.
5. `AuthenticationDetails.authentication` é atualizado com o novo token.

**Resultado Esperado:**
- Novo access token é obtido antes da expiração do antigo.
- Usuário não percebe interrupção.
- `shouldRefreshToken()` usa a expiração real do JWT (não tempo fixo desde a emissão).

**Referência CDU:** UC-058-Refresh-Token-View
**Referência RN:** RN-VIEW-SEC-002 (critério: threshold baseado na expiração real)

---

### TC-CDU058-002: Fluxo Principal Reativo - Renovação após erro 401

**Cenário:** Renovação reativa quando o servidor retorna 401

**Dado** que o usuário está autenticado com access token expirado
**E** o refresh token válido está disponível

**Quando** o cliente Feign faz requisição a endpoint protegido
**E** o servidor retorna HTTP 401
**E** o `JwtRefreshInterceptor` captura o 401 e adquire o `ReentrantLock`
**E** o sistema chama `AuthenticationDetails.refreshAccessToken()`
**E** o serviço renova o token com sucesso
**E** o interceptor repete a requisição original com o novo token

**Então** o token é renovado automaticamente
**E** a requisição original é repetida com sucesso
**E** apenas uma renovação é executada mesmo com múltiplas requisições 401 concorrentes

**Pré-condições:**
- Usuário autenticado com access token expirado
- Refresh token válido disponível

**Passos:**
1. Cliente Feign faz requisição a endpoint protegido.
2. Servidor retorna HTTP 401.
3. `JwtRefreshInterceptor` captura o 401 e adquire o `ReentrantLock`.
4. Sistema chama `AuthenticationDetails.refreshAccessToken()`.
5. Serviço renova o token com sucesso.
6. Interceptor repete a requisição original com o novo token.
7. Requisição original é bem-sucedida.

**Resultado Esperado:**
- Token é renovado automaticamente.
- Requisição original é repetida com sucesso.
- Apenas uma renovação é executada mesmo com múltiplas requisições 401 concorrentes (controle de concorrência).

**Referência CDU:** UC-058-Refresh-Token-View
**Referência RN:** RN-VIEW-SEC-002 (critério: renovação reativa após 401, controle de concorrência)

---

### TC-CDU058-003: Fluxo de Exceção EX-1 - Refresh token expirado (fallback de logout)

**Cenário:** Logout forçado quando o refresh token expira

**Dado** que o usuário está autenticado com access token expirado
**E** o refresh token também está expirado

**Quando** o sistema tenta renovar o access token (proativo ou reativo)
**E** o servidor rejeita o refresh token (expirado ou inválido)
**E** o `TokenRefreshManager.handleRefreshFailure()` é invocado
**E** o sistema exibe notificação "Sessão expirada. Faça login novamente."
**E** o sistema limpa todo o estado de autenticação
**E** o usuário é redirecionado para `/login`

**Então** a notificação amigável é exibida ao usuário
**E** `AuthenticationDetails.authentication` é null
**E** `SecurityContextHolder` é limpo
**E** `TokenRefreshTimer` é parado
**E** o usuário é redirecionado para `/login`

**Pré-condições:**
- Usuário autenticado com access token expirado
- Refresh token também expirado

**Passos:**
1. Sistema tenta renovar o access token (proativo ou reativo).
2. Servidor rejeita o refresh token (expirado ou inválido).
3. `TokenRefreshManager.handleRefreshFailure()` é invocado.
4. Sistema exibe notificação "Sessão expirada. Faça login novamente."
5. Sistema limpa todo o estado de autenticação.
6. Usuário é redirecionado para `/login`.

**Resultado Esperado:**
- Notificação amigável é exibida ao usuário.
- `AuthenticationDetails.authentication` é null.
- `SecurityContextHolder` é limpo.
- `TokenRefreshTimer` parado.
- Usuário redirecionado para `/login`.

**Referência CDU:** UC-058-Refresh-Token-View
**Referência RN:** RN-VIEW-SEC-005 (critério: notificação + redirecionamento + limpeza de estado)

---

### TC-CDU058-004: Fluxo de Exceção EX-2 - Falha de rede durante refresh

**Cenário:** Comportamento quando a rede falha durante renovação

**Dado** que a rede está indisponível durante tentativa de refresh

**Quando** o sistema tenta renovar o token
**E** a falha de rede é capturada
**E** o `TokenRefreshManager.handleRefreshFailure()` é invocado
**E** a notificação e redirecionamento para `/login` ocorrem

**Então** a falha de rede não trava a UI
**E** a notificação amigável é exibida
**E** o logout limpo é executado
**E** o usuário é redirecionado para `/login`

**Pré-condições:**
- Rede indisponível durante tentativa de refresh

**Passos:**
1. Sistema tenta renovar o token.
2. Falha de rede é capturada.
3. `TokenRefreshManager.handleRefreshFailure()` é invocado.
4. Notificação e redirecionamento para `/login` ocorrem.

**Resultado Esperado:**
- Falha de rede não trava a UI.
- Notificação amigável é exibida.
- Logout limpo é executado.
- Usuário é redirecionado para `/login`.

**Referência CDU:** UC-058-Refresh-Token-View
**Referência RN:** RN-VIEW-SEC-005

---

### TC-CDU058-005: Fluxo Alternativo AF-1 - Token não próximo de expiração

**Cenário:** Não há renovação desnecessária

**Dado** que o usuário está autenticado com access token válido e longe da expiração (mais de 5 minutos)

**Quando** o `TokenRefreshManager` executa verificação
**E** `shouldRefreshToken()` avalia a expiração real

**Então** `shouldRefreshToken()` retorna false
**E** nenhuma renovação é disparada
**E** o usuário continua com o token atual

**Pré-condições:**
- Usuário autenticado com access token válido e longe da expiração (mais de 5 minutos)

**Passos:**
1. `TokenRefreshManager` executa verificação.
2. `shouldRefreshToken()` avalia a expiração real.

**Resultado Esperado:**
- `shouldRefreshToken()` retorna false.
- Nenhuma renovação é disparada.
- Usuário continua com o token atual.

**Referência CDU:** UC-058-Refresh-Token-View
**Referência RN:** RN-VIEW-SEC-002 (critério: renovar apenas dentro do threshold)
