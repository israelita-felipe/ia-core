---
adr: ADR-071
title: adr-071:-usar-builder-pattern-para-objetos-complexos
status: Aceito
deciders: Joshua Bloch
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-071
title: "ADR-071: Usar Builder Pattern para Objetos Complexos"
status: Aceito
deciders: Joshua Bloch
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-071: Usar Builder Pattern para Objetos Complexos

## Status

✅ Aceito

## Contexto

O projeto ia-core frequentemente precisa criar objetos complexos com muitos parâmetros opcionais. O uso de construtores com muitos parâmetros torna o código ilegível e propenso a erros. Telescoping constructors (construtores encadeados) é difícil de manter e usar.

## Decisão

Usar o padrão **Builder** para construção de objetos complexos com muitos parâmetros opcionais, especialmente quando a ordem dos parâmetros não é óbvia ou quando alguns parâmetros são opcionais.

## Detalhes

### Definição

Builder separa a construção de um objeto complexo de sua representação, permitindo que o mesmo processo de construção crie diferentes representações. O padrão é especialmente útil quando um objeto tem muitos parâmetros opcionais.

### Quando Usar

- Quando um objeto tem muitos parâmetros opcionais
- Quando a ordem dos parâmetros não é óbvia
- Quando você quer criar objetos imutáveis
- Quando o processo de construção é complexo
- Quando você precisa criar diferentes representações do mesmo objeto

### Estrutura

```
Builder
    - product: Product
    + buildPart(): Builder
    + getResult(): Product

ConcreteBuilder
    + buildPart(): Builder
    + getResult(): Product

Director (opcional)
    + construct(): Product
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Builder | Legível, flexível, imutável | Mais classes |
| Telescoping Constructor | Simples | Ilegível, erro-prone |
| JavaBeans | Simples | Mutável, inconsistência |
| Factory Method | Simples | Não para objetos complexos |

### Critérios de Decisão

1. **Legibilidade**: Código de criação deve ser claro e auto-explicativo
2. **Imutabilidade**: Objetos devem ser thread-safe e consistentes
3. **Flexibilidade**: Parâmetros opcionais devem ser fáceis de omitir
4. **Validação**: Validação deve ocorrer na construção

## Implementação

### Exemplo Básico

```java
public class Pessoa {

    private final String nome;
    private final String email;
    private final String telefone;
    private final String endereco;
    private final LocalDate dataNascimento;

    private Pessoa(Builder builder) {
        this.nome = builder.nome;
        this.email = builder.email;
        this.telefone = builder.telefone;
        this.endereco = builder.endereco;
        this.dataNascimento = builder.dataNascimento;
    }

    public static class Builder {
        private String nome;
        private String email;
        private String telefone;
        private String endereco;
        private LocalDate dataNascimento;

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder telefone(String telefone) {
            this.telefone = telefone;
            return this;
        }

        public Builder endereco(String endereco) {
            this.endereco = endereco;
            return this;
        }

        public Builder dataNascimento(LocalDate dataNascimento) {
            this.dataNascimento = dataNascimento;
            return this;
        }

        public Pessoa build() {
            validar();
            return new Pessoa(this);
        }

        private void validar() {
            if (nome == null || nome.isBlank()) {
                throw new IllegalArgumentException("Nome é obrigatório");
            }
        }
    }

    // Getters...
}
```

### Exemplo com Lombok @Builder

```java
@Builder
public class PessoaDTO {

    @Builder.Default
    private String nome = "";

    private String email;
    private String telefone;
    private String endereco;
    private LocalDate dataNascimento;

    @Singular
    private List<String> tags = new ArrayList<>();

    @Builder.Default
    private PessoaStatus status = PessoaStatus.ATIVO;
}

// Uso
PessoaDTO dto = PessoaDTO.builder()
    .nome("João Silva")
    .email("joao@example.com")
    .telefone("11999999999")
    .tag("prioridade")
    .tag("vip")
    .build();
```

### Exemplo com Validação

```java
@Builder
public class PedidoDTO {

    private String clienteId;
    private List<ItemPedidoDTO> itens;
    private BigDecimal valorTotal;
    private String enderecoEntrega;

    private PedidoDTO(Builder builder) {
        this.clienteId = builder.clienteId;
        this.itens = builder.itens;
        this.valorTotal = builder.valorTotal;
        this.enderecoEntrega = builder.enderecoEntrega;
        validar();
    }

    private void validar() {
        if (clienteId == null || clienteId.isBlank()) {
            throw new IllegalArgumentException("Cliente ID é obrigatório");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Pedido deve ter pelo menos um item");
        }
        if (valorTotal == null || valorTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor total deve ser positivo");
        }
    }
}
```

### Exemplo com @SuperBuilder (para JPA)

```java
@SuperBuilder
@Entity
public class Pessoa extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    private String email;
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PessoaStatus status = PessoaStatus.ATIVO;
}

// Uso
Pessoa pessoa = Pessoa.builder()
    .nome("João Silva")
    .email("joao@example.com")
    .status(PessoaStatus.ATIVO)
    .build();
```

### Anti-Padrões a Evitar

1. **Builder para objetos simples**: Use construtor direto
2. **Builder sem validação**: Valide no método build()
3. **Builder mutável após build():** Garanta imutabilidade
4. **Builder com muitos parâmetros obrigatórios**: Considere refatorar
5. **Builder sem fluent interface**: Retorne this em cada método

## Consequências

### Positivas

- ✅ Código de criação legível e auto-explicativo
- ✅ Suporte a parâmetros opcionais
- ✅ Objetos imutáveis e thread-safe
- ✅ Validação centralizada na construção
- ✅ Flexibilidade para adicionar novos parâmetros

### Negativas

- ❌ Mais código (classe Builder adicional)
- ❌ Overhead para objetos simples
- ❌ Pode ser overkill para poucos parâmetros

## Status de Implementação

✅ **COMPLETO**

- Padrão amplamente adotado no projeto
- Lombok @Builder configurado em todos os módulos
- ADR-020: SuperBuilder para entidades JPA
- ADR-023: Builder Pattern com Lombok
- Exemplos em DTOs, entidades e objetos de domínio

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Effective Java (3rd Edition) - Item 2**
   - Autor: Joshua Bloch
   - "Consider a builder when faced with many constructor parameters"

2. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Builder

3. **Refactoring Guru - Builder**
   - URL: https://refactoring.guru/design-patterns/builder
   - Exemplos detalhados em Java

4. **Lombok @Builder Documentation**
   - URL: https://projectlombok.org/features/Builder
   - Documentação oficial do Lombok

5. **ADR-020: Usar SuperBuilder para JPA**
   - ADR complementar para entidades com herança

6. **ADR-023: Usar Builder Pattern com Lombok**
   - ADR complementar sobre uso de Lombok
