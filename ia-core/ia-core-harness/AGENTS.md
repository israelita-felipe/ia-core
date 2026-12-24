# AGENTS.md

## Project

IA Core é um framework modular Java para aplicações empresariais, fornecendo componentes reutilizáveis para desenvolvimento ágil seguindo padrões consolidados. O framework inclui suporte completo para agentes LLM via Spring AI, agendamento com Quartz, comunicação, segurança, e muito mais.

O inventário da fonte canônica `.agents/` e de seus adaptadores de ferramentas está em [`.agents/HARNESS.md`](.agents/HARNESS.md).

## Stack

- **Language**: Java 25 (LTS)
- **Framework**: Spring Boot 4.x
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
- Aplique o gate `.agents/rules/coding-methodology-governance.md` a toda implementação, correção ou refatoração: percorra Reversa, use artefatos/skills AIUP, cumpra a task OpenSpec e delegue via Alethe global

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
- Nunca trate uma task OpenSpec como evidência suficiente: requisitos, CDU/use cases, RN, Test-Cases e stack têm sua fonte canônica AIUP em `docs/`; vincule-os à change sem duplicar/mover a fonte de verdade
- Nunca implemente antes do preflight OpenSpec+AIUP nem conclua task sem sincronizar `tasks.md` e `state.json.change_tracking` com evidência
- Nunca arquive/remova uma change sem aprovação explícita do usuário após validação final; nunca apague seu histórico arquivado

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
- AIUP test-case documentation: `docs/test_cases/` (canonical; OpenSpec changes link to applicable cases)
- Do not create new test-case documents in `src/test/resources/test-cases/`

### AIUP, OpenSpec e metodologia de codificação
- AIUP mantém os artefatos de domínio e stack em `docs/` (`use_cases/`, `business-rules/`, `test_cases/`, `architecture/stack.md`); consulte e aprove os artefatos relevantes antes de implementar.
- OpenSpec mantém `proposal.md`, `spec.md`/`specs/`, `design.md` e `tasks.md` para controlar a mudança de código; referências conectam tarefas aos artefatos AIUP sem duplicar suas fontes.
- Antes de alterar código, valide completude/aprovação pelo `.agents/rules/domain-artifacts-governance.md` e siga `.agents/rules/coding-methodology-governance.md`.
- Use Red-Green-Refactor com evidência executável e skills AIUP específicas da stack/camada. A revisão verifica os gates Reversa, AIUP, OpenSpec e Alethe, não apenas os testes.
- Antes de implementar, rode `python3 scripts/validate_change_readiness.py <change>`; UC/RN/TC precisam existir, ter formato válido, estar aprovados e rastreáveis a cada task.
- Inicialize `state.json.change_tracking` ao criar a change; registre cada task como `in_progress` e, ao concluí-la, use `scripts/update_change_task.py` para sincronizar status/evidência e checkbox em `tasks.md`.
- Antes de encerrar, valide todas as tasks/testes/revisão e pergunte ao usuário se autoriza arquivar. Só então use `scripts/archive_change.py`; não exclua o histórico arquivado.

### Melhorias de Rastreabilidade e Governança SDD

O framework implementa melhorias de rastreabilidade e governança para o Specification-Driven Development (SDD):

**Confidence Report:** Cada artefato AIUP (CDU, RN, TC) deve ter nível de confiança definido individualmente:
- 🟢 CONFIRMED: Extraído diretamente do código com referência a arquivo e linha
- 🟡 INFERRED: Deduzido de padrões — pode estar incorreto
- 🔴 GAP: Não determinável do código — requer validação humana

GAPs devem ser registrados como questões em aberto em `docs/open_questions.md`. O relatório de confiança é gerado em `docs/coverage/confidence-report.md` pelo script `scripts/validate_confidence_levels.py`.

**Estágio Físico dos Artefatos:** O `state.json` inclui detecção de estado físico dos artefatos em `docs/` (seção `stagio_fisico`). O próximo passo do fluxo é sugerido com base na existência e atualização dos arquivos, não apenas em metadados de status.

**Traceabilidade Causal de Bugs:** Defeitos devem ter YAML front matter rastreável à spec (`SPEC ↔ CODE ↔ TEST ↔ BUG`), visual fix plan aprovado antes da mudança, e `DONE.md` lock ao fechar. Mantenha a matriz em `rastreabilidade/bugs-traceability.md`.

**Specs de UI e Banco de Dados:**
- Views Vaadin devem ter specs extraídas via screenshots (Visor) em `docs/ui/` e tokens de design em `docs/design-system/`, vinculadas ao UC correspondente.
- Migrations Flyway, esquema, ERD, triggers e procedures devem ter specs em `docs/database/`, vinculadas aos UC de persistência.

### Test types
- **Unit tests**: JUnit 5 com Mockito
- **Integration tests**: Testcontainers para banco de dados
- **View/UI tests**: Vaadin Browserless Testing (gratuito, ADR-105)
- **E2E tests**: Playwright for Java para jornadas em navegador real (TestBench/Selenium não são mais usados)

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
Agentes LLM são configurados via `LlmConfig` (@ConfigurationProperties prefix "ia-core.llm"). As classes antigas `LlmModuleProperties`, `SpringAiProperties` e `LlmConfigurationProvider` estão marcadas como `@Deprecated`. Modificações nessas configurações requerem reinicialização da aplicação.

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

## Persona de Orquestração de Harness

Quando o agente orquestrador principal precisar entender o fluxo completo do harness, delegar tarefas de manutenção, reconfigurar scripts/personas/skills, fazer prune de elementos obsoletos ou avaliar a saúde do harness, **delegue para a persona `harness-orchestrator`** em `.agents/agents/harness-orchestrator.md`.

Esta persona concentra conhecimento sobre:

- **Fluxo de harness**: fases obrigatórias, checkpoints de confirmação humana (G-017), gate de codificação (Reversa → AIUP → OpenSpec → Alethe), estagio físico dos artefatos (G-011), confiança por afirmação (G-001), traceabilidade causal de bugs (G-007).
- **Delegação via Alethe global**: configuração global, classificação de tarefa, worker specializations, heterogeneous models, blast radius gates, dry-run obrigatório, proibição de commit por workers.
- **Ferramentas e scripts**: validação de readiness, atualização de tarefas, arquivamento, blast radius, constitutional check, closed-loop TDD, traceability, evidence pack, sandboxed executor, migrate state, detect estado físico, harness health.
- **OpenSpec**: todo o workflow de changes (new, continue, propose, verify, archive, sync, explore, update, bulk-archive, ff, onboard).
- **Regras de governança**: coding-methodology, domain-artifacts, delegate-tasks-via-alethe, use-adr, auto-generate-skills-from-patterns.
- **state.json**: seções change_tracking, stagio_fisico, confianca_por_afirmacao, provider_por_tarefa, aprovacao_code_review, checkpoints, fluxo, resumo, panorama_codigo, bugs.
- **Skills e personas**: catálogo de 95 skills e 18 personas, validação de frontmatter e catálogo.

Quando o agente orquestrador solicitar "fluxo de harness", "entendimento de harness", "saúde do harness", "reconfigurar harness", "evoluir harness" ou "prune de elementos do harness", a delegação é obrigatória para esta persona antes de qualquer ação no próprio harness.

## Additional context

### ADRs (Architecture Decision Records)
Localização canônica: `docs/architecture/decisions/`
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
Localização canônica: `docs/use_cases/`. OpenSpec changes link to applicable cases
without duplicating or moving their source of truth.

### RNs (Regras de Negócio)
Localização canônica: `docs/business-rules/`. OpenSpec changes link to applicable
rules without duplicating or moving their source of truth.

### Test-Cases
Localização canônica: `docs/test_cases/`. OpenSpec changes link to applicable
cases without duplicating or moving their source of truth.

### LLM Agents
O framework fornece infraestrutura completa para:
- Orquestração multi-agente
- Ferramentas customizadas (Tools)
- Skills especializadas
- Integração com Spring AI (Ollama, OpenAI)
- MCP (Model Context Protocol) server
- Auditoria de sessões de agentes

### Simplificação dos Módulos LLM (Change ia-core-llm-simplification)
Os módulos `ia-core-llm-*` foram simplificados consolidando classes duplicadas:

| Antes (legado) | Depois (unificado) |
|----------------|-------------------|
| ChatService + 5 camadas duplicadas | LlmChatService |
| ChatSession + AgentSession + ContextoConversacao | LlmSession |
| ChatSessionCrudService + ChatSessionService + AgentSessionService | LlmSessionService |
| AgenteService + AgentOrchestratorService + ConversationalAgentService | LlmAgentService |
| 12 controllers REST | 4 controllers consolidados |
| 60+ classes Owl*Tool | OwlTool genérica + OwlToolType enum |
| LlmModuleProperties + SpringAiProperties + LlmConfigurationProvider + LLMConfiguration | LlmConfig |

Classes antigas mantidas como `@Deprecated` com delegação para novas classes unificadas (retrocompatibilidade).
Novas classes usam Lombok (@Data, @NoArgsConstructor, @RequiredArgsConstructor) conforme ADR-021.
