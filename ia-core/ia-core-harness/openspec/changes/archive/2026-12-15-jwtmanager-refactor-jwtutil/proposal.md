# Proposta: Refatoração JwtManager com JwtUtil centralizado

## Why

A lógica de manipulação de JWT (construção de SecretKey, validação de assinatura, extração de claims e expiração) está duplicada entre `JwtCoreManager` (service) e potenciais implementações futuras na view. A interface `JwtManager` não possui métodos `default`, forçando cada implementação a reescrever lógica comum. Além disso, a camada view não tem sua própria implementação de `JwtManager` declarada como bean, dependendo indiretamente de beans do service/rest. Essa refatoração centraliza a lógica em `JwtUtil`, adiciona métodos `default` à interface, migra `JwtManager` para `security-service-model`, e cria `JwtCoreViewManager` com bean na view, eliminando duplicação e acoplamento indevido.

## What Changes

- Criar `JwtUtil` (classe utilitária estática) em `ia-core-security-service-model/.../authentication/`.
- Adicionar métodos `default` em `JwtManager` delegando a `JwtUtil`.
- Migrar `JwtManager` de `ia-core-security-model` para `ia-core-security-service-model`.
- Criar `JwtCoreViewManager` implementando `JwtManager` em `ia-core-security-view/.../authentication/` e declarar como bean.
- Atualizar `JwtCoreManager` para delegar a `JwtUtil`.
- Atualizar importações de `JwtManager` em todas as camadas (view, rest, service, testes).

## Objetivo

Centralizar a lógica de manipulação de JWT em uma classe utilitária `JwtUtil` estática localizada em `ia-core-security-service-model`, adicionar métodos `default` na interface `JwtManager` que deleguem para `JwtUtil`, migrar a interface `JwtManager` para `ia-core-security-service-model`, criar `JwtCoreViewManager` implementando `JwtManager` na camada `ia-core-security-view` com bean registrado, e garantir que ambas as implementações (view e service/rest) deleguem a `JwtUtil`.

## Contexto

Atualmente:
- `JwtManager` é uma interface em `ia-core-security-model` sem métodos default.
- `JwtCoreManager` (implementação) está em `ia-core-security-service/authentication`, com toda a lógica JJWT embarcada na própria classe.
- A camada view (`ia-core-security-view`) consome `JwtManager` via `TokenRefreshManager`, `JwtUserProvider` e `AuthenticationDetails`, mas não tem uma própria implementação de `JwtManager` declarada como bean na view — depende de beans do service/rest.
- Não existe uma classe utilitária centralizada para operações comuns de JWT (ex: extrair claims, validar assinatura, calcular expiração).

Dessa forma, cada camada duplica lógica de manipulação de JWT, e a view depende indiretamente de beans definidos em outras camadas.

## Escopo

### Incluído
- Criar `JwtUtil` em `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtUtil.java` com métodos estáticos auxiliares (extrair subject, extrair claim, validar assinatura, calcular expiração, construir SecretKey, etc.).
- Adicionar métodos `default` em `JwtManager` delegando para `JwtUtil` (ex: `default long getExpirationFromToken(String token)`).
- Migrar a interface `JwtManager` de `ia-core-security-model` para `ia-core-security-service-model`.
- Criar `JwtCoreViewManager` em `ia-core-security-view/src/main/java/com/ia/core/security/service/authentication/JwtCoreViewManager.java` implementando `JwtManager`, delegando toda a lógica para `JwtUtil`.
- Declarar bean `JwtCoreViewManager` na configuração de segurança da view (`CoreRestSecurityConfig` ou config específica da view).
- Atualizar `JwtCoreManager` (service) para delegar a `JwtUtil` em vez de conter a lógica embarcada.
- Atualizar todas as importações referentes a `JwtManager` nas camadas view, rest e service.

### Excluído
- Nenhuma classe pública será excluída; apenas a interface `JwtManager` muda de módulo.

## Critérios de aceite

1. `JwtUtil` existe em `ia-core-security-service-model/.../authentication/` com métodos estáticos para operações comuns de JWT.
2. `JwtManager` tem métodos `default` que delegam para `JwtUtil`.
3. `JwtManager` está localizado em `ia-core-security-service-model/.../authentication/`.
4. `JwtCoreViewManager` existe em `ia-core-security-view/.../authentication/` implementando `JwtManager` e delegando a `JwtUtil`.
5. Bean `JwtCoreViewManager` está registrado na configuração de segurança da view.
6. `JwtCoreManager` (service) delega a `JwtUtil` para operações comuns.
7. Nenhum código de produção importa `com.ia.core.security.model.authentication.JwtManager` (antigo local).
8. Compilação sem erros em todos os módulos afetados.
9. Todos os testes passam.

## Rastreabilidade AIUP

- CDU: `docs/use_cases/UC-015-manter-security.md`
- RN: `docs/business-rules/RN-AutenticacaoJWT.md`
- TC: `docs/test_cases/TC-CDU015-cdu015-manter-security.md`
