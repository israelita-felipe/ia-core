# Referências AIUP: JwtCoreViewManager com ConfigurationManager

Este documento vincula a change OpenSpec aos artefatos canônicos AIUP em `docs/`.

## CDU (Casos de Uso)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| UC-015 — Manter Security | `docs/use_cases/UC-015-manter-security.md` | CDU principal de segurança que abrange autenticação JWT. |

## RN (Regras de Negócio)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| RN-AutenticacaoJWT | `docs/business-rules/RN-AutenticacaoJWT.md` | Regra de negócio para autenticação stateless baseada em JWT. |

## TC (Casos de Teste)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| TC-CDU015-cdu015-manter-security | `docs/test_cases/TC-CDU015-cdu015-manter-security.md` | Casos de teste vinculados a UC-015 e RN-AutenticacaoJWT. |

## Rastreabilidade bidirecional

- Change OpenSpec → `openspec/changes/jwtcoreviewmanager-configurationmanager/`
- Tasks OpenSpec → `tasks.md` (T-001 a T-005)
- Código → `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtCoreViewManager.java`
