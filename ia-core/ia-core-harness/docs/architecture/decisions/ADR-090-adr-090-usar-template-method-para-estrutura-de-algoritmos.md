---
adr: ADR-090
title: adr-090:-usar-template-method-para-estrutura-de-algoritmos
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-090
title: "ADR-090: Usar Template Method para Estrutura de Algoritmos"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-090: Usar Template Method para Estrutura de Algoritmos

## Status

✅ Aceito

## Contexto

O projeto ia-core tem algoritmos com estrutura similar mas implementações diferentes em alguns passos. Duplicar o código ou usar condicionais torna o código difícil de manter e estender.

## Decisão

Usar o padrão **Template Method** quando precisar definir o esqueleto de um algoritmo em uma operação, deferindo alguns passos para subclasses, permitindo que subclasses redefinam certos passos de um algoritmo sem mudar a estrutura do algoritmo.

## Detalhes

### Definição

Template Method define o esqueleto de um algoritmo em uma operação, deferindo alguns passos para subclasses. O padrão permite que subclasses redefinam certos passos de um algoritmo sem mudar a estrutura do algoritmo.

### Quando Usar

- Quando você tem algoritmos com estrutura similar mas implementações diferentes
- Quando você quer evitar duplicação de código em subclasses
- Quando você quer controlar extensão de subclasses
- Quando você tem código com muitos condicionais baseados em tipo

### Estrutura

```
AbstractClass
    + templateMethod()
    # primitiveOperation1()
    # primitiveOperation2()
    # hook()

ConcreteClassA
    # primitiveOperation1()
    # primitiveOperation2()

ConcreteClassB
    # primitiveOperation1()
    # primitiveOperation2()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Template Method | Reutilização de código, controle | Herança rígida |
| Strategy | Algoritmos intercambiáveis | Mais classes |
| Command | Encapsula operações | Não para estrutura |
| Condicionais | Simples | Duplicação de código |

### Critérios de Decisão

1. **Estrutura Comum**: Algoritmos têm estrutura similar
2. **Variação**: Alguns passos variam
3. **Reutilização**: Evitar duplicação de código

## Implementação

### Exemplo Básico

```java
// Abstract Class
public abstract class ProcessadorPedido {

    // Template method
    public final void processar(Pedido pedido) {
        validarPedido(pedido);
        processarPagamento(pedido);
        atualizarEstoque(pedido);
        enviarConfirmacao(pedido);
    }

    // Primitive operations
    protected abstract void validarPedido(Pedido pedido);
    protected abstract void processarPagamento(Pedido pedido);
    protected abstract void atualizarEstoque(Pedido pedido);
    protected abstract void enviarConfirmacao(Pedido pedido);

    // Hook (opcional)
    protected void logProcessamento(Pedido pedido) {
        System.out.println("Processando pedido: " + pedido.getId());
    }
}

// Concrete Classes
public class ProcessadorPedidoPadrao extends ProcessadorPedido {

    @Override
    protected void validarPedido(Pedido pedido) {
        System.out.println("Validando pedido padrão");
    }

    @Override
    protected void processarPagamento(Pedido pedido) {
        System.out.println("Processando pagamento padrão");
    }

    @Override
    protected void atualizarEstoque(Pedido pedido) {
        System.out.println("Atualizando estoque padrão");
    }

    @Override
    protected void enviarConfirmacao(Pedido pedido) {
        System.out.println("Enviando confirmação padrão");
    }
}

public class ProcessadorPedidoExpresso extends ProcessadorPedido {

    @Override
    protected void validarPedido(Pedido pedido) {
        System.out.println("Validando pedido expresso");
    }

    @Override
    protected void processarPagamento(Pedido pedido) {
        System.out.println("Processando pagamento expresso");
    }

    @Override
    protected void atualizarEstoque(Pedido pedido) {
        System.out.println("Atualizando estoque expresso");
    }

    @Override
    protected void enviarConfirmacao(Pedido pedido) {
        System.out.println("Enviando confirmação expresso");
    }

    @Override
    protected void logProcessamento(Pedido pedido) {
        System.out.println("Processamento EXPRESSO do pedido: " + pedido.getId());
    }
}
```

### Exemplo com Spring

```java
// Abstract Class
public abstract class AbstractExportService {

    // Template method
    public final void exportarDados(ExportRequest request) {
        validarRequest(request);
        List<Dados> dados = buscarDados(request);
        byte[] arquivo = processarDados(dados, request);
        salvarArquivo(arquivo, request);
        notificarConclusao(request);
    }

    // Primitive operations
    protected abstract void validarRequest(ExportRequest request);
    protected abstract List<Dados> buscarDados(ExportRequest request);
    protected abstract byte[] processarDados(List<Dados> dados, ExportRequest request);
    protected abstract void salvarArquivo(byte[] arquivo, ExportRequest request);

    // Hook
    protected void notificarConclusao(ExportRequest request) {
        // Implementação padrão vazia
    }
}

// Concrete Classes
@Service
public class CsvExportService extends AbstractExportService {

    @Override
    protected void validarRequest(ExportRequest request) {
        // Validação específica para CSV
    }

    @Override
    protected List<Dados> buscarDados(ExportRequest request) {
        // Busca dados para CSV
        return repository.findAll();
    }

    @Override
    protected byte[] processarDados(List<Dados> dados, ExportRequest request) {
        // Converte para CSV
        return csvConverter.converter(dados);
    }

    @Override
    protected void salvarArquivo(byte[] arquivo, ExportRequest request) {
        // Salva arquivo CSV
        fileService.salvar(request.getNomeArquivo(), arquivo);
    }
}

@Service
public class PdfExportService extends AbstractExportService extends AbstractExportService {

    private final NotificacaoService notificacaoService;

    public PdfExportService(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @Override
    protected void validarRequest(ExportRequest request) {
        // Validação específica para PDF
    }

    @Override
    protected List<Dados> buscarDados(ExportRequest request) {
        // Busca dados para PDF
        return repository.findAll();
    }

    @Override
    protected byte[] processarDados(List<Dados> dados, ExportRequest request) {
        // Converte para PDF
        return pdfConverter.converter(dados);
    }

    @Override
    protected void salvarArquivo(byte[] arquivo, ExportRequest request) {
        // Salva arquivo PDF
        fileService.salvar(request.getNomeArquivo(), arquivo);
    }

    @Override
    protected void notificarConclusao(ExportRequest request) {
        notificacaoService.enviar(request.getEmail(), "Exportação PDF concluída");
    }
}
```

### Exemplo com JPA Repository

```java
// Abstract Class
public abstract class AbstractBaseRepository<T extends BaseEntity> {

    protected abstract JpaRepository<T, Long> getRepository();

    // Template method
    public final T criar(T entity) {
        validarCriacao(entity);
        T saved = getRepository().save(entity);
        posCriacao(saved);
        return saved;
    }

    public final T atualizar(T entity) {
        validarAtualizacao(entity);
        T updated = getRepository().save(entity);
        posAtualizacao(updated);
        return updated;
    }

    public final void deletar(Long id) {
        validarDelecao(id);
        getRepository().deleteById(id);
        posDelecao(id);
    }

    // Hooks
    protected void validarCriacao(T entity) {
        // Validação padrão
    }

    protected void validarAtualizacao(T entity) {
        // Validação padrão
    }

    protected void validarDelecao(Long id) {
        // Validação padrão
    }

    protected void posCriacao(T entity) {
        // Hook pós-criação
    }

    protected void posAtualizacao(T entity) {
        // Hook pós-atualização
    }

    protected void posDelecao(Long id) {
        // Hook pós-deleção
    }
}

// Concrete Class
@Repository
public class PessoaRepository extends AbstractBaseRepository<Pessoa> {

    private final PessoaJpaRepository jpaRepository;

    public PessoaRepository(PessoaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    protected JpaRepository<Pessoa, Long> getRepository() {
        return jpaRepository;
    }

    @Override
    protected void validarCriacao(Pessoa entity) {
        super.validarCriacao(entity);
        // Validação específica de pessoa
    }

    @Override
    protected void posCriacao(Pessoa entity) {
        super.posCriacao(entity);
        // Hook específico pós-criação de pessoa
    }
}
```

### Exemplo com Spring Batch

```java
// Abstract Class
public abstract class AbstractItemProcessor<I, O> implements ItemProcessor<I, O> {

    // Template method
    @Override
    public final O process(I item) throws Exception {
        validarItem(item);
        O processed = processarItem(item);
        validarResultado(processed);
        return processed;
    }

    // Primitive operations
    protected abstract void validarItem(I item);
    protected abstract O processarItem(I item);
    protected abstract void validarResultado(O result);

    // Hook
    protected void logProcessamento(I item, O result) {
        // Log padrão
    }
}

// Concrete Class
@Component
public class PessoaItemProcessor extends AbstractItemProcessor<PessoaDTO, Pessoa> {

    @Override
    protected void validarItem(PessoaDTO item) {
        if (item.getNome() == null || item.getNome().isBlank()) {
            throw new ValidationException("Nome é obrigatório");
        }
    }

    @Override
    protected Pessoa processarItem(PessoaDTO item) {
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(item.getNome());
        pessoa.setEmail(item.getEmail());
        return pessoa;
    }

    @Override
    protected void validarResultado(Pessoa result) {
        // Validação do resultado
    }

    @Override
    protected void logProcessamento(PessoaDTO item, Pessoa result) {
        log.info("Processando pessoa: {}", item.getNome());
    }
}
```

### Anti-Padrões a Evitar

1. **Template method sem estrutura fixa**: O esqueleto deve ser fixo
2. **Template method com muitos hooks**: Limite número de hooks
3. **Template method que viola Liskov**: Subclasses não devem quebrar contrato
4. **Template method sem documentação**: Documente o template e primitivas

## Consequências

### Positivas

- ✅ Reutilização de código
- ✅ Estrutura de algoritmo fixa
- ✅ Controle sobre extensão
- ✅ Elimina duplicação

### Negativas

- ❌ Herança rígida
- ❌ Dificuldade em testar
- ❌ Subclasses podem quebrar contrato
- ❌ Complexidade em hierarquias profundas

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em services e batch processing

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Template Method

2. **Refactoring Guru - Template Method**
   - URL: https://refactoring.guru/design-patterns/template-method
   - Exemplos detalhados em Java

3. **Baeldung - Template Method Pattern in Java**
   - URL: https://www.baeldung.com/java-template-method-pattern
   - Exemplos práticos em Java

4. **Spring Batch**
   - URL: https://docs.spring.io/spring-batch/docs/current/reference/html/
   - Framework para batch processing

5. **ADR-089: Strategy**
   - ADR complementar para algoritmos intercambiáveis
