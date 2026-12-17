# Referências AIUP: Refatoração JwtManager com JwtUtil centralizado

Este documento vincula a change OpenSpec aos artefatos canônicos AIUP em `docs/`. A change OpenSpec apenas referencia; não duplica nem move as fontes de verdade.

## CDU (Casos de Uso)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| UC-047 — DTOs e Mappers LLM | `docs/use_cases/UC-047-dtos-mappers-llm.md` | Não diretamente relacionada; mantida como referência de estrutura de change LLM existente. |
| UC-015 — Manter Security | `docs/use_cases/UC-015-manter-security.md` | CDU principal de segurança que abrange autenticação JWT, configuração de tokens e regras de JWT. |

## RN (Regras de Negócio)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| RN-AutenticacaoJWT | `docs/business-rules/RN-AutenticacaoJWT.md` | Define a regra de negócio para autenticação stateless baseada em JWT, incluindo validação de tokens, expiração e uso de `CoreJwtAuthenticationFilter` e `TokenService`. Diretamente relacionada à refatoração de `JwtManager`. |

## TC (Casos de Teste)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| TC-CDU015-cdu015-manter-security | `docs/test_cases/TC-CDU015-cdu015-manter-security.md` | Casos de teste vinculados a UC-015 e RN-AutenticacaoJWT, cobrindo fluxo principal e exceções de segurança. |

## OpenSpec specs relacionadas (não canônicos AIUP)

Nenhuma spec OpenSpec existente relacionada diretamente a esta mudança.

## Rastreabilidade bidirecional

- Change OpenSpec → `openspec/changes/jwtmanager-refactor-jwtutil/`
- Tasks OpenSpec → `tasks.md` (T-001 a T-008)
- Código → `ia-core-security-service-model/.../authentication/JwtUtil.java`, `ia-core-security-service-model/.../authentication/JwtManager.java`, `ia-core-security-service/.../authentication/JwtCoreManager.java`, `ia-core-security-view/.../authentication/JwtCoreViewManager.java`, entre outros.
- Testes → `ia-core-security-service-model/src/test/...`, `ia-core-security-service/src/test/...`, `ia-core-security-view/src/test/...`, `ia-core-rest/src/test/...`
