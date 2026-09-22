---
name: using-superbuilder-for-jpa-entities
description: >-
  Using @SuperBuilder from Lombok instead of standard @Builder for JPA entities that extend
  BaseEntity to enable fluent builders with all fields from the inheritance hierarchy,
  including audit and versioning fields. Use when creating a JPA entity that extends BaseEntity,
  creating entity instances with fluent builder, copying entities with toBuilder, creating test
  data with entities, or including superclass fields in the builder.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - lombok
  - builder-pattern
  - jpa
  - java
---

# Usando SuperBuilder para Entidades JPA

Usando @SuperBuilder para builders fluentes com suporte a herança em entidades JPA.

## 💡 Quando Usar Esta Skill

- Ao criar uma entidade JPA que estende BaseEntity
- Ao criar instâncias de entidade com builder fluente
- Ao copiar entidades com toBuilder
- Ao criar dados de teste com entidades
- Ao incluir campos de superclasse no builder

## ⚡ Referência Rápida

**Anotação**: `@SuperBuilder(toBuilder = true)` em vez de `@Builder`

**Obrigatório**: `@NoArgsConstructor` e `@AllArgsConstructor`

**BaseEntity**: Já configurado com `@SuperBuilder(toBuilder = true)`

**Coleções**: Use `@Builder.Default` para inicialização de coleção

**Ordem Maven**: Lombok deve estar antes de MapStruct em annotationProcessorPaths

## 📝 Exemplos de Código

### Exemplo 1: Configuração BaseEntity

```java
@MappedSuperclass
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEntity implements Serializable, HasVersion<Long>, Comparable<BaseEntity> {
    @Id
    private Long id;

    @Default
    @Version
    private Long version = HasVersion.DEFAULT_VERSION;

    @PrePersist
    public void generateIdIfAbsent() {
        if (this.id == null) {
            this.id = TSID.Factory.getTsid4096().toLong();
        }
    }
}
```

### Exemplo 2: Entidade com SuperBuilder

**Antes (@Builder simples - ❌)**:
```java
@Entity
@Table(name = "pessoa")
@Builder  // ❌ Doesn't include BaseEntity fields
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pessoa extends BaseEntity {
    @Column(length = 100, nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoPessoa tipo;
}

// Usage - BaseEntity fields not available in builder
Pessoa pessoa = Pessoa.builder()
    .nome("João")  // OK
    // .id(...)     // ❌ Not available with @Builder
    .build();
```

**Depois (@SuperBuilder - ✅)**:
```java
@Entity
@Table(name = "pessoa")
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = false)
@EqualsAndHashCode(callSuper = false)
public class Pessoa extends BaseEntity {
    @Column(length = 100, nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoPessoa tipo;
}
```

### Exemplo 3: Usando o Builder

```java
// Creating new entity
Pessoa pessoa = Pessoa.builder()
    .nome("João Silva")
    .tipo(TipoPessoa.FISICA)
    .build();

// ID will be generated automatically by TSID in @PrePersist
repository.save(pessoa);

// After persist, BaseEntity fields are populated
Long id = pessoa.getId();         // TSID generated
Long version = pessoa.getVersion(); // 1 (default)
LocalDateTime createdAt = pessoa.getCreatedAt(); // Timestamp
```

### Exemplo 4: Usando toBuilder para Cópia

```java
// Immutable copy with modifications
Pessoa atualizada = pessoa.toBuilder()
    .nome("João Silva Santos")  // Change name
    .build();

// Unmodified fields are preserved
assertThat(atualizada.getTipo()).isEqualTo(pessoa.getTipo());
assertThat(atualizada.getId()).isEqualTo(pessoa.getId());
```

### Exemplo 5: Entidade com Relacionamentos e Builder.Default

```java
@Entity
@Table(name = "pessoa")
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pessoa extends BaseEntity {
    @Column(length = 100, nullable = false)
    private String nome;

    @OneToMany(mappedBy = "pessoa", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default  // Initialize collection in builder
    private List<Contato> contatos = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "endereco_id")
    private Endereco endereco;
}

// Usage with collection
Pessoa pessoa = Pessoa.builder()
    .nome("Maria")
    .contatos(List.of(
        Contato.builder().tipo(EMAIL).valor("maria@email.com").build()
    ))
    .build();
```

### Exemplo 6: Configuração Maven

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <!-- Lombok FIRST -->
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
            </path>
            <!-- MapStruct AFTER -->
            <path>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct-processor</artifactId>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

### Exemplo 7: Teste com Builder

```java
@Test
void deveCriarPessoaComBuilder() {
    // Given
    Pessoa pessoa = Pessoa.builder()
        .nome("Teste Builder")
        .tipo(TipoPessoa.FISICA)
        .build();

    // When
    repository.saveAndFlush(pessoa);

    // Then
    assertThat(pessoa.getId()).isNotNull();
    assertThat(pessoa.getVersion()).isEqualTo(1L);
    assertThat(pessoa.getCreatedAt()).isNotNull();
    assertThat(pessoa.getNome()).isEqualTo("Teste Builder");
}
```

## 🔧 Referência de API

**@SuperBuilder vs @Builder**:

| Recurso | @Builder | @SuperBuilder |
|---------|----------|---------------|
| Suporte a herança | ❌ Não | ✅ Sim |
| Campos BaseEntity | Não incluídos | Incluídos automaticamente |
| toBuilder | Sim | Sim |
| Compatibilidade JPA | Sim | Sim |
| Uso recomendado | DTOs simples | Entidades JPA |

**Anotações Obrigatórias**:
- `@SuperBuilder(toBuilder = true)`: Anotação principal
- `@NoArgsConstructor`: Obrigatório pelo JPA
- `@AllArgsConstructor`: Obrigatório pelo builder
- `@Getter`, `@Setter`: Para acesso a campo
- `@ToString(callSuper = false)`: Para entidades
- `@EqualsAndHashCode(callSuper = false)`: Para entidades

**Inicialização de Coleção**: `@Builder.Default` para coleções

## 🏗️ Arquitetura

**Geração de Builder**:
- @SuperBuilder gera classe builder com todos os campos da hierarquia
- Inclui campos BaseEntity (id, version, createdAt, updatedAt, etc.)
- Método toBuilder() cria builder a partir de instância existente

**Ordem de Processamento Maven**:
1. Lombok processa anotações @SuperBuilder
2. MapStruct processa anotações de mapper
3. A ordem importa - Lombok deve ser primeiro

**Padrão de Design**: Padrão Builder com suporte a herança

## ⚠️ Problemas Comuns

**Problema**: Campos BaseEntity não no builder
**Solução**: Use `@SuperBuilder` em vez de `@Builder`

**Problema**: Erro de compilação com MapStruct
**Solução**: Garanta que Lombok está antes de MapStruct em annotationProcessorPaths

**Problema**: Coleções null no builder
**Solução**: Use `@Builder.Default` para inicializar coleções

**Problema**: @NoArgsConstructor ou @AllArgsConstructor ausente
**Solução**: Adicione ambas as anotações obrigatórias para JPA e builder

**Problema**: Anotações Lombok erradas na entidade
**Solução**: Use `@EqualsAndHashCode(callSuper = false)` e `@ToString(callSuper = false)` para entidades

## 📚 References

- [ADR-020: SuperBuilder](/home/israel/git/ia-core-apps/ia-core/ADR/020-use-superbuilder-for-jpa-entities.md)
- [ADR-007: BaseEntity](/home/israel/git/ia-core-apps/ia-core/ADR/007-use-baseentity-for-entity-standardization.md)
- [ADR-021: Lombok](/home/israel/git/ia-core-apps/ia-core/ADR/021-use-lombok-for-boilerplate-reduction.md)
- [ADR-015: TSID](/home/israel/git/ia-core-apps/ia-core/ADR/015-use-tsid-for-entity-identity.md)
- [Lombok @SuperBuilder](https://projectlombok.org/features/SuperBuilder)
- [Baeldung - Lombok SuperBuilder](https://www.baeldung.com/lombok-builder-superbuilder)
