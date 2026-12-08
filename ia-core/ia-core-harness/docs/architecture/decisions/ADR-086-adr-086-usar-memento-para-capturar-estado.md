---
adr: ADR-086
title: adr-086:-usar-memento-para-capturar-estado
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-086
title: "ADR-086: Usar Memento para Capturar Estado"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-086: Usar Memento para Capturar Estado

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa capturar e restaurar o estado de objetos sem violar encapsulamento, especialmente para implementar undo/redo, checkpoints ou snapshots de estado.

## Decisão

Usar o padrão **Memento** quando precisar capturar e restaurar o estado interno de um objeto sem violar seu encapsulamento, permitindo que o objeto retorne a estados anteriores.

## Detalhes

### Definição

Memento captura e externaliza o estado interno de um objeto sem violar encapsulamento, permitindo que o objeto retorne a esse estado posteriormente.

### Quando Usar

- Quando você precisa salvar e restaurar o estado de um objeto
- Quando você quer implementar undo/redo
- Quando você quer criar checkpoints ou snapshots
- Quando o encapsulamento deve ser preservado

### Estrutura

```
Memento
    - state: Object
    + getState(): Object

Originator
    - state: Object
    + createMemento(): Memento
    + restore(memento: Memento)

Caretaker
    - mementos: List<Memento>
    + save(memento: Memento)
    + restore(index): Memento
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Memento | Preserva encapsulamento | Mais classes |
| Serialization | Simples | Não type-safe, lento |
| Command | Undo/redo | Não captura estado completo |
| Clone | Simples | Viola encapsulamento |

### Critérios de Decisão

1. **Encapsulamento**: Estado deve ser encapsulado
2. **Undo/Redo**: Precisa restaurar estados anteriores
3. **Snapshots**: Precisa capturar pontos no tempo

## Implementação

### Exemplo Básico

```java
// Memento
public class EditorMemento {

    private final String content;

    public EditorMemento(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }
}

// Originator
public class TextEditor {

    private String content;

    public TextEditor() {
        this.content = "";
    }

    public void write(String text) {
        content += text;
    }

    public EditorMemento save() {
        return new EditorMemento(content);
    }

    public void restore(EditorMemento memento) {
        this.content = memento.getContent();
    }

    public String getContent() {
        return content;
    }
}

// Caretaker
public class EditorHistory {

    private final Stack<EditorMemento> history = new Stack<>();

    public void save(EditorMemento memento) {
        history.push(memento);
    }

    public EditorMemento undo() {
        if (!history.isEmpty()) {
            return history.pop();
        }
        return null;
    }
}
```

### Exemplo com Spring

```java
// Memento
public class PedidoMemento {

    private final PedidoDTO estado;
    private final LocalDateTime timestamp;

    public PedidoMemento(PedidoDTO estado) {
        this.estado = estado;
        this.timestamp = LocalDateTime.now();
    }

    public PedidoDTO getEstado() {
        return estado;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

// Originator
@Service
public class PedidoService {

    private final PedidoRepository repository;

    public PedidoDTO criar(PedidoDTO pedido) {
        return repository.save(pedido);
    }

    public PedidoMemento criarMemento(Long pedidoId) {
        PedidoDTO pedido = repository.findById(pedidoId)
            .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
        return new PedidoMemento(pedido);
    }

    public void restaurarMemento(Long pedidoId, PedidoMemento memento) {
        PedidoDTO estado = memento.getEstado();
        estado.setId(pedidoId);
        repository.save(estado);
    }
}

// Caretaker
@Service
public class PedidoHistoryService {

    private final Map<Long, List<PedidoMemento>> history = new ConcurrentHashMap<>();
    private final PedidoService pedidoService;

    public void salvarEstado(Long pedidoId) {
        PedidoMemento memento = pedidoService.criarMemento(pedidoId);
        history.computeIfAbsent(pedidoId, k -> new ArrayList<>()).add(memento);
    }

    public PedidoMemento obterUltimoEstado(Long pedidoId) {
        List<PedidoMemento> mementos = history.get(pedidoId);
        if (mementos == null || mementos.isEmpty()) {
            throw new IllegalStateException("Nenhum estado salvo para o pedido");
        }
        return mementos.get(mementos.size() - 1);
    }

    public void restaurarUltimoEstado(Long pedidoId) {
        PedidoMemento memento = obterUltimoEstado(pedidoId);
        pedidoService.restaurarMemento(pedidoId, memento);
    }

    public List<PedidoMemento> obterHistorico(Long pedidoId) {
        return new ArrayList<>(history.getOrDefault(pedidoId, Collections.emptyList()));
    }
}
```

### Exemplo com Serializable

```java
// Memento usando Serializable
public class SerializableMemento implements Serializable {

    private byte[] estado;

    public SerializableMemento(Serializable objeto) {
        this.estado = serializar(objeto);
    }

    private byte[] serializar(Serializable objeto) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(objeto);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao serializar", e);
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Serializable> T restaurar() {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(estado);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return (T) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Erro ao deserializar", e);
        }
    }
}

// Originator
public class Configuracao implements Serializable {

    private Map<String, String> propriedades = new HashMap<>();

    public SerializableMemento criarMemento() {
        return new SerializableMemento(this);
    }

    public void restaurarMemento(SerializableMemento memento) {
        Configuracao config = memento.restaurar();
        this.propriedades = config.propriedades;
    }
}
```

### Exemplo com JSON

```java
// Memento usando JSON
public class JsonMemento {

    private final String json;

    public JsonMemento(Object objeto) {
        this.json = converterParaJson(objeto);
    }

    private String converterParaJson(Object objeto) {
        // Usa Jackson ou Gson
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao converter para JSON", e);
        }
    }

    public <T> T restaurar(Class<T> classe) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(json, classe);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao restaurar do JSON", e);
        }
    }
}

// Originator
public class Formulario {

    private Map<String, Object> dados = new HashMap<>();

    public JsonMemento criarMemento() {
        return new JsonMemento(dados);
    }

    public void restaurarMemento(JsonMemento memento) {
        this.dados = memento.restaurar(Map.class);
    }
}
```

### Anti-Padrões a Evitar

1. **Memento muito grande**: Limite tamanho do estado
2. **Memento sem versão**: Adicione timestamp/versão
3. **Memento que não é imutável**: Mementos devem ser imutáveis
4. **Memento sem limpeza**: Limpe mementos antigos

## Consequências

### Positivas

- ✅ Preserva encapsulamento do originator
- ✅ Simplifica implementação de undo/redo
- ✅ Permite snapshots e checkpoints
- ✅ Estado pode ser persistido

### Negativas

- ❌ Mais classes no projeto
- ❌ Consumo de memória para mementos
- ❌ Complexidade em restaurar referências
- ❌ Dificuldade com objetos complexos

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em undo/redo e snapshots

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Memento

2. **Refactoring Guru - Memento**
   - URL: https://refactoring.guru/design-patterns/memento
   - Exemplos detalhados em Java

3. **Baeldung - Memento Pattern in Java**
   - URL: https://www.baeldung.com/java-memento-pattern
   - Exemplos práticos em Java

4. **Java Serialization**
   - URL: https://docs.oracle.com/javase/8/docs/api/java/io/Serializable.html
   - Serialização nativa em Java

5. **ADR-082: Command**
   - ADR complementar para undo/redo
