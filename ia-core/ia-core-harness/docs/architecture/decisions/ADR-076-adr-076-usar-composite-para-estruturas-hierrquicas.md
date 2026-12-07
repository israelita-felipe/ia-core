---
adr: ADR-076
title: adr-076:-usar-composite-para-estruturas-hierárquicas
status: Aceito
deciders: private Set<String> usuariosAutorizados;
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-076
title: "ADR-076: Usar Composite para Estruturas Hierárquicas"
status: Aceito
deciders: private Set<String> usuariosAutorizados;
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-076: Usar Composite para Estruturas Hierárquicas

## Status

✅ Aceito

## Contexto

O projeto ia-core frequentemente trabalha com estruturas hierárquicas como menus, árvores de permissões, organização de entidades e composições de objetos. Tratar objetos individuais e composições de forma diferente causa código duplicado e complexidade.

## Decisão

Usar o padrão **Composite** quando precisar trabalhar com estruturas hierárquicas de objetos, permitindo que clientes tratem objetos individuais e composições de objetos de forma uniforme.

## Detalhes

### Definição

Composite compõe objetos em estruturas de árvore para representar hierarquias parte-todo. O padrão permite que clientes tratem objetos individuais e composições de objetos de forma uniforme.

### Quando Usar

- Quando você quer representar hierarquias parte-todo de objetos
- Quando você quer que clientes possam ignorar a diferença entre composições de objetos e objetos individuais
- Quando a estrutura pode ter qualquer nível de aninhamento

### Estrutura

```
Component (interface/abstract)
    + operation()
    + add(component)
    + remove(component)
    + getChild(index)

Leaf
    + operation()

Composite
    - children: List<Component>
    + operation()
    + add(component)
    + remove(component)
    + getChild(index)
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Composite | Tratamento uniforme, hierarquias | Complexidade em navegação |
| Iterator | Navegação sequencial | Não para hierarquias |
| Visitor | Operações em estrutura | Mais complexo |
| Herança direta | Simples | Não trata composições |

### Critérios de Decisão

1. **Hierarquia**: Estrutura tem relação parte-todo
2. **Uniformidade**: Cliente deve tratar folhas e composições igualmente
3. **Aninhamento**: Estrutura pode ter múltiplos níveis

## Implementação

### Exemplo Básico

```java
// Component interface
public interface MenuComponent {
    void exibir();
    void adicionar(MenuComponent componente);
    void remover(MenuComponent componente);
    MenuComponent obterFilho(int indice);
}

// Leaf
public class MenuItem implements MenuComponent {

    private String nome;
    private String url;

    public MenuItem(String nome, String url) {
        this.nome = nome;
        this.url = url;
    }

    @Override
    public void exibir() {
        System.out.println("Item: " + nome + " (" + url + ")");
    }

    @Override
    public void adicionar(MenuComponent componente) {
        throw new UnsupportedOperationException("Não é possível adicionar a item de menu");
    }

    @Override
    public void remover(MenuComponent componente) {
        throw new UnsupportedOperationException("Não é possível remover de item de menu");
    }

    @Override
    public MenuComponent obterFilho(int indice) {
        throw new UnsupportedOperationException("Item de menu não tem filhos");
    }
}

// Composite
public class Menu implements MenuComponent {

    private final List<MenuComponent> componentes = new ArrayList<>();
    private String nome;

    public Menu(String nome) {
        this.nome = nome;
    }

    @Override
    public void exibir() {
        System.out.println("Menu: " + nome);
        for (MenuComponent componente : componentes) {
            componente.exibir();
        }
    }

    @Override
    public void adicionar(MenuComponent componente) {
        componentes.add(componente);
    }

    @Override
    public void remover(MenuComponent componente) {
        componentes.remove(componente);
    }

    @Override
    public MenuComponent obterFilho(int indice) {
        return componentes.get(indice);
    }
}
```

### Exemplo com Permissões

```java
// Component interface
public interface PermissaoComponent {
    boolean verificarPermissao(String usuario);
    void adicionar(PermissaoComponent componente);
    void remover(PermissaoComponent componente);
    List<PermissaoComponent> obterFilhos();
}

// Leaf
public class PermissaoSimples implements PermissaoComponent {

    private String nome;
    private Set<String> usuariosAutorizados;

    public PermissaoSimples(String nome, Set<String> usuariosAutorizados) {
        this.nome = nome;
        this.usuariosAutorizados = usuariosAutorizados;
    }

    @Override
    public boolean verificarPermissao(String usuario) {
        return usuariosAutorizados.contains(usuario);
    }

    @Override
    public void adicionar(PermissaoComponent componente) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void remover(PermissaoComponent componente) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<PermissaoComponent> obterFilhos() {
        return Collections.emptyList();
    }
}

// Composite
public class GrupoPermissao implements PermissaoComponent {

    private final List<PermissaoComponent> componentes = new ArrayList<>();
    private String nome;

    public GrupoPermissao(String nome) {
        this.nome = nome;
    }

    @Override
    public boolean verificarPermissao(String usuario) {
        // Verifica se usuário tem permissão em qualquer componente
        return componentes.stream()
            .anyMatch(c -> c.verificarPermissao(usuario));
    }

    @Override
    public void adicionar(PermissaoComponent componente) {
        componentes.add(componente);
    }

    @Override
    public void remover(PermissaoComponent componente) {
        componentes.remove(componente);
    }

    @Override
    public List<PermissaoComponent> obterFilhos() {
        return new ArrayList<>(componentes);
    }
}
```

### Exemplo com Estrutura Organizacional

```java
// Component interface
public interface OrganizacaoComponent {
    String getNome();
    BigDecimal getOrcamento();
    void adicionar(OrganizacaoComponent componente);
    void remover(OrganizacaoComponent componente);
    List<OrganizacaoComponent> obterFilhos();
}

// Leaf
public class Funcionario implements OrganizacaoComponent {

    private String nome;
    private BigDecimal salario;

    public Funcionario(String nome, BigDecimal salario) {
        this.nome = nome;
        this.salario = salario;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public BigDecimal getOrcamento() {
        return salario;
    }

    @Override
    public void adicionar(OrganizacaoComponent componente) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void remover(OrganizacaoComponent componente) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<OrganizacaoComponent> obterFilhos() {
        return Collections.emptyList();
    }
}

// Composite
public class Departamento implements OrganizacaoComponent {

    private final List<OrganizacaoComponent> componentes = new ArrayList<>();
    private String nome;

    public Departamento(String nome) {
        this.nome = nome;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public BigDecimal getOrcamento() {
        return componentes.stream()
            .map(OrganizacaoComponent::getOrcamento)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public void adicionar(OrganizacaoComponent componente) {
        componentes.add(componente);
    }

    @Override
    public void remover(OrganizacaoComponent componente) {
        componentes.remove(componente);
    }

    @Override
    public List<OrganizacaoComponent> obterFilhos() {
        return new ArrayList<>(componentes);
    }
}
```

### Exemplo com Spring

```java
// Component interface
public interface TreeNode {
    String getId();
    String getLabel();
    List<TreeNode> getChildren();
    void addChild(TreeNode child);
}

@Service
public class MenuService {

    public TreeNode construirMenu() {
        TreeNode root = new MenuNode("root", "Menu Principal");

        TreeNode cadastros = new MenuNode("cadastros", "Cadastros");
        cadastros.addChild(new MenuItemNode("pessoas", "Pessoas"));
        cadastros.addChild(new MenuItemNode("produtos", "Produtos"));

        TreeNode relatorios = new MenuNode("relatorios", "Relatórios");
        relatorios.addChild(new MenuItemNode("vendas", "Vendas"));
        relatorios.addChild(new MenuItemNode("estoque", "Estoque"));

        root.addChild(cadastros);
        root.addChild(relatorios);

        return root;
    }
}
```

### Anti-Padrões a Evitar

1. **Composite para listas simples**: Use List padrão
2. **Composite sem hierarquia**: Se não é parte-todo, use outro padrão
3. **Composite com operações específicas**: Use Visitor para operações complexas
4. **Composite muito profundo**: Limite profundidade para performance

## Consequências

### Positivas

- ✅ Tratamento uniforme de objetos individuais e composições
- ✅ Código cliente simplificado
- ✅ Fácil adicionar novos tipos de componentes
- ✅ Estrutura hierárquica natural

### Negativas

- ❌ Complexidade em navegação
- ❌ Dificuldade em restringir tipos de componentes
- ❌ Pode tornar o sistema muito geral
- ❌ Overhead para estruturas simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em menus e estruturas organizacionais

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Composite

2. **Refactoring Guru - Composite**
   - URL: https://refactoring.guru/design-patterns/composite
   - Exemplos detalhados em Java

3. **Baeldung - Composite Pattern in Java**
   - URL: https://www.baeldung.com/java-composite-pattern
   - Exemplos práticos em Java

4. **JavaFX TreeView**
   - URL: https://docs.oracle.com/javafx/2/ui_controls/treeview.htm
   - Implementação de árvores em Java

5. **ADR-081: Chain of Responsibility**
   - ADR complementar para processamento em cadeia
