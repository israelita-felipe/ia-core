---
adr: ADR-082
title: adr-082:-usar-command-para-encapsular-requisições
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-082
title: "ADR-082: Usar Command para Encapsular Requisições"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-082: Usar Command para Encapsular Requisições

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa encapsular requisições como objetos, permitindo parametrização, enfileiramento, logging e undo/redo de operações. Chamar métodos diretamente torna difícil implementar essas funcionalidades.

## Decisão

Usar o padrão **Command** quando precisar encapsular uma requisição como um objeto, permitindo parametrização de clientes com diferentes requisições, enfileiramento ou logging de operações, e suporte a undo/redo.

## Detalhes

### Definição

Command encapsula uma requisição como um objeto, permitindo parametrizar clientes com diferentes requisições, enfileirar ou registrar requisições, e suportar operações undo.

### Quando Usar

- Quando você quer parametrizar objetos com uma operação a executar
- Quando você quer especificar, enfileirar e executar requisições em diferentes tempos
- Quando você precisa suportar undo
- Quando você quer estruturar o sistema em operações de alto nível construídas sobre operações primitivas

### Estrutura

```
Command (interface)
    + execute()
    + undo()

ConcreteCommand
    - receiver: Receiver
    + execute()
    + undo()

Invoker
    - command: Command
    + setCommand(command)
    + executeCommand()

Receiver
    + action()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Command | Encapsula, undo/redo, enfileiramento | Mais classes |
| Strategy | Algoritmos intercambiáveis | Não para requisições |
| Template Method | Estrutura algoritmos | Não para encapsulamento |
| Chamada direta | Simples | Sem undo/redo, sem enfileiramento |

### Critérios de Decisão

1. **Encapsulamento**: Requisição deve ser encapsulada como objeto
2. **Undo/Redo**: Precisa suportar reversão de operações
3. **Enfileiramento**: Precisa enfileirar ou agendar operações

## Implementação

### Exemplo Básico

```java
// Command interface
public interface Command {
    void_EXECUTE();
    void undo();
}

// Receiver
public class Light {
    private boolean on;

    public void turnOn() {
        on = true;
        System.out.println("Luz ligada");
    }

    public void turnOff() {
        on = false;
        System.out.println("Luz desligada");
    }
}

// Concrete Commands
public class TurnOnLightCommand implements Command {

    private Light light;

    public TurnOnLightCommand(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.turnOn();
    }

    @Override
    public void undo() {
        light.turnOff();
    }
}

public class TurnOffLightCommand implements Command {

    private Light light;

    public TurnOffLightCommand(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.turnOff();
    }

    @Override
    public void undo() {
        light.turnOn();
    }
}

// Invoker
public class RemoteControl {

    private Command command;

    public void setCommand(Command command) {
        this.command = command;
    }

    public void pressButton() {
        command.execute();
    }

    public void pressUndo() {
        command.undo();
    }
}
```

### Exemplo com Spring - Operações de Negócio

```java
// Command interface
public interface PedidoCommand {
    PedidoResult execute(PedidoContext context);
    void undo(PedidoContext context);
}

// Concrete Commands
@Component
public class CriarPedidoCommand implements PedidoCommand {

    private final PedidoRepository repository;

    @Override
    public PedidoResult execute(PedidoContext context) {
        Pedido pedido = new Pedido();
        pedido.setClienteId(context.getClienteId());
        pedido.setValor(context.getValor());
        pedido = repository.save(pedido);

        context.setPedidoId(pedido.getId());
        return PedidoResult.success(pedido.getId());
    }

    @Override
    public void undo(PedidoContext context) {
        repository.deleteById(context.getPedidoId());
    }
}

@Component
public class ProcessarPagamentoCommand implements PedidoCommand {

    private final PagamentoService pagamentoService;

    @Override
    public PedidoResult execute(PedidoContext context) {
        PagamentoResult result = pagamentoService.processar(
            context.getClienteId(),
            context.getValor(),
            context.getMetodoPagamento()
        );

        if (result.isSuccess()) {
            context.setPagamentoId(result.getPagamentoId());
            return PedidoResult.success(result.getPagamentoId());
        }

        return PedidoResult.failure("Pagamento falhou");
    }

    @Override
    public void undo(PedidoContext context) {
        pagamentoService.cancelar(context.getPagamentoId());
    }
}

@Component
public class AtualizarEstoqueCommand implements PedidoCommand {

    private final EstoqueService estoqueService;

    @Override
    public PedidoResult execute(PedidoContext context) {
        for (ItemPedido item : context.getItens()) {
            estoqueService.baixarEstoque(item.getProdutoId(), item.getQuantidade());
        }
        return PedidoResult.success();
    }

    @Override
    public void undo(PedidoContext context) {
        for (ItemPedido item : context.getItens()) {
            estoqueService.adicionarEstoque(item.getProdutoId(), item.getQuantidade());
        }
    }
}

// Invoker
@Service
public class PedidoInvoker {

    private final Stack<PedidoCommand> commandHistory = new Stack<>();

    public PedidoResult executar(PedidoCommand command, PedidoContext context) {
        try {
            PedidoResult result = command.execute(context);
            commandHistory.push(command);
            return result;
        } catch (Exception e) {
            // Rollback commands executados
            while (!commandHistory.isEmpty()) {
                PedidoCommand cmd = commandHistory.pop();
                cmd.undo(context);
            }
            throw new PedidoException("Falha ao executar comando", e);
        }
    }

    public void undo(PedidoContext context) {
        if (!commandHistory.isEmpty()) {
            PedidoCommand command = commandHistory.pop();
            command.undo(context);
        }
    }
}
```

### Exemplo com Enfileiramento

```java
// Command interface
public interface TaskCommand {
    void execute();
}

// Queue
@Component
public class TaskQueue {

    private final Queue<TaskCommand> queue = new LinkedList<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    public void enqueue(TaskCommand command) {
        queue.add(command);
    }

    @Scheduled(fixedDelay = 1000)
    public void processQueue() {
        while (!queue.isEmpty()) {
            TaskCommand command = queue.poll();
            executor.submit(command::execute);
        }
    }
}

// Concrete Commands
@Component
public class EmailTaskCommand implements TaskCommand {

    private final EmailService emailService;
    private String destinatario;
    private String assunto;
    private String corpo;

    public EmailTaskCommand(EmailService emailService, String destinatario, String assunto, String corpo) {
        this.emailService = emailService;
        this.destinatario = destinatario;
        this.assunto = assunto;
        this.corpo = corpo;
    }

    @Override
    public void execute() {
        emailService.enviar(destinatario, assunto, corpo);
    }
}
```

### Exemplo com Macro Command

```java
// Macro Command
public class MacroCommand implements Command {

    private final List<Command> commands = new ArrayList<>();

    public void addCommand(Command command) {
        commands.add(command);
    }

    @Override
    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }

    @Override
    public void undo() {
        // Undo em ordem reversa
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}

// Uso
MacroCommand processarPedido = new MacroCommand();
processarPedido.addCommand(new CriarPedidoCommand(repository));
processarPedido.addCommand(new ProcessarPagamentoCommand(pagamentoService));
processarPedido.addCommand(new AtualizarEstoqueCommand(estoqueService));

processarPedido.execute();
```

### Anti-Padrões a Evitar

1. **Command sem undo**: Se não precisa undo, considere outro padrão
2. **Command muito complexo**: Mantenha commands simples e focados
3. **Command sem contexto**: Deve ter contexto claro
4. **Command que faz tudo**: Divida em commands menores

## Consequências

### Positivas

- ✅ Encapsulamento de requisições como objetos
- ✅ Suporte a undo/redo
- ✅ Enfileiramento e agendamento de operações
- ✅ Desacoplamento entre invocador e receptor

### Negativas

- ❌ Mais classes no projeto
- ❌ Complexidade adicional
- ❌ Overhead para operações simples
- ❌ Dificuldade em implementar undo para algumas operações

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em operações de negócio

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Command

2. **Refactoring Guru - Command**
   - URL: https://refactoring.guru/design-patterns/command
   - Exemplos detalhados em Java

3. **Baeldung - Command Pattern in Java**
   - URL: https://www.baeldung.com/java-command-pattern
   - Exemplos práticos em Java

4. **Spring @Async**
   - URL: https://docs.spring.io/spring-framework/reference/integration/scheduling/annotation-support.html
   - Execução assíncrona de commands

5. **ADR-081: Chain of Responsibility**
   - ADR complementar para processamento em cadeia
