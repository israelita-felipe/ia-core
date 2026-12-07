---
adr: ADR-073
title: adr-073:-usar-singleton-com-cuidado-e-preferir-spring-beans
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-073
title: "ADR-073: Usar Singleton com Cuidado e Preferir Spring Beans"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-073: Usar Singleton com Cuidado e Preferir Spring Beans

## Status

✅ Aceito

## Contexto

O projeto ia-core ocasionalmente precisa de instâncias únicas de certas classes. No entanto, o padrão Singleton tradicional tem problemas conhecidos com testabilidade, thread-safety e acoplamento. Com Spring Framework, a injeção de dependências fornece uma alternativa superior.

## Decisão

Usar **Singleton** apenas quando estritamente necessário, preferindo **Spring Beans com escopo singleton** gerenciados pelo container Spring. Evitar implementações manuais de Singleton sempre que possível.

## Detalhes

### Definição

Singleton garante que uma classe tenha apenas uma instância e fornece um ponto global de acesso a ela. No contexto Spring, beans com escopo singleton são gerenciados pelo container.

### Quando Usar Singleton Manual

- Quando você precisa de uma instância única fora do container Spring
- Quando a classe não pode ser gerenciada pelo Spring
- Quando você precisa de inicialização preguiçosa (lazy) controlada
- Quando você precisa de controle explícito sobre o ciclo de vida

### Quando NÃO Usar Singleton

- Quando testabilidade é importante (Singletons são difíceis de testar)
- Quando você precisa de múltiplas instâncias com configurações diferentes
- Quando a classe tem estado mutável compartilhado
- Quando você pode usar Spring beans

### Estrutura Tradicional

```java
public class Singleton {
    private static volatile Singleton instance;
    private Singleton() {}

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}
```

### Alternativas Consideradas

| Abordagem | Prós | Contras |
|-----------|------|---------|
| Spring Singleton | Gerenciado, testável, thread-safe | Requer Spring |
| Enum Singleton | Thread-safe, simples | Não pode estender classe |
| Double-Checked Locking | Lazy initialization | Complexo, erro-prone |
| Eager Initialization | Simples, thread-safe | Sempre criado |

### Critérios de Decisão

1. **Testabilidade**: Deve ser fácil de mockar e testar
2. **Thread-safety**: Deve ser thread-safe por padrão
3. **Gerenciamento**: Deve ser gerenciado pelo Spring quando possível
4. **Estado**: Deve evitar estado mutável compartilhado

## Implementação

### Abordagem Recomendada: Spring Bean

```java
@Service
public class ConfiguracaoService {

    private final ConfiguracaoRepository repository;

    @Autowired
    public ConfiguracaoService(ConfiguracaoRepository repository) {
        this.repository = repository;
    }

    public String obterConfiguracao(String chave) {
        return repository.findByChave(chave)
            .map(Configuracao::getValor)
            .orElse(null);
    }
}
```

### Enum Singleton (quando necessário)

```java
public enum DatabaseConnectionPool {
    INSTANCE;

    private final DataSource dataSource;

    DatabaseConnectionPool() {
        this.dataSource = criarDataSource();
    }

    private DataSource criarDataSource() {
        // Configuração do data source
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost/db");
        config.setUsername("user");
        config.setPassword("password");
        return new HikariDataSource(config);
    }

    public DataSource getDataSource() {
        return dataSource;
    }
}
```

### Double-Checked Locking (quando necessário)

```java
public class CacheManager {

    private static volatile CacheManager instance;
    private final Map<String, Object> cache = new ConcurrentHashMap<>();

    private CacheManager() {
        // Inicialização
    }

    public static CacheManager getInstance() {
        if (instance == null) {
            synchronized (CacheManager.class) {
                if (instance == null) {
                    instance = new CacheManager();
                }
            }
        }
        return instance;
    }

    public void put(String key, Object value) {
        cache.put(key, value);
    }

    public Object get(String key) {
        return cache.get(key);
    }
}
```

### Singleton com Spring @Scope

```java
@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
public class ApplicationCache {

    private final Map<String, Object> cache = new ConcurrentHashMap<>();

    public void put(String key, Object value) {
        cache.put(key, value);
    }

    public Object get(String key) {
        return cache.get(key);
    }
}
```

### Singleton com Inicialização Preguiçosa

```java
@Component
@Lazy
public class LazySingletonService {

    private final ExpensiveResource resource;

    public LazySingletonService() {
        this.resource = new ExpensiveResource(); // Criado apenas quando usado
    }

    public ExpensiveResource getResource() {
        return resource;
    }
}
```

### Anti-Padrões a Evitar

1. **Singleton com estado mutável**: Evita compartilhar estado mutável
2. **Singleton sem thread-safety**: Use volatile ou sincronização
3. **Singleton para tudo**: Prefira Spring beans
4. **Singleton que depende de outros Singletons**: Cria acoplamento
5. **Singleton em bibliotecas**: Dificulta testes de consumidores

## Consequências

### Positivas

- ✅ Spring beans são gerenciados e testáveis
- ✅ Thread-safety garantido pelo container
- ✅ Fácil de mockar em testes
- ✅ Ciclo de vida controlado pelo Spring

### Negativas

- ❌ Singletons manuais são difíceis de testar
- ❌ Estado global compartilhado pode causar bugs
- ❌ Dificulta paralelização de testes
- ❌ Acoplamento oculto entre componentes

## Status de Implementação

✅ **COMPLETO**

- Spring beans com escopo singleton são o padrão
- Singleton manual evitado em favor de Spring
- Documentação de quando usar Singleton manual
- Exemplos de implementações seguras

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Singleton

2. **Effective Java (3rd Edition) - Item 3**
   - Autor: Joshua Bloch
   - "Enforce the singleton property with a private constructor or an enum type"

3. **Refactoring Guru - Singleton**
   - URL: https://refactoring.guru/design-patterns/singleton
   - Exemplos detalhados em Java

4. **Spring Bean Scopes**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html
   - Documentação de escopos do Spring

5. **Baeldung - Singleton Pattern in Java**
   - URL: https://www.baeldung.com/java-singleton
   - Exemplos práticos em Java

6. **ADR-004: Usar ServiceConfig para DI**
   - ADR complementar sobre injeção de dependências
