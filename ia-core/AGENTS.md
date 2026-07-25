# AGENTS.md

## Project

IA Core é um framework modular Java para aplicações empresariais, fornecendo componentes reutilizáveis para desenvolvimento ágil seguindo padrões consolidados. O framework inclui suporte completo para agentes LLM via Spring AI, agendamento com Quartz, comunicação, segurança, e muito mais.

## Stack

- **Language**: Java 21 (LTS)
- **Framework**: Spring Boot 3.x
- **Build Tool**: Maven 3.9+
- **Frontend**: Vaadin 25.x (MVVM pattern)
- **ORM**: Spring Data JPA com Hibernate
- **Database**: PostgreSQL/MySQL/H2
- **LLM Integration**: Spring AI com Ollama e OpenAI
- **Scheduling**: Quartz
- **Security**: Spring Security com JWT
- **Communication**: Email, SMS, WhatsApp, Telegram
- **Testing**: JUnit 5, Mockito, Testcontainers
- **Architecture**: Clean Architecture com separação em camadas (model, service, rest, view)

## Architecture

```
ia-core/
├── ia-core-model/           # Entidades base e modelos de domínio
├── ia-core-service/         # Lógica de negócio base e regras
├── ia-core-rest/           # Controllers REST genéricos
├── ia-core-view/           # Interface MVVM (Vaadin)
├── ia-core-llm-model/      # Modelos específicos de LLM
├── ia-core-llm-service/    # Serviços de LLM (Spring AI)
├── ia-core-llm-rest/       # REST para LLM
├── ia-core-llm-view/       # View de LLM
├── ia-core-quartz-model/    # Modelo de agendamento
├── ia-core-quartz-service/ # Serviços de agendamento
├── ia-core-quartz-view/    # View de agendamento
├── ia-core-nlp/           # Processamento de linguagem natural
├── ia-core-grammar/       # Gramáticas ANTLR
├── ia-core-report/        # Relatórios Jasper
├── ia-core-flyway/        # Migrações de banco
├── ia-core-security-*     # Módulos de segurança
└── ia-core-communication-* # Módulos de comunicação
```

**Entry Points**:
- **Web UI**: `ia-core-view/src/main/java/com/ia/core/view/Application.java`
- **REST API**: `ia-core-rest/src/main/java/com/ia/core/rest/`
- **LLM Agents**: `ia-core-llm-service/src/main/java/com/ia/core/llm/service/`

## Conventions

### Always

- Siga ADRs (Architecture Decision Records) para decisões arquiteturais
- Use Business Rule Chain para validações (ADR-018)
- Use Service Validator para validação dinâmica (ADR-019)
- Implemente Javadoc completo para classes públicas (ADR-014)
- Use TSID para IDs de entidades (ADR-015)
- Use @SuperBuilder para entidades JPA (ADR-020)
- Mantenha 85% de cobertura de testes (ADR-012)
- Use Conventional Commits para mensagens de commit (ADR-036)
- Use Specification para filtros dinâmicos (ADR-002)
- Use Translator para internacionalização (ADR-003)
- Use ServiceConfig para injeção de dependências (ADR-004)

### Ask first

- Antes de modificar ADRs existentes
- Ao criar novos módulos ou alterar estrutura de pacotes
- Ao modificar configurações de agentes LLM
- Ao adicionar novas dependências ao pom.xml pai
- Ao alterar versões do Spring Boot ou Java

### Never

- Nunca remova ou modifique ADRs sem aprovação
- Nunca use IDs sequenciais para entidades (use TSID)
- Nunca faça chamadas diretas a banco de dados nas camadas view ou rest
- Nunca exponha entidades JPA diretamente em endpoints REST (use DTOs)
- Nunca ignore validações de negócio (Business Rules)
- Nunca faça commits sem passar nos testes
- Nunca use default exports em TypeScript (use named exports)
- Nunca hardcode strings de UI (use Translator pattern)

## Testing

### Run all tests
```bash
mvn test
```

### Run tests with coverage
```bash
mvn verify jacoco:report
```

### Run tests for specific module
```bash
mvn test -pl ia-core-service
mvn test -pl ia-core-llm-service
```

### View coverage report
```bash
open target/site/jacoco/index.html
```

### Coverage expectations
- **Minimum**: 85% (ver ADR-012)
- **Target**: 90%+
- **Critical paths**: 100%

### Test location
- Tests mirror source structure: `src/test/java/` mirrors `src/main/java/`
- Test resources: `src/test/resources/`
- Test cases documentation: `src/test/resources/test-cases/`

### Test types
- **Unit tests**: JUnit 5 com Mockito
- **Integration tests**: Testcontainers para banco de dados
- **E2E tests**: Selenium/WebDriver para Vaadin views

## Build

### Build all modules
```bash
mvn clean install
```

### Build specific module
```bash
mvn clean install -pl ia-core-service
```

### Skip tests (development only)
```bash
mvn clean install -DskipTests
```

### Run application
```bash
# Web UI (Vaadin)
mvn spring-boot:run -pl ia-core-view

# REST API
mvn spring-boot:run -pl ia-core-rest
```

## Deployment

### Environment variables
Configure em `application.yml`:
- `spring.datasource.url`: URL do banco de dados
- `spring.datasource.username`: Usuário do banco
- `spring.datasource.password`: Senha do banco
- `ia.llm.ollama.base-url`: URL do Ollama (para agentes LLM)

### Database migrations
Flyway migrations são executadas automaticamente no startup:
- Location: `src/main/resources/db/migration/`
- Prefix: `V`
- Separator: `__`
- Suffix: `.sql`

### Docker deployment
```bash
docker-compose up -d
```

## Gotchas

### Multi-module structure
O ia-core é um projeto multi-module. Sempre use `-pl <module>` para trabalhar em módulos específicos e evite builds desnecessários.

### LLM Agent configuration
Agentes LLM são configurados via `LlmConfigurationProvider`. Modificações nessas configurações requerem reinicialização da aplicação.

### Vaadin hot reload
Para desenvolvimento com hot reload em Vaadin, use:
```bash
mvn spring-boot:run -pl ia-core-view -Dvaadin.productionMode=false
```

### TSID IDs
Entidades usam TSID (Time-Sorted Unique Identifier) em vez de UUIDs ou sequências. Isso é configurado automaticamente pelo framework.

### Business Rules
Regras de negócio são implementadas usando o padrão Business Rule Chain. Nunca implemente validações diretamente nos services sem usar este padrão.

### Translation (i18n)
Use o padrão Translator (ADR-003) para internacionalização. Nunca hardcode strings de UI.

### Configuration read-only
Algumas configurações do sistema são marcadas como `somenteLeitura=true` e não podem ser modificadas via UI. Verifique `ConfigurationProvider` implementations.

### ADR precedence
ADRs têm precedência sobre convenções informais. Sempre consulte os ADRs relevantes antes de implementar novos recursos.

## Dev environment tips

- Use `mvn clean install -pl <module>` para compilar apenas um módulo específico
- Use `mvn dependency:tree` para verificar conflitos de dependências
- Para debug de agentes LLM, habilite logging: `logging.level.com.ia.core.llm=DEBUG`
- Use `./mvnw` em vez de `mvn` para garantir versão consistente do Maven
- Verifique ADRs relevantes antes de implementar novas features
- Use `mvn versions:display-dependency-updates` para verificar atualizações de dependências

## Additional context

### ADRs (Architecture Decision Records)
Localização: `ADR/`
- ADR-001: MapStruct para DTOs
- ADR-002: Specification para Filtros
- ADR-003: Translator para i18n
- ADR-004: ServiceConfig para DI
- ADR-005: Domain Events
- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern
- ADR-015: TSID para Identidade
- ADR-020: SuperBuilder para JPA
- E mais 40+ ADRs documentados

### CDUs (Casos de Uso)
Localização: `CDU/`
Documentação de fluxos de uso e requisitos funcionais.

### RNs (Regras de Negócio)
Localização: `RN/`
Regras de validação e comportamento do sistema, organizadas por módulo funcional.

### LLM Agents
O framework fornece infraestrutura completa para:
- Orquestração multi-agente
- Ferramentas customizadas (Tools)
- Skills especializadas
- Integração com Spring AI (Ollama, OpenAI)
- MCP (Model Context Protocol) server
- Auditoria de sessões de agentes
