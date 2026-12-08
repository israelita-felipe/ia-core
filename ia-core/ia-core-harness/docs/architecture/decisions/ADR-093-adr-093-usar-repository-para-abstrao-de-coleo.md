---
adr: ADR-093
title: adr-093:-usar-repository-para-abstração-de-coleção
status: Aceito
deciders: Martin Fowler
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-093
title: "ADR-093: Usar Repository para Abstração de Coleção"
status: Aceito
deciders: Martin Fowler
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-093: Usar Repository para Abstração de Coleção

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa abstrair o acesso a dados, fornecendo uma interface orientada a coleção para persistência e recuperação de objetos. Misturar código de acesso a dados com lógica de negócio viola o princípio de responsabilidade única.

## Decisão

Usar o padrão **Repository** quando precisar abstrair o acesso a dados, fornecendo uma interface que se assemelha a uma coleção para persistência e recuperação de objetos de domínio.

## Detalhes

### Definição

Repository é um padrão que media entre o domínio e o mapeamento de dados, agindo como uma coleção orientada a domínio de objetos. O padrão fornece uma interface orientada a coleção para acesso a objetos de domínio.

### Quando Usar

- Quando você precisa abstrair o acesso a dados
- Quando você quer fornecer uma interface orientada a coleção
- Quando você precisa testar lógica de negócio sem banco de dados
- Quando você quer separar lógica de acesso a dados de lógica de negócio

### Estrutura

```
Repository (interface)
    + add(entity)
    + remove(entity)
    + findById(id): Entity
    + findAll(): List<Entity>
    + findByCriteria(criteria): List<Entity>

ConcreteRepository
    - dataMapper: DataMapper
    + add(entity)
    + remove(entity)
    + findById(id): Entity
    + findAll(): List<Entity>
    + findByCriteria(criteria): List<Entity>
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Repository | Interface coleção, abstração | Mais código |
| Data Mapper | Separa persistência | Menos abstrato |
| DAO | Simples | Menos orientado a domínio |
| Active Record | Simples | Acopla persistência |

### Critérios de Decisão

1. **Abstração**: Interface orientada a coleção
2. **Separação**: Separar acesso a dados de negócio
3. **Testabilidade**: Fácil testar sem banco

## Implementação

### Exemplo Básico

```java
// Repository interface
public interface PessoaRepository {

    Pessoa salvar(Pessoa pessoa);
    void deletar(Long id);
    Optional<Pessoa> buscarPorId(Long id);
    List<Pessoa> buscarTodos();
    List<Pessoa> buscarPorNome(String nome);
}

// Concrete Repository
@Repository
public class PessoaRepositoryImpl implements PessoaRepository {

    private final EntityManager entityManager;

    public PessoaRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public Pessoa salvar(Pessoa pessoa) {
        if (pessoa.getId() == null) {
            entityManager.persist(pessoa);
            return pessoa;
        } else {
            return entityManager.merge(pessoa);
        }
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Pessoa pessoa = entityManager.find(Pessoa.class, id);
        if (pessoa != null) {
            entityManager.remove(pessoa);
        }
    }

    @Override
    public Optional<Pessoa> buscarPorId(Long id) {
        Pessoa pessoa = entityManager.find(Pessoa.class, id);
        return Optional.ofNullable(pessoa);
    }

    @Override
    public List<Pessoa> buscarTodos() {
        TypedQuery<Pessoa> query = entityManager.createQuery(
            "SELECT p FROM Pessoa p", Pessoa.class);
        return query.getResultList();
    }

    @Override
    public List<Pessoa> buscarPorNome(String nome) {
        TypedQuery<Pessoa> query = entityManager.createQuery(
            "SELECT p FROM Pessoa p WHERE p.nome LIKE :nome", Pessoa.class);
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }
}
```

### Exemplo com Spring Data JPA

```java
// Repository interface (Spring Data)
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    List<Pessoa> findByNomeContaining(String nome);

    Optional<Pessoa> findByEmail(String email);

    @Query("SELECT p FROM Pessoa p WHERE p.nome = :nome AND p.email = :email")
    Optional<Pessoa> findByNomeAndEmail(@Param("nome") String nome, @Param("email") String email);

    @Query("SELECT p FROM Pessoa p WHERE p.dataCriacao >= :dataInicio")
    List<Pessoa> buscarCriadosApos(@Param("dataInicio") LocalDateTime dataInicio);
}

// Service usando Repository
@Service
public class PessoaService {

    private final PessoaRepository repository;

    public PessoaService(PessoaRepository repository) {
        this.repository = repository;
    }

    public PessoaDTO criar(PessoaDTO dto) {
        Pessoa pessoa = converterParaEntidade(dto);
        Pessoa saved = repository.save(pessoa);
        return converterParaDTO(saved);
    }

    public PessoaDTO atualizar(Long id, PessoaDTO dto) {
        Pessoa pessoa = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Pessoa não encontrada"));

        pessoa.setNome(dto.getNome());
        pessoa.setEmail(dto.getEmail());

        Pessoa updated = repository.save(pessoa);
        return converterParaDTO(updated);
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    public PessoaDTO buscar(Long id) {
        Pessoa pessoa = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Pessoa não encontrada"));
        return converterParaDTO(pessoa);
    }

    public List<PessoaDTO> buscarTodos() {
        return repository.findAll().stream()
            .map(this::converterParaDTO)
            .collect(Collectors.toList());
    }

    public List<PessoaDTO> buscarPorNome(String nome) {
        return repository.findByNomeContaining(nome).stream()
            .map(this::converterParaDTO)
            .collect(Collectors.toList());
    }
}
```

### Exemplo com Specification (ADR-002)

```java
// Repository interface
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long>, JpaSpecificationExecutor<Pessoa> {
}

// Specification
public class PessoaSpecification {

    public static Specification<Pessoa> comNome(String nome) {
        return (root, query, cb) -> {
            if (nome == null || nome.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(root.get("nome"), "%" + nome + "%");
        };
    }

    public static Specification<Pessoa> comEmail(String email) {
        return (root, query, cb) -> {
            if (email == null || email.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("email"), email);
        };
    }

    public static Specification<Pessoa> comStatus(PessoaStatus status) {
        return (root, query, cb) -> {
            if (status == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("status"), status);
        };
    }
}

// Service usando Specification
@Service
public class PessoaService {

    private final PessoaRepository repository;

    public List<PessoaDTO> buscarComFiltros(PessoaFilter filter) {
        Specification<Pessoa> spec = Specification.where(null);

        if (filter.getNome() != null) {
            spec = spec.and(PessoaSpecification.comNome(filter.getNome()));
        }

        if (filter.getEmail() != null) {
            spec = spec.and(PessoaSpecification.comEmail(filter.getEmail()));
        }

        if (filter.getStatus() != null) {
            spec = spec.and(PessoaSpecification.comStatus(filter.getStatus()));
        }

        return repository.findAll(spec).stream()
            .map(this::converterParaDTO)
            .collect(Collectors.toList());
    }
}
```

### Exemplo com Paginação

```java
// Repository interface
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    Page<Pessoa> findByNomeContaining(String nome, Pageable pageable);
}

// Service com paginação
@Service
public class PessoaService {

    private final PessoaRepository repository;

    public Page<PessoaDTO> buscarPaginado(PessoaFilter filter, Pageable pageable) {
        Specification<Pessoa> spec = Specification.where(null);

        if (filter.getNome() != null) {
            spec = spec.and(PessoaSpecification.comNome(filter.getNome()));
        }

        Page<Pessoa> page = repository.findAll(spec, pageable);

        return page.map(this::converterParaDTO);
    }

    public Page<PessoaDTO> buscarPorNomePaginado(String nome, Pageable pageable) {
        Page<Pessoa> page = repository.findByNomeContaining(nome, pageable);
        return page.map(this::converterParaDTO);
    }
}
```

### Exemplo com Custom Repository

```java
// Custom Repository Interface
public interface CustomPessoaRepository {

    Page<Pessoa> buscarComFiltrosComplexos(PessoaFilter filter, Pageable pageable);

    List<Pessoa> buscarPorCriteriosDinamicos(Map<String, Object> criterios);
}

// Custom Repository Implementation
@Repository
public class CustomPessoaRepositoryImpl implements CustomPessoaRepository {

    private final EntityManager entityManager;

    public CustomPessoaRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<Pessoa> buscarComFiltrosComplexos(PessoaFilter filter, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Pessoa> query = cb.createQuery(Pessoa.class);
        Root<Pessoa> root = query.from(Pessoa.class);

        // Aplica filtros
        List<Predicate> predicates = new ArrayList<>();
        if (filter.getNome() != null) {
            predicates.add(cb.like(root.get("nome"), "%" + filter.getNome() + "%"));
        }
        if (filter.getEmail() != null) {
            predicates.add(cb.equal(root.get("email"), filter.getEmail()));
        }
        if (filter.getStatus() != null) {
            predicates.add(cb.equal(root.get("status"), filter.getStatus()));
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

    @Override
    public List<Pessoa> buscarPorCriteriosDinamicos(Map<String, Object> criterios) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Pessoa> query = cb.createQuery(Pessoa.class);
        Root<Pessoa> root = query.from(Pessoa.class);

        List<Predicate> predicates = new ArrayList<>();
        for (Map.Entry<String, Object> entry : criterios.entrySet()) {
            String campo = entry.getKey();
            Object valor = entry.getValue();

            if (valor != null) {
                predicates.add(cb.equal(root.get(campo), valor));
            }
        }

        query.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(query).getResultList();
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
        if (filter.getEmail() != null) {
            predicates.add(cb.equal(root.get("email"), filter.getEmail()));
        }
        if (filter.getStatus() != null) {
            predicates.add(cb.equal(root.get("status"), filter.getStatus()));
        }

        query.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(query).getSingleResult();
    }
}
```

### Anti-Padrões a Evitar

1. **Repository com lógica de negócio**: Mantenha apenas lógica de acesso a dados
2. **Repository que expõe EntityManager**: Não exponha detalhes de implementação
3. **Repository sem transação**: Sempre use transações
4. **Repository com queries muito complexas**: Use custom repositories para queries complexas

## Consequências

### Positivas

- ✅ Interface orientada a coleção
- ✅ Separa acesso a dados de negócio
- ✅ Fácil testar com mocks
- ✅ Abstração de implementação

### Negativas

- ❌ Mais código e complexidade
- ❌ Curva de aprendizado
- ❌ Overhead para casos simples
- ❌ Pode esconder performance issues

## Status de Implementação

✅ **COMPLETO**

- Spring Data JPA usado como implementação de Repository
- ADR-002: Specification para filtros dinâmicos
- Repositories customizados para queries complexas
- Paginação e ordenação suportadas

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Patterns of Enterprise Application Architecture**
   - Autor: Martin Fowler
   - Capítulo sobre Repository

2. **Spring Data JPA**
   - URL: https://docs.spring.io/spring-data/jpa/docs/current/reference/html/
   - Implementação de Repository via Spring

3. **ADR-002: Specification**
   - ADR complementar para filtros dinâmicos

4. **ADR-092: Data Mapper**
   - ADR complementar sobre persistência de dados

5. **ADR-017: Flyway**
   - ADR complementar sobre migrações de banco
