# Tasks: JwtCoreViewManager com ConfigurationManager

- [ ] T-001 — Modificar JwtCoreViewManager para receber ConfigurationManager via construtor [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md objetivo; design.md seção 1
  - Descrição: Alterar construtor de `JwtCoreViewManager` para receber `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` via injeção de dependência. Remover `@Value("${ia-core.security.jwt.secret}")`.
  - Critérios de aceite:
    - Construtor recebe `ConfigurationManager`.
    - `@Value` removido.

- [ ] T-002 — Buscar jwt.secret via ConfigurationManager no JwtCoreViewManager [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-002; design.md seção 1
  - Descrição: No construtor/inicialização, chamar `configurationManager.getConfiguracoesModulo(SecurityModel.NAME)`, filtrar por `SecurityPropertiesConstants.JWT_SECRET`, obter o valor e construir `signingKey` via `JwtUtil.buildSecretKey(secret)`.
  - Critérios de aceite:
    - Busca configurações do módulo SecurityModel.NAME.
    - Filtra por SecurityPropertiesConstants.JWT_SECRET.
    - Constrói SecretKey com o valor obtido.
    - Lança IllegalArgumentException se não encontrar ou estiver em branco.

- [ ] T-003 — Configurar bean ConfigurationManager como bean Spring (se necessário) [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 2
  - Descrição: Criar/verificar configuração Spring que expoe `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` como bean para injeção no `JwtCoreViewManager`.
  - Critérios de aceite:
    - Bean `ConfigurationManager` disponível para injeção.
    - `JwtCoreViewManager` recebe o bean via construtor.

- [ ] T-004 — Atualizar testes de JwtCoreViewManager [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 1
  - Descrição: Atualizar testes existentes para usar `ConfigurationManager` mockado em vez de `@Value`.
  - Critérios de aceite:
    - Testes compilam e passam.
    - Nenhuma referência a `@Value("${ia-core.security.jwt.secret}")` nos testes.

- [ ] T-005 — Executar testes e validar compilação [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md critérios de aceite
  - Descrição: Executar `mvn compile -pl ia-core-security-view -am` e testes do módulo.
  - Critérios de aceite:
    - Compilação sem erros.
    - Testes passam.
