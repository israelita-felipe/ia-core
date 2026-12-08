---
name: implementing-resilience-with-resilience4j
description: >-
  Implementing resilience patterns using Resilience4j with a modular skill based on design patterns,
  centralized YAML configuration, and AOP support for applying circuit breaker, retry, bulkhead,
  rate limiter, and timeout patterns. Use when calling external APIs, implementing LLM service calls,
  performing web scraping operations, calling internal services via Feign, or requiring fault tolerance
  and observability for service calls.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - resilience
  - resilience4j
  - circuit-breaker
  - retry
  - spring-boot
  - aop
---

# Implementando Resiliência com Resilience4j

Implementando padrões de resiliência com configuração centralizada e suporte AOP.

**Importante**: Esta skill se aplica ao módulo `ia-core-resilience4j`, que funciona como biblioteca/framework e não pode compor uma aplicação por si só. Este módulo é base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de resiliência. Uma aplicação real é composta pela combinação de múltiplos módulos ia-core mais código específico do domínio da aplicação.

## 💡 Quando Usar Esta Skill

- Ao chamar APIs externas (IBGE, WhatsApp, Telegram)
- Ao implementar chamadas de serviço LLM (OpenAI, Ollama)
- Ao realizar operações de web scraping
- Ao chamar serviços internos via Feign
- Ao exigir tolerância a falhas e observabilidade para chamadas de serviço

## ⚡ Referência Rápida

**Anotação**: `@Resilient(ResilienceProfile.EXTERNAL_API)` substitui anotações nativas

**Perfis**: EXTERNAL_API, LLM_SERVICE, WEB_SCRAPING, INTERNAL_SERVICE, DATABASE

**Dependência**: `ia-core-resilience4j` do ia-core

**Arquitetura**: @Resilient → ResilienceAspect (AOP) → RateLimiter → Bulkhead → CircuitBreaker → Retry → TimeLimiter → Method

**Configuração**: YAML centralizado em `application-resilience.yml`

## 📝 Exemplos de Código

### Exemplo 1: Usando Anotação @Resilient

```java
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;

@Resilient(ResilienceProfile.LLM_SERVICE)
public String ask(ChatRequestDTO request) {
    // LLM service logic
}

@Resilient(ResilienceProfile.EXTERNAL_API)
public IbgeResponse getDadosMunicipio(String codigo) {
    return ibgeClient.getDadosMunicipio(codigo);
}
```

### Exemplo 2: Dependência Maven

```xml
<dependency>
    <groupId>com.ia</groupId>
    <artifactId>ia-core-resilience4j</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Exemplo 3: Perfis de Resiliência

| Perfil | Retry | Limiar CB | Bulkhead | Limite de Taxa | Timeout | Caso de Uso |
|---------|-------|-------------|----------|------------|---------|----------|
| EXTERNAL_API | 5 | 40% | 10 | 100/s | 15s | IBGE, WhatsApp, Telegram |
| LLM_SERVICE | 2 | 30% | 3 | 10/s | 30s | OpenAI, Ollama |
| WEB_SCRAPING | 3 | 50% | 2 | 2/s | 60s | MiracleScraper |
| INTERNAL_SERVICE | 3 | 50% | 20 | 200/s | 10s | Feign entre módulos |
| DATABASE | 3 | 60% | 15 | 500/s | 5s | JPA/Repository |

### Exemplo 4: Fluxo de Arquitetura

```
@Resilient (Annotation)
    ↓
ResilienceAspect (AOP / @Around)
    ↓
RateLimiter → Bulkhead → CircuitBreaker → Retry → TimeLimiter → Method
    ↓
FallbackStrategy or Propagate Error
```

### Exemplo 5: Detalhes do Perfil

**EXTERNAL_API** - Para APIs externas:
- Mais tentativas de retry (5) para APIs externas instáveis
- Limiar moderado de circuit breaker (40%)
- Bulkhead limitado (10 chamadas concorrentes)
- Rate limiter generoso (100/s)
- Timeout moderado (15s)

**LLM_SERVICE** - Para serviços LLM:
- Poucas tentativas de retry (2)
- Limiar baixo de circuit breaker (30%)
- Bulkhead muito limitado (3)
- Rate limiter restritivo (10/s)
- Timeout alto (30s)

**WEB_SCRAPING** - Para web scraping:
- Tentativas moderadas de retry (3)
- Limiar alto de circuit breaker (50%)
- Bulkhead muito limitado (2)
- Rate limiter muito restritivo (2/s)
- Timeout alto (60s)

**INTERNAL_SERVICE** - Para serviços internos:
- Tentativas moderadas de retry (3)
- Limiar moderado de circuit breaker (50%)
- Bulkhead alto (20)
- Rate limiter generoso (200/s)
- Timeout baixo (10s)

**DATABASE** - Para operações de banco de dados:
- Tentativas moderadas de retry (3)
- Limiar alto de circuit breaker (60%)
- Bulkhead moderado (15)
- Rate limiter muito generoso (500/s)
- Timeout baixo (5s)

## 🔧 Referência de API

**Anotação**: `@Resilient(ResilienceProfile profile)`

**Enum de Perfis**:
- `EXTERNAL_API`: Chamadas de API externa
- `LLM_SERVICE`: Chamadas de serviço LLM
- `WEB_SCRAPING`: Operações de web scraping
- `INTERNAL_SERVICE`: Chamadas Feign internas
- `DATABASE`: Operações de banco de dados

**Componentes**:
- `Resilient`: Anotação multi-padrão customizada
- `ResilienceAspect`: Interceptor AOP
- `ResilienceProfile`: Enum de perfis predefinidos
- `ResilienceProperties`: Configuração YAML
- `ResilienceRegistry`: Factory/Registry
- `FallbackStrategyRegistry`: Estratégias de fallback
- `ResilienceMetrics`: Integração Micrometer

## 🏗️ Arquitetura

**Padrões de Design Aplicados**:
- Estratégia: FallbackStrategy para diferentes comportamentos
- Factory: ResilienceRegistry cria instâncias configuradas
- Registry: Catálogo centralizado de componentes Resilience4j
- Decorator: @Resilient envolve métodos com camadas de proteção
- Template Method: ResilienceTemplate define esqueleto de execução
- Aspect (AOP): ResilienceAspect aplica resiliência transversalmente
- Chain of Responsibility: ResilienceFallbackHandler processa erros
- Facade: @EnableResilience e ResilienceAutoConfiguration
- Observer: ResilienceMetrics observa e registra eventos
- Value Object: FallbackResponse, ResilienceContext

**Package Structure**:
```
com.ia.core.resilience4j/
├── annotation/ (Resilient, EnableResilience)
├── aspect/ (ResilienceAspect, ResilienceFallbackHandler)
├── config/ (ResilienceProperties, ResilienceAutoConfiguration)
├── profile/ (ResilienceProfile)
├── registry/ (ResilienceRegistry)
├── fallback/ (FallbackStrategy, FallbackStrategyRegistry)
├── metrics/ (ResilienceMetrics)
├── template/ (ResilienceTemplate)
└── exception/ (ResilienceException hierarchy)
```

## ⚠️ Problemas Comuns

**Problema**: Configuração dispersa
**Solução**: Use configuração YAML centralizada

**Problema**: Sem fallback consistente
**Solução**: Use FallbackStrategy por perfil

**Problema**: Sem observabilidade
**Solução**: Habilite integração de métricas Micrometer

**Problema**: Duplicação de código
**Solução**: Use anotação @Resilient em vez de anotações nativas

**Problema**: Chamadas LLM desprotegidas
**Solução**: Use perfil LLM_SERVICE com bulkhead e rate limiting

## 📚 References

- [ADR-047: Resilience4j Skill](/home/israel/git/ia-core-apps/ia-core/ADR/047-resilience4j-skill.md)
- [ADR-025: Resilience4j Patterns](/home/israel/git/ia-core-apps/ia-core/ADR/025-use-resilience4j-for-resilience-patterns.md)
- [Resilience4j Documentation](https://resilience4j.readme.io/)
- [Spring Boot Resilience4j](https://resilience4j.readme.io/getting-started/spring-boot)
