# TC-JWT-001

## Identificador
TC-JWT-001

## Título
Fluxo de login, validação tipada, refresh automático e logout automático limpo

## CDU Relacionado
UC-120 - Corrigir Fluxo de Login, Refresh e Logout JWT

## RN Relacionada
RN-JWT-007 - Fluxo JWT de login, validação tipada, refresh transparente e logout automático limpo

## Descrição
Verificar que o login e o refresh persistem os registros de token em transação de escrita, que a validação consulta o registro persistido via `JwtTokenRecordRepositoryPort`/adapter exigindo status, expiração persistida e tipo (`ACCESS`/`REFRESH`), que token inválido/expirado retorna HTTP 401 com `x-service-error-invalid-token` e é reconhecido pelo Feign, que o access token é renovado automática e transparentemente enquanto o refresh token for válido e que a expiração/falha do refresh token executa logout automático com limpeza completa do estado de autenticação.

## Pré-condições
- Blast radius `HARD` aprovado humanamente e registrado em `state.json`
- Tabela `JWT_TOKEN_RECORD` com `jti`, `sub`, `tipo`, `iat`, `exp` e `status` disponível no ambiente de teste
- `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter` presentes no `ia-core-security-service`
- Endpoints `/authenticate` e `/refresh` disponíveis e fluxo Feign/view configurado
- Alterações JWT não commitadas do working tree preservadas e changes ativas coordenadas
- Maven Wrapper `./mvnw` disponível na raiz do reactor `ia-core`

## Dados de Teste
- Usuário de teste com credenciais válidas e papel `ROLE_USER`
- Access token válido com `tipo=ACCESS`, `jti` único, `exp` no futuro (ex.: 30 minutos)
- Refresh token válido com `tipo=REFRESH`, `jti` único, `exp` no futuro (ex.: 7 dias)
- Access token expirado, refresh token expirado, token revogado, token sem registro e token com assinatura inválida
- Access token com `tipo=REFRESH` e refresh token com `tipo=ACCESS` para confusão de tipos
- Configuração de threshold de refresh de 5 minutos e verificação de 1 minuto
- Stubs/mocks Feign para requisição protegida e para `/refresh` sem chamar servidor externo real

## Cenários de Teste

### Cenário 1 - Login persiste registros ACCESS e REFRESH em transação de escrita
**Dado** o usuário de teste com credenciais válidas
**Quando** o login é executado por `JwtAuthenticationService.login`
**Então** a operação executa em transação de escrita (`@TransactionalWrite`) e os registros `ACCESS` e `REFRESH` são persistidos via `JwtTokenRecordRepositoryPort`/adapter com `status=ACTIVE`, `jti`, `sub`, `iat`, `exp` e `tipo` correspondentes antes de os tokens serem entregues
**E** os tokens retornados contêm os mesmos `jti` dos registros persistidos

### Cenário 2 - Falha ao persistir token reverte a transação e não entrega tokens
**Dado** que o repositório/port falha ao gravar o registro durante o login ou o refresh
**Quando** o login ou o refresh é executado
**Então** a transação de escrita é revertida e a exceção é propagada
**E** nenhum token é retornado e nenhum registro parcial permanece no banco

### Cenário 3 - Validação consulta o port/adapter e exige status, expiração persistida e tipo ACCESS
**Dado** um access token válido, um access token expirado no registro persistido, um access token revogado e um access token sem registro
**Quando** `JwtCoreManager.validateToken` é executado para cada token
**Então** apenas o access token com registro `ACTIVE`, `exp` persistido não expirado e `tipo=ACCESS` é aceito
**E** os demais são rejeitados (fail-closed)
**E** a consulta em cache miss passa por `JwtTokenRecordRepositoryPort`/adapter; em cache hit a entrada só é aceita após revalidar status, expiração e tipo

### Cenário 4 - Refresh rejeita access token e exige tipo REFRESH
**Dado** um refresh token válido com `tipo=REFRESH` e um access token válido com `tipo=ACCESS`
**Quando** `JwtCoreManager.validateRefreshToken` e o endpoint `/refresh` são chamados com cada token
**Então** o refresh token válido é aceito e um novo access token é emitido e registrado com `tipo=ACCESS` na mesma transação de escrita, mantendo o refresh token original
**E** o access token com `tipo=ACCESS` é rejeitado em `/refresh`
**E** um refresh token com `tipo=REFRESH` é rejeitado no filtro REST de token de acesso

### Cenário 5 - Token inválido/expirado retorna HTTP 401 com marcador de token inválido
**Dado** uma requisição protegida com access token expirado, revogado, sem registro, com assinatura inválida ou `jti` ausente
**Quando** `OncePerRequestAuthenticationFilter`/`CoreJwtAuthenticationFilter` processam a requisição
**Então** a resposta é HTTP 401 com o header `x-service-error-invalid-token`
**E** não há `x-error`/`x-service-error` de `INTERNAL_ERROR` nem HTTP 500

### Cenário 6 - Decoder Feign prioriza token inválido e preserva o conteúdo do body
**Dado** uma resposta HTTP 401 contendo `x-service-error-invalid-token` e, opcionalmente, `x-error` ou `x-service-error`
**Quando** `FeignErrorDecoder` processa a resposta
**Então** o decoder produz `ExpiredJwtException`/erro reconhecido como token inválido, com precedência sobre `x-error`/`x-service-error`
**E** o body é lido de forma segura e a mensagem padrão usa o conteúdo lido, sem `asInputStream()` destrutivo nem `body().toString()`

### Cenário 7 - Refresh reativo transparente após 401 usa refresh token real e sem reentrância
**Dado** o usuário autenticado com access token expirado e refresh token válido armazenado em `AuthenticationDetails`
**Quando** uma chamada Feign protegida recebe HTTP 401 com `x-service-error-invalid-token` e os handlers Feign estão ligados pela configuração padrão
**Então** o handler de refresh usa o refresh token real (não um request vazio), não intercepta `/refresh`, `/authenticate` nem `/firstuser`, renova o access token e repete a requisição original uma única vez com o novo token
**E** múltiplas requisições 401 concorrentes executam apenas uma renovação sob lock
**E** o monitoramento proativo é (re)iniciado após o refresh bem-sucedido

### Cenário 8 - Refresh proativo dentro do threshold e timer recriável
**Dado** o usuário autenticado após login bem-sucedido com `TokenRefreshManager.startProactiveRefresh()` iniciado
**Quando** o access token entra no threshold baseado no `exp` real (padrão 5 minutos) na verificação de 1 minuto
**Então** o access token é renovado proativamente e atualizado em `AuthenticationDetails` sem interrupção perceptível
**E** se o token ainda não está no threshold, nenhuma renovação é disparada

### Cenário 9 - Logout automático limpo na expiração/falha do refresh token
**Dado** o usuário autenticado com access token expirado e refresh token expirado/inválido ou falha de rede na renovação
**Quando** o refresh falha (proativo ou reativo) e `TokenRefreshManager.handleRefreshFailure` é acionado
**Então** `AuthenticationDetails.clearAuthentication()` limpa `SecurityContextHolder`, invalida a `HttpSession` quando disponível, remove os tokens e para o monitoramento
**E** o usuário recebe notificação amigável e é redirecionado para `/login` quando há UI
**E** fora da thread da UI/request, a limpeza de `SecurityContextHolder`/tokens ocorre sem lançar exceção
**E** um novo login depois do logout reinicia o monitoramento sem `IllegalStateException` de `Timer` cancelado

### Cenário 10 - Suítes de teste sem regressão
**Dado** os módulos afetados e o reactor `ia-core`
**Quando** os testes dos módulos afetados e ao final `./mvnw -q test` são executados
**Então** o build fica verde sem regressão de compilação, autenticação, JWT, segurança, Feign ou view

## Validações Esperadas
- [ ] Login e refresh usam `@TransactionalWrite` e persistem os registros `ACCESS`/`REFRESH` via port/adapter antes de entregar tokens (RN-JWT-007)
- [ ] Falha de persistência reverte a transação e nenhum token é entregue (RN-JWT-007)
- [ ] Validação via `JwtTokenRecordRepositoryPort`/adapter exige assinatura válida, `status=ACTIVE`, `exp` persistido não expirado e tipo esperado (`ACCESS`/`REFRESH`), inclusive em cache hit (RN-JWT-007)
- [ ] REST retorna HTTP 401 + `x-service-error-invalid-token` e Feign prioriza esse header sem consumir o body de forma destrutiva (RN-JWT-007)
- [ ] Handlers Feign padrão ligados, sem reentrância em `/refresh`, usando refresh token real e retentativa única (RN-JWT-007)
- [ ] Refresh proativo e reativo automáticos e transparentes, com lock, timer recriável após logout (RN-JWT-007)
- [ ] Logout automático limpo via `AuthenticationDetails.clearAuthentication()` em expiração/falha do refresh token, com notificação/redirecionamento quando há UI (RN-JWT-007)
- [ ] Compilação e testes dos módulos afetados passam; `./mvnw -q test` do reactor passa (RN-JWT-007)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-120** e valida a regra de negócio **RN-JWT-007**.

## Nível de confiança
🟢 CONFIRMED (cenários derivados dos achados verificados no código-fonte em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service-model, ia-core-security-service, ia-core-security-view, ia-core-view, ia-core-rest, ia-core-harness |
| Linked OpenSpec change | fix-jwt-login-logout-flow |
