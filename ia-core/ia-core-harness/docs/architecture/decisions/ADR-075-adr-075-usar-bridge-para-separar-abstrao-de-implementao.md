---
adr: ADR-075
title: adr-075:-usar-bridge-para-separar-abstração-de-implementação
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-075
title: "ADR-075: Usar Bridge para Separar Abstração de Implementação"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-075: Usar Bridge para Separar Abstração de Implementação

## Status

✅ Aceito

## Contexto

O projeto ia-core tem componentes que podem ter múltiplas implementações (ex: diferentes bancos de dados, diferentes provedores de notificação). Misturar abstração com implementação causa acoplamento e dificulta extensão.

## Decisão

Usar o padrão **Bridge** quando precisar separar uma abstração de sua implementação, permitindo que ambas variem independentemente. O Bridge desacopla a abstração da implementação para que ambas possam variar independentemente.

## Detalhes

### Definição

Bridge desacopla uma abstração de sua implementação para que ambas possam variar independentemente. O padrão usa composição em vez de herança para separar a abstração da implementação.

### Quando Usar

- Quando você quer evitar uma ligação permanente entre uma abstração e sua implementação
- Quando tanto as abstrações quanto as implementações devem ser extensíveis por subclasses
- Quando mudanças na implementação de uma abstração não devem afetar os clientes
- Quando você quer compartilhar uma implementação entre múltiplos objetos

### Estrutura

```
Abstraction
    - implementor: Implementor
    + operation()

RefinedAbstraction
    + operation()

Implementor (interface)
    + operationImpl()

ConcreteImplementorA
    + operationImpl()

ConcreteImplementorB
    + operationImpl()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Bridge | Separação completa, extensibilidade | Complexidade alta |
| Adapter | Integração de incompatíveis | Não separa abstração |
| Strategy | Algoritmos intercambiáveis | Foco em algoritmos |
| Herança direta | Simples | Acoplamento forte |

### Critérios de Decisão

1. **Independência**: Abstração e implementação devem variar independentemente
2. **Extensibilidade**: Fácil adicionar novas abstrações ou implementações
3. **Desacoplamento**: Reduzir acoplamento entre componentes

## Implementação

### Exemplo Básico

```java
// Implementor interface
public interface MensagemImplementor {
    void enviar(String mensagem, String destinatario);
}

// Concrete Implementors
public class EmailImplementor implements MensagemImplementor {
    @Override
    public void enviar(String mensagem, String destinatario) {
        System.out.println("Enviando email para " + destinatario + ": " + mensagem);
    }
}

public class SmsImplementor implements MensagemImplementor {
    @Override
    public void enviar(String mensagem, String destinatario) {
        System.out.println("Enviando SMS para " + destinatario + ": " + mensagem);
    }
}

// Abstraction
public abstract class Mensagem {

    protected MensagemImplementor implementor;

    public Mensagem(MensagemImplementor implementor) {
        this.implementor = implementor;
    }

    public abstract void enviar(String destinatario);
}

// Refined Abstraction
public class MensagemSimples extends Mensagem {

    public MensagemSimples(MensagemImplementor implementor) {
        super(implementor);
    }

    @Override
    public void enviar(String destinatario) {
        String mensagem = "Mensagem simples";
        implementor.enviar(mensagem, destinatario);
    }
}

public class MensagemUrgente extends Mensagem {

    public MensagemUrgente(MensagemImplementor implementor) {
        super(implementor);
    }

    @Override
    public void enviar(String destinatario) {
        String mensagem = "URGENTE: Mensagem importante";
        implementor.enviar(mensagem, destinatario);
    }
}
```

### Exemplo com Spring

```java
// Implementor interface
public interface DatabaseImplementor {
    void conectar();
    void desconectar();
    void executarQuery(String query);
}

// Concrete Implementors
@Component
@Profile("postgres")
public class PostgresImplementor implements DatabaseImplementor {

    @Override
    public void conectar() {
        System.out.println("Conectando ao PostgreSQL");
    }

    @Override
    public void desconectar() {
        System.out.println("Desconectando do PostgreSQL");
    }

    @Override
    public void executarQuery(String query) {
        System.out.println("Executando query no PostgreSQL: " + query);
    }
}

@Component
@Profile("mysql")
public class MysqlImplementor implements DatabaseImplementor {

    @Override
    public void conectar() {
        System.out.println("Conectando ao MySQL");
    }

    @Override
    public void desconectar() {
        System.out.println("Desconectando do MySQL");
    }

    @Override
    public void executarQuery(String query) {
        System.out.println("Executando query no MySQL: " + query);
    }
}

// Abstraction
@Service
public abstract class DatabaseService {

    protected final DatabaseImplementor implementor;

    public DatabaseService(DatabaseImplementor implementor) {
        this.implementor = implementor;
    }

    public abstract void executarOperacao();
}

// Refined Abstractions
@Service
public class UsuarioDatabaseService extends DatabaseService {

    public UsuarioDatabaseService(DatabaseImplementor implementor) {
        super(implementor);
    }

    @Override
    public void executarOperacao() {
        implementor.conectar();
        implementor.executarQuery("SELECT * FROM usuarios");
        implementor.desconectar();
    }
}

@Service
public class ProdutoDatabaseService extends DatabaseService {

    public ProdutoDatabaseService(DatabaseImplementor implementor) {
        super(implementor);
    }

    @Override
    public void executarOperacao() {
        implementor.conectar();
        implementor.executarQuery("SELECT * FROM produtos");
        implementor.desconectar();
    }
}
```

### Exemplo com Notificações

```java
// Implementor interface
public interface NotificacaoChannel {
    void enviar(String titulo, String corpo, String destinatario);
}

// Concrete Implementors
@Component
public class EmailChannel implements NotificacaoChannel {
    @Override
    public void enviar(String titulo, String corpo, String destinatario) {
        // Implementação de email
    }
}

@Component
public class SmsChannel implements NotificacaoChannel {
    @Override
    public void enviar(String titulo, String corpo, String destinatario) {
        // Implementação de SMS
    }
}

@Component
public class PushChannel implements NotificacaoChannel {
    @Override
    public void enviar(String titulo, String corpo, String destinatario) {
        // Implementação de push notification
    }
}

// Abstraction
public abstract class Notificacao {

    protected final NotificacaoChannel channel;

    public Notificacao(NotificacaoChannel channel) {
        this.channel = channel;
    }

    public abstract void notificar(String destinatario);
}

// Refined Abstractions
public class NotificacaoAlerta extends Notificacao {

    public NotificacaoAlerta(NotificacaoChannel channel) {
        super(channel);
    }

    @Override
    public void notificar(String destinatario) {
        channel.enviar("ALERTA", "Alerta do sistema", destinatario);
    }
}

public class NotificacaoPromocao extends Notificacao {

    public NotificacaoPromocao(NotificacaoChannel channel) {
        super(channel);
    }

    @Override
    public void notificar(String destinatario) {
        channel.enviar("PROMOÇÃO", "Oferta especial!", destinatario);
    }
}
```

### Anti-Padrões a Evitar

1. **Bridge para casos simples**: Use composição direta
2. **Bridge sem variação independente**: Se não variam independentemente, use outro padrão
3. **Bridge com herança**: O objetivo é evitar herança
4. **Bridge complexo demais**: Simplifique se possível

## Consequências

### Positivas

- ✅ Separação completa de abstração e implementação
- ✅ Extensibilidade independente
- ✅ Redução de subclasses
- ✅ Melhor organização do código

### Negativas

- ❌ Complexidade alta
- ❌ Mais classes e interfaces
- ❌ Overhead para casos simples
- ❌ Curva de aprendizado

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
   - Capítulo sobre Bridge

2. **Refactoring Guru - Bridge**
   - URL: https://refactoring.guru/design-patterns/bridge
   - Exemplos detalhados em Java

3. **Baeldung - Bridge Pattern in Java**
   - URL: https://www.baeldung.com/java-bridge-pattern
   - Exemplos práticos em Java

4. **Spring Profiles**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/environment.html
   - Implementação de múltiplas configurações

5. **ADR-074: Adapter**
   - ADR complementar para integração de interfaces
