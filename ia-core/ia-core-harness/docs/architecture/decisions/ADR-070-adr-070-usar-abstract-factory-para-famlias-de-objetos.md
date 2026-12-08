---
adr: ADR-070
title: adr-070:-usar-abstract-factory-para-famílias-de-objetos
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-070
title: "ADR-070: Usar Abstract Factory para Famílias de Objetos"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-070: Usar Abstract Factory para Famílias de Objetos

## Status

✅ Aceito

## Contexto

O projeto ia-core necessita criar famílias de objetos relacionados ou dependentes sem especificar suas classes concretas. Isso é especialmente útil quando o sistema deve ser independente de como seus objetos são criados, compostos e representados.

## Decisão

Usar o padrão **Abstract Factory** quando precisar criar famílias de objetos relacionados ou dependentes, fornecendo uma interface para criar famílias de objetos relacionados ou dependentes sem especificar suas classes concretas.

## Detalhes

### Definição

Abstract Factory fornece uma interface para criar famílias de objetos relacionados ou dependentes sem especificar suas classes concretas. Clientes usam a interface da fábrica abstrata para criar objetos, sem precisar saber quais classes concretas estão sendo instanciadas.

### Quando Usar

- Quando o sistema deve ser independente de como seus produtos são criados
- Quando o sistema deve ser configurado com uma de múltiplas famílias de produtos
- Quando uma família de objetos relacionados é projetada para usar juntos
- Quando você quer fornecer uma biblioteca de produtos e revelar apenas suas interfaces

### Estrutura

```
AbstractFactory (interface)
    + createProductA(): AbstractProductA
    + createProductB(): AbstractProductB

ConcreteFactory1
    + createProductA(): ConcreteProductA1
    + createProductB(): ConcreteProductB1

ConcreteFactory2
    + createProductA(): ConcreteProductA2
    + createProductB(): ConcreteProductB2

AbstractProductA (interface)
ConcreteProductA1, ConcreteProductA2

AbstractProductB (interface)
ConcreteProductB1, ConcreteProductB2
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Abstract Factory | Famílias de objetos, consistência | Complexidade alta |
| Factory Method | Simples, flexível | Não lida com famílias |
| Builder | Objetos complexos | Não para famílias |
| Prototype | Clonagem de objetos | Não para criação |

### Critérios de Decisão

1. **Famílias de Objetos**: Quando produtos devem ser usados juntos
2. **Consistência**: Garantir que produtos da mesma família sejam compatíveis
3. **Independência**: Cliente não conhece classes concretas

## Implementação

### Exemplo Básico

```java
// Abstract Products
public interface Button {
    void render();
}

public interface Checkbox {
    void render();
}

// Concrete Products - Windows
public class WindowsButton implements Button {
    @Override
    public void render() {
        System.out.println("Renderizando botão Windows");
    }
}

public class WindowsCheckbox implements Checkbox {
    @Override
    public void render() {
        System.out.println("Renderizando checkbox Windows");
    }
}

// Concrete Products - Mac
public class MacButton implements Button {
    @Override
    public void render() {
        System.out.println("Renderizando botão Mac");
    }
}

public class MacCheckbox implements Checkbox {
    @Override
    public void render() {
        System.out.println("Renderizando checkbox Mac");
    }
}

// Abstract Factory
public interface GUIFactory {
    Button createButton();
    Checkbox createCheckbox();
}

// Concrete Factories
public class WindowsFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new WindowsButton();
    }

    @Override
    public Checkbox createCheckbox() {
        return new WindowsCheckbox();
    }
}

public class MacFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new MacButton();
    }

    @Override
    public Checkbox createCheckbox() {
        return new MacCheckbox();
    }
}
```

### Exemplo com Spring

```java
// Abstract Factory interface
public interface NotificacaoFactory {
    NotificacaoEmail criarEmail();
    NotificacaoSms criarSms();
    NotificacaoPush criarPush();
}

// Concrete Factory para produção
@Service
@Profile("prod")
public class ProducaoNotificacaoFactory implements NotificacaoFactory {

    @Override
    public NotificacaoEmail criarEmail() {
        return new AwsSesNotificacaoEmail();
    }

    @Override
    public NotificacaoSms criarSms() {
        return new TwilioNotificacaoSms();
    }

    @Override
    public NotificacaoPush criarPush() {
        return new FirebaseNotificacaoPush();
    }
}

// Concrete Factory para desenvolvimento
@Service
@Profile("dev")
public class DesenvolvimentoNotificacaoFactory implements NotificacaoFactory {

    @Override
    public NotificacaoEmail criarEmail() {
        return new ConsoleNotificacaoEmail();
    }

    @Override
    public NotificacaoSms criarSms() {
        return new ConsoleNotificacaoSms();
    }

    @Override
    public NotificacaoPush criarPush() {
        return new ConsoleNotificacaoPush();
    }
}
```

### Exemplo com Enum

```java
public enum TipoDatabase {
    POSTGRESQL {
        @Override
        public DatabaseFactory criarFactory() {
            return new PostgresDatabaseFactory();
        }
    },
    MYSQL {
        @Override
        public DatabaseFactory criarFactory() {
            return new MysqlDatabaseFactory();
        }
    };

    public abstract DatabaseFactory criarFactory();
}

public interface DatabaseFactory {
    Connection criarConnection();
    Statement criarStatement();
    ResultSet criarResultSet();
}
```

### Anti-Padrões a Evitar

1. **Abstract Factory para objetos simples**: Use Factory Method
2. **Abstract Factory com uma única família**: Use Factory Method
3. **Abstract Factory complexo demais**: Simplifique ou divida
4. **Abstract Factory sem variação**: Use construtor direto

## Consequências

### Positivas

- ✅ Isola classes concretas do cliente
- ✅ Facilita troca de famílias de produtos
- ✅ Promove consistência entre produtos
- ✅ Garante que produtos de uma família sejam compatíveis

### Negativas

- ❌ Complexidade alta
- ❌ Muitas classes e interfaces
- ❌ Difícil adicionar novos tipos de produtos
- ❌ Overkill para casos simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em módulos de comunicação e banco de dados

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Abstract Factory

2. **Refactoring Guru - Abstract Factory**
   - URL: https://refactoring.guru/design-patterns/abstract-factory
   - Exemplos detalhados em Java

3. **Baeldung - Abstract Factory Pattern in Java**
   - URL: https://www.baeldung.com/design-patterns-abstract-factory
   - Exemplos práticos em Java

4. **Spring Factory Beans**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html
   - Integração com Spring Framework

5. **ADR-069: Factory Method**
   - ADR complementar para criação simples

6. **ADR-023: Builder Pattern**
   - ADR complementar para objetos complexos
