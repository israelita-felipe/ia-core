# UC-084 - Substituicao JwtManager por JwtUtil na View

## Identificador
UC-084

## Objetivo
Substituir a dependência da interface `JwtManager` pela classe utilitária estática `JwtUtil` na camada `ia-core-security-view`, removendo a classe `JwtCoreViewManager` e obtendo o segredo JWT da variável de ambiente `JWT_SECRET`.

## Rastreabilidade
- Fonte: Mudança de refatoração de segurança da camada view (ia-core-security-view)
- Artefato OpenSpec: change `2026-12-15-substituicao-jwtmanager-por-jwtutil-security-view`, tasks T-001 a T-009
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-SEC-006
- TC vinculados: TC-CDU084-cdu084-substituicao-jwtutil-view

## Atores
- Desenvolvedor da camada view (ia-core-security-view)
- Aplicação consumidora do ia-core (sobrescreve property Maven)

## Pré-condições
- Módulo `ia-core-security-service-model` disponível com classe `JwtUtil`
- Variável de ambiente `JWT_SECRET` definida (ou property Maven `ia.core.security.jwt.secret` sobrescrita)

## Pós-condições
- `JwtCoreViewManager` removido do código-fonte
- `JwtUserProvider`, `AuthenticationDetails` e `TokenRefreshManager` usam `JwtUtil` diretamente
- Nenhuma referência a `JwtManager` permanece na camada view (exceto imports de interface, se houver)
- Segredo JWT obtido via `System.getenv("JWT_SECRET")`

## Fluxo principal
1. Aplicação define a variável de ambiente `JWT_SECRET` com o segredo Base64 do JWT.
2. `JwtUtil.getJwtSecret()` lê o valor da variável de ambiente `JWT_SECRET`.
3. `JwtUtil.getSigningKey()` constrói a `SecretKey` a partir do segredo.
4. `JwtUserProvider.get(response)` extrai userCode, userName e funcionalidades do token usando `JwtUtil` estaticamente.
5. `TokenRefreshManager.shouldRefreshToken()` verifica expiração usando `JwtUtil.extractExpiration()` com a chave de `JwtUtil.getSigningKey()`.
6. `AuthenticationDetails.createUser()` instancia `JwtUserProvider` sem parâmetros de `JwtManager`.

## Fluxos alternativos
- **AF-1 (Variável de ambiente não definida):** `JwtUtil.getJwtSecret()` lança `IllegalStateException` informando que `JWT_SECRET` não está definida.
- **AF-2 (Segredo inválido):** `JwtUtil.buildSecretKey()` lança `IllegalArgumentException` se o segredo não for Base64 válido ou tiver menos de 32 bytes.

## Fluxos de exceção
- **EX-1 (Token malformado):** `JwtUtil.extractSubject()`, `extractClaim()`, `extractExpiration()` retornam `null` / `-1` respectivamente.
- **EX-2 (Token expirado):** `JwtUtil.extractExpiration()` retorna a data de expiração extraída da exceção `ExpiredJwtException`.

## Regras de negócio
- RN-VIEW-SEC-006: Substituicao JwtManager por JwtUtil na View.

## Casos de teste
- TC-CDU084: Cenários de substituição JwtManager por JwtUtil (remoção de JwtCoreViewManager, uso de JwtUtil estático, leitura de JWT_SECRET, testes atualizados).

## Nível de confiança
🟢 CONFIRMED (extraído de código existente em `JwtCoreViewManager.java`, `JwtUserProvider.java`, `AuthenticationDetails.java`, `TokenRefreshManager.java` e `JwtUtil.java`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-15-substituicao-jwtmanager-por-jwtutil-security-view |
