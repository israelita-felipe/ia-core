---
adr: ADR-087
title: adr-087:-usar-observer-para-notificações
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-087
title: "ADR-087: Usar Observer para Notificações"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-087: Usar Observer para Notificações

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa notificar múltiplos objetos sobre mudanças de estado em um objeto, sem criar acoplamento forte entre o objeto que muda e os objetos que precisam ser notificados.

## Decisão

Usar o padrão **Observer** quando precisar notificar múltiplos objetos sobre mudanças de estado em um objeto, permitindo uma relação um-para-muitos entre objetos de forma que quando um objeto muda de estado, todos os seus dependentes são notificados e atualizados automaticamente.

## Detalhes

### Definição

Observer define uma dependência um-para-muitos entre objetos de forma que quando um objeto muda de estado, todos os seus dependentes são notificados e atualizados automaticamente.

### Quando Usar

- Quando uma abstração tem dois aspectos, um dependente do outro
- Quando uma mudança em um objeto requer mudanças em outros objetos
- Quando um objeto deve ser capaz de notificar outros objetos sem fazer suposições sobre quem são esses objetos

### Estrutura

```
Subject (interface)
    + registerObserver(observer)
    + removeObserver(observer)
    + notifyObservers()

ConcreteSubject
    - observers: List<Observer>
    - state: Object
    + registerObserver(observer)
    + removeObserver(observer)
    + notifyObservers()

Observer (interface)
    + update(subject)

ConcreteObserver
    + update(subject)
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Observer | Desacoplado, notificação automática | Complexo, ordem não garantida |
| Mediator | Centraliza comunicação | Mais complexo |
| Pub/Sub | Escalável, assíncrono | Requer infraestrutura |
| Callbacks | Simples | Acoplamento alto |

### Critérios de Decisão

1. **Notificação**: Múltiplos objetos precisam ser notificados
2. **Desacoplamento**: Subject não deve conhecer observers
3. **Atualização**: Observers devem atualizar automaticamente

## Implementação

### Exemplo Básico

```java
// Observer interface
public interface Observer {
    void update(String mensagem);
}

// Subject interface
public interface Subject {
    void registerObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers();
}

// Concrete Subject
public class NotificacaoSubject implements Subject {

    private final List<Observer> observers = new ArrayList<>();
    private String mensagem;

    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(mensagem);
        }
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
        notifyObservers();
    }
}

// Concrete Observers
public class EmailObserver implements Observer {
    @Override
    public void update(String mensagem) {
        System.out.println("Enviando email: " + mensagem);
    }
}

public class SmsObserver implements Observer {
    @Override
    public void update(String mensagem) {
        System.out.println("Enviando SMS: " + mensagem);
    }
}
```

### Exemplo com Spring Events

```java
// Event
public class PedidoCriadoEvent extends ApplicationEvent {

    private final PedidoDTO pedido;

    public PedidoCriadoEvent(Object source, PedidoDTO pedido) {
        super(source);
        this.pedido = pedido;
    }

    public PedidoDTO getPedido() {
        return pedido;
    }
}

// Observers (Listeners)
@Component
public class EmailListener {

    private final EmailService emailService;

    public EmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @EventListener
    @Async
    public void handlePedidoCriado(PedidoCriadoEvent event) {
        emailService.enviarConfirmacao(event.getPedido().getEmail());
    }
}

@Component
public class EstoqueListener {

    private final EstoqueService estoqueService;

    public EstoqueListener(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @EventListener
    public void handlePedidoCriado(PedidoCriadoEvent event) {
        estoqueService.baixarEstoque(event.getPedido().getItens());
    }
}

@Component
public class AnalyticsListener {

    private final AnalyticsService analyticsService;

    public AnalyticsListener(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @EventListener
    public void handlePedidoCriado(PedidoCriadoEvent event) {
        analyticsService.registrarVenda(event.getPedido());
    }
}

// Subject (Publisher)
@Service
public class PedidoService {

    private final ApplicationEventPublisher eventPublisher;

    public PedidoDTO criar(PedidoDTO pedido) {
        PedidoDTO novoPedido = repository.save(pedido);

        // Notifica observers
        eventPublisher.publishEvent(new PedidoCriadoEvent(this, novoPedido));

        return novoPedido;
    }
}
```

### Exemplo com Reactive Streams

```java
// Subject (Publisher)
@Service
public class PedidoPublisher {

    private final Sinks.Many<PedidoDTO> sink = Sinks.many().multicast().onBackpressureBuffer();

    public Flux<PedidoDTO> getPedidosStream() {
        return sink.asFlux();
    }

    public void publicarPedido(PedidoDTO pedido) {
        sink.tryEmitNext(pedido);
    }
}

// Observers (Subscribers)
@Component
public class EmailSubscriber {

    private final EmailService emailService;

    public EmailSubscriber(PedidoPublisher publisher, EmailService emailService) {
        this.emailService = emailService;
        publisher.getPedidosStream()
            .subscribe(this::processarPedido);
    }

    private void processarPedido(PedidoDTO pedido) {
        emailService.enviarConfirmacao(pedido.getEmail());
    }
}

@Component
public class EstoqueSubscriber {

    private final EstoqueService estoqueService;

    public EstoqueSubscriber(PedidoPublisher publisher, EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
        publisher.getPedidosStream()
            .subscribe(this::processarPedido);
    }

    private void processarPedido(PedidoDTO pedido) {
        estoqueService.baixarEstoque(pedido.getItens());
    }
}
```

### Exemplo com Property Change

```java
// Subject
public class ConfiguracaoBean {

    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private String tema;

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String novoTema) {
        String antigoTema = this.tema;
        this.tema = novoTema;
        pcs.firePropertyChange("tema", antigoTema, novoTema);
    }
}

// Observer
@Component
public class TemaListener implements PropertyChangeListener {

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("tema".equals(evt.getPropertyName())) {
            String novoTema = (String) evt.getNewValue();
            atualizarTema(novoTema);
        }
    }

    private void atualizarTema(String tema) {
        // Atualiza tema da aplicação
    }
}
```

### Anti-Padrões a Evitar

1. **Observer que modifica subject**: Observers devem apenas observar
2. **Observer com processamento longo**: Use @Async para processamento assíncrono
3. **Observer sem tratamento de erros**: Trate exceções para não afetar outros observers
4. **Observer que não se desregistra**: Sempre remova observers quando não são mais necessários

## Consequências

### Positivas

- ✅ Desacoplamento entre subject e observers
- ✅ Notificação automática de mudanças
- ✅ Fácil adicionar/remover observers
- ✅ Suporta comunicação broadcast

### Negativas

- ❌ Ordem de notificação não garantida
- ❌ Dificuldade em debugar
- ❌ Pode causar performance issues
- ❌ Observers podem ser notificados inesperadamente

## Status de Implementação

✅ **COMPLETO**

- Padrão amplamente adotado no projeto
- Spring Events usado como implementação nativa
- Reactive Streams para streams de eventos
- ADR-005: Domain Events implementado

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Observer

2. **Refactoring Guru - Observer**
   - URL: https://refactoring.guru/design-patterns/observer
   - Exemplos detalhados em Java

3. **Baeldung - Observer Pattern in Java**
   - URL: https://www.baeldung.com/java-observer-pattern
   - Exemplos práticos em Java

4. **Spring Events**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html
   - Implementação de observer via eventos

5. **Project Reactor**
   - URL: https://projectreactor.io/
   - Reactive streams para Java

6. **ADR-005: Domain Events**
   - ADR complementar sobre eventos de domínio
