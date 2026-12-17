# Spec: CoreJwtAuthenticationService com SecurityConfigurationProvider

## Requisitos funcionais

### RF-001 — SecurityConfigurationProvider via construtor

`CoreJwtAuthenticationService` deve receber `SecurityConfigurationProvider` como parâmetro de construtor, injetado via Lombok `@RequiredArgsConstructor`.

### RF-002 — getExpirationTime usa propriedade configurada

`getExpirationTime()` deve retornar `securityConfigurationProvider.getSecurityProperties().getJwt().getExpiration()`.

### RF-003 — getRefreshExpirationTime usa propriedade configurada

`getRefreshExpirationTime()` deve retornar `securityConfigurationProvider.getSecurityProperties().getJwt().getRefreshExpiration()`.

### RF-004 — Propriedade refreshExpiration em SecurityProperties

`SecurityProperties.JwtConfig` deve ter campo `refreshExpiration` com default `604800000L` (7 dias em ms).

### RF-005 — Constante JWT_REFRESH_EXPIRATION

`SecurityPropertiesConstants` deve ter constante `JWT_REFRESH_EXPIRATION = "security.jwt.refresh-expiration"`.

### RF-006 — Validação e aplicação em SecurityConfigurationProvider

`SecurityConfigurationProvider` deve validar (`validar()`) e aplicar (`aplicar()`) a chave `security.jwt.refresh-expiration`, e registrá-la em `buildConfigurations()` e `createProperties()`.

### RF-007 — Atualização de CoreSecurityServiceConfiguration

`@Bean authenticationService()` deve receber `SecurityConfigurationProvider` e repassá-lo para `CoreJwtAuthenticationService`.

## Requisitos não funcionais

- **ADR-014**: Javadoc completo.
- **ADR-028**: JWT para autenticação stateless.

## Rastreabilidade com OpenSpec specs existentes

Nenhuma.

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".

## Deltas

### MODIFIED Requirements

#### Scenario: RF-001 - SecurityConfigurationProvider via construtor
Dado que CoreJwtAuthenticationService precisa de SecurityConfigurationProvider
Quando o construtor é atualizado com @RequiredArgsConstructor
Então o campo securityConfigurationProvider é injetado

#### Scenario: RF-002 - getExpirationTime usa propriedade configurada
Dado que o método getExpirationTime existe
Quando ele usa securityConfigurationProvider.getSecurityProperties().getJwt().getExpiration()
Então o tempo de expiração vem da propriedade configurada

#### Scenario: RF-003 - getRefreshExpirationTime usa propriedade configurada
Dado que o método getRefreshExpirationTime existe
Quando ele usa securityConfigurationProvider.getSecurityProperties().getJwt().getRefreshExpiration()
Então o tempo de expiração do refresh vem da propriedade configurada

#### Scenario: RF-004 - Propriedade refreshExpiration em SecurityProperties
Dado que SecurityProperties.JwtConfig precisa de refreshExpiration
Quando o campo é adicionado com default 604800000L
Então a propriedade está disponível para configuração

#### Scenario: RF-005 - Constante JWT_REFRESH_EXPIRATION
Dado que SecurityPropertiesConstants precisa da nova chave
Quando a constante é adicionada com valor "security.jwt.refresh-expiration"
Então a chave pode ser usada em validações e aplicações

#### Scenario: RF-006 - Validação e aplicação em SecurityConfigurationProvider
Dado que SecurityConfigurationProvider processa chaves de configuração
Quando JWT_REFRESH_EXPIRATION é adicionado a ALLOWED_CHAVES, validar(), aplicar(), buildConfigurations() e createProperties()
Então a propriedade é completamente gerenciada pelo provedor

#### Scenario: RF-007 - Atualização de CoreSecurityServiceConfiguration
Dado que CoreSecurityServiceConfiguration cria o bean CoreJwtAuthenticationService
Quando o @Bean recebe SecurityConfigurationProvider e o repassa
Então o serviço é construído com todas as dependências

### ADDED Requirements

#### Scenario: RF-004 - refreshExpiration campo novo
Dado que SecurityProperties.JwtConfig não tinha refreshExpiration
Quando o campo é adicionado
Então a nova propriedade está disponível
