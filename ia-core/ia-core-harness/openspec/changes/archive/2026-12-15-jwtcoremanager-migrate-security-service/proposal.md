# Proposta: Migrar JwtCoreManager para security-service/authentication

## Objetivo

Migrar `JwtCoreManager` de `ia-core-security-model` para `ia-core-security-service/authentication`, substituindo a injeção de secret via `@Value("${jwt.secret}")` por injeção de `SecurityConfigurationProvider` via construtor. O secret é obtido através de `securityConfigurationProvider.getSecurityProperties().getJwt().getSecret()`.

## Contexto

Atualmente `JwtCoreManager` está em `ia-core-security-model` e injeta o secret JWT via `@Value("${jwt.secret}")`, o que:
- Acopla a classe a uma propriedade Spring específica
- Não permite validação centralizada via `SecurityConfigurationProvider`
- Não segue o padrão `*ModuleProperties` + `ConfigurationProvider` adotado pelo framework

## Escopo

### Incluído
- Criar `JwtCoreManager` em `ia-core-security-service/src/main/java/com/ia/core/security/service/authentication/`
- Excluir `JwtCoreManager` de `ia-core-security-model`
- Atualizar imports em `CoreRestSecurityConfig`, `CoreJwtAuthenticationFilter`, `CoreJwtAuthenticationService`, `CoreSecurityServiceConfiguration`
- Adicionar dependências jjwt ao `pom.xml` do `ia-core-security-service`

### Excluído
- Alteração na interface `JwtManager` (permanece no model)
- Alteração em `AuthenticationRequest`, `AuthenticationResponse`, `JwtToken`, `TokenValidationResult` (permanecem no model)

## Critérios de aceite
1. `JwtCoreManager` existe apenas em `ia-core-security-service/.../authentication/`
2. `JwtCoreManager` injeta `SecurityConfigurationProvider` via construtor
3. `JwtCoreManager` obtém secret via `securityConfigurationProvider.getSecurityProperties().getJwt().getSecret()`
4. Nenhum código de produção importa `com.ia.core.security.model.authentication.JwtCoreManager`
5. Compilação e testes passam

## Rastreabilidade AIUP
- CDU: `docs/use_cases/UC-015-manter-security.md`
- RN: `docs/business-rules/RN-AutenticacaoJWT.md`
