# UC-058 - Refresh Token View

## Identificador
UC-058

## Objetivo
Gerenciar a renovação automática do token de acesso (JWT) antes de sua expiração, incluindo monitoramento proativo, renovação reativa após erro 401, interceptador Feign com retry, controle de concorrência e fallback de logout quando o refresh token expira ou falha.

## Rastreabilidade
- Fonte: Novo CDU para revisão de segurança da camada view (ia-core-security-view)
- Artefato OpenSpec: change `2026-12-07-revisao-seguranca-ia-core`, tasks T-003, T-004, T-007
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-SEC-002, RN-VIEW-SEC-005
- TC vinculados: TC-CDU058

## Atores
- Usuário Final (autenticado)
- Sistema (monitoramento proativo)

## Pré-condições
- Usuário autenticado com access token e refresh token válidos
- `TokenRefreshManager` inicializado com `AuthenticationDetails`

## Pós-condições
- Access token renovado antes da expiração (fluxo proativo) ou após 401 (fluxo reativo)
- Ou: logout forçado com limpeza de estado e redirecionamento para `/login` (fluxo de exceção)

## Fluxo principal
1. `TokenRefreshManager` inicia monitoramento via `java.util.Timer` a cada 1 minuto.
2. A cada verificação, `shouldRefreshToken()` compara a expiração real do JWT (claim `exp`) com o tempo atual + threshold (5 minutos).
3. Se dentro do threshold, sistema chama `AuthenticationDetails.refreshAccessToken()`.
4. Serviço renova o access token e retorna novo `JwtAuthenticationResponseDTO`.
5. Sistema atualiza `AuthenticationDetails.authentication` com o novo token.
6. Usuário continua navegando sem interrupção.

## Fluxos alternativos
- **AF-1 (Token não próximo de expiração):** `shouldRefreshToken()` retorna false; nenhuma renovação é disparada.
- **AF-2 (Concorrência de requisições):** Múltiplas requisições 401 simultâneas aguardam o lock; apenas uma executa o refresh; as outras reutilizam o novo token.

## Fluxos de exceção
- **EX-1 (Refresh token expirado):** `refreshAccessToken()` lança exceção; fallback de logout é invocado (notificação + redirecionamento para `/login`).
- **EX-2 (Falha de rede durante refresh):** Exceção é capturada; fallback de logout é invocado após tentativas esgotadas.
- **EX-3 (Sem refresh token disponível):** `hasRefreshToken()` retorna false; monitoramento proativo não inicia; usuário permanece autenticado até o access token expirar.

## Regras de negócio
- RN-VIEW-SEC-002: Renovação de JWT deve ocorrer antes da expiração, com threshold configurável.
- RN-VIEW-SEC-005: Falha na renovação deve forçar logout limpo com notificação.

## Casos de teste
- TC-CDU058: Cenários de refresh token (renovação proativa, reativa após 401, refresh expirado, falha de rede, token não próximo de expiração)

## Nível de confiança
🟡 INFERRED (baseado em `TokenRefreshManager.java` existente, que tem `shouldRefreshToken()` sempre retornando true — gap identificado)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
