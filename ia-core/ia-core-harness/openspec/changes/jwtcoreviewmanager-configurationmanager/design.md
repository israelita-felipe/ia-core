# Design: JwtCoreViewManager com ConfigurationManager

## Visão geral

`JwtCoreViewManager` deixa de usar `@Value("${ia-core.security.jwt.secret}")` e passa a obter o segredo JWT via `ConfigurationManager`, buscando configurações persistidas no módulo `SecurityModel.NAME` ("SECURITY") filtradas pela chave `SecurityPropertiesConstants.JWT_SECRET` ("jwt.secret").

## Mudanças por classe

### 1. JwtCoreViewManager (atualizado)

**Construtor:** Recebe `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` via injeção de construtor.

**Inicialização:** No construtor (ou método `@PostConstruct`):
1. Chama `configurationManager.getConfiguracoesModulo(SecurityModel.NAME)` 
2. Filtra resultados por `config.getChave().equals(SecurityPropertiesConstants.JWT_SECRET)`
3. Obtém `config.getValor()` como o segredo JWT
4. Constrói `signingKey = JwtUtil.buildSecretKey(secret)`
5. Lança `IllegalArgumentException` se não encontrar ou se estiver em branco

**Removido:** Campo `@Value("${ia-core.security.jwt.secret}")`, import de `org.springframework.beans.factory.annotation.Value`.

### 2. Nova classe @Configuration (se necessário)

Criar uma configuração Spring que expõe `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` como bean, configurando o `DefaultBaseManagerConfig` com um `ConfigurationClient` (Feign).

## Diagrama (textual)

### Antes

```
application.yml: ia-core.security.jwt.secret = "..."
    │
    ▼
@Value("${ia-core.security.jwt.secret}") → JwtCoreViewManager.signingKey
```

### Depois

```
ConfigurationManager (Feign client → REST /configuracao/modulo/SECURITY)
    │
    └─► getConfiguracoesModulo("SECURITY")
        └─► filtrar por chave "jwt.secret"
            └─► obter valor
                └─► JwtCoreViewManager.signingKey = JwtUtil.buildSecretKey(valor)
```

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".
