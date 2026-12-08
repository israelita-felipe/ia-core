---
adr: ADR-085
title: adr-085:-usar-mediator-para-coordenação-de-comunicação
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-085
title: "ADR-085: Usar Mediator para Coordenação de Comunicação"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-085: Usar Mediator para Coordenação de Comunicação

## Status

✅ Aceito

## Contexto

O projeto ia-core tem componentes que precisam se comunicar entre si, criando dependências cruzadas e acoplamento alto. Comunicação direta entre componentes torna o sistema difícil de manter e evoluir.

## Decisão

Usar o padrão **Mediator** quando precisar coordenar comunicação entre múltiplos objetos, definindo um objeto que centraliza a comunicação e reduz dependências cruzadas.

## Detalhes

### Definição

Mediator define um objeto que encapsula como um conjunto de objetos interage. O padrão promove o loose coupling ao manter os objetos de se referirem uns aos outros explicitamente.

### Quando Usar

- Quando um conjunto de objetos se comunica de maneiras bem definidas, mas complexas
- Quando você quer reutilizar um objeto sem reutilizar suas comunicações
- Quando o comportamento distribuído entre várias classes deve ser personalizável sem muitas subclasses

### Estrutura

```
Mediator (interface)
    + colleagueChanged(colleague)

ConcreteMediator
    - colleagues: List<Colleague>
    + colleagueChanged(colleague)

Colleague (interface/abstract)
    - mediator: Mediator
    + changed()

ConcreteColleague
    + changed()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Mediator | Centraliza comunicação, desacoplamento | Ponto único de falha |
| Observer | Comunicação um-para-muitos | Não centraliza |
| Facade | Simplifica interfaces | Não coordena comunicação |
| Comunicação direta | Simples | Acoplamento alto |

### Critérios de Decisão

1. **Complexidade**: Comunicação entre objetos é complexa
2. **Desacoplamento**: Reduzir dependências cruzadas
3. **Centralização**: Centralizar lógica de comunicação

## Implementação

### Exemplo Básico

```java
// Mediator interface
public interface ChatMediator {
    void enviarMensagem(String mensagem, Usuario usuario);
    void adicionarUsuario(Usuario usuario);
}

// Concrete Mediator
public class ChatMediatorImpl implements ChatMediator {

    private final List<Usuario> usuarios = new ArrayList<>();

    @Override
    public void enviarMensagem(String mensagem, Usuario usuario) {
        for (Usuario u : usuarios) {
            if (u != usuario) {
                u.receber(mensagem);
            }
        }
    }

    @Override
    public void adicionarUsuario(Usuario usuario) {
        usuarios.add(usuario);
    }
}

// Colleague
public abstract class Usuario {

    protected ChatMediator mediator;
    protected String nome;

    public Usuario(ChatMediator mediator, String nome) {
        this.mediator = mediator;
        this.nome = nome;
    }

    public abstract void enviar(String mensagem);
    public abstract void receber(String mensagem);
}

// Concrete Colleagues
public class UsuarioImpl extends Usuario {

    public UsuarioImpl(ChatMediator mediator, String nome) {
        super(mediator, nome);
    }

    @Override
    public void enviar(String mensagem) {
        System.out.println(nome + " enviando: " + mensagem);
        mediator.enviarMensagem(mensagem, this);
    }

    @Override
    public void receber(String mensagem) {
        System.out.println(nome + " recebeu: " + mensagem);
    }
}
```

### Exemplo com Spring

```java
// Mediator interface
public interface EventMediator {
    void publicarEvento(Evento evento);
    void registrarAssinante(AssinanteEvento assinante);
}

// Concrete Mediator
@Service
public class EventMediatorImpl implements EventMediator {

    private final Map<Class<? extends Evento>, List<AssinanteEvento>> assinantes = new ConcurrentHashMap<>();

    @Override
    public void publicarEvento(Evento evento) {
        List<AssinanteEvento> listaAssinantes = assinantes.get(evento.getClass());
        if (listaAssinantes != null) {
            for (AssinanteEvento assinante : listaAssinantes) {
                assinante.handleEvento(evento);
            }
        }
    }

    @Override
    public void registrarAssinante(AssinanteEvento assinante) {
        for (Class<? extends Evento> eventoTipo : assinante.eventosInteressados()) {
            assinantes.computeIfAbsent(eventoTipo, k -> new ArrayList<>()).add(assinante);
        }
    }
}

// Colleague interface
public interface AssinanteEvento {
    void handleEvento(Evento evento);
    List<Class<? extends Evento>> eventosInteressados();
}

// Concrete Colleagues
@Component
public class EmailAssinante implements AssinanteEvento {

    private final EmailService emailService;

    public EmailAssinante(EmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void handleEvento(Evento evento) {
        if (evento instanceof PedidoCriadoEvento) {
            PedidoCriadoEvento pedidoEvento = (PedidoCriadoEvento) evento;
            emailService.enviarConfirmacao(pedidoEvento.getEmail());
        }
    }

    @Override
    public List<Class<? extends Evento>> eventosInteressados() {
        return Arrays.asList(PedidoCriadoEvento.class);
    }
}

@Component
public class EstoqueAssinante implements AssinanteEvento {

    private final EstoqueService estoqueService;

    public EstoqueAssinante(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @Override
    public void handleEvento(Evento evento) {
        if (evento instanceof PedidoCriadoEvento) {
            PedidoCriadoEvento pedidoEvento = (PedidoCriadoEvento) evento;
            estoqueService.baixarEstoque(pedidoEvento.getItens());
        }
    }

    @Override
    public List<Class<? extends Evento>> eventosInteressados() {
        return Arrays.asList(PedidoCriadoEvento.class);
    }
}
```

### Exemplo com Spring Events (Mediator nativo)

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

// Colleague (Listener)
@Component
public class EmailListener {

    private final EmailService emailService;

    public EmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @EventListener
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

// Publisher (Mediator)
@Service
public class PedidoService {

    private final ApplicationEventPublisher eventPublisher;

    public PedidoDTO criar(PedidoDTO pedido) {
        // Cria pedido
        PedidoDTO novoPedido = repository.save(pedido);

        // Publica evento (mediator coordena comunicação)
        eventPublisher.publishEvent(new PedidoCriadoEvent(this, novoPedido));

        return novoPedido;
    }
}
```

### Exemplo com UI Components (Vaadin)

```java
// Mediator interface
public interface FormMediator {
    void notificarMudanca(ComponenteFormulario componente);
    void registrarComponente(ComponenteFormulario componente);
}

// Concrete Mediator
@Component
public class FormMediatorImpl implements FormMediator {

    private final Map<String, ComponenteFormulario> componentes = new HashMap<>();

    @Override
    public void notificarMudanca(ComponenteFormulario componente) {
        // Lógica de coordenação entre componentes
        if (componente instanceof CepField) {
            CepField cepField = (CepField) componente;
            EnderecoDTO endereco = buscarEndereco(cepField.getValue());
            atualizarEndereco(endereco);
        }
    }

    @Override
    public void registrarComponente(ComponenteFormulario componente) {
        componentes.put(componente.getNome(), componente);
    }

    private void atualizarEndereco(EnderecoDTO endereco) {
        ComponenteFormulario logradouro = componentes.get("logradouro");
        ComponenteFormulario bairro = componentes.get("bairro");
        ComponenteFormulario cidade = componentes.get("cidade");

        if (logradouro != null) logradouro.setValue(endereco.getLogradouro());
        if (bairro != null) bairro.setValue(endereco.getBairro());
        if (cidade != null) cidade.setValue(endereco.getCidade());
    }
}

// Colleague
public abstract class ComponenteFormulario {

    protected FormMediator mediator;
    protected String nome;

    public ComponenteFormulario(FormMediator mediator, String nome) {
        this.mediator = mediator;
        this.nome = nome;
        mediator.registrarComponente(this);
    }

    public abstract void notificarMudanca();
    public abstract void setValue(Object value);
    public abstract Object getValue();
    public String getNome() { return nome; }
}
```

### Anti-Padrões a Evitar

1. **Mediator que faz tudo**: Mantenha mediadores focados
2. **Mediator sem valor**: Se não centraliza comunicação, não use
3. **Mediator complexo demais**: Divida em múltiplos mediadores
4. **Mediator que esconde funcionalidades**: Mantenha transparência

## Consequências

### Positivas

- ✅ Reduz dependências cruzadas entre componentes
- ✅ Centraliza lógica de comunicação
- ✅ Simplifica manutenção e evolução
- ✅ Facilita adicionar/remover componentes

### Negativas

- ❌ Mediator pode se tornar complexo
- ❌ Ponto únicode falha
- ❌ Dificuldade em debugar
- ❌ Overhead para comunicações simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Spring Events usado como mediator nativo
- Exemplos de implementação criados
- Aplicação em coordenação de componentes

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Mediator

2. **Refactoring Guru - Mediator**
   - URL: https://refactoring.guru/design-patterns/mediator
   - Exemplos detalhados em Java

3. **Baeldung - Mediator Pattern in Java**
   - URL: https://www.baeldung.com/java-mediator-pattern
   - Exemplos práticos em Java

4. **Spring Events**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html
   - Implementação de mediator via eventos

5. **ADR-005: Domain Events**
   - ADR complementar sobre eventos de domínio
