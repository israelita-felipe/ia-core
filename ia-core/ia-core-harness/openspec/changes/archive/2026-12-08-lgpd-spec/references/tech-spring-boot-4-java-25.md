# Spring Boot 4 / Spring Framework 7 / Java 25 — Referências de Tecnologia

## Spring Boot 4 (GA Novembro 2025)
- **Fonte**: https://spring.io/blog/2025/10/28/modularizing-spring-boot/
- **Fonte**: https://www.infoq.com/articles/spring-team-spring-7-boot-4
- **Principais mudanças**:
  - Modularização do spring-boot-autoconfigure em módulos focados (menor footprint, startup mais rápido)
  - Cada tecnologia tem seu próprio starter
  - Suporte a Java 17, 21 e 25 (LTS)
  - Jackson 3 para JSON
  - Primeira classe de versionamento de API REST
  - Resilience built-in (RetryTemplate, @Retryable, @ConcurrencyLimit no Spring Framework 7)
  - JSpecify para null safety padronizado
  - Suporte a AOT (Ahead-of-Time) e GraalVM native image

## Spring Framework 7
- **Fonte**: https://www.infoq.com/articles/spring-team-spring-7-boot-4
- **Principais mudanças**:
  - Jakarta EE 11 como baseline
  - Kotlin 2.2 como baseline
  - Retry e concurrency throttling integrados ao core framework
  - Primeira classe de versionamento de API REST

## Java 25 (LTS)
- **Fonte**: https://andersswanson.dev/2026/06/17/its-time-to-upgrade-to-spring-boot-4-1-and-java-25/
- **Principais features**:
  - Scoped values (contexto imutável leve para virtual threads)
  - Flexible constructor bodies, module import declarations, compact source files, instance main methods
  - Pattern matching improvements
  - Crypto API improvements (PEM handling, key derivation)
  - ZGC/Shenandoah para baixa latência; G1 para balanceamento padrão

## Padrões de Arquitetura Observados
- **Fonte**: https://github.com/wgayton/providence-ai/blob/main/docs/architecture/ENGINEERING_STANDARDS.md
- **Stack recomendado**: Java 25+, Spring Boot 4.x, Spring Framework 7.x, PostgreSQL 17+, Hibernate ORM 7.1+, Flyway 10+, Spring Security 7.x, Micrometer + OpenTelemetry, JUnit 5/6, Mockito, Testcontainers 2.0
- **Padrões**: Records para DTOs/value objects, RestClient (não RestTemplate), @HttpExchange com @ImportHttpServices, JSpecify @Nullable, Debezium para Outbox/CDC

## Relevância para ambas as changes
- **Alta**: Ambas as changes são módulos do framework ia-core que rodam sobre Spring Boot 4 + Java 25. Devem usar registros (records) para DTOs, RestClient para chamadas externas, Flyway para migrações, OpenTelemetry para observabilidade, e seguir os padrões ADR do projeto (TSID, @SuperBuilder, Business Rule Chain, Service Validator, Translator).
