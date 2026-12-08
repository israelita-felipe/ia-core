---
adr: ADR-079
title: adr-079:-usar-flyweight-para-otimizar-memória
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-079
title: "ADR-079: Usar Flyweight para Otimizar Memória"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-079: Usar Flyweight para Otimizar Memória

## Status

✅ Aceito

## Contexto

O projeto ia-core ocasionalmente precisa lidar com um grande número de objetos similares que consomem muita memória. Criar instâncias separadas para cada objeto pode causar problemas de performance e uso excessivo de memória.

## Decisão

Usar o padrão **Flyweight** quando precisar compartilhar estado intrínseco comum entre múltiplos objetos, reduzindo o uso de memória e melhorando performance.

## Detalhes

### Definição

Flyweight usa compartilhamento para suportar eficientemente grandes quantidades de objetos de granularidade fina. O padrão compartilha o estado intrínseco (compartilhável) entre objetos, mantendo o estado extrínseco (não compartilhável) externamente.

### Quando Usar

- Quando uma aplicação usa um grande número de objetos
- Quando o custo de armazenamento é alto devido à quantidade de objetos
- Quando a maior parte do estado do objeto pode ser tornada extrínseca
- Quando muitos grupos de objetos podem ser substituídos por poucos grupos compartilhados

### Estrutura

```
Flyweight (interface)
    + operation(extrinsicState)

ConcreteFlyweight
    - intrinsicState
    + operation(extrinsicState)

UnsharedConcreteFlyweight
    - allState
    + operation(extrinsicState)

FlyweightFactory
    - flyweights: Map
    + getFlyweight(key): Flyweight
```

### Tipos de Estado

1. **Intrínseco**: Estado compartilhado, armazenado no flyweight
2. **Extrínseco**: Estado não compartilhado, passado como parâmetro

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Flyweight | Economia de memória, performance | Complexidade adicional |
| Object Pool | Reuso de objetos | Não compartilha estado |
| Singleton | Instância única | Não para múltiplos objetos |
| Instância direta | Simples | Alto consumo de memória |

### Critérios Decisão

1. **Quantidade**: Grande número de objetos similares
2. **Memória**: Consumo de memória é alto
3. **Compartilhamento**: Estado pode ser compartilhado

## Implementação

### Exemplo Básico

```java
// Flyweight interface
public interface ArvoreFlyweight {
    void desenhar(int x, int y);
}

// Concrete Flyweight
public class TipoArvore implements ArvoreFlyweight {

    private String nome;
    private String cor;
    private String textura;

    public TipoArvore(String nome, String cor, String textura) {
        this.nome = nome;
        this.cor = cor;
        this.textura = textura;
    }

    @Override
    public void desenhar(int x, int y) {
        System.out.println("Desenhando árvore " + nome + " em (" + x + ", " + y + ")");
        System.out.println("Cor: " + cor + ", Textura: " + textura);
    }
}

// Flyweight Factory
public class ArvoreFactory {

    private static final Map<String, ArvoreFlyweight> flyweights = new HashMap<>();

    public static ArvoreFlyweight getTipoArvore(String nome, String cor, String textura) {
        String key = nome + "-" + cor + "-" + textura;

        ArvoreFlyweight flyweight = flyweights.get(key);
        if (flyweight == null) {
            flyweight = new TipoArvore(nome, cor, textura);
            flyweights.put(key, flyweight);
            System.out.println("Criando novo tipo de árvore: " + key);
        }

        return flyweight;
    }

    public static int getTotalTipos() {
        return flyweights.size();
    }
}

// Context (estado extrínseco)
public class Arvore {

    private int x;
    private int y;
    private ArvoreFlyweight tipo;

    public Arvore(int x, int y, ArvoreFlyweight tipo) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
    }

    public void desenhar() {
        tipo.desenhar(x, y);
    }
}
```

### Exemplo com Strings

```java
// Flyweight Factory para strings
public class StringFlyweightFactory {

    private static final Map<String, String> flyweights = new HashMap<>();

    public static String getString(String valor) {
        String flyweight = flyweights.get(valor);
        if (flyweight == null) {
            flyweight = valor.intern(); // Java String pool
            flyweights.put(valor, flyweight);
        }
        return flyweight;
    }
}
```

### Exemplo com Cores

```java
// Flyweight interface
public interface CorFlyweight {
    String getRgb();
}

// Concrete Flyweight
public class Cor implements CorFlyweight {

    private final String rgb;

    public Cor(String rgb) {
        this.rgb = rgb;
    }

    @Override
    public String getRgb() {
        return rgb;
    }
}

// Flyweight Factory
@Component
public class CorFactory {

    private final Map<String, CorFlyweight> cores = new ConcurrentHashMap<>();

    public CorFlyweight getCor(String rgb) {
        return cores.computeIfAbsent(rgb, Cor::new);
    }

    public int getTotalCores() {
        return cores.size();
    }
}

// Uso
@Service
public class ProdutoService {

    private final CorFactory corFactory;

    public ProdutoDTO criarProduto(String nome, String corRgb) {
        CorFlyweight cor = corFactory.getCor(corRgb);

        ProdutoDTO produto = new ProdutoDTO();
        produto.setNome(nome);
        produto.setCor(cor);

        return produto;
    }
}
```

### Exemplo com Formatação

```java
// Flyweight interface
public interface FormatoFlyweight {
    String formatar(String texto);
}

// Concrete Flyweights
public class FormatoNegrito implements FormatoFlyweight {
    @Override
    public String formatar(String texto) {
        return "<b>" + texto + "</b>";
    }
}

public class FormatoItalico implements FormatoFlyweight {
    @Override
    public String formatar(String texto) {
        return "<i>" + texto + "</i>";
    }
}

public class FormatoSublinhado implements FormatoFlyweight {
    @Override
    public String formatar(String texto) {
        return "<u>" + texto + "</u>";
    }
}

// Flyweight Factory
@Component
public class FormatoFactory {

    private final Map<String, FormatoFlyweight> formatos = new ConcurrentHashMap<>();

    public FormatoFlyweight getFormato(String tipo) {
        return formatos.computeIfAbsent(tipo, this::criarFormato);
    }

    private FormatoFlyweight criarFormato(String tipo) {
        switch (tipo.toLowerCase()) {
            case "negrito":
                return new FormatoNegrito();
            case "italico":
                return new FormatoItalico();
            case "sublinhado":
                return new FormatoSublinhado();
            default:
                return new FormatoPadrao(texto -> texto);
        }
    }
}
```

### Exemplo com Cache de Imagens

```java
// Flyweight interface
public interface ImagemFlyweight {
    void desenhar(int x, int y);
}

// Concrete Flyweight
public class Imagem implements ImagemFlyweight {

    private final String nomeArquivo;
    private byte[] dados;

    public Imagem(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
        this.dados = carregarImagem(nomeArquivo);
    }

    private byte[] carregarImagem(String nomeArquivo) {
        // Carrega imagem do disco
        return new byte[0];
    }

    @Override
    public void desenhar(int x, int y) {
        System.out.println("Desenhando imagem " + nomeArquivo + " em (" + x + ", " + y)");
    }
}

// Flyweight Factory
@Component
public class ImagemFactory {

    private final Map<String, ImagemFlyweight> imagens = new ConcurrentHashMap<>();

    public ImagemFlyweight getImagem(String nomeArquivo) {
        return imagens.computeIfAbsent(nomeArquivo, Imagem::new);
    }

    public void limparCache() {
        imagens.clear();
    }

    public int getTotalImagens() {
        return imagens.size();
    }
}
```

### Anti-Padrões a Evitar

1. **Flyweight para objetos únicos**: Use apenas para muitos objetos similares
2. **Flyweight sem estado compartilhável**: Se não há estado intrínseco, não use
3. **Flyweight com estado extrínseco complexo**: Mantenha estado extrínseco simples
4. **Flyweight que afeta thread-safety**: Cuidado com estado compartilhado em threads

## Consequências

### Positivas

- ✅ Redução significativa de uso de memória
- ✅ Melhoria de performance
- ✅ Compartilhamento eficiente de estado
- ✅ Escalabilidade para grandes quantidades de objetos

### Negativas

- ❌ Complexidade adicional
- ❌ Estado extrínseco pode ser complexo
- ❌ Pode afetar thread-safety
- ❌ Overhead para pequenas quantidades de objetos

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em cache e recursos compartilhados

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Flyweight

2. **Refactoring Guru - Flyweight**
   - URL: https://refactoring.guru/design-patterns/flyweight
   - Exemplos detalhados em Java

3. **Baeldung - Flyweight Pattern in Java**
   - URL: https://www.baeldung.com/java-flyweight
   - Exemplos práticos em Java

4. **Java String Interning**
   - URL: https://docs.oracle.com/javase/specs/jls/se8/html/jls-3.html#jls-3.10.5
   - Exemplo de flyweight nativo em Java

5. **Spring Cache**
   - URL: https://docs.spring.io/spring-framework/reference/integration/cache.html
   - Implementação de cache via Spring
