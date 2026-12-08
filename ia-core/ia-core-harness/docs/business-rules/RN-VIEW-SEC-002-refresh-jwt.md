# RN-VIEW-SEC-002

## Visão Geral
Define as regras para renovação automática do token JWT (access token) na camada view, incluindo monitoramento proativo com threshold baseado na expiração real do token, renovação reativa após erro 401, controle de concorrência e fallback quando o refresh token expira.

## Referência
- **CDU**: UC-058 (Refresh Token View)
- **Service**: ia-core-security-view / com.ia.core.security.view.authentication.TokenRefreshManager
- **Módulo**: ia-core-security-view
- **Regra**: VIEW-SEC-002

## Regra

### VIEW-SEC-002 - Renovação de JWT com threshold e controle de concorrência
- **Nome**: Renovação de JWT com threshold e controle de concorrência
- **Descrição**: Garante que o access token seja renovado antes de expirar, usando a expiração real do JWT (claim exp) e um threshold configurável (padrão 5 minutos). A renovação reativa ocorre após erro 401 com controle de concorrência (uma renovação por vez).
- **Severidade**: CRÍTICO
- **Referência CDU**: UC-058-Refresh-Token-View

## Critérios
- O access token deve ser renovado proativamente quando estiver dentro do threshold de expiração.
- O threshold é baseado na expiração real do JWT (claim exp), não em tempo fixo desde a emissão.
- O intervalo de verificação do monitoramento proativo é de 1 minuto.
- A renovação reativa é disparada ao receber resposta HTTP 401.
- O controle de concorrência usa um lock para garantir que apenas uma renovaçãoExecute por vez.
- Requisições concorrentes que recebem 401 aguardam o lock e reutilizam o novo token.
- Se o refresh token estiver expirado ou inválido, o fallback de logout é invocado (RN-VIEW-SEC-005).
- Se não houver refresh token disponível, o monitoramento proativo não inicia.

## Padrão de implementação
A renovação é implementada em `TokenRefreshManager.java` (monitoramento proativo e reativo) e em um novo `JwtRefreshInterceptor` (Feign `RequestInterceptor`) que intercepta 401, dispara `AuthenticationDetails.refreshAccessToken()` dentro de um `ReentrantLock`, e repete a requisição original.

## Referências
- Classe: `com.ia.core.security.view.authentication.TokenRefreshManager`
- Classe: `com.ia.core.security.view.authentication.AuthenticationDetails`
- Classe (nova): `com.ia.core.security.view.authentication.JwtRefreshInterceptor`
- Modelo: `com.ia.core.security.model.authentication.JwtToken`
- Nível de confiança: 🟡 INFERRED (baseado em `TokenRefreshManager.java` existente com `shouldRefreshToken()` sempre retornando true — gap identificado)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
