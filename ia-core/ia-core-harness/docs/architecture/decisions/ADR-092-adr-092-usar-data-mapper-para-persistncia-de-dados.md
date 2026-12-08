---
adr: ADR-092
title: adr-092:-usar-data-mapper-para-persistência-de-dados
status: Aceito
deciders: Martin Fowler
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-092
title: "ADR-092: Usar Data Mapper para Persistência de Dados"
status: Aceito
deciders: Martin Fowler
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-092: Usar Data Mapper para Persistência de Dados

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa persistir objetos de domínio em banco de dados relacionais. Misturar lógica de persistência com lógica de negócio viola o princípio de responsabilidade única e torna o código difícil de manter e testar.

## Decisão

Usar o padrão **Data Mapper** quando precisar mover dados entre objetos e banco de dados, mantendo-os independentes e separando a lógica de persistência da lógica de negócio.

## Detalhes

### Definição

Data Mapper é uma camada de mapeamento que move dados entre objetos e banco de dados, mantendo-os independentes. O padrão separa a lógica de persistência da lógica de negócio.

### Quando Usar

- Quando você quer separar lógica de persistência de lógica de negócio
- Quando você quer manter objetos de domínio independentes do banco de dados
- Quando você precisa de flexibilidade para mudar o esquema de banco de dados
- Quando você quer testar lógica de negócio sem banco de dados

### Estrutura

```
DomainObject
    - id: Long
    - data: Object

DataMapper (interface)
    + insert(domainObject)
    + update(domainObject)
    + delete(domainObject)
    + find(id): DomainObject

ConcreteDataMapper
    - database: Database
    + insert(domainObject)
    + update(domainObject)
    + delete(domainObject)
    + find(id): DomainObject
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Data Mapper | Separa persistência, testável | Mais código |
| Active Record | Simples | Acopla persistência |
| Repository | Abstração de coleção | Pode ser complexo |
| DAO | Simples | Menos abstrato |

### Critérios de Decisão

1. **Separação**: Lógica de persistência separada de negócio
2. **Independência**: Objetos independentes do banco
3. **Testabilidade**: Fácil testar sem banco

## Implementação

### Exemplo Básico

```java
// Domain Object
public class Pessoa {

    private Long id;
    private String nome;
    private String email;

    // Getters e setters sem lógica de persistência
}

// Data Mapper interface
public interface PessoaMapper {
    void insert(Pessoa pessoa);
    void update(Pessoa pessoa);
    void delete(Long id);
    Pessoa find(Long id);
    List<Pessoa> findAll();
}

// Concrete Data Mapper
public class PessoaMapperImpl implements PessoaMapper {

    private final DataSource dataSource;

    public PessoaMapperImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void insert(Pessoa pessoa) {
        String sql = "INSERT INTO pessoa (nome, email) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, pessoa.getNome());
            stmt.setString(2, pessoa.getEmail());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    pessoa.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pessoa", e);
        }
    }

    @Override
    public void update(Pessoa pessoa) {
        String sql = "UPDATE pessoa SET nome = ?, email = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pessoa.getNome());
            stmt.setString(2, pessoa.getEmail());
            stmt.setLong(3, pessoa.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar pessoa", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM pessoa WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar pessoa", e);
        }
    }

    @Override
    public Pessoa find(Long id) {
        String sql = "SELECT id, nome, email FROM pessoa WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Pessoa pessoa = new Pessoa();
                    pessoa.setId(rs.getLong("id"));
                    pessoa.setNome(rs.getString("nome"));
                    pessoa.setEmail(rs.getString("email"));
                    return pessoa;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pessoa", e);
        }
    }

    @Override
    public List<Pessoa> findAll() {
        String sql = "SELECT id, nome, email FROM pessoa";
        List<Pessoa> pessoas = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Pessoa pessoa = new Pessoa();
                pessoa.setId(rs.getLong("id"));
                pessoa.setNome(rs.getString("nome"));
                pessoa.setEmail(rs.getString("email"));
                pessoas.add(pessoa);
            }
            return pessoas;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pessoas", e);
        }
    }
}
```

### Exemplo com Spring Data JPA

```java
// Domain Object (Entity)
@Entity
@Table(name = "pessoa")
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome")
    private String nome;

    @Column(name = "email")
    private String email;

    // Getters e setters
}

// Repository (Data Mapper via Spring Data)
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    List<Pessoa> findByNomeContaining(String nome);

    Optional<Pessoa> findByEmail(String email);
}

// Service (Domain Logic)
@Service
public class PessoaService {

    private final PessoaRepository repository;

    public PessoaService(PessoaRepository repository) {
        this.repository = repository;
    }

    public Pessoa criar(Pessoa pessoa) {
        // Lógica de negócio
        validarPessoa(pessoa);
        return repository.save(pessoa);
    }

    public Pessoa atualizar(Pessoa pessoa) {
        validarPessoa(pessoa);
        return repository.save(pessoa);
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    public Pessoa buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Pessoa não encontrada"));
    }

    private void validarPessoa(Pessoa pessoa) {
        if (pessoa.getNome() == null || pessoa.getNome().isBlank()) {
            throw new ValidationException("Nome é obrigatório");
        }
    }
}
```

### Exemplo com MapStruct (DTO Mapper)

```java
// Entity
@Entity
public class Pessoa {

    @Id
    private Long id;
    private String nome;
    private String email;

    // Getters e setters
}

// DTO
public class PessoaDTO {

    private Long id;
    private String nome;
    private String email;

    // Getters e setters
}

// Mapper Interface
@Mapper(componentModel = "spring")
public interface PessoaMapper {

    PessoaDTO toDTO(Pessoa pessoa);
    Pessoa toEntity(PessoaDTO dto);

    List<PessoaDTO> toDTOList(List<Pessoa> pessoas);
    List<Pessoa> toEntityList(List<PessoaDTO> dtos);
}

// Service
@Service
public class PessoaService {

    private final PessoaRepository repository;
    private final PessoaMapper mapper;

    public PessoaDTO criar(PessoaDTO dto) {
        Pessoa pessoa = mapper.toEntity(dto);
        Pessoa saved = repository.save(pessoa);
        return mapper.toDTO(saved);
    }

    public PessoaDTO buscar(Long id) {
        Pessoa pessoa = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Pessoa não encontrada"));
        return mapper.toDTO(pessoa);
    }
}
```

### Exemplo com Custom Repository

```java
// Custom Repository Interface
public interface PessoaCustomRepository {

    List<Pessoa> buscarPorCriterios(String nome, String email);

    Page<Pessoa> buscarPaginado(PessoaFilter filter, Pageable pageable);
}

// Custom Repository Implementation
@Repository
public class PessoaCustomRepositoryImpl implements PessoaCustomRepository {

    private final EntityManager entityManager;

    public PessoaCustomRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Pessoa> buscarPorCriterios(String nome, String email) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Pessoa> query = cb.createQuery(Pessoa.class);
        Root<Pessoa> root = query.from(Pessoa.class);

        List<Predicate> predicates = new ArrayList<>();

        if (nome != null && !nome.isBlank()) {
            predicates.add(cb.like(root.get("nome"), "%" + nome + "%"));
        }

        if (email != null && !email.isBlank()) {
            predicates.add(cb.equal(root.get("email"), email));
        }

        query.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public Page<Pessoa> buscarPaginado(PessoaFilter filter, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Pessoa> query = cb.createQuery(Pessoa.class);
        Root<Pessoa> root = query.from(Pesa.class);

        // Aplica filtros
        List<Predicate> predicates = new ArrayList<>();
        if (filter.getNome() != null) {
            predicates.add(cb.like(root.get("nome"), "%" + filter.getNome() + "%"));
        }
        query.where(predicates.toArray(new Predicate[0]));

        // Aplica ordenação
        if (pageable.getSort() != null) {
            for (Sort.Order order : pageable.getSort()) {
                Path<Object> path = root.get(order.getProperty());
                query.orderBy(order.isAscending() ? cb.asc(path) : cb.desc(path));
            }
        }

        TypedQuery<Pessoa> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Pessoa> resultados = typedQuery.getResultList();
        long total = contarTotal(filter);

        return new PageImpl<>(resultados, pageable, total);
    }

    private long contarTotal(PessoaFilter filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Pessoa> root = query.from(Pessoa.class);

        query.select(cb.count(root));

        List<Predicate> predicates = new ArrayList<>();
        if (filter.getNome() != null) {
            predicates.add(cb.like(root.get("nome"), "%" + filter.getNome() + "%"));
        }
        query.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(query).getSingleResult();
    }
}
```

### Anti-Padrões a Evitar

1. **Data Mapper com lógica de negócio**: Mantenha apenas lógica de persistência
2. **Data Mapper que expõe banco**: Não exponha detalhes do banco
3. **Data Mapper sem transação**: Sempre use transações
4. **Data Mapper sem validação**: Valide dados antes de persistir

## Consequências

### Positivas

- ✅ Separa lógica de persistência de negócio
- ✅ Objetos independentes do banco
- ✅ Fácil testar sem banco
- ✅ Flexibilidade para mudar schema

### Negativas

- ❌ Mais código e complexidade
- ❌ Curva de aprendizado
- ❌ Overhead para casos simples
- ❌ Dificuldade em mapeamentos complexos

## Status de Implementação

✅ **COMPLETO**

- Spring Data JPA usado como implementação de Data Mapper
- ADR-001: MapStruct para mapeamento DTO-Entity
- Repositories customizados para queries complexas
- Separação clara entre entidades e DTOs

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Patterns of Enterprise Application Architecture**
   - Autor: Martin Fowler
   - Capítulo sobre Data Mapper

2. **Spring Data JPA**
   - URL: https://docs.spring.io/spring-data/jpa/docs/current/reference/html/
   - Implementação de Data Mapper via Spring

3. **ADR-001: MapStruct**
   - ADR complementar sobre mapeamento DTO-Entity

4. **ADR-002: Specification**
   - ADR complementar para filtros dinâmicos

5. **ADR-017: Flyway**
   - ADR complementar sobre migrações de banco
