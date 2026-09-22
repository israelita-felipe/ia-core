---
name: refactoring-with-architecture-decision-records
description: >-
  Refactoring code using Architecture Decision Records (ADRs) as a guide to identify missing patterns,
  apply best practices, and ensure architectural consistency. Use when refactoring existing code,
  reviewing code for ADR deviations, onboarding developers, conducting architectural code reviews,
  or migrating legacy code to current patterns.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - refactoring
  - architecture
  - adr
  - java
  - spring-boot
  - mapstruct
  - specification
  - mvvm
---

# Refatorando com Architecture Decision Records

Refatorando código usando ADRs como guia abrangente para aplicar padrões arquiteturais consistentemente no projeto.

**Importante**: Esta skill se aplica aos módulos do **ia-core**, que funcionam como bibliotecas/framework e não podem compor uma aplicação por si só. Esses módulos são base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de desenvolvimento. Uma aplicação real é composta pela combinação de múltiplos módulos ia-core mais código específico do domínio da aplicação.

## 💡 Quando Usar Esta Skill

- Ao refatorar código existente para seguir padrões arquiteturais
- Ao revisar código e identificar desvios dos ADRs
- Ao integrar novos desenvolvedores e explicar padrões
- Ao conduzir code reviews com critérios arquiteturais
- Ao migrar código legado para padrões atuais

## ⚡ Referência Rápida

**ADRs Principais para Refatoração**:
- **ADR-001**: MapStruct para mapeamento DTO-Entity (interface com @Mapper)
- **ADR-002**: Padrão Specification para filtros dinâmicos (SearchRequestDTO)
- **ADR-003**: Padrão Translator para i18n (classes constantes)
- **ADR-004**: ServiceConfig para injeção de dependências (classes config)
- **ADR-005**: Domain events para comunicação desacoplada (publicação automática)
- **ADR-006**: EntityGraph para otimização de query N+1
- **ADR-007**: BaseEntity para padronização de entidade (extends BaseEntity)
- **ADR-008**: MVVM com ViewModel (ViewModel + ViewModelConfig + PageView)
- **ADR-011**: Exception handling (hierarquia DomainException)
- **ADR-014**: Padrões Javadoc (documentação completa)
- **ADR-020**: SuperBuilder para entidades JPA (com herança)
- **ADR-021**: Lombok para redução de boilerplate
- **ADR-022**: Recursos Java 21 (records, pattern matching)

**Checklist de Refatoração**:
- Model: Extende BaseEntity, usa Lombok (@Getter/@Setter, não @Data), @EqualsAndHashCode(callSuper=false)
- DTO: Usa @Data/@Builder, validações com Translator, classe CAMPOS ou Record
- Mapper: Interface com @Mapper(componentModel="spring"), estende BaseEntityMapper
- Repository: Estende BaseEntityRepository, @EntityGraph para relações
- Service: Estende DefaultSecuredBaseService, recebe ServiceConfig, @Slf4j
- Controller: Estende ListBaseController, @RequestMapping("/api/${api.version}/...")
- View: Padrão MVVM (ViewModel @Scope("prototype"), ViewModelConfig @Component)

## 📝 Exemplos de Código

### Exemplo 1: Mapper MapStruct (ADR-001)

**Antes (Manual - ❌)**:
```java
public class PessoaMapper {
    public PessoaDTO toDTO(Pessoa pessoa) {
        PessoaDTO dto = new PessoaDTO();
        dto.setId(pessoa.getId());
        dto.setNome(pessoa.getNome());
        dto.setCpf(pessoa.getCpf());
        return dto;
    }
    
    public Pessoa toEntity(PessoaDTO dto) {
        Pessoa pessoa = new Pessoa();
        pessoa.setId(dto.getId());
        pessoa.setNome(dto.getNome());
        pessoa.setCpf(dto.getCpf());
        return pessoa;
    }
}
```

**Depois (MapStruct - ✅)**:
```java
@Mapper(componentModel = "spring")
public interface PessoaMapper extends BaseEntityMapper<Pessoa, PessoaDTO> {
    @Override
    PessoaDTO toDTO(Pessoa entity);
    
    @Override
    Pessoa toEntity(PessoaDTO dto);
}
```

### Exemplo 2: Padrão Specification (ADR-002)

**Antes (Múltiplos métodos de repositório - ❌)**:
```java
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    List<Pessoa> findByNome(String nome);
    List<Pessoa> findByTipo(TipoPessoa tipo);
    List<Pessoa> findByNomeAndTipo(String nome, TipoPessoa tipo);
    List<Pessoa> findByCpf(String cpf);
}
```

**Depois (Specification - ✅)**:
```java
public class PessoaSearchRequest extends SearchRequestDTO {
    private static final Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();
    
    protected PessoaSearchRequest() {
        createFilters(filterMap, PessoaTranslator.NOME,
                      PessoaDTO.CAMPOS.NOME, FieldType.STRING,
                      OperatorDTO.LIKE, OperatorDTO.EQUAL);
        createFilters(filterMap, PessoaTranslator.TIPO,
                      PessoaDTO.CAMPOS.TIPO, FieldType.ENUM,
                      OperatorDTO.EQUAL, OperatorDTO.IN);
    }
    
    @Override
    public Map<FilterProperty, Collection<FilterRequestDTO>> getAvaliableFilters() {
        return filterMap;
    }
}
```

### Exemplo 3: Padrão ServiceConfig (ADR-004)

**Antes (Injeção direta - ❌)**:
```java
@Service
public class PessoaService {
    @Autowired
    private PessoaRepository repository;
    @Autowired
    private PessoaMapper mapper;
    @Autowired
    private EnderecoRepository enderecoRepository;
}
```

**Depois (ServiceConfig - ✅)**:
```java
@Component
public class PessoaServiceConfig extends DefaultSecuredBaseServiceConfig<Pessoa, PessoaDTO> {
    @Getter
    private final EnderecoRepository enderecoRepository;
    
    public PessoaServiceConfig(
            PlatformTransactionManager transactionManager,
            BaseEntityRepository<Pessoa> repository,
            BaseEntityMapper<Pessoa, PessoaDTO> mapper,
            EnderecoRepository enderecoRepository) {
        super(transactionManager, repository, mapper);
        this.enderecoRepository = enderecoRepository;
    }
}

@Service
public class PessoaService extends DefaultSecuredBaseService<Pessoa, PessoaDTO> {
    public PessoaService(PessoaServiceConfig config) {
        super(config);
    }
}
```

### Exemplo 4: Padrão MVVM (ADR-008)

**Antes (Lógica misturada na View - ❌)**:
```java
@Route("pessoa")
public class PessoaView extends VerticalLayout {
    public PessoaView(PessoaService service) {
        Grid<PessoaDTO> grid = new Grid<>();
        grid.setItems(service.findAll());
        
        Button novo = new Button("Novo", e -> {
            PessoaDTO dto = new PessoaDTO();
            service.save(dto);
            grid.setItems(service.findAll());
        });
        
        add(grid, novo);
    }
}
```

**Depois (MVVM - ✅)**:
```java
@Scope("prototype")
public class PessoaPageViewModel extends ViewModel<PessoaDTO> {
    public PessoaPageViewModel(PessoaPageViewModelConfig config) {
        super(config);
    }
    
    @Override
    protected void onSearch(SearchRequestDTO request) {
        Page<PessoaDTO> page = getService().findAll(request);
        setItems(page.getContent());
        setTotalCount(page.getTotalElements());
    }
}

@Component
public class PessoaPageViewModelConfig extends ViewModelConfig<PessoaDTO> {
    public PessoaPageViewModelConfig(
            BaseClient<PessoaDTO> client,
            PessoaService service,
            CoreSecurityAuthorizationManager auth) {
        super(client, auth);
    }
    
    @Override
    public PessoaPageViewModel createViewModel() {
        return new PessoaPageViewModel(this);
    }
}

@Route("pessoa")
public class PessoaPageView extends PageView<PessoaDTO> {
    public PessoaPageView(PessoaPageViewModelConfig config) {
        super(config);
        buildUI();
    }
}
```

### Exemplo 5: Exception Handling (ADR-011)

**Antes (Exceções genéricas - ❌)**:
```java
public PessoaDTO buscar(Long id) {
    if (id == null) {
        throw new RuntimeException("ID não pode ser null");
    }
    Pessoa pessoa = repository.findById(id).orElse(null);
    if (pessoa == null) {
        throw new Exception("Pessoa não encontrada");
    }
    return mapper.toDTO(pessoa);
}
```

**Depois (Exceções de domínio - ✅)**:
```java
public PessoaDTO buscar(Long id) {
    Objects.requireNonNull(id, "ID não pode ser null");
    Pessoa pessoa = repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Pessoa", id));
    return mapper.toDTO(pessoa);
}
```

### Exemplo 6: EntityGraph para Performance (ADR-006)

**Antes (Queries N+1 - ❌)**:
```java
List<Evento> eventos = repository.findAll();
for (Evento e : eventos) {
    System.out.println(e.getLocal().getNome()); // Additional query!
}
```

**Depois (EntityGraph - ✅)**:
```java
@NamedEntityGraph(
    name = "Evento.withAll",
    attributeNodes = {
        @NamedAttributeNode("local"),
        @NamedAttributeNode("materiais")
    }
)
public class Evento extends BaseEntity { }

@EntityGraph("Evento.withAll")
Optional<Evento> findByIdWithAll(Long id);
```

## 🔧 Referência de API

**Classes Base**:
- `BaseEntity`: Entidade padrão com id, version, campos de auditoria
- `BaseEntityRepository`: Repositório com métodos comuns
- `BaseEntityMapper<Entity, DTO>`: Interface mapper para MapStruct
- `DefaultSecuredBaseService<Entity, DTO>`: Serviço com segurança
- `DefaultSecuredBaseServiceConfig<Entity, DTO>`: Classe de configuração
- `ViewModel<DTO>`: ViewModel para padrão MVVM
- `ViewModelConfig<DTO>`: Configuração de ViewModel
- `PageView<DTO>`: View de página Vaadin

**Hierarquia de Exceções**:
```
RuntimeException
    └── DomainException (abstrata)
        ├── ResourceNotFoundException (404)
        ├── ValidationException (400)
        └── BusinessException (400)
```

**Anotações Principais**:
- `@Mapper(componentModel = "spring")`: Mapper MapStruct
- `@NamedEntityGraph`: Definição de entity graph JPA
- `@EntityGraph`: Aplica entity graph à query
- `@Scope("prototype")`: Escopo ViewModel
- `@Component`: Escopo ViewModelConfig
- `@Slf4j`: Logging Lombok

## 🏗️ Arquitetura

**Estrutura de Camadas**:
1. **Camada Model**: Entidades JPA estendendo BaseEntity
2. **Camada DTO**: Objetos de transferência de dados com validações
3. **Camada Mapper**: Interfaces MapStruct para mapeamento
4. **Camada Repository**: Repositórios JPA com EntityGraph
5. **Camada Service**: Lógica de negócio com ServiceConfig
6. **Camada Controller**: Endpoints REST com versionamento
7. **Camada View**: Views Vaadin com padrão MVVM

**Princípios de Design**:
- **Responsabilidade Única**: Cada classe tem uma responsabilidade
- **Inversão de Dependência**: Dependa de abstrações, não de implementações
- **DRY**: Use classes base para evitar repetição
- **KISS**: Mantenha código simples e legível
- **Clean Code**: Nomes significativos, métodos pequenos

## ⚠️ Problemas Comuns

**Problema**: Mapeamento manual entre DTO e Entity
**Solução**: Use MapStruct com anotação @Mapper

**Problema**: Múltiplos métodos de repositório para combinações de filtro
**Solução**: Use padrão Specification com SearchRequestDTO

**Problema**: Lógica de negócio em classes View
**Solução**: Use padrão MVVM com ViewModel

**Problema**: Problema de query N+1
**Solução**: Use @EntityGraph para carregar relações eager

**Problema**: Campos de auditoria duplicados em entidades
**Solução**: Estenda BaseEntity em vez de duplicar campos

**Problema**: Exceções genéricas sem contexto
**Solução**: Use hierarquia DomainException com exceções específicas

**Problema**: Strings hardcoded para labels/mensagens
**Solução**: Use padrão Translator com classes constantes

**Problema**: Injeção direta de campo em serviços
**Solução**: Use padrão ServiceConfig com injeção de construtor

## 📚 References

- [ADR-001: MapStruct](/home/israel/git/ia-core-apps/ia-core/ADR/001-use-mapstruct-for-mapping.md)
- [ADR-002: Specification](/home/israel/git/ia-core-apps/ia-core/ADR/002-use-specification-for-filtering.md)
- [ADR-003: Translator](/home/israel/git/ia-core-apps/ia-core/ADR/003-use-translator-for-i18n.md)
- [ADR-004: ServiceConfig](/home/israel/git/ia-core-apps/ia-core/ADR/004-use-serviceconfig-for-di.md)
- [ADR-005: Domain Events](/home/israel/git/ia-core-apps/ia-core/ADR/005-use-domain-events.md)
- [ADR-006: EntityGraph](/home/israel/git/ia-core-apps/ia-core/ADR/006-use-entitygraph-for-performance.md)
- [ADR-007: BaseEntity](/home/israel/git/ia-core-apps/ia-core/ADR/007-use-baseentity-for-entity-standardization.md)
- [ADR-008: MVVM](/home/israel/git/ia-core-apps/ia-core/ADR/008-mvvm-architecture-with-viewmodel.md)
- [ADR-011: Exception Handling](/home/israel/git/ia-core-apps/ia-core/ADR/011-exception-handling-patterns.md)
- [ADR-014: Javadoc](/home/israel/git/ia-core-apps/ia-core/ADR/014-javadoc-standards.md)
- [ADR-020: SuperBuilder](/home/israel/git/ia-core-apps/ia-core/ADR/020-use-superbuilder-for-jpa-entities.md)
- [ADR-021: Lombok](/home/israel/git/ia-core-apps/ia-core/ADR/021-use-lombok-for-boilerplate-reduction.md)
- [ADR-022: Java 21](/home/israel/git/ia-core-apps/ia-core/ADR/022-use-java-21-as-base-version.md)
