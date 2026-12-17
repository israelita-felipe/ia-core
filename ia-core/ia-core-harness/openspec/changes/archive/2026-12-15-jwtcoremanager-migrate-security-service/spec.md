# Spec: Migração JwtCoreManager para security-service/authentication

## Requisitos funcionais

### RF-001 — JwtCoreManager em security-service/authentication

`JwtCoreManager` deve estar localizado em `ia-core-security-service/src/main/java/com/ia/core/security/service/authentication/`, anotado com `@Service`, implementando `JwtManager`.

### RF-002 — Injeção via SecurityConfigurationProvider

O construtor de `JwtCoreManager` deve injetar `SecurityConfigurationProvider` e obter o secret JWT via `securityConfigurationProvider.getSecurityProperties().getJwt().getSecret()`. Não deve usar `@Value("${jwt.secret}")`.

### RF-003 — Exclusão do model

A classe `JwtCoreManager` deve ser excluída de `ia-core-security-model/src/main/java/com/ia/core/security/model/authentication/`.

### RF-004 — Atualização de imports

Todas as classes que referenciam `JwtCoreManager` devem importar de `com.ia.core.security.service.authentication.JwtCoreManager`:
- `CoreRestSecurityConfig` (ia-core-rest)
- `CoreJwtAuthenticationFilter` (ia-core-rest)
- `CoreJwtAuthenticationService` (ia-core-security-service)
- `CoreSecurityServiceConfiguration` (ia-core-security-service)

### RF-005 — Dependências jjwt

O `pom.xml` do `ia-core-security-service` deve ter dependências diretas para `jjwt-api` (compile), `jjwt-impl` e `jjwt-jackson` (runtime).

## Requisitos não funcionais

- **ADR-014**: Javadoc completo em classes públicas.
- **ADR-021**: Lombok para boilerplate (se aplicável).
- **ADR-028**: JWT para autenticação stateless.

## Rastreabilidade com OpenSpec specs existentes

Nenhuma.

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".

## Deltas

### ADDED Requirements

#### Scenario: RF-001 - JwtCoreManager em security-service/authentication
Dado que a migração do JwtCoreManager está sendo executada
Quando a classe é criada em security-service/authentication
Então a classe está anotada com @Service e implementa JwtManager

#### Scenario: RF-002 - Injeção via SecurityConfigurationProvider
Dado que o construtor recebe SecurityConfigurationProvider
Quando o secret é obtido via getSecurityProperties().getJwt().getSecret()
Então o @Value("${jwt.secret}") não é mais usado

#### Scenario: RF-003 - Exclusão do model
Dado que a classe antiga está no model
Quando a migração é concluída
Então a classe JwtCoreManager não existe mais no model

#### Scenario: RF-004 - Atualização de imports
Dado que classes dependentes referenciam JwtCoreManager
Quando os imports são atualizados
Então todas apontam para com.ia.core.security.service.authentication.JwtCoreManager

### MODIFIED Requirements

#### Scenario: RF-005 - Dependências jjwt
Dado que o pom.xml do security-service precisa de jjwt
Quando as dependências são adicionadas
Então jjwt-api, jjwt-impl e jjwt-jackson estão disponíveis

### REMOVED Requirements

#### Scenario: RF-003 - JwtCoreManager do model
Dado que a classe antiga está no model
Quando a migração é concluída
Então o arquivo JwtCoreManager.java é removido do model
