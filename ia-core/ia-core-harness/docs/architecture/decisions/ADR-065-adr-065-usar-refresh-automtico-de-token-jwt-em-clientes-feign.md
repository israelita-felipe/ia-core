---
adr: ADR-065
title: adr-065:-usar-refresh-automático-de-token-jwt-em-clientes-feign
status: Aceito
deciders: Bearer <token>`.
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-065
title: "ADR-065: Usar Refresh Automático de Token JWT em Clientes Feign"
status: Aceito
deciders: Bearer <token>`.
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-065: Usar Refresh Automático de Token JWT em Clientes Feign

## Status

✅ Aceito

## Contexto

O projeto `ia-core` e os projetos baseados nele (como Biblia) utilizam OpenFeign para comunicação entre a camada de view (Vaadin) e a API REST. As requisições Feign incluem o token JWT atual no header `Authorization: Bearer <token>`.

Quando o access token expira, o REST retorna `401 Unauthorized` ou `403 Forbidden` com header `x-service-error-invalid-token`. O `FeignErrorDecoder` já converte esses erros em `ExpiredJwtException` ou `ServiceException`.

O fluxo atual obriga o usuário a fazer login novamente quando o token expira, mesmo que exista um refresh token válido armazenado na sessão (`AuthenticationDetails`). Isso degrada a experiência do usuário em aplicações Vaadin de longa duração.

O `ia-core` já possui:
- Endpoint `POST /api/auth/refresh` para troca de refresh token por novo access token (ADR-042).
- `AuthenticationDetails.refreshAccessToken()` para executar o refresh na camada view.
- `FeignErrorDecoder` que detecta token inválido via header `x-service-error-invalid-token`.

## Decisão

Implementar refresh automático de token JWT no lado do cliente Feign quando uma requisição falhar por token expirado ou inválido.

### Mecanismo

1. **InvocationHandler customizado para refresh**: `RefreshTokenFeignInvocationHandler` tenta refresh automático quando detecta `ExpiredJwtException` ou token inválido.
2. **InvocationHandler customizado para logout**: `ExpiredTokenFeignInvocationHandler` realiza logout quando o refresh não é possível ou não foi realizado.
3. **Detecção de falha**: Capturar `ExpiredJwtException` e `RuntimeException` com indicação de token inválido.
4. **Refresh automático**: Chamar `AuthenticationManager.refreshAccessToken()` usando o refresh token armazenado em `AuthenticationDetails`.
5. **Atualização do token**: O `AuthenticationDetails` já atualiza o token no `SecurityContext` via `setAuthentication()`.
6. **Retentativa**: Reexecutar a chamada Feign original uma única vez com o novo token.
7. **Fallback**: Se o refresh falhar (refresh token também expirado) ou se a retentativa falhar, o `ExpiredTokenFeignInvocationHandler` realiza logout e recarrega a página ou limpa o contexto de segurança.

### Integração com Feign

```java
@Bean
@Override
public Builder feignBuilder() {
    Builder builder = super.feignBuilder();

    InvocationHandlerFactory defaultFactory = new InvocationHandlerFactory.Default();

    RefreshTokenFeignInvocationHandlerFactory refreshFactory =
            new RefreshTokenFeignInvocationHandlerFactory(
                    defaultFactory,
                    authenticationDetailsProvider,
                    authenticationManager
            );

    ExpiredTokenFeignInvocationHandlerFactory expiredTokenFactory =
            new ExpiredTokenFeignInvocationHandlerFactory(
                    refreshFactory,
                    authenticationDetailsProvider,
                    authenticationManager
            );

    builder.invocationHandlerFactory(expiredTokenFactory);

    return builder;
}
```

### Comportamento

| Cenário | Ação |
|---------|------|
| Requisição bem-sucedida | Retorna resultado normalmente |
| Token expirado + refresh OK | Atualiza token, retenta, retorna resultado |
| Token expirado + refresh falhou | Realiza logout e recarrega página |
| Token expirado + refresh OK + retentativa falhou | Realiza logout e recarrega página |
| Outro erro (não token) | Propaga exceção original diretamente |

## Detalhes

### ADRs e RFCs Relacionados

- **ADR-042**: Define o fluxo de refresh token via endpoint `/api/auth/refresh`.
- **ADR-043**: Padroniza JWT para autenticação, incluindo claims e algoritmos.
- **ADR-028**: Define JWT para autenticação stateless.
- **ADR-051**: Semântica HTTP RFC 9110 — `401 Unauthorized` para credenciais ausentes ou expiradas.
- **RFC 6749**: OAuth 2.0 Authorization Framework — seção 6 sobre refresh tokens.
- **RFC 6750**: Bearer Token Usage — envio de access tokens no header `Authorization`.
- **RFC 8725**: JWT Best Current Practices — melhores práticas para implementação de JWT.

### Padrões de Projeto

- **Chain of Responsibility**: `RefreshTokenFeignInvocationHandler` tenta refresh; se falhar, propaga para `ExpiredTokenFeignInvocationHandler` realizar logout.
- **Decorator / Wrapper**: Ambos os handlers decoram o `InvocationHandler` padrão do Feign adicionando comportamento de autenticação sem alterar o handler original.
- **Factory**: `RefreshTokenFeignInvocationHandlerFactory` e `ExpiredTokenFeignInvocationHandlerFactory` encapsulam a criação dos handlers decorados.
- **Provider**: `ObjectProvider<AuthenticationDetails>` garante acesso à instância da sessão atual (escopo `@VaadinSessionScope`).

### Escopo de Aplicação

- Aplica-se a todos os clientes Feign do módulo `biblia-view` (e outros módulos view que estendam `FeignConfig`).
- Aplica-se apenas a erros de autenticação por token expirado/inválido.
- Não interfere em erros de negócio, validação ou outros erros HTTP.

### Limitações

- Refresh é tentado apenas uma vez por requisição falha.
- Se o refresh token também estiver expirado, o usuário é redirecionado para login.
- O mecanismo depende do header `x-service-error-invalid-token` ou da exceção `ExpiredJwtException` lançada pelo backend.
- O `AuthenticationDetails` deve estar disponível no contexto Spring (sessão Vaadin ativa).

## Consequências

### Positivas

- ✅ Experiência do usuário melhorada — não precisa reautenticar manualmente quando o access token expira.
- ✅ Transparência — o refresh acontece automaticamente antes de propagar erros.
- ✅ Aderência aos ADRs existentes — reusa endpoints, serviços e beans já definidos.
- ✅ Padronizado — aplica-se a todos os clientes Feign via configuração central.
- ✅ Seguro — se o refresh falhar, a exceção é propagada e o fluxo formal de login é preservado.

### Negativas

- ❌ Overhead mínimo — uma chamada adicional ao endpoint de refresh em caso de token expirado.
- ❌ Complexidade adicional no ciclo de vida do Feign.
- ❌ Dependência de `AuthenticationDetails` estar disponível no contexto da requisição.

## Confirmação de Implementação

- `RefreshTokenFeignInvocationHandler` intercepta `ExpiredJwtException` e `RuntimeException` com indicação de token inválido, tenta refresh e retenta.
- `ExpiredTokenFeignInvocationHandler` intercepta exceções não recuperadas por refresh e realiza logout/limpeza do contexto.
- `RefreshTokenFeignInvocationHandlerFactory` e `ExpiredTokenFeignInvocationHandlerFactory` encapsulam a criação dos handlers decorados.
- `BibliaFeignConfig` integra ambas as factories no `Feign.Builder` em cadeia.
- `BibliaAppShell.handleError()` não trata mais `ExpiredJwtException` para logout.
- Testes unitários cobrem: sucesso sem refresh, refresh com sucesso, refresh com falha, sem refresh token disponível, retentativa com falha, logout por token expirado, logout por token inválido, propagação de outros erros.
- Nenhum teste existente quebrado.

## Referências

1. **ADR-042 — OAuth 2.0 for Refresh Token Flow**
2. **ADR-043 — JWT Tokens for Authentication**
3. **ADR-028 — JWT for Stateless Authentication**
4. **ADR-051 — HTTP Semantics RFC 9110**
5. **RFC 6749 — OAuth 2.0 Authorization Framework**
6. **RFC 6750 — OAuth 2.0 Bearer Token Usage**
7. **RFC 8725 — JSON Web Token Best Current Practices**
8. **Spring Cloud OpenFeign — InvocationHandlerFactory**
9. **Feign — ErrorDecoder e RequestInterceptor**
10. **SecurityUtils — Logout e limpeza de contexto de segurança**

## Data

2026-08-05

## Revisores

- Team Lead
- Architect
- Senior Developers
