---
adr: ADR-091
title: adr-091:-usar-visitor-para-operações-em-estruturas
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-091
title: "ADR-091: Usar Visitor para Operações em Estruturas"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-091: Usar Visitor para Operações em Estruturas

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa realizar operações em estruturas de objetos complexas (como árvores, grafos ou coleções heterogêneas). Adicionar novas operações diretamente nas classes viola o princípio de responsabilidade única e torna o código difícil de manter.

## Decisão

Usar o padrão **Visitor** quando precisar definir operações em uma estrutura de objetos sem alterar as classes dos objetos sobre os quais opera, permitindo separar algoritmos da estrutura de objetos.

## Detalhes

### Definição

Visitor representa uma operação a ser executada nos elementos de uma estrutura de objetos. O padrão permite definir uma nova operação sem mudar as classes dos elementos sobre os quais opera.

### Quando Usar

- Quando você tem uma estrutura de objetos complexa e precisa realizar operações diferentes sobre ela
- Quando você precisa adicionar novas operações sem modificar as classes existentes
- Quando a estrutura de objetos é relativamente estável, mas as operações mudam frequentemente

### Estrutura

```
Visitor (interface)
    + visit(elementA)
    + visit(elementB)

ConcreteVisitor
    + visit(elementA)
    + visit(elementB)

Element (interface)
    + accept(visitor)

ConcreteElementA
    + accept(visitor)

ConcreteElementB
    + accept(visitor)

ObjectStructure
    - elements: List<Element>
    + accept(visitor)
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Visitor | Separa operações, extensível | Difícil adicionar novos elementos |
| Iterator | Percorre coleções | Não para operações complexas |
| Strategy | Algoritmos intercambiáveis | Não para estruturas |
| Métodos nas classes | Simples | Viola SRP, difícil estender |

### Critérios de Decisão

1. **Estrutura Estável**: Estrutura de objetos é estável
2. **Operações Variáveis**: Operações mudam frequentemente
3. **Separação**: Separar algoritmos da estrutura

## Implementação

### Exemplo Básico

```java
// Visitor interface
public interface Visitor {
    void visit(Livro livro);
    void visit(Fruta fruta);
}

// Element interface
public interface Element {
    void accept(Visitor visitor);
}

// Concrete Elements
public class Livro implements Element {

    private String titulo;
    private BigDecimal preco;
    private int isbn;

    public Livro(String titulo, BigDecimal preco, int isbn) {
        this.titulo = titulo;
        this.preco = preco;
        this.isbn = isbn;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    // Getters...
}

public class Fruta implements Element {

    private String nome;
    private BigDecimal precoPorKg;
    private double peso;

    public Fruta(String nome, BigDecimal precoPorKg, double peso) {
        this.nome = nome;
        this.precoPorKg = precoPorKg;
        this.peso = peso;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    // Getters...
}

// Concrete Visitors
public class PrecoVisitor implements Visitor {

    private BigDecimal totalPreco = BigDecimal.ZERO;

    @Override
    public void visit(Livro livro) {
        totalPreco = totalPreco.add(livro.getPreco());
    }

    @Override
    public void visit(Fruta fruta) {
        BigDecimal preco = fruta.getPrecoPorKg().multiply(BigDecimal.valueOf(fruta.getPeso()));
        totalPreco = totalPreco.add(preco);
    }

    public BigDecimal getTotalPreco() {
        return totalPreco;
    }
}

public class DetalhesVisitor implements Visitor {

    @Override
    public void visit(Livro livro) {
        System.out.println("Livro: " + livro.getTitulo() + ", ISBN: " + livro.getIsbn());
    }

    @Override
    public void visit(Fruta fruta) {
        System.out.println("Fruta: " + fruta.getNome() + ", Peso: " + fruta.getPeso() + "kg");
    }
}
```

### Exemplo com Spring

```java
// Visitor interface
public interface RelatorioVisitor {
    void visit(Pessoa pessoa);
    void visit(Empresa empresa);
    void visit(Produto produto);
}

// Element interface
public interface RelatorioElement {
    void accept(RelatorioVisitor visitor);
}

// Concrete Elements
@Entity
public class Pessoa implements RelatorioElement {

    private String nome;
    private String cpf;

    @Override
    public void accept(RelatorioVisitor visitor) {
        visitor.visit(this);
    }

    // Getters...
}

@Entity
public class Empresa implements RelatorioElement {

    private String razaoSocial;
    private String cnpj;

    @Override
    public void accept(RelatorioVisitor visitor) {
        visitor.visit(this);
    }

    // Getters...
}

// Concrete Visitors
@Component
public class CsvRelatorioVisitor implements RelatorioVisitor {

    private final StringBuilder csv = new StringBuilder();

    @Override
    public void visit(Pessoa pessoa) {
        csv.append("Pessoa,").append(pessoa.getNome()).append(",").append(pessoa.getCpf()).append("\n");
    }

    @Override
    public void visit(Empresa empresa) {
        csv.append("Empresa,").append(empresa.getRazaoSocial()).append(",").append(empresa.getCnpj()).append("\n");
    }

    @Override
    public void visit(Produto produto) {
        csv.append("Produto,").append(produto.getNome()).append(",").append(produto.getPreco()).append("\n");
    }

    public String getCsv() {
        return csv.toString();
    }
}

@Component
public class JsonRelatorioVisitor implements RelatorioVisitor {

    private final List<Map<String, Object>> dados = new ArrayList<>();

    @Override
    public void visit(Pessoa pessoa) {
        Map<String, Object> map = new HashMap<>();
        map.put("tipo", "Pessoa");
        map.put("nome", pessoa.getNome());
        map.put("cpf", pessoa.getCpf());
        dados.add(map);
    }

    @Override
    public void visit(Empresa empresa) {
        Map<String, Object> map = new HashMap<>();
        map.put("tipo", "Empresa");
        map.put("razaoSocial", empresa.getRazaoSocial());
        map.put("cnpj", empresa.getCnpj());
        dados.add(map);
    }

    @Override
    public void visit(Produto produto) {
        Map<String, Object> map = new HashMap<>();
        map.put("tipo", "Produto");
        map.put("nome", produto.getNome());
        map.put("preco", produto.getPreco());
        dados.add(map);
    }

    public String getJson() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(dados);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao converter para JSON", e);
        }
    }
}

// Service
@Service
public class RelatorioService {

    private final List<RelatorioVisitor> visitors;

    public RelatorioService(List<RelatorioVisitor> visitors) {
        this.visitors = visitors;
    }

    public String gerarRelatorio(String tipo, List<RelatorioElement> elementos) {
        RelatorioVisitor visitor = visitors.stream()
            .filter(v -> v.getClass().getSimpleName().toLowerCase().contains(tipo.toLowerCase()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Tipo de relatório não encontrado"));

        for (RelatorioElement elemento : elementos) {
            elemento.accept(visitor);
        }

        if (visitor instanceof CsvRelatorioVisitor) {
            return ((CsvRelatorioVisitor) visitor).getCsv();
        } else if (visitor instanceof JsonRelatorioVisitor) {
            return ((JsonRelatorioVisitor) visitor).getJson();
        }

        throw new IllegalArgumentException("Tipo de visitante não suportado");
    }
}
```

### Exemplo com Árvore

```java
// Visitor interface
public interface ArvoreVisitor {
    void visit(No no);
    void visit(Folha folha);
}

// Element interface
public interface ArvoreElement {
    void accept(ArvoreVisitor visitor);
}

// Concrete Elements
public class No implements ArvoreElement {

    private String nome;
    private List<ArvoreElement> filhos = new ArrayList<>();

    public No(String nome) {
        this.nome = nome;
    }

    public void adicionarFilho(ArvoreElement filho) {
        filhos.add(filho);
    }

    @Override
    public void accept(ArvoreVisitor visitor) {
        visitor.visit(this);
        for (ArvoreElement filho : filhos) {
            filho.accept(visitor);
        }
    }

    // Getters...
}

public class Folha implements ArvoreElement {

    private String valor;

    public Folha(String valor) {
        this.valor = valor;
    }

    @Override
    public void accept(ArvoreVisitor visitor) {
        visitor.visit(this);
    }

    // Getters...
}

// Concrete Visitors
public class ImprimirVisitor implements ArvoreVisitor {

    private int indentacao = 0;

    @Override
    public void visit(No no) {
        System.out.println("  ".repeat(indentacao) + "No: " + no.getNome());
        indentacao++;
    }

    @Override
    public void visit(Folha folha) {
        System.out.println("  ".repeat(indentacao) + "Folha: " + folha.getValor());
        indentacao--;
    }
}

public class SomaVisitor implements ArvoreVisitor {

    private int soma = 0;

    @Override
    public void visit(No no) {
        // Não faz nada, apenas visita filhos
    }

    @Override
    public void visit(Folha folha) {
        soma += Integer.parseInt(folha.getValor());
    }

    public int getSoma() {
        return soma;
    }
}
```

### Exemplo com Double Dispatch

```java
// Visitor interface
public interface Visitor {
    void visit(A a);
    void visit(B b);
}

// Element interface
public interface Element {
    void accept(Visitor visitor);
}

// Concrete Elements
public class A implements Element {
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}

public class B implements Element {
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}

// Concrete Visitor
public class ComparisonVisitor implements Visitor {

    @Override
    public void visit(A a) {
        System.out.println("Visitando A");
    }

    @Override
    public void visit(B b) {
        System.out.println("Visitando B");
    }
}

// Uso
Element element = new A();
Visitor visitor = new ComparisonVisitor();
element.accept(visitor); // Chama visit(A)
```

### Anti-Padrões a Evitar

1. **Visitor sem double dispatch**: Use accept/visit para double dispatch
2. **Visitor que modifica estado**: Visitors devem ser stateless ou ter estado claro
3. **Visitor muito complexo**: Divida em múltiplos visitors
4. **Visitor que quebra encapsulamento**: Respeite encapsulamento dos elementos

## Consequências

### Positivas

- ✅ Separa operações da estrutura
- ✅ Fácil adicionar novas operações
- ✅ Reúne operações relacionadas
- ✅ Elimina condicionais complexos

### Negativas

- ❌ Difícil adicionar novos elementos
- ❌ Complexidade adicional
- ❌ Viola encapsulamento em alguns casos
- ❌ Curva de aprendizado

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em relatórios e estruturas complexas

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Visitor

2. **Refactoring Guru - Visitor**
   - URL: https://refactoring.guru/design-patterns/visitor
   - Exemplos detalhados em Java

3. **Baeldung - Visitor Pattern in Java**
   - URL: https://www.baeldung.com/java-visitor-pattern
   - Exemplos práticos em Java

4. **Double Dispatch**
   - URL: https://en.wikipedia.org/wiki/Double_dispatch
   - Conceito de double dispatch

5. **ADR-076: Composite**
   - ADR complementar para estruturas hierárquicas
