# Spec: Refatoração JwtManager com JwtUtil centralizado

## Requisitos funcionais

### RF-001 — JwtUtil como utilitário estático centralizado

Criar classe `JwtUtil` em `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtUtil.java` com métodos estáticos públicos para operações comuns de JWT, incluindo ao menos:
- Construir `SecretKey` a partir de uma string base64.
- Extrair `subject` (userCode) de um token JWT.
- Extrair qualquer `claim` de um token JWT.
- Validar a assinatura de um token JWT.
- Extrair a data de expiração de um token JWT.
- Validar se um token não está expirado.

### RF-002 — Métodos default em JwtManager delegando a JwtUtil

A interface `JwtManager` deve conter métodos `default` que deleguem a `JwtUtil`, reduzindo a duplicação de lógica nas implementações. Exemplos:
- `default long getExpirationFromToken(String token)` delega a `JwtUtil.getExpirationFromToken(token)`.
- Outros métodos conforme adequado.

### RF-003 — Migração de JwtManager para security-service-model

A interface `JwtManager` deve ser movida de `ia-core-security-model/src/main/java/com/ia/core/security/model/authentication/JwtManager.java` para `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtManager.java`.

### RF-004 — JwtCoreViewManager na camada view

Criar classe `JwtCoreViewManager` em `ia-core-security-view/src/main/java/com/ia/core/security/service/authentication/JwtCoreViewManager.java` implementando `JwtManager`, delegando toda a lógica de JWT para `JwtUtil`.

### RF-005 — Bean JwtCoreViewManager registrado na view

Registrar `JwtCoreViewManager` como bean Spring na configuração de segurança da view (ex: `CoreRestSecurityConfig` ou config específica de view), de modo que `TokenRefreshManager`, `JwtUserProvider` e `AuthenticationDetails` possam injetá-lo diretamente.

### RF-006 — JwtCoreManager delega a JwtUtil

Atualizar `JwtCoreManager` (em `ia-core-security-service/authentication/`) para que seus métodos deleguem a `JwtUtil` para operações comuns (ex: extração de expiração, validação de assinatura), mantendo apenas a lógica específica de orquestração na própria classe.

### RF-007 — Atualização de importações

Todas as classes que importam `com.ia.core.security.model.authentication.JwtManager` devem ser atualizadas para importar de `com.ia.core.security.service.model.authentication.JwtManager`.

## Requisitos não funcionais

- **ADR-014**: Javadoc completo em classes e interfaces públicas.
- **ADR-021**: Lombok para boilerplate (se aplicável).
- **ADR-028**: JWT para autenticação stateless.
- **Princípio de simplicidade**: Não adicionar complexidade desnecessária; manter `JwtUtil` como uma classe utilitária pura (construtor privado, métodos estáticos).

## Rastreabilidade com OpenSpec specs existentes

Nenhuma spec OpenSpec existente relacionada diretamente a esta mudança.

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".
