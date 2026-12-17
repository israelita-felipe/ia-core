# Tasks: CoreJwtAuthenticationService com SecurityConfigurationProvider

- [x] T-001 — Adicionar SecurityConfigurationProvider ao construtor de CoreJwtAuthenticationService [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md objetivo; design.md seção 1
  - Descrição: Adicionar campo `private final SecurityConfigurationProvider securityConfigurationProvider` a `CoreJwtAuthenticationService`. O `@RequiredArgsConstructor` existente incluirá o novo campo.
  - Critérios de aceite:
    - Campo `securityConfigurationProvider` presente.
    - Construtor injeta `SecurityConfigurationProvider`.

- [x] T-002 — Adicionar propriedade refreshExpiration a SecurityProperties [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 2
  - Descrição: Adicionar `private long refreshExpiration = 604800000L` a `SecurityProperties.JwtConfig` com Javadoc.
  - Critérios de aceite:
    - Campo `refreshExpiration` existe com default 604800000L.
    - Getter/setter via Lombok.

- [x] T-003 — Adicionar constante JWT_REFRESH_EXPIRATION a SecurityPropertiesConstants [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 3
  - Descrição: Adicionar `public static final String JWT_REFRESH_EXPIRATION = "security.jwt.refresh-expiration";`.
  - Critérios de aceite:
    - Constante existe com valor correto.
    - Javadoc presente.

- [x] T-004 — Atualizar getExpirationTime e getRefreshExpirationTime para usar SecurityConfigurationProvider [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 1
  - Descrição: `getExpirationTime()` retorna `securityConfigurationProvider.getSecurityProperties().getJwt().getExpiration()`. `getRefreshExpirationTime()` retorna `securityConfigurationProvider.getSecurityProperties().getJwt().getRefreshExpiration()`. Remover constantes hardcoded.
  - Critérios de aceite:
    - Métodos usam o provedor.
    - Nenhuma constante hardcoded de expiração.

- [x] T-005 — Validar e aplicar refreshExpiration em SecurityConfigurationProvider + atualizar CoreSecurityServiceConfiguration [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seções 4-5
  - Descrição: Adicionar `JWT_REFRESH_EXPIRATION` a `ALLOWED_CHAVES`, validar em `validar()`, aplicar em `aplicar()`, registrar em `buildConfigurations()` e `createProperties()`. Atualizar `@Bean authenticationService()` para injetar `SecurityConfigurationProvider`.
  - Critérios de aceite:
    - Validação > 0 para refreshExpiration.
    - Aplicação via setRefreshExpiration.
    - Registro em buildConfigurations e createProperties.
    - @Bean passa SecurityConfigurationProvider.

- [x] T-006 — Executar testes e validar [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md critérios de aceite
  - Descrição: Executar `mvn test -pl ia-core-security-service` e verificar que todos os testes passam.
  - Critérios de aceite:
    - Compilação sem erros.
    - Todos os testes passam.
