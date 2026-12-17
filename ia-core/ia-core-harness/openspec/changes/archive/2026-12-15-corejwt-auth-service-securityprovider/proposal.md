# Proposta: CoreJwtAuthenticationService com SecurityConfigurationProvider

## Objetivo

Modificar `CoreJwtAuthenticationService` para receber `SecurityConfigurationProvider` via construtor (Lombok `@RequiredArgsConstructor`) e usar propriedades de `SecurityConfigurationProvider` para `getExpirationTime()` e `getRefreshExpirationTime()`. Adicionar propriedade `refreshExpiration` a `SecurityProperties` e `SecurityPropertiesConstants` se não existir.

## Contexto

Atualmente `CoreJwtAuthenticationService` usa constantes hardcoded (`TOKEN_EXPIRATION_HOURS = 1`, `REFRESH_TOKEN_EXPIRATION_DAYS = 7`) para expiração de tokens. Estas devem vir das propriedades configuradas via `SecurityConfigurationProvider`.

## Escopo

### Incluído
- Adicionar `SecurityConfigurationProvider` como campo final em `CoreJwtAuthenticationService`
- `getExpirationTime()` retorna `securityConfigurationProvider.getSecurityProperties().getJwt().getExpiration()`
- `getRefreshExpirationTime()` retorna `securityConfigurationProvider.getSecurityProperties().getJwt().getRefreshExpiration()`
- Adicionar `refreshExpiration` a `SecurityProperties.JwtConfig` (default 604800000L = 7 dias)
- Adicionar `JWT_REFRESH_EXPIRATION = "security.jwt.refresh-expiration"` a `SecurityPropertiesConstants`
- Validar e aplicar `refreshExpiration` em `SecurityConfigurationProvider`
- Atualizar `CoreSecurityServiceConfiguration @Bean` para injetar `SecurityConfigurationProvider`

### Excluído
- Constantes hardcoded `TOKEN_EXPIRATION_HOURS` e `REFRESH_TOKEN_EXPIRATION_DAYS`

## Critérios de aceite

1. `CoreJwtAuthenticationService` tem campo `securityConfigurationProvider` injetado via construtor
2. `getExpirationTime()` usa `securityConfigurationProvider.getSecurityProperties().getJwt().getExpiration()`
3. `getRefreshExpirationTime()` usa `securityConfigurationProvider.getSecurityProperties().getJwt().getRefreshExpiration()`
4. `SecurityProperties.JwtConfig` tem campo `refreshExpiration` com default 604800000L
5. `SecurityPropertiesConstants` tem constante `JWT_REFRESH_EXPIRATION = "security.jwt.refresh-expiration"`
6. `SecurityConfigurationProvider.validar()` valida a nova chave
7. `SecurityConfigurationProvider.aplicar()` aplica a nova chave
8. `SecurityConfigurationProvider.buildConfigurations()` e `createProperties()` incluem a nova chave
9. Compilação sem erros
10. Testes passam

## Rastreabilidade AIUP

- CDU: `docs/use_cases/UC-015-manter-security.md`
- RN: `docs/business-rules/RN-AutenticacaoJWT.md`
