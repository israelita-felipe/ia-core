---
adr: ADR-069
title: adr-069:-usar-factory-method-para-criação-de-objetos
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-069
title: "ADR-069: Usar Factory Method para Criação de Objetos"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-069: Usar Factory Method para Criação de Objetos

## Status

✅ Aceito

## Contexto

O projeto ia-core necessita de um padrão para criação de objetos complexos, especialmente quando a lógica de criação varia conforme o tipo de objeto ou quando subclasses devem decidir quais classes instanciar. O uso direto de `new` pode levar a código acoplado e difícil de manter.

## Decisão

Usar o padrão **Factory Method** quando subclasses precisam delegar a criação de objetos para subclasses, permitindo flexibilidade na instanciação sem especificar a classe exata do objeto que será criado.

## Detalhes

### Definição

Factory Method define uma interface para criar um objeto, mas deixa as subclasses decidirem qual classe instanciar. O Factory Method permite que uma classe delegue a instanciação para subclasses.

### Quando Usar

- Quando uma classe não pode antecipar a classe de objetos que deve criar
- Quando uma classe quer que suas subclasses especifiquem os objetos que cria
- Quando classes delegam responsabilidade para uma entre várias subclasses auxiliares

### Estrutura

```
Creator (interface/abstract)
    + factoryMethod(): Product

ConcreteCreator
    + factoryMethod(): Product

Product (interface/abstract)

ConcreteProduct
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Factory Method | Flexibilidade, extensibilidade | Mais classes |
| Abstract Factory | Famílias de objetos | Complexidade maior |
| Builder | Objetos complexos | Verboso para objetos simples |
| Constructor direto | Simples | Acoplado, inflexível |

### Critérios de Decisão

1. **Flexibilidade**: Subclasses podem decidir o que criar
2. **Extensibilidade**: Fácil adicionar novos tipos sem modificar código existente
3. **Desacoplamento**: Código cliente não conhece classes concretas

## Implementação

### Exemplo Básico

```java
// Product interface
public interface Notificacao {
    void enviar(String mensagem, String destinatario);
}

// Concrete Products
public class EmailNotificacao implements Notificacao {
    @Override
    public void enviar(String mensagem, String destinatario) {
        // Implementação de email
    }
}

public class SmsNotificacao implements Notificacao {
    @Override
    public void enviar(String mensagem, String destinatario) {
        // Implementação de SMS
    }
}

// Creator abstract class
public abstract class NotificacaoCreator {

    public abstract Notificacao criarNotificacao();

    public void notificar(String mensagem, String destinatario) {
        Notificacao notificacao = criarNotificacao();
        notificacao.enviar(mensagem, destinatario);
    }
}

// Concrete Creators
public class EmailNotificacaoCreator extends NotificacaoCreator {
    @Override
    public Notificacao criarNotificacao() {
        return new EmailNotificacao();
    }
}

public class SmsNotificacaoCreator extends NotificacaoCreator {
    @Override
    public Notificacao criarNotificacao() {
        return new SmsNotificacao();
    }
}
```

### Exemplo com Enum

```java
public enum TipoNotificacao {
    EMAIL {
        @Override
        public Notificacao criar() {
            return new EmailNotificacao();
        }
    },
    SMS {
        @Override
        public Notificacao criar() {
            return new SmsNotificacao();
        }
    },
    WHATSAPP {
        @Override
        public Notificacao criar() {
            return new WhatsAppNotificacao();
        }
    };

    public abstract Notificacao criar();
}

// Uso public class NotificacaoService {

    public void enviar(TipoNotificacao tipo, String mensagem, String destinatario) {
        Notificacao notificacao = tipo.criar();
        notificacao.enviar(mensagem, destinatario);
    }
}
```

### Integração com Spring

```java
@Service
public class NotificacaoFactory {

    private final Map<TipoNotificacao, Notificacao> notificacoes;

    @Autowired
    public NotificacaoFactory(List<Notificacao> notificacoes) {
        this.notificacoes = notificacoes.stream()
            .collect(Collectors.toMap(
                Notificacao::getTipo,
                Function.identity()
            ));
    }

    public Notificacao criar(TipoNotificacao tipo) {
        return notificacoes.get(tipo);
    }
}
```

### Anti-Padrões a Evitar

1. **Factory Method em objetos simples**: Use construtor direto
2. **Factory Method sem variação**: Se sempre cria o mesmo tipo, use construtor
3. **Factory Method complexo**: Se lógica é complexa, considere Builder
4. **Factory Method com muitos parâmetros**: Considere Builder ou Parameter Object

## Consequências

### Positivas

- ✅ Flexibilidade na criação de objetos
- ✅ Extensibilidade para novos tipos
- ✅ Desacoplamento entre cliente e classes concretas
- ✅ Código mais limpo e organizado

### Negativas

- ❌ Mais classes no projeto
- ❌ Complexidade adicional para casos simples
- ❌ Pode ser overkill para objetos simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em módulos de comunicação

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Factory Method

2. **Refactoring Guru - Factory Method**
   - URL: https://refactoring.guru/design-patterns/factory-method
   - Exemplos detalhados em Java

3. **Baeldung - Factory Method Pattern in Java**
   - URL: https://www.baeldung.com/design-patterns-factory-method
   - Exemplos práticos em Java

4. **Spring Factory Beans**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html
   - Integração com Spring Framework

5. **ADR-023: Usar Builder Pattern com Lombok**
   - ADR complementar para objetos complexos
