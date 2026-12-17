# Tasks: Refatoração JwtManager com JwtUtil centralizado

- [x] T-001 — Criar JwtUtil em security-service-model/authentication [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-001; design.md seção 1
  - Descrição: Criar classe final `JwtUtil` com construtor privado e métodos estáticos públicos para operações comuns de JWT (buildSecretKey, extractSubject, extractClaim, validateSignature, extractExpiration, isTokenExpired).
  - Critérios de aceite:
    - Classe `JwtUtil` existe em `ia-core-security-service-model/.../authentication/`.
    - Construtor privado.
    - Métodos estáticos para as operações listadas.

- [x] T-002 — Adicionar métodos default em JwtManager delegando a JwtUtil [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-002; design.md seção 2
  - Descrição: Adicionar métodos `default` em `JwtManager` que deleguem para `JwtUtil` (ex: `getExpirationFromToken`).
  - Critérios de aceite:
    - `JwtManager` possui métodos default.
    - Métodos default delegam a `JwtUtil`.

- [x] T-003 — Migrar JwtManager para security-service-model [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-003; design.md seção 3
  - Descrição: Mover a interface `JwtManager` de `ia-core-security-model` para `ia-core-security-service-model/.../authentication/`. Excluir o arquivo antigo do model.
  - Critérios de aceite:
    - `JwtManager` existe apenas em `ia-core-security-service-model/.../authentication/`.
    - Arquivo antigo excluído do model.
    - Nenhum código de produção importa `com.ia.core.security.model.authentication.JwtManager`.

- [x] T-004 — Criar JwtCoreViewManager implementando JwtManager na camada view [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-004; design.md seção 4
  - Descrição: Criar `JwtCoreViewManager` em `ia-core-security-view/.../authentication/` implementando `JwtManager`, delegando toda a lógica para `JwtUtil`. Declarar como bean Spring.
  - Critérios de aceite:
    - Classe `JwtCoreViewManager` existe na view.
    - Implementa `JwtManager`.
    - Delega para `JwtUtil`.
    - Registrada como bean Spring.

- [x] T-005 — Registrar bean JwtCoreViewManager na configuração de segurança da view [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-005; design.md seção 5
  - Descrição: Declarar `JwtCoreViewManager` como bean na configuração de segurança da view (ex: `CoreRestSecurityConfig` ou config específica de view), de modo que `TokenRefreshManager`, `JwtUserProvider` e `AuthenticationDetails` possam injetá-lo.
  - Critérios de aceite:
    - Bean `JwtCoreViewManager` registrado na view.
    - `TokenRefreshManager`, `JwtUserProvider`, `AuthenticationDetails` injetam `JwtManager` do bean da view.

- [x] T-006 — Atualizar JwtCoreManager (service) para delegar a JwtUtil [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-006; design.md seção 6
  - Descrição: Atualizar `JwtCoreManager` para delegar operações comuns de JWT (expiração, validação de assinatura, extração de claims) a `JwtUtil`.
  - Critérios de aceite:
    - `JwtCoreManager` delega a `JwtUtil` para operações comuns.
    - Lógica específica de orquestração mantida na própria classe.

- [x] T-007 — Atualizar importações de JwtManager em todas as camadas [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md RF-007; design.md seção 7
  - Descrição: Atualizar imports em `TokenRefreshManager`, `JwtUserProvider`, `AuthenticationDetails`, `CoreRestSecurityConfig`, `CoreJwtAuthenticationFilter`, `CoreJwtAuthenticationService`, `CoreSecurityServiceConfiguration` e testes para apontar para `com.ia.core.security.service.model.authentication.JwtManager`.
  - Critérios de aceite:
    - Nenhum código importa `com.ia.core.security.model.authentication.JwtManager`.
    - Todos importam `com.ia.core.security.service.model.authentication.JwtManager`.

- [x] T-008 — Executar testes e validar compilação [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md critérios de aceite
  - Descrição: Executar `mvn test -pl ia-core-security-model,ia-core-security-service-model,ia-core-security-service,ia-core-security-view,ia-core-rest -am` e verificar que todos os testes passam.
  - Critérios de aceite:
    - Compilação sem erros em todos os módulos afetados.
    - Todos os testes passam.
