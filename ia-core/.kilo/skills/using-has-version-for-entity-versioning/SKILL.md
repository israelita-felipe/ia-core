---
name: using-has-version-for-entity-versioning
description: >-
  Using the HasVersion<T> interface as a standardized contract for version control in JPA entities
  to ensure compatibility between different version types (Long, Integer) and provide a consistent
  default value for optimistic locking. Use when creating or refactoring JPA entities with version
  control, implementing optimistic locking to prevent concurrent updates, standardizing the version
  field across multiple entities, or using different version types (Long, Integer).
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - version-control
  - optimistic-locking
  - jpa
  - java
---

# Usando HasVersion para Versionamento de Entidade

Usando interface HasVersion para bloqueio otimista padronizado em entidades JPA.

## 💡 Quando Usar Esta Skill

- Ao criar ou refatorar entidades JPA com controle de versão
- Ao implementar bloqueio otimista para prevenir atualizações concorrentes
- Ao padronizar o campo de versão em múltiplas entidades
- Ao usar diferentes tipos de versão (Long, Integer)

## ⚡ Referência Rápida

**Interface**: `HasVersion<T>` com método `getVersion()` e `DEFAULT_VERSION = 1L`

**Integração BaseEntity**: Já implementa `HasVersion<Long>` - apenas estenda BaseEntity

**Gerenciamento Automático**: JPA/Hibernate gerencia incrementos de versão automaticamente

**Bloqueio Otimista**: Lança `OptimisticLockException` em atualizações concorrentes

**Valor Padrão**: Versão começa em 1, incrementa em cada atualização

## 📝 Exemplos de Código

### Exemplo 1: Interface HasVersion

```java
public interface HasVersion<T> {
    Long DEFAULT_VERSION = 1L;
    T getVersion();
}
```

### Exemplo 2: Entidade com HasVersion via BaseEntity

**Antes (Campo de versão manual - ❌)**:
```java
@Entity
@Table(name = "pessoa")
public class Pessoa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;  // ❌ Duplicated in each entity

    @Column(length = 100, nullable = false)
    private String nome;
}
```

**Depois (Via BaseEntity com HasVersion - ✅)**:
```java
@Entity
@Table(name = "pessoa")
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@ToString(callSuper = false)
@EqualsAndHashCode(callSuper = false)
public class Pessoa extends BaseEntity {
    @Column(length = 100, nullable = false)
    private String nome;
    // Version inherited from BaseEntity via HasVersion<Long>
}
```

### Exemplo 3: Configuração BaseEntity

```java
@MappedSuperclass
@SuperBuilder(toBuilder = true)
public abstract class BaseEntity implements Serializable, HasVersion<Long>, Comparable<BaseEntity> {
    @Id
    private Long id;

    @Default
    @Version
    @Column(name = "version", columnDefinition = "bigint default 1", nullable = false)
    private Long version = HasVersion.DEFAULT_VERSION;
}
```

### Exemplo 4: Comportamento de Bloqueio Otimista

```java
// Scenario 1: Concurrent update detected
Pessoa pessoa1 = repository.findById(id).get(); // version = 1
Pessoa pessoa2 = repository.findById(id).get(); // version = 1

pessoa1.setNome("Nome A");
repository.save(pessoa1); // version = 2, OK

pessoa2.setNome("Nome B");
repository.save(pessoa2); // ❌ OptimisticLockException!
// version 1 != 2 (stale data)
```

### Exemplo 5: Testando Incremento de Versão

```java
@Test
void deveIncrementarVersaoAoAtualizar() {
    // Given
    Pessoa pessoa = Pessoa.builder()
        .nome("Original")
        .build();
    repository.saveAndFlush(pessoa);
    
    Long versaoInicial = pessoa.getVersion();
    assertThat(versaoInicial).isEqualTo(1L);

    // When
    pessoa.setNome("Atualizado");
    repository.saveAndFlush(pessoa);

    // Then
    assertThat(pessoa.getVersion()).isEqualTo(2L);
}
```

### Exemplo 6: Tratando OptimisticLockException

```java
@Service
@Slf4j
public class PessoaService {
    public PessoaDTO updateWithRetry(Long id, PessoaDTO dto) {
        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                Pessoa pessoa = repository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Pessoa", id));
                
                pessoa.setNome(dto.getNome());
                Pessoa saved = repository.save(pessoa);
                return mapper.toDTO(saved);
                
            } catch (OptimisticLockException e) {
                if (attempt == maxRetries) {
                    log.error("Falha após {} tentativas de update para id: {}", maxRetries, id);
                    throw new BusinessException("Conflito de atualização, tente novamente");
                }
                log.warn("Conflito na tentativa {}/{}, retrying...", attempt, maxRetries);
            }
        }
        throw new IllegalStateException("Não deveria chegar aqui");
    }
}
```

### Exemplo 7: Método Genérico com HasVersion

```java
public <T extends BaseEntity & HasVersion<Long>> boolean isStale(T entity) {
    T fresh = repository.findById(entity.getId()).orElse(null);
    if (fresh == null) {
        return true; // Entity was removed
    }
    return !fresh.getVersion().equals(entity.getVersion());
}
```

## 🔧 Referência de API

**Interface HasVersion<T>**:
- `DEFAULT_VERSION`: Valor constante `1L`
- `getVersion()`: Retorna versão atual

**Anotações JPA**:
- `@Version`: Marca campo para bloqueio otimista
- `@Column(columnDefinition = "bigint default 1")`: Define valor padrão

**Exceção**: `OptimisticLockException` lançada em conflito de atualização concorrente

## 🏗️ Arquitetura

**Gerenciamento de Versão**:
1. Entidade criada com versão = 1 (padrão)
2. Entidade persistida, versão armazenada no banco de dados
3. Na atualização, JPA verifica se versão corresponde ao banco
4. Se corresponder, versão incrementa e atualização tem sucesso
5. Se não corresponder, OptimisticLockException lançada

**Fluxo de Bloqueio Otimista**:
- Lê entidade com versão N
- Modifica entidade na memória
- Ao salvar, verifica se banco ainda tem versão N
- Se sim, atualiza para N+1
- Se não (versão mudou), lança exceção

## ⚠️ Problemas Comuns

**Problema**: Entidade define seu próprio campo de versão
**Solução**: Remova campo, estenda BaseEntity

**Problema**: Versão não começando em 1
**Solução**: Garanta `columnDefinition = "bigint default 1"` em BaseEntity

**Problema**: OptimisticLockException não tratado
**Solução**: Adicione lógica de retry ou mensagem de erro amigável

**Problema**: Campo de versão redefinido em classe filha
**Solução**: Não redefina, herde de BaseEntity

## 📚 References

- [ADR-026: HasVersion](/home/israel/git/ia-core-apps/ia-core/ADR/026-use-has-version-for-entity-versioning.md)
- [ADR-007: BaseEntity](/home/israel/git/ia-core-apps/ia-core/ADR/007-use-baseentity-for-entity-standardization.md)
- [ADR-020: SuperBuilder](/home/israel/git/ia-core-apps/ia-core/ADR/020-use-superbuilder-for-jpa-entities.md)
- [JPA Optimistic Locking](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#locking-optimistic)
