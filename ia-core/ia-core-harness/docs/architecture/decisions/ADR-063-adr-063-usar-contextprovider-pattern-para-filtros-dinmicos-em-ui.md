---
adr: ADR-063
title: core_063-use-context-provider-pattern-for-dynamic-filtering
status: accepted
deciders: 
data: 
tags:
  - adr
  - decisao-arquitetural
---

---
status: accepted
date: 2026-08-05
decision-makers:
  - Architect
  - Team Lead
consulted:
  - Development Team
informed:
  - UI Developers
  - Service Developers
---

# ADR-063: Usar ContextProvider Pattern para Filtros Dinâmicos em UI

## Status

✅ Aceito

## Contexto e Problema

A aplicação precisa de uma forma padronizada de fornecer contexto de filtros dinâmicos para componentes de UI, especialmente em formulários de busca e seleção. Cada entidade pode ter diferentes campos filtráveis, tipos de dados e operadores suportados. Sem um padrão unificado, cada componente UI precisaria implementar sua própria lógica de filtragem, resultando em código duplicado, inconsistências e dificuldade de manutenção.

**Importante**: Este ADR se aplica aos módulos do ia-core, que funcionam como bibliotecas/framework e não podem compor uma aplicação por si só. Esses módulos são base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de desenvolvimento.

## Drivers da Decisão

- **Consistência**: Padronizar a definição de filtros entre diferentes entidades e componentes UI
- **Type-safety**: Usar constantes DTO.CAMPOS (ADR-040) para evitar strings hardcoded
- **Manutenibilidade**: Centralizar a definição de filtros em classes dedicadas
- **Flexibilidade**: Suportar diferentes tipos de campos (FieldType) e operadores
- **Integração**: Integrar com Specification pattern (ADR-002) e Translator pattern (ADR-003)
- **Reutilização**: Permitir que múltiplos componentes UI usem a mesma definição de contexto

## Opções Consideradas

### Opção 1: ContextProvider Pattern
- Implementar interface `ContextProvider<D>` com método `getContextFilters()`
- Criar classe base `AbstractContextProvider<T, D>` com implementação comum
- Usar `ContextDefinition<D>` com builder pattern para definir filtros
- Integrar com `BaseEntityRepository<T>` e `SearchSpecification<T>`

### Opção 2: Anotações em DTOs
- Usar anotações `@FilterField` nos campos do DTO
- Processar anotações via reflection em tempo de execução
- Desvantagens: overhead de reflection, menos type-safe, difícil de customizar

### Opção 3: Configuração JSON/YAML
- Definir filtros em arquivos de configuração externos
- Carregar configuração em tempo de execução
- Desvantagens: perda de type-safety, difícil de manter sincronizado com DTOs, não compilável

### Opção 4: Hardcoded em Componentes UI
- Implementar lógica de filtro diretamente em cada componente UI
- Desvantagens: código duplicado, difícil de manter, inconsistências

## Resultado da Decisão

**Opção 1: ContextProvider Pattern**

O ContextProvider Pattern oferece o melhor equilíbrio entre type-safety, manutenibilidade e flexibilidade. Ele permite:

- Definição centralizada e type-safe de filtros
- Integração natural com padrões existentes (Specification, Translator, DTO.CAMPOS)
- Suporte a diferentes FieldTypes e operadores
- Reutilização entre múltiplos componentes UI
- Validação em tempo de compilação

## Detalhes

### Estrutura do Pattern

```java
public interface ContextProvider<D extends DTO<?>> {
    String getContextName();
    List<ContextDefinition<D>> getContextFilters();
    Page<?> getContextValues(SearchRequestDTO request);
}

@RequiredArgsConstructor
public abstract class AbstractContextProvider<T extends Serializable, D extends DTO<?>>
    implements ContextProvider<D> {

    private final BaseEntityRepository<T> repository;
    private final Mapper<T, D> mapper;
    private final SearchRequestMapper searchRequestMapper;

    // Implementação comum de getContextValues usando SearchSpecification
}
```

### ContextDefinition

```java
public class ContextDefinition<D extends DTO<?>> {
    private FilterRequestDTO filter;
    private Function<D, ?> extractor;

    public boolean matches(FilterRequestDTO filter) {
        return this.filter.getKey().equals(filter.getKey());
    }

    public Object extract(D dto) {
        return extractor.apply(dto);
    }
}
```

### Implementação de Exemplo

```java
@Component
public class AgenciaContextProvider extends AbstractContextProvider<Agencia, AgenciaDTO> {

    public AgenciaContextProvider(
        BaseEntityRepository<Agencia> repository,
        Mapper<Agencia, AgenciaDTO> mapper,
        SearchRequestMapper searchRequestMapper
    ) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return AgenciaTranslator.AGENCIA;
    }

    @Override
    public List<ContextDefinition<AgenciaDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<AgenciaDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(AgenciaDTO.CAMPOS.NOME)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(AgenciaDTO::getNome)
                .build(),
            ContextDefinition.<AgenciaDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(AgenciaDTO.CAMPOS.NUMERO)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(AgenciaDTO::getNumero)
                .build());
    }
}
```

### Regras de Implementação

1. **ContextProvider DEVE ser implementado apenas para entidades com BaseEntityRepository**
   - Entidades sem repositório não precisam de ContextProvider
   - Exemplos de entidades que NÃO devem ter ContextProvider:
     - Entidades de relacionamento (ex: EnderecoFamilia, IntegranteFamilia)
     - Entidades com @ElementCollection (ex: Contato, ContaTipoMovimento)
     - Entidades que não estendem BaseEntity (ex: SchedulerConfigTrigger)

2. **FilterRequestDTO.key DEVE usar DTO.CAMPOS constants**
   - Seguir ADR-040 para constantes de campos
   - Nunca usar strings hardcoded
   - Exemplo: `.key(AgenciaDTO.CAMPOS.NOME)` em vez de `.key("nome")`

3. **ContextName DEVE usar Translator constants**
   - Seguir ADR-003 para internacionalização
   - Exemplo: `return AgenciaTranslator.AGENCIA;`

4. **FieldType DEVE corresponder ao tipo Java do campo**
   - STRING para String
   - INTEGER para Integer
   - LONG para Long
   - DOUBLE para Double
   - DATE para LocalDate
   - TIME para LocalTime
   - DATE_TIME para LocalDateTime
   - BOOLEAN para Boolean
   - ENUM para Enum
   - OBJECT para Object genérico
   - CHAR para Character

5. **Extractor DEVE usar método getter do DTO**
   - Exemplo: `.extractor(AgenciaDTO::getNome)`
   - Garante type-safety e consistência

### Integração com Componentes UI

Componentes UI como `FilterRequestCollectionFormView` podem usar ContextProvider para:

1. Obter lista de filtros disponíveis via `getContextFilters()`
2. Criar campos dinâmicos baseados em FieldType
3. Carregar valores disponíveis via `getContextValues()`
4. Aplicar filtros usando SearchSpecification

## Consequências

### Positivas

- ✅ Definição centralizada e type-safe de filtros
- ✅ Integração natural com ADR-002 (Specification), ADR-003 (Translator), ADR-040 (DTO.CAMPOS)
- ✅ Suporte a diferentes FieldTypes e operadores
- ✅ Reutilização entre múltiplos componentes UI
- ✅ Validação em tempo de compilação
- ✅ Separação clara entre definição de contexto e lógica UI
- ✅ Facilita testes unitários de definição de filtros

### Negativas

- ❌ Requer criação de classe ContextProvider por entidade
- ❌ Aumenta número de classes no projeto
- ❌ Curva de aprendizado inicial para o padrão

## Confirmação de Implementação

A conformidade com este ADR é validada através de:

1. **Revisão de código**: Verificar se ContextProviders usam DTO.CAMPOS constants
2. **ArchUnit**: Regras para garantir que ContextProviders só existam para entidades com BaseEntityRepository
3. **Testes unitários**: Verificar que getContextFilters() retorna definições corretas
4. **Integração contínua**: Build falha se ContextProvider violar regras

### Exemplo de Regra ArchUnit

```java
@ArchTest
static final ArchRule context_providers_must_only_exist_for_entities_with_repository =
    classes().that().implement(ContextProvider.class)
        .should().beAssignableTo(AbstractContextProvider.class)
        .andShould(new ArchCondition<JavaClass>("have corresponding BaseEntityRepository") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                // Verificar se existe BaseEntityRepository para a entidade
            }
        });
```

## Referências

1. **ADR-002: Usar Specification Pattern para Filtros Dinâmicos**
   - ContextProvider usa SearchSpecification para executar filtros
   - Integração com OperatorDTO e FieldType

2. **ADR-003: Usar Translator para i18n**
   - ContextName deve usar Translator constants
   - Internacionalização de rótulos de filtros

3. **ADR-040: Usar Classe CAMPOS Aninhada para Constantes**
   - FilterRequestDTO.key deve usar DTO.CAMPOS constants
   - Evita strings hardcoded

4. **ADR-012: Testing Patterns**
   - ContextProviders devem ter testes unitários
   - Cobertura mínima de 85% para módulos Service

5. **Spring Data JPA Documentation**
   - URL: https://spring.io/projects/spring-data-jpa
   - Documentação sobre Specification e Repository

6. **Vaadin Documentation**
   - URL: https://vaadin.com/docs
   - Integração de componentes UI com Spring Data

## Data

2026-08-05

## Revisores

- Architect
- Team Lead
- UI Developer
