# use-adr.md

---
trigger: always_on
description: Regras para uso de ADRs e fluxo de desenvolvimento consistente
globs:
---

# Regras para Uso de ADRs e Fluxo de Desenvolvimento

## ADRs Relevantes

Ao implementar um arquivo Java, leve em consideração os ADRs em `/home/israel/git/ia-core-apps/ia-core/ADR`.

Leia primeiro o arquivo `/home/israel/git/ia-core-apps/ia-core/ADR/README.md` e decida quais ADRs utilizar.

## Fluxo de Desenvolvimento Orientado a Casos de Uso e Testes

### Fase 1: Identificação e Criação de Casos de Uso

1. **Analisar requisitos do módulo**
    - Ler README.md do módulo para entender objetivo e contexto
    - Identificar funcionalidades principais e casos de uso

2. **Identificar casos de uso principais**
    - Mapear requisitos funcionais para casos de uso
    - Identificar atores e pré-condições

3. **Criar CDUs seguindo ADR-053**
    - Localização: `/home/israel/git/ia-core-apps/ia-core/CDU`
    - Estrutura: `CDUXXX-NomeDoCasoDeUso/README.md`
    - Seguir estrutura completa do ADR-053 (metadados, descrição, atores, fluxos, regras, etc.)

4. **Documentar fluxos e regras de negócio**
    - Fluxo principal (Given-When-Then)
    - Fluxos alternativos e de exceção
    - Regras de negócio com identificadores (RN001, RN002, etc.)

5. **Criar RNs seguindo ADR-054**
    - Localização: `/home/israel/git/ia-core-apps/ia-core/RN`
    - Estrutura: `ModuloFuncionalidade/README.md`
    - Seguir estrutura completa do ADR-054 (visão geral, regras, critérios, severidade, etc.)
    - Mapear regras do CDU para códigos de regra (PREFIXO_001, PREFIXO_002, etc.)

### Fase 2: Varredura de Classes Testáveis

1. **Analisar estrutura do módulo**
    - Identificar classes testáveis em `src/main/java`
    - Verificar métodos públicos e complexidade ciclomática

2. **Identificar classes testáveis**
    - Classes com lógica de negócio
    - Métodos com complexidade ciclomática > 3
    - Validações e regras de negócio
    - Conversões e transformações

3. **Avaliar tipos de testes aplicáveis**
    - Consultar ADR-012 para critérios por tipo de módulo
    - Model: Unitários, Validação, Conversão
    - Service: Unitários, Integração, Transação
    - REST: Unitários, Integração, Segurança
    - View: Unitários, Integração, E2E

4. **Ler README.md do módulo**
    - Entender objetivo e contexto
    - Identificar tipos de testes aplicáveis
    - Verificar ADRs relevantes

### Fase 3: Criação de Casos de Teste Básicos

1. **Criar documentos de casos de teste**
    - Localização: `src/test/resources/test-cases`
    - Nomenclatura: `<NomeDaClasse>-<Camada>-<Cenário>.md`
    - Exemplo: `ServiceExecutionContext-Service-layer.md`

2. **Casos de teste básicos e incompletos**
    - Focar em cenários principais e happy paths
    - Documentar cenários que guiarão implementação
    - Não implementar testes completos ainda

3. **Mapear cenários do CDU**
    - Referenciar CDU correspondente
    - Mapear fluxos do CDU para casos de teste
    - Documentar gaps de cobertura

4. **Criar feature files Cucumber (opcional para testes BDD)**
    - Localização: `src/test/resources/features`
    - Nomenclatura: `<NomeDoCasoDeUso>.feature`
    - Usar linguagem Gherkin (Given-When-Then)
    - Mapear cenários do CDU para scenarios do Cucumber
    - Exemplo: `gerenciamento-usuarios.feature`

5. **Criar step definitions Cucumber (se feature files existirem)**
    - Localização: `src/test/java/.../cucumber`
    - Nomenclatura: `<NomeDoCasoDeUso>StepDefinitions.java`
    - Estender `BaseCucumberTest` do ia-core-test
    - Implementar steps que correspondem aos scenarios

### Fase 4: Implementação do Caso de Uso

1. **Implementar classes e métodos**
    - Basear-se em casos de teste básicos
    - Seguir ADRs aplicáveis ao módulo
    - Implementar stack completa (entidades, DTOs, services, controllers, etc.)

2. **Usar padrões definidos nos ADRs**
    - ADR-010: Padrões de Nomenclatura
    - ADR-011: Padrões de Tratamento de Exceções
    - ADR-018: Business Rule Chain Pattern
    - ADR-019: Service Validator Pattern
    - Outros ADRs relevantes ao contexto

3. **Criar testes simultaneamente com classes**
    - Seguir ADR-012: padrão de criação de testes junto com classes
    - Criar classe de teste correspondente
    - Implementar testes básicos inicialmente

### Fase 5: Refinamento dos Casos de Teste

1. **Expandir casos de teste**
    - Adicionar cenários de borda
    - Incluir casos de exceção
    - Documentar fluxos alternativos

2. **Adicionar testes de integração**
    - Quando necessário conforme critérios do ADR-012
    - Testar interação com banco de dados
    - Testar publicação de eventos

3. **Documentar todos os cenários**
    - Garantir cobertura de todos os fluxos do CDU
    - Mapear cada cenário para testes

### Fase 6: Refinamento dos Testes

1. **Implementar testes completos**
    - Basear-se em casos de teste refinados
    - Usar classes base do ia-core-test
    - Seguir padrões do ADR-012

2. **Garantir cobertura mínima de 85%**
    - Executar testes com JaCoCo
    - Adicionar testes até atingir cobertura mínima
    - Priorizar linhas, branches e condições não cobertas

3. **Executar testes com cobertura por módulo**
    - Para testar um módulo individualmente: `mvn test jacoco:report -pl <nome-do-modulo>`
    - Para testar todos os módulos: `mvn test jacoco:report`
    - Verificar relatório de cobertura em `target/site/jacoco/index.html`
    - Adicionar testes adicionais se cobertura < 85%

4. **Configuração do JaCoCo**
    - O plugin jacoco-maven-plugin já está configurado no pom.xml pai
    - Execução automática na fase `verify` do Maven
    - Relatório gerado em `target/site/jacoco/index.html`
    - Cobertura mínima obrigatória: 85%

## Estrutura Centralizada de CDUs

**Localização**: `/home/israel/git/ia-core-apps/ia-core/CDU`

**Estrutura**:
```
CDU/
├── CDU001-NomeDoCasoDeUso/
│   └── README.md
├── CDU002-OutroCasoDeUso/
│   └── README.md
└── ...
```

**Padrão de Nomenclatura**:
- CDU seguido de número sequencial de 3 dígitos
- Nome descritivo em kebab-case
- Exemplo: CDU001-GerenciamentoUsuarios

## Estrutura Centralizada de RNs (Regras de Negócio)

**Localização**: `/home/israel/git/ia-core-apps/ia-core/RN`

**Estrutura**:
```
RN/
├── README.md
├── ModuloFuncionalidade1/
│   └── README.md
├── ModuloFuncionalidade2/
│   └── README.md
└── ...
```

**Padrão de Nomenclatura**:
- 3 letras em maiúsculas identificando o módulo (PREFIXO)
- 3 dígitos sequenciais por módulo (001, 002, 003, ...)
- Exemplo: FAM_001, PES_001, FIN_001

**Estrutura do Documento RN**:
- Visão Geral
- Referência (CDU, Service, Módulo)
- Regras de Negócio (Nome, Descrição, Critérios, Severidade, Referência CDU)
- Padrão de Implementação
- Referências

## Integração com README.md dos Módulos

Cada módulo deve ter README.md na raiz explicando:
- Objetivo do módulo
- Principais funcionalidades
- Tipos de testes aplicáveis
- Dependências principais
- ADRs relevantes

## Critérios de Tipos de Testes por Módulo

**Módulos Model (ia-core-*-model)**:
- Testes Unitários: DTOs, Entities, Enums, Interfaces
- Testes de Validação: Jakarta Validation annotations
- Testes de Conversão: Mappers e Converters
- Cobertura Esperada: 85%+

**Módulos Service (ia-core-*-service)**:
- Testes Unitários: Services, Validators, Rules, Business Logic
- Testes de Integração: Repositories, Event Publishing
- Testes de Transação: @Transactional annotations
- Cobertura Esperada: 85%+

**Módulos REST (ia-core-*-rest)**:
- Testes Unitários: Controllers, Filters, Exception Handlers
- Testes de Integração: Endpoints REST com MockMvc
- Testes de Segurança: JWT, Authentication, Authorization
- Cobertura Esperada: 85%+

**Módulos View (ia-core-*-view)**:
- Testes Unitários: Managers, Converters, Validators
- Testes de Integração: Views com SpringUIUnitTest
- Testes E2E: Fluxos críticos com TestBench (ADR-039)
- Cobertura Esperada: 85%+

## ADRs Principais

### Padrões de Desenvolvimento (001-099)

- **ADR-001**: Usar MapStruct para Mapeamento
- **ADR-002**: Usar Specification para Filtros
- **ADR-003**: Usar Translator para i18n
- **ADR-004**: Usar ServiceConfig para DI
- **ADR-005**: Usar Domain Events
- **ADR-010**: Padrões de Nomenclatura
- **ADR-011**: Padrões de Tratamento de Exceções
- **ADR-012**: Testing Patterns (inclui fluxo de desenvolvimento)
- **ADR-014**: Javadoc Standards
- **ADR-015**: Usar TSID para Identidade
- **ADR-018**: Business Rule Chain Pattern
- **ADR-019**: Service Validator Pattern
- **ADR-020**: Usar SuperBuilder para JPA
- **ADR-021**: Usar Lombok para Boilerplate
- **ADR-022**: Usar Java 21 como Base
- **ADR-023**: Usar Builder Pattern com Lombok
- **ADR-026**: Usar HasVersion para Versionamento
- **ADR-040**: Usar Classe CAMPOS Aninhada para Constantes

### Arquitetura de Aplicação (100-299)

- **ADR-006**: Usar EntityGraph para Performance
- **ADR-007**: Usar BaseEntity para Padronização
- **ADR-008**: Arquitetura MVVM
- **ADR-009**: Paginação com ListBaseController
- **ADR-017**: Usar Flyway para Migrações
- **ADR-024**: Versionamento de API via URL
- **ADR-025**: Usar Resilience4j
- **ADR-028**: Usar JWT para Autenticação
- **ADR-044**: Usar HTTP/1.1 para Comunicação REST
- **ADR-045**: Usar iCalendar/iTIP para Agendamento
- **ADR-047**: Usar UTF-8, Tags de Idioma e Web Linking para NLP

### Qualidade e Metodologia (300-599)

- **ADR-016**: Best Practices de ADRs
- **ADR-035**: Code Review Guidelines
- **ADR-036**: Conventional Commits
- **ADR-037**: Semantic Versioning
- **ADR-039**: Testes E2E Vaadin
- **ADR-041**: Implementar Análise de Pontos de Função
- **ADR-050**: Diretrizes Gerais de Padronização do Projeto
- **ADR-051**: Usar Semântica HTTP RFC 9110 para APIs REST
- **ADR-052**: Adotar MADR e Linguagem Normativa RFC 2119/8174
- **ADR-053**: Usar CDU para Documentação de Casos de Uso
- **ADR-054**: Usar RN para Documentação de Regras de Negócio