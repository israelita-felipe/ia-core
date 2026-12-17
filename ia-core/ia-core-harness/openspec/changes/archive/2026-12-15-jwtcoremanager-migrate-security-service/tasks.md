# Tasks: Migração JwtCoreManager para security-service/authentication

- [x] T-001 — Criar JwtCoreManager em security-service/authentication com SecurityConfigurationProvider [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md objetivo; design.md seção 1
  - Descrição: Criar `JwtCoreManager` em `ia-core-security-service/src/main/java/com/ia/core/security/service/authentication/` com construtor injetando `SecurityConfigurationProvider`, obtendo secret via `getSecurityProperties().getJwt().getSecret()`, implementando `JwtManager`, com Javadoc completo (ADR-014).
  - Critérios de aceite:
    - Classe `@Service` no pacote correto.
    - Construtor injeta `SecurityConfigurationProvider`.
    - Obtém secret via `getSecurityProperties().getJwt().getSecret()`.
    - Implementa `JwtManager`.

- [x] T-002 — Excluir JwtCoreManager antigo do model [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 2
  - Descrição: Excluir fisicamente `ia-core-security-model/src/main/java/com/ia/core/security/model/authentication/JwtCoreManager.java` e seus testes associados.
  - Critérios de aceite:
    - `JwtCoreManager.java` não existe mais no model.
    - Nenhum código de produção importa `com.ia.core.security.model.authentication.JwtCoreManager`.

- [x] T-003 — Atualizar imports em classes dependentes [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seções 3-6
  - Descrição: Atualizar imports em `CoreRestSecurityConfig`, `CoreJwtAuthenticationFilter`, `CoreJwtAuthenticationService`, `CoreSecurityServiceConfiguration` para apontar para `com.ia.core.security.service.authentication.JwtCoreManager`.
  - Critérios de aceite:
    - Nenhum arquivo importa `com.ia.core.security.model.authentication.JwtCoreManager`.
    - Todos importam `com.ia.core.security.service.authentication.JwtCoreManager`.

- [x] T-004 — Adicionar dependências jjwt ao pom.xml do security-service [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: design.md seção 1
  - Descrição: Adicionar dependências diretas `jjwt-api` (compile) e `jjwt-impl`/`jjwt-jackson` (runtime) ao `pom.xml` do `ia-core-security-service`.
  - Critérios de aceite:
    - `pom.xml` contém dependências jjwt.
    - Compilação bem-sucedida.

- [x] T-005 — Executar testes e validar [UC-015] [RN-AutenticacaoJWT] [TC-CDU015-cdu015-manter-security] docs/use_cases/UC-015-manter-security.md docs/business-rules/RN-AutenticacaoJWT.md docs/test_cases/TC-CDU015-cdu015-manter-security.md
  - Referências: proposal.md critérios de aceite
  - Descrição: Executar `mvn test -pl ia-core-security-model,ia-core-security-service,ia-core-rest -am` e verificar que todos os testes passam.
  - Critérios de aceite:
    - Compilação sem erros.
    - Todos os testes passam.
