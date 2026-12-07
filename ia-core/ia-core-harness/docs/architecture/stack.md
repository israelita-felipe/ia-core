# Stack Técnico do Projeto ia-core

Este documento registra as camadas técnicas e o mapeamento de superfície de código do projeto ia-core conforme o padrão AI Unified Process. Confiança: 🟢 CONFIRMED (pom.xml + estrutura de src), 🟡 INFERRED, 🔴 GAP.

## Camadas Técnicas

| Camada | Tecnologia | Skill Correspondente |
|--------|------------|---------------------|
| Persistência | Spring Data JPA, Flyway | `/jpa-persistence`, `/flyway-schema` |
| Serviço | Spring Boot | `/spring-service` |
| API REST | Spring MVC, SpringDoc OpenAPI | `/spring-rest` |
| View | Vaadin | `/vaadin-flow-ui` |
| NLP | OpenNLP | - |
| LLM | Ollama, Spring AI, OWL API | - |
| Quartz | Quartz Scheduler | - |
| Comunicação | Spring Mail, WebFlux, OpenFeign | - |
| Segurança | Spring Security, JWT (JJWT) | - |
| Resiliência | Resilience4j | - |
| Relatórios | JasperReports, POI | - |

## Módulos do Projeto (38 totais)

### Núcleo (Core)

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-model | 50 | Java 25, Spring Data JPA, Hibernate, Lombok, MapStruct | spring-boot-starter-data-jpa, gson, validation | JPA entities, TSID, @SuperBuilder, MapStruct mappers | 🟢 |
| ia-core-service-model | 70 | Java 25, Spring Boot, Jackson, Lombok, MapStruct | jackson-databind, validation | DTOs, @SuperBuilder, MapStruct | 🟢 |
| ia-core-service | 101 | Java 25, Spring Boot, Spring Data JPA, Resilience4j | resilience4j-spring-boot3, mapstruct | @Service, Business Rule Chain, Service Validator | 🟢 |
| ia-core-rest | 26 | Java 25, Spring MVC, SpringDoc OpenAPI, Spring Security | spring-boot-starter-web, springdoc-openapi | @RestController, DTOs, JWT | 🟢 |
| ia-core-view | 218 | Java 25, Vaadin 25, Spring Boot, Vaadin Spring | vaadin-spring-boot-starter, vaadin-card-flow | PageView/MVVM, FormView, ListView, Binder | 🟢 |

### Comunicação

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-communication-model | 13 | Java 25, JPA, Lombok | spring-boot-starter-data-jpa | JPA entities, TSID | 🟢 |
| ia-core-communication-service-model | 40 | Java 25, Spring Boot, Validation, MapStruct | spring-boot-starter-validation | DTOs, MapStruct | 🟢 |
| ia-core-communication-service | 80 | Java 25, Spring Boot, Mail, WebFlux, OpenFeign, Resilience4j | spring-boot-starter-mail, webflux, openfeign | @Service, templates, resilience | 🟢 |
| ia-core-communication-rest | 4 | Java 25, Spring MVC | ia-core-rest | @RestController | 🟢 |
| ia-core-communication-view | 41 | Java 25, Vaadin 25 | vaadin-bom | Vaadin views, MVVM | 🟢 |

### Flyway

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-flyway-model | 3 | Java 25, JPA, Lombok | spring-boot-starter-data-jpa | JPA entities | 🟢 |
| ia-core-flyway-service-model | 7 | Java 25, Lombok, MapStruct | - | DTOs | 🟢 |
| ia-core-flyway-service | 19 | Java 25, Spring Boot, Flyway | spring-boot-starter-flyway | @Service, migration runner | 🟢 |
| ia-core-flyway-view | 7 | Java 25, Vaadin 25 | vaadin-bom | Vaadin views | 🟢 |

### Grammar / Harness

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-grammar | 0 (ANTLR) | ANTLR 4.13.2 | antlr4-runtime, antlr4-maven-plugin | .g4 grammars, generated parsers | 🟢 |
| ia-core-harness | 0 | Maven exec plugin | exec-maven-plugin | Harness tooling, state.json, openspec | 🟢 |

### LLM

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-llm-model | 36 | Java 25, JPA, Lombok, OWL API | owlapi, openllet | JPA entities, OWL ontology model | 🟢 |
| ia-core-llm-service-model | 81 | Java 25, Spring Boot, MapStruct | - | DTOs, MapStruct | 🟢 |
| ia-core-llm-service | 133 | Java 25, Spring AI, Ollama, OWL API, OpenNLP-adjacent | spring-ai-starter-model-ollama, owlapi, openllet, gson | @Service, agents, tools, skills, neuro-symbolic | 🟢 |
| ia-core-llm-rest | 5 | Java 25, Spring MVC, SpringDoc | springdoc-openapi | @RestController | 🟢 |
| ia-core-llm-view | 77 | Java 25, Vaadin 25 | vaadin-bom | Vaadin views, chat UI | 🟢 |

### NLP

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-nlp | 13 | Java 25, OpenNLP | opennlp-tools | NLP processors, sentiment | 🟢 |

### Quartz

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-quartz-model | 25 | Java 25, JPA, Lombok | spring-boot-starter-data-jpa | JPA entities, TSID | 🟢 |
| ia-core-quartz-service-model | 37 | Java 25, cron-utils, Quartz, MapStruct | cron-utils, quartz, rfc5545-datetime | DTOs, cron expressions | 🟢 |
| ia-core-quartz-service | 54 | Java 25, Spring Boot, Quartz | spring-boot-starter-quartz | @Service, schedulers, jobs | 🟢 |
| ia-core-quartz-view | 37 | Java 25, Vaadin 25 | vaadin-bom | Vaadin views, cron UI | 🟢 |

### Report

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-report | 8 | Java 25, JasperReports, POI, Jackson | jasperreports, poi, jackson-databind | Report generators | 🟢 |

### Resilience

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-resilience4j | 36 | Java 25, Resilience4j, Spring AOP | resilience4j-spring-boot3, resilience4j-micrometer | Circuit breaker, retry, bulkhead | 🟢 |

### Segurança

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-security-model | 27 | Java 25, JPA, JWT, Lombok, MapStruct | jjwt-api/impl/jackson | JPA entities, TSID, JWT claims | 🟢 |
| ia-core-security-service-model | 47 | Java 25, Spring Security, Lombok, MapStruct | spring-boot-starter-security | DTOs, MapStruct | 🟢 |
| ia-core-security-service | 86 | Java 25, Spring Security, Spring AI (Ollama), Resilience4j | spring-boot-starter-security, spring-ai-starter-model-ollama | @Service, auth, JWT, security rules | 🟢 |
| ia-core-security-view | 120 | Java 25, Vaadin 25, Spring Security | vaadin-bom, spring-boot-starter-security | Login views, security-aware views | 🟢 |

### Testes / Test Fixtures

| Módulo | Java files | Stack principal | Dependências chave | Padrões observados | Confiança |
|--------|-----------|-----------------|-------------------|-------------------|-----------|
| ia-core-model-test | 1 | Java 25 | ia-core-model, ia-core-test | Test fixtures | 🟢 |
| ia-core-service-model-test | 1 | Java 25 | ia-core-service-model, ia-core-test | Test fixtures | 🟢 |
| ia-core-service-test | 3 | Java 25, Testcontainers, PostgreSQL, JUnit | testcontainers, postgresql | Integration test base | 🟢 |
| ia-core-test | 1 | Java 25, JUnit 5, Mockito, AssertJ, Instancio | junit-jupiter, mockito, assertj | Test utilities base | 🟢 |
| ia-core-view-test | 5 | Java 25, Vaadin Testbench, Selenium | vaadin-testbench-junit5, selenium-java | E2E test base | 🟢 |

## Resumo Executivo

- **Total de módulos mapeados:** 38
- **Tecnologias mais usadas:** Java 25, Spring Boot 4.1.2, Maven 3.9+, Lombok 1.18.38, MapStruct 1.6.3, Vaadin 25.3.4, JPA/Hibernate, TSID, @SuperBuilder, Spring Security + JWT, Spring AI + Ollama, Quartz, Flyway, Resilience4j, JasperReports, OpenNLP, ANTLR 4.13.2, OWL API/OpenLlet.
- **Padrões predominantes:** Clean Architecture em camadas (model, service-model, service, rest, view); DTOs via MapStruct; TSID para IDs; @SuperBuilder para entidades JPA; Business Rule Chain + Service Validator; Specification para filtros; Translator para i18n; ServiceConfig para DI; Testcontainers para integração; Vaadin MVVM (PageView/FormView/ListView).
- **Nível de confiança geral:** 🟢 CONFIRMED (pom.xml + estrutura src observada; anotações JPA/Spring inferidas a partir de dependências e padrão do projeto, 🟡 INFERRED onde não verificado arquivo a arquivo).
