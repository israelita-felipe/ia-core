---
adr: ADR-072
title: adr-072:-usar-prototype-para-clonagem-de-objetos
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-072
title: "ADR-072: Usar Prototype para Clonagem de Objetos"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-072: Usar Prototype para Clonagem de Objetos

## Status

✅ Aceito

## Contexto

O projeto ia-core ocasionalmente precisa criar cópias de objetos complexos sem depender de suas classes concretas. Isso é útil quando o custo de criar um novo objeto é alto ou quando você precisa criar objetos baseados em um protótipo existente.

## Decisão

Usar o padrão **Prototype** quando precisar criar cópias de objetos complexos, especialmente quando a criação de um novo objeto é cara ou quando você precisa criar objetos baseados em um protótipo existente.

## Detalhes

### Definição

Prototype especifica os tipos de objetos a criar usando uma instância protótipo e cria novos objetos copiando este protótipo. O padrão permite que você copie objetos existentes sem depender de suas classes concretas.

### Quando Usar

- Quando as classes a instanciar são especificadas em tempo de execução
- Quando você quer evitar a criação de uma hierarquia de classes de factories
- Quando instâncias de uma classe podem ter apenas algumas combinações de estados
- Quando a criação de um novo objeto é cara (ex: carregamento de banco de dados)

### Estrutura

```
Prototype (interface)
    + clone(): Prototype

ConcretePrototype
    + clone(): Prototype

Client
    - prototype: Prototype
    + operation()
```

### Tipos de Clonagem

1. **Shallow Copy**: Copia o objeto, mas referências internas apontam para os mesmos objetos
2. **Deep Copy**: Copia o objeto e todos os objetos referenciados recursivamente

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Prototype | Cópia rápida, flexível | Complexidade de clonagem |
| Factory Method | Simples, claro | Não para cópias |
| Builder | Construção controlada | Não para cópias |
| Serializable | Fácil de implementar | Lento, não type-safe |

### Critérios de Decisão

1. **Performance**: Cópia deve ser mais rápida que criação
2. **Independência**: Cliente não deve conhecer classes concretas
3. **Estado**: Objetos devem ter estados similares

## Implementação

### Exemplo Básico com Cloneable

```java
public class Produto implements Cloneable {

    private String nome;
    private BigDecimal preco;
    private Categoria categoria;

    public Produto(String nome, BigDecimal preco, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.categoria = categoria;
    }

    @Override
    public Produto clone() {
        try {
            Produto clone = (Produto) super.clone();
            // Deep copy para objetos mutáveis
            clone.categoria = this.categoria.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clonagem não suportada", e);
        }
    }

    // Getters e setters...
}
```

### Exemplo com Copy Constructor

```java
public class Produto {

    private String nome;
    private BigDecimal preco;
    private Categoria categoria;

    // Construtor padrão
    public Produto(String nome, BigDecimal preco, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.categoria = categoria;
    }

    // Copy constructor
    public Produto(Produto outro) {
        this.nome = outro.nome;
        this.preco = outro.preco;
        this.categoria = new Categoria(outro.categoria); // Deep copy
    }

    // Método de cópia
    public Produto copiar() {
        return new Produto(this);
    }
}
```

### Exemplo com Lombok @Builder

```java
@Builder
public class ProdutoDTO {

    private String nome;
    private BigDecimal preco;
    private CategoriaDTO categoria;

    public ProdutoDTO copiar() {
        return ProdutoDTO.builder()
            .nome(this.nome)
            .preco(this.preco)
            .categoria(this.categoria)
            .build();
    }
}
```

### Exemplo com Prototype Registry

```java
public interface Prototype<T> {
    T copiar();
}

public class Produto implements Prototype<Produto> {

    private String nome;
    private BigDecimal preco;

    public Produto(String nome, BigDecimal preco) {
        this.nome = nome;
        this.preco = preco;
    }

    private Produto(Produto outro) {
        this.nome = outro.nome;
        this.preco = outro.preco;
    }

    @Override
    public Produto copiar() {
        return new Produto(this);
    }
}

public class PrototypeRegistry {

    private final Map<String, Prototype<?>> prototypes = new HashMap<>();

    public void registrar(String chave, Prototype<?> prototype) {
        prototypes.put(chave, prototype);
    }

    @SuppressWarnings("unchecked")
    public <T extends Prototype<T>> T obter(String chave) {
        Prototype<?> prototype = prototypes.get(chave);
        if (prototype == null) {
            throw new IllegalArgumentException("Protótipo não encontrado: " + chave);
        }
        return (T) prototype.copiar();
    }
}
```

### Exemplo com Spring

```java
@Service
public class ProdutoService {

    @Cacheable("prototipos")
    public Produto obterPrototipo(String tipo) {
        // Carrega do banco de dados ou cache
        return repository.findByTipo(tipo);
    }

    public Produto criarProduto(String tipo, String nome, BigDecimal preco) {
        Produto prototipo = obterPrototipo(tipo);
        Produto novo = prototipo.copiar();
        novo.setNome(nome);
        novo.setPreco(preco);
        return novo;
    }
}
```

### Anti-Padrões a Evitar

1. **Prototype para objetos simples**: Use construtor direto
2. **Prototype sem deep copy**: Cuidado com referências compartilhadas
3. **Prototype com Cloneable**: Preferir copy constructor
4. **Prototype para objetos imutáveis**: Imutáveis não precisam de cópia

## Consequências

### Positivas

- ✅ Criação rápida de objetos complexos
- ✅ Independência de classes concretas
- ✅ Redução de subclasses
- ✅ Flexibilidade para adicionar/remover protótipos

### Negativas

- ❌ Complexidade de implementar clonagem correta
- ❌ Deep copy pode ser complexo
- ❌ Cloneable tem problemas de design
- ❌ Overhead para objetos simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Copy constructors usados em DTOs
- Integração com Spring documentada

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Prototype

2. **Refactoring Guru - Prototype**
   - URL: https://refactoring.guru/design-patterns/prototype
   - Exemplos detalhados em Java

3. **Effective Java (3rd Edition) - Item 13**
   - Autor: Joshua Bloch
   - "Override clone judiciously"

4. **Baeldung - Prototype Pattern in Java**
   - URL: https://www.baeldung.com/java-patterns-prototype
   - Exemplos práticos em Java

5. **ADR-071: Builder Pattern**
   - ADR complementar para construção de objetos
