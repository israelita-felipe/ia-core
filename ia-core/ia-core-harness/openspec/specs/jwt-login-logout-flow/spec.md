# jwt-login-logout-flow Specification

## Purpose

TBD - created by archiving change fix-jwt-login-logout-flow. Update Purpose after archive.

## Requirements

### Requirement: Persistência transacional dos registros de token no login e no refresh
`JwtAuthenticationService.login` e `JwtAuthenticationService.refreshToken` MUST
executar em transação de escrita (`@TransactionalWrite`) e os registros de token
(`tipo` `ACCESS` e `REFRESH`, `status=ACTIVE`, `jti`, `sub`, `iat`, `exp`) MUST
ser persistidos via `JwtTokenRecordRepositoryPort`/`JwtTokenRecordRepositoryAdapter`
antes de os tokens serem entregues ao cliente. Em falha de persistência, a
transação MUST ser revertida e nenhum token MUST ser retornado.

#### Scenario: Login bem-sucedido persiste access e refresh
- **WHEN** um usuário válido se autentica via `/authenticate`
- **THEN** existem registros `ACCESS` e `REFRESH` com `status=ACTIVE` e os mesmos `jti` dos tokens retornados

#### Scenario: Falha de persistência no login ou refresh
- **WHEN** a gravação do registro falha durante o login ou o refresh
- **THEN** a transação de escrita é revertida e nenhum token é entregue

### Requirement: Validação via port/adapter com expiração persistida
A validação de token MUST consultar `JwtTokenRecordRepositoryPort`/adapter,
revalidar entradas positivas do cache e exigir assinatura válida, `jti` presente,
registro persistido `ACTIVE` e `exp` persistido não expirado.

#### Scenario: Token válido
- **WHEN** um token com registro `ACTIVE` não expirado é validado
- **THEN** a validação retorna verdadeiro usando o port/adapter

#### Scenario: Token expirado no registro persistido
- **WHEN** um token cujo registro persistido tem `exp` no passado é validado
- **THEN** a validação retorna falso mesmo que o cache contenha entrada positiva

#### Scenario: Token sem registro, revogado ou assinatura inválida
- **WHEN** o token não possui registro, está revogado ou tem assinatura inválida
- **THEN** a validação retorna falso

### Requirement: Validação tipada de tokens ACCESS e REFRESH
`JwtCoreManager.validateToken` MUST exigir `tipo=ACCESS` e
`validateRefreshToken` MUST exigir `tipo=REFRESH`, rejeitando divergências em
fail-closed. O endpoint `/refresh` MUST rejeitar access token no corpo; o filtro
REST MUST rejeitar refresh token como token de acesso.

#### Scenario: Confusão de tipos no refresh
- **WHEN** um access token é enviado ao `/refresh`
- **THEN** o token é rejeitado como inválido

#### Scenario: Refresh token usado como token de acesso
- **WHEN** um refresh token é apresentado ao filtro REST de token de acesso
- **THEN** o token é rejeitado como inválido

### Requirement: Contrato 401 e reconhecimento de token inválido pelo Feign
Token inválido, expirado, revogado, sem registro ou com tipo divergente MUST
resultar em HTTP 401 com o header `x-service-error-invalid-token` e MUST NOT
resultar em HTTP 500 com `x-error`/`x-service-error` de erro interno.
`FeignErrorDecoder` MUST priorizar `x-service-error-invalid-token` sobre
`x-error`/`x-service-error` e MUST preservar o conteúdo do body sem leitura
destrutiva.

#### Scenario: Filtro REST recebe token inválido
- **WHEN** uma requisição protegida apresenta token inválido ou expirado
- **THEN** a resposta é HTTP 401 com `x-service-error-invalid-token` e sem header de erro interno

#### Scenario: Decoder Feign recebe 401 com marcador de token inválido
- **WHEN** uma resposta 401 contém `x-service-error-invalid-token` e também `x-error`
- **THEN** o decoder produz um erro reconhecido como token inválido e preserva o body lido

### Requirement: Refresh reativo automático e transparente
Os handlers Feign de refresh e token expirado MUST estar ligados por
configuração padrão do reactor, MUST NOT interceptar `/refresh`, `/authenticate`
ou `/firstuser`, MUST usar o refresh token real de `AuthenticationDetails` e
MUST limitar a renovação a uma retentativa sob lock.

#### Scenario: Refresh reativo após 401
- **WHEN** uma chamada Feign protegida recebe 401 com `x-service-error-invalid-token` e o refresh token é válido
- **THEN** o token é renovado com o refresh token real e a requisição original é repetida uma única vez com sucesso

#### Scenario: Múltiplas requisições 401 concorrentes
- **WHEN** duas ou mais requisições recebem 401 simultaneamente
- **THEN** apenas uma renovação é executada e as demais reutilizam o novo access token

### Requirement: Refresh proativo com timer recreável
O refresh proativo MUST ser iniciado após autenticação bem-sucedida e após
refresh, usando o `exp` real do JWT (threshold padrão de 5 minutos, verificação
a cada 1 minuto), e o timer MUST ser recriável após logout.

#### Scenario: Refresh proativo dentro do threshold
- **WHEN** o access token entra no threshold baseado no `exp` real durante a verificação periódica
- **THEN** o access token é renovado e atualizado em `AuthenticationDetails` sem interrupção perceptível

#### Scenario: Novo login após logout
- **WHEN** um novo login ocorre depois de um logout que parou o monitoramento
- **THEN** o timer de refresh é recriado/reagendado sem `IllegalStateException`

### Requirement: Logout automático limpo na expiração ou falha do refresh token
Quando o refresh token expirar, for inválido ou a renovação falhar,
`TokenRefreshManager.handleRefreshFailure` MUST chamar
`AuthenticationDetails.clearAuthentication()` para limpar `SecurityContextHolder`,
invalidar a `HttpSession` quando disponível, remover os tokens e parar o
monitoramento; MUST notificar o usuário e redirecionar para `/login` quando
houver UI; e MUST NOT lançar exceção quando executado fora da thread da UI.

#### Scenario: Refresh token expirado ou inválido
- **WHEN** o refresh proativo ou reativo falha porque o refresh token expirou ou foi rejeitado
- **THEN** o estado de autenticação é limpo, o monitoramento é parado e o usuário é redirecionado para `/login` com notificação

#### Scenario: Falha de renovação fora da UI
- **WHEN** a renovação falha em uma thread sem UI ou request Vaadin atual
- **THEN** `SecurityContextHolder` e os tokens são limpos sem lançar exceção
