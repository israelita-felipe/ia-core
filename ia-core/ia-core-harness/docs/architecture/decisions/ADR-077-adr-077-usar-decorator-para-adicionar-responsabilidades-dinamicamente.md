---
adr: ADR-077
title: adr-077:-usar-decorator-para-adicionar-responsabilidades-dinamicamente
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-077
title: "ADR-077: Usar Decorator para Adicionar Responsabilidades Dinamicamente"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-077: Usar Decorator para Adicionar Responsabilidades Dinamicamente

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa adicionar funcionalidades a objetos dinamicamente sem criar subclasses. Herança estática torna o sistema rígido e difícil de manter quando múltiplas combinações de comportamentos são necessárias.

## Decisão

Usar o padrão **Decorator** quando precisar adicionar responsabilidades a objetos individuais dinamicamente e de forma transparente, sem afetar outros objetos da mesma classe.

## Detalhes

### Definição

Decorator anexa responsabilidades adicionais a um objeto dinamicamente. Decorators fornecem uma alternativa flexível à herança para estender funcionalidades.

### Quando Usar

- Quando você precisa adicionar responsabilidades a objetos individuais de forma dinâmica e transparente
- Quando você quer adicionar responsabilidades a objetos que você não pode modificar
- Quando a extensão por herança é impraticável por causa de um grande número de subclasses independentes

### Estrutura

```
Component (interface)
    + operation()

ConcreteComponent
    + operation()

Decorator (abstract)
    - component: Component
    + operation()

ConcreteDecoratorA
    + operation()

ConcreteDecoratorB
    + operation()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Decorator | Flexível, dinâmico, composição | Mais classes |
| Herança | Simples | Rígido, explosão de subclasses |
| Strategy | Algoritmos intercambiáveis | Não adiciona comportamentos |
| Proxy | Controle de acesso | Foco em controle, não extensão |

### Critérios de Decisão

1. **Dinamicidade**: Comportamentos devem ser adicionados em runtime
2. **Transparência**: Cliente não deve saber sobre decoração
3. **Composição**: Múltiplas combinações de comportamentos

## Implementação

### Exemplo Básico

```java
// Component interface
public interface Notificacao {
    void enviar(String mensagem, String destinatario);
}

// Concrete Component
public class EmailNotificacao implements Notificacao {
    @Override
    public void enviar(String mensagem, String destinatario) {
        System.out.println("Enviando email para " + destinatario + ": " + mensagem);
    }
}

// Decorator abstract
public abstract class NotificacaoDecorator implements Notificacao {

    protected Notificacao notificacao;

    public NotificacaoDecorator(Notificacao notificacao) {
        this.notificacao = notificacao;
    }

    @Override
    public void enviar(String mensagem, String destinatario) {
        notificacao.enviar(mensagem, destinatario);
    }
}

// Concrete Decorators
public class CriptografiaDecorator extends NotificacaoDecorator {

    public CriptografiaDecorator(Notificacao notificacao) {
        super(notificacao);
    }

    @Override
    public void enviar(String mensagem, String destinatario) {
        String mensagemCriptografada = criptografar(mensagem);
        super.enviar(mensagemCriptografada, destinatario);
    }

    private String criptografar(String mensagem) {
        return "CRYPT:" + mensagem;
    }
}

public class LogDecorator extends NotificacaoDecorator {

    public LogDecorator(Notificacao notificacao) {
        super(notificacao);
    }

    @Override
    public void enviar(String mensagem, String destinatario) {
        System.out.println("LOG: Enviando notificação para " + destinatario);
        super.enviar(mensagem, destinatario);
        System.out.println("LOG: Notificação enviada");
    }
}

public class PrioridadeDecorator extends NotificacaoDecorator {

    private String prioridade;

    public PrioridadeDecorator(Notificacao notificacao, String prioridade) {
        super(notificacao);
        this.prioridade = prioridade;
    }

    @Override
    public void enviar(String mensagem, String destinatario) {
        String mensagemComPrioridade = "[" + prioridade + "] " + mensagem;
        super.enviar(mensagemComPrioridade, destinatario);
    }
}
```

### Exemplo com Spring

```java
// Component interface
public interface DataSource {
    void escrever(String dados);
    String ler();
}

// Concrete Component
@Component
public class FileDataSource implements DataSource {

    private String arquivo;

    public FileDataSource(String arquivo) {
        this.arquivo = arquivo;
    }

    @Override
    public void escrever(String dados) {
        // Escreve no arquivo
    }

    @Override
    public String ler() {
        // Lê do arquivo
        return "dados";
    }
}

// Decorator abstract
public abstract class DataSourceDecorator implements DataSource {

    protected DataSource dataSource;

    public DataSourceDecorator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void escrever(String dados) {
        dataSource.escrever(dados);
    }

    @Override
    public String ler() {
        return dataSource.ler();
    }
}

// Concrete Decorators
@Component
public class CompressionDecorator extends DataSourceDecorator {

    public CompressionDecorator(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void escrever(String dados) {
        String dadosComprimidos = comprimir(dados);
        super.escrever(dadosComprimidos);
    }

    @Override
    public String ler() {
        String dados = super.ler();
        return descomprimir(dados);
    }

    private String comprimir(String dados) {
        return "COMPRESSED:" + dados;
    }

    private String descomprimir(String dados) {
        return dados.replace "COMPRESSED:", "");
    }
}

@Component
public class EncryptionDecorator extends DataSourceDecorator {

    public EncryptionDecorator(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void escrever(String dados) {
        String dadosCriptografados = criptografar(dados);
        super.escrever(dadosCriptografados);
    }

    @Override
    public String ler() {
        String dados = super.ler();
        return descriptografar(dados);
    }

    private String criptografar(String dados) {
        return "ENCRYPTED:" + dados;
    }

    private String descriptografar(String dados) {
        return dados.replace("ENCRYPTED:", "");
    }
}
```

### Exemplo com Validação em Camadas

```java
// Component interface
public interface Validator<T> {
    ValidationResult validar(T objeto);
}

// Concrete Component
@Component
public class BasicValidator<T> implements Validator<T> {
    @Override
    public ValidationResult validar(T objeto) {
        return ValidationResult.valid();
    }
}

// Decorator abstract
public abstract class ValidatorDecorator<T> implements Validator<T> {

    protected Validator<T> validator;

    public ValidatorDecorator(Validator<T> validator) {
        this.validator = validator;
    }

    @Override
    public ValidationResult validar(T objeto) {
        return validator.validar(objeto);
    }
}

// Concrete Decorators
@Component
public class NotNullValidator<T> extends ValidatorDecorator<T> {

    private final String fieldName;

    public NotNullValidator(Validator<T> validator, String fieldName) {
        super(validator);
        this.fieldName = fieldName;
    }

    @Override
    public ValidationResult validar(T objeto) {
        ValidationResult result = super.validar(objeto);
        // Adiciona validação de not null
        return result;
    }
}

@Component
public class SizeValidator<T> extends ValidatorDecorator<T> {

    private final String fieldName;
    private final int min;
    private final int max;

    public SizeValidator(Validator<T> validator, String fieldName, int min, int max) {
        super(validator);
        this.fieldName = fieldName;
        this.min = min;
        this.max = max;
    }

    @Override
    public ValidationResult validar(T objeto) {
        ValidationResult result = super.validar(objeto);
        // Adiciona validação de tamanho
        return result;
    }
}
```

### Exemplo com Caching

```java
// Component interface
public interface Cache {
    void put(String key, Object value);
    Object get(String key);
}

// Concrete Component
@Component
public class SimpleCache implements Cache {

    private final Map<String, Object> cache = new ConcurrentHashMap<>();

    @Override
    public void put(String key, Object value) {
        cache.put(key, value);
    }

    @Override
    public Object get(String key) {
        return cache.get(key);
    }
}

// Decorator
@Component
public class LoggingCacheDecorator implements Cache {

    private final Cache cache;

    public LoggingCacheDecorator(Cache cache) {
        this.cache = cache;
    }

    @Override
    public void put(String key, Object value) {
        System.out.println("CACHE PUT: " + key);
        cache.put(key, value);
    }

    @Override
    public Object get(String key) {
        System.out.println("CACHE GET: " + key);
        return cache.get(key);
    }
}
```

### Anti-Padrões a Evitar

1. **Decorator para tudo**: Use apenas quando comportamentos são opcionais
2. **Decorator com estado complexo**: Mantenha decorators simples
3. **Decorator sem transparência**: Cliente não deve saber sobre decoração
4. **Decorator muito profundo**: Limite número de decorators

## Consequências

### Positivas

- ✅ Flexibilidade para adicionar comportamentos
- ✅ Evita explosão de subclasses
- ✅ Comportamentos podem ser combinados
- ✅ Transparência para o cliente

### Negativas

- ❌ Mais classes no projeto
- ❌ Complexidade em inicialização
- ❌ Dificuldade em debugar
- ❌ Pode afetar performance

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em validações e cache

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Decorator

2. **Refactoring Guru - Decorator**
   - URL: https://refactoring.guru/design-patterns/decorator
   - Exemplos detalhados em Java

3. **Baeldung - Decorator Pattern in Java**
   - URL: https://www.baeldung.com/java-decorator-pattern
   - Exemplos práticos em Java

4. **Spring AOP**
   - URL: https://docs.spring.io/spring-framework/reference/core/aop.html
   - Implementação de decorators via AOP

5. **ADR-018: Business Rule Chain**
   - ADR complementar para validações em cadeia
