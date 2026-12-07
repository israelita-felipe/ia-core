---
adr: ADR-084
title: adr-084:-usar-iterator-para-percorrer-coleções
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-084
title: "ADR-084: Usar Iterator para Percorrer Coleções"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-084: Usar Iterator para Percorrer Coleções

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa percorrer coleções de dados de forma uniforme, independentemente de sua implementação interna. Expor a estrutura interna das coleções viola o encapsulamento e torna o código rígido.

## Decisão

Usar o padrão **Iterator** quando precisar percorrer coleções de forma uniforme, sem expor sua estrutura interna, permitindo acesso sequencial aos elementos de uma coleção sem expor sua representação subjacente.

## Detalhes

### Definição

Iterator fornece uma maneira de acessar os elementos de um objeto agregado sequencialmente sem expor sua representação subjacente.

### Quando Usar

- Quando você quer acessar o conteúdo de uma coleção sem expor sua representação interna
- Quando você quer percorrer coleções de diferentes maneiras
- Quando você quer fornecer uma interface uniforme para percorrer diferentes estruturas de agregação

### Estrutura

```
Iterator (interface)
    + hasNext(): boolean
    + next(): T
    + remove()

Aggregate (interface)
    + createIterator(): Iterator

ConcreteAggregate
    - items: List<T>
    + createIterator(): Iterator

ConcreteIterator
    - aggregate: ConcreteAggregate
    - index: int
    + hasNext(): boolean
    + next(): T
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Iterator | Encapsula estrutura, uniforme | Mais código |
| For-each loop | Simples | Expose estrutura |
| Stream API | Funcional, poderoso | Java 8+ |
| Visitor | Operações em estrutura | Mais complexo |

### Critérios de Decisão

1. **Encapsulamento**: Não expor estrutura interna
2. **Uniformidade**: Interface consistente para diferentes coleções
3. **Flexibilidade**: Suportar diferentes tipos de iteração

## Implementação

### Exemplo Básico

```java
// Iterator interface
public interface Iterator<T> {
    boolean hasNext();
    T next();
}

// Aggregate interface
public interface Aggregate<T> {
    Iterator<T> createIterator();
}

// Concrete Aggregate
public class ListaNomes implements Aggregate<String> {

    private final List<String> nomes = new ArrayList<>();

    public void adicionar(String nome) {
        nomes.add(nome);
    }

    @Override
    public Iterator<String> createIterator() {
        return new ListaNomesIterator(this);
    }

    public int size() {
        return nomes.size();
    }

    public String get(int index) {
        return nomes.get(index);
    }
}

// Concrete Iterator
public class ListaNomesIterator implements Iterator<String> {

    private final ListaNomes lista;
    private int index = 0;

    public ListaNomesIterator(ListaNomes lista) {
        this.lista = lista;
    }

    @Override
    public boolean hasNext() {
        return index < lista.size();
    }

    @Override
    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return lista.get(index++);
    }
}
```

### Exemplo com Java Iterator

```java
// Custom collection
public class MinhaColecao<T> implements Iterable<T> {

    private final List<T> itens = new ArrayList<>();

    public void adicionar(T item) {
        itens.add(item);
    }

    @Override
    public Iterator<T> iterator() {
        return itens.iterator();
    }
}

// Uso
MinhaColecao<String> colecao = new MinhaColecao<>();
colecao.adicionar("Item 1");
colecao.adicionar("Item 2");

for (String item : colecao) {
    System.out.println(item);
}
```

### Exemplo com Stream API

```java
// Custom collection with stream support
public class PessoaCollection implements Iterable<Pessoa> {

    private final List<Pessoa> pessoas = new ArrayList<>();

    public void adicionar(Pessoa pessoa) {
        pessoas.add(pessoa);
    }

    @Override
    public Iterator<Pessoa> iterator() {
        return pessoas.iterator();
    }

    public Stream<Pessoa> stream() {
        return pessoas.stream();
    }

    public List<Pessoa> filtrarPorStatus(PessoaStatus status) {
        return stream()
            .filter(p -> p.getStatus() == status)
            .collect(Collectors.toList());
    }
}
```

### Exemplo com Árvore

```java
// Tree node
public class TreeNode<T> {

    private T data;
    private List<TreeNode<T>> children = new ArrayList<>();

    public TreeNode(T data) {
        this.data = data;
    }

    public void addChild(TreeNode<T> child) {
        children.add(child);
    }

    public Iterator<T> iterator() {
        return new TreeIterator(this);
    }
}

// Tree iterator (depth-first)
public class TreeIterator<T> implements Iterator<T> {

    private final Stack<TreeNode<T>> stack = new Stack<>();

    public TreeIterator(TreeNode<T> root) {
        stack.push(root);
    }

    @Override
    public boolean hasNext() {
        return !stack.isEmpty();
    }

    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }

        TreeNode<T> node = stack.pop();
        // Push children in reverse order for correct traversal
        for (int i = node.children.size() - 1; i >= 0; i--) {
            stack.push(node.children.get(i));
        }

        return node.data;
    }
}
```

### Exemplo com Paginação

```java
// Paginated iterator
public class PaginatedIterator<T> implements Iterator<T> {

    private final Supplier<List<T>> pageSupplier;
    private List<T> currentPage;
    private int currentIndex = 0;
    private boolean hasMore = true;

    public PaginatedIterator(Supplier<List<T>> pageSupplier) {
        this.pageSupplier = pageSupplier;
        loadNextPage();
    }

    private void loadNextPage() {
        currentPage = pageSupplier.get();
        currentIndex = 0;
        hasMore = !currentPage.isEmpty();
    }

    @Override
    public boolean hasNext() {
        return hasMore && (currentIndex < currentPage.size() || hasMore);
    }

    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }

        if (currentIndex >= currentPage.size()) {
            loadNextPage();
            if (!hasMore) {
                throw new NoSuchElementException();
            }
        }

        return currentPage.get(currentIndex++);
    }
}
```

### Exemplo com Spring Data

```java
// Repository with custom iterator
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    @Query("SELECT p FROM Pessoa p WHERE p.status = :status")
    @QueryHints(@QueryHint(name = org.hibernate.jpa.QueryHints.HINT_FETCH_SIZE, value = "100"))
    Stream<Pessoa> streamByStatus(@Param("status") PessoaStatus status);
}

// Service using stream
@Service
public class PessoaService {

    private final PessoaRepository repository;

    public void processarPessoasAtivas() {
        try (Stream<Pessoa> stream = repository.streamByStatus(PessoaStatus.ATIVO)) {
            stream.forEach(this::processarPessoa);
        }
    }

    private void processarPessoa(Pessoa pessoa) {
        // Processamento
    }
}
```

### Anti-Padrões a Evitar

1. **Iterator que modifica coleção**: Use apenas para leitura
2. **Iterator sem hasNext**: Sempre implementar hasNext
3. **Iterator com estado compartilhado**: Iteradores devem ser independentes
4. **Iterator complexo demais**: Mantenha iteração simples

## Consequências

### Positivas

- ✅ Encapsula estrutura interna de coleções
- ✅ Interface uniforme para diferentes coleções
- ✅ Suporta múltiplos tipos de iteração
- ✅ Simplifica código cliente

### Negativas

- ❌ Mais código para implementações customizadas
- ❌ Overhead para coleções simples
- ❌ Dificuldade em implementar remove()
- ❌ Pode ser menos eficiente que acesso direto

## Status de Implementação

✅ **COMPLETO**

- Padrão nativo em Java (Iterable, Iterator)
- Stream API amplamente adotada
- Spring Data usa iterators para grandes datasets
- Exemplos em coleções customizadas

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Iterator

2. **Refactoring Guru - Iterator**
   - URL: https://refactoring.guru/design-patterns/iterator
   - Exemplos detalhados em Java

3. **Java Iterator Documentation**
   - URL: https://docs.oracle.com/javase/8/docs/api/java/util/Iterator.html
   - Documentação oficial

4. **Java Stream API**
   - URL: https://docs.oracle.com/javase/8/docs/api/java/util/stream/package-summary.html
   - API funcional para coleções

5. **Spring Data Streaming**
   - URL: https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#projections
   - Streaming de grandes datasets

6. **ADR-076: Composite**
   - ADR complementar para estruturas hierárquicas
