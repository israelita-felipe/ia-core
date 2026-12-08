---
adr: ADR-080
title: adr-080:-usar-proxy-para-controle-de-acesso-e-lazy-loading
status: Aceito
deciders: private Set<String> usuariosAutorizados;
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-080
title: "ADR-080: Usar Proxy para Controle de Acesso e Lazy Loading"
status: Aceito
deciders: private Set<String> usuariosAutorizados;
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-080: Usar Proxy para Controle de Acesso e Lazy Loading

## Status

✅ Aceito

## Contexto

O projeto ia-core precisa controlar acesso a objetos, adicionar comportamentos como logging, caching, e lazy loading, e gerenciar recursos caros. Implementar essas funcionalidades diretamente nas classes causa acoplamento e violação de princípios de design.

## Decisão

Usar o padrão **Proxy** quando precisar controlar acesso a objetos, adicionar comportamentos intermediários, ou gerenciar recursos caros, permitindo que um proxy represente um objeto real e controle seu acesso.

## Detalhes

### Definição

Proxy fornece um substituto ou representante para controlar o acesso a outro objeto. O padrão permite adicionar uma camada de indireção para controlar acesso, gerenciar recursos ou adicionar comportamentos.

### Quando Usar

- Quando você precisa de um substituto ou representante para controlar acesso a um objeto
- Quando você quer adicionar comportamentos como logging, caching ou lazy loading
- Quando você precisa gerenciar recursos caros ou remotos
- Quando você precisa controlar acesso baseado em permissões

### Tipos de Proxy

1. **Remote Proxy**: Representa um objeto remoto
2. **Virtual Proxy**: Cria objetos sob demanda (lazy loading)
3. **Protection Proxy**: Controla acesso baseado em permissões
4. **Smart Reference**: Adiciona comportamentos como counting, logging, caching

### Estrutura

```
Subject (interface)
    + request()

RealSubject
    + request()

Proxy
    - realSubject: RealSubject
    + request()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Proxy | Controle de acesso, flexível | Indireção adicional |
| Decorator | Adiciona comportamentos | Não controla acesso |
| Adapter | Adapta interfaces | Não controla acesso |
| Facade | Simplifica interfaces | Não controla acesso |

### Critérios de Decisão

1. **Controle**: Precisa controlar acesso ao objeto
2. **Comportamento**: Precisa adicionar comportamentos intermediários
3. **Recursos**: Precisa gerenciar recursos caros

## Implementação

### Exemplo Básico - Virtual Proxy (Lazy Loading)

```java
// Subject interface
public interface Imagem {
    void exibir();
}

// Real Subject
public class ImagemReal implements Imagem {

    private String nomeArquivo;

    public ImagemReal(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
        carregarDoDisco();
    }

    private void carregarDoDisco() {
        System.out.println("Carregando " + nomeArquivo + " do disco...");
    }

    @Override
    public void exibir() {
        System.out.println("Exibindo " + nomeArquivo);
    }
}

// Proxy
public class ImagemProxy implements Imagem {

    private ImagemReal imagemReal;
    private String nomeArquivo;

    public ImagemProxy(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    @Override
    public void exibir() {
        if (imagemReal == null) {
            imagemReal = new ImagemReal(nomeArquivo);
        }
        imagemReal.exibir();
    }
}
```

### Exemplo com Spring - Caching Proxy

```java
// Subject interface
public interface ProdutoService {
    ProdutoDTO buscarPorId(Long id);
}

// Real Subject
@Service
public class ProdutoServiceImpl implements ProdutoService {

    private final ProdutoRepository repository;

    @Override
    public ProdutoDTO buscarPorId(Long id) {
        // Busca do banco de dados
        return repository.findById(id)
            .map(this::converter)
            .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
    }

    private ProdutoDTO converter(Produto produto) {
        // Conversão
        return new ProdutoDTO();
    }
}

// Proxy com Caching
@Service
public class ProdutoServiceProxy implements ProdutoService {

    private final ProdutoService produtoService;
    private final Map<Long, ProdutoDTO> cache = new ConcurrentHashMap<>();

    public ProdutoServiceProxy(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @Override
    public ProdutoDTO buscarPorId(Long id) {
        return cache.computeIfAbsent(id, produtoService::buscarPorId);
    }

    public void limparCache() {
        cache.clear();
    }
}
```

### Exemplo com Spring AOP - Logging Proxy

```java
// Subject interface
public interface UsuarioService {
    UsuarioDTO criar(UsuarioDTO dto);
    UsuarioDTO buscarPorId(Long id);
}

// Real Subject
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;

    @Override
    public UsuarioDTO criar(UsuarioDTO dto) {
        // Implementação
        return new UsuarioDTO();
    }

    @Override
    public UsuarioDTO buscarPorId(Long id) {
        // Implementação
        return new UsuarioDTO();
    }
}

// Aspect (Proxy via AOP)
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.ia.core.service.UsuarioService.*(..))")
    public Object logMethodCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        logger.info("Chamando método: {} com argumentos: {}", methodName, Arrays.toString(args));

        try {
            Object result = joinPoint.proceed();
            logger.info("Método {} retornou: {}", methodName, result);
            return result;
        } catch (Exception e) {
            logger.error("Erro no método {}: {}", methodName, e.getMessage());
            throw e;
        }
    }
}
```

### Exemplo - Protection Proxy (Controle de Acesso)

```java
// Subject interface
public interface Documento {
    void visualizar(Usuario usuario);
    void editar(Usuario usuario);
}

// Real Subject
public class DocumentoReal implements Documento {

    private String conteudo;
    private String proprietario;

    public DocumentoReal(String conteudo, String proprietario) {
        this.conteudo = conteudo;
        this.proprietario = proprietario;
    }

    @Override
    public void visualizar(Usuario usuario) {
        System.out.println(usuario.getNome() + " está visualizando: " + conteudo);
    }

    @Override
    public void editar(Usuario usuario) {
        System.out.println(usuario.getNome() + " está editando: " + conteudo);
    }
}

// Protection Proxy
public class DocumentoProxy implements Documento {

    private DocumentoReal documentoReal;
    private String proprietario;
    private Set<String> usuariosAutorizados;

    public DocumentoProxy(String conteudo, String proprietario, Set<String> usuariosAutorizados) {
        this.documentoReal = new DocumentoReal(conteudo, proprietario);
        this.proprietario = proprietario;
        this.usuariosAutorizados = usuariosAutorizados;
    }

    @Override
    public void visualizar(Usuario usuario) {
        if (temPermissao(usuario)) {
            documentoReal.visualizar(usuario);
        } else {
            throw new AcessoNegadoException("Usuário não tem permissão para visualizar");
        }
    }

    @Override
    public void editar(Usuario usuario) {
        if (usuario.getNome().equals(proprietario)) {
            documentoReal.editar(usuario);
        } else {
            throw new AcessoNegadoException("Apenas o proprietário pode editar");
        }
    }

    private boolean temPermissao(Usuario usuario) {
        return usuariosAutorizados.contains(usuario.getNome());
    }
}
```

### Exemplo com Spring Security

```java
// Subject interface
public interface ContaService {
    void transferir(Long contaOrigem, Long contaDestino, BigDecimal valor);
    BigDecimal consultarSaldo(Long contaId);
}

// Real Subject
@Service
public class ContaServiceImpl implements ContaService {

    @Override
    @PreAuthorize("hasRole('USER')")
    public void transferir(Long contaOrigem, Long contaDestino, BigDecimal valor) {
        // Implementação
    }

    @Override
    @PreAuthorize("hasRole('USER') and @contaSecurity.isOwner(#contaId, authentication)")
    public BigDecimal consultarSaldo(Long contaId) {
        // Implementação
        return BigDecimal.ZERO;
    }
}
```

### Exemplo com Remote Proxy (Feign)

```java
// Subject interface
public interface CepService {
    EnderecoDTO buscarEndereco(String cep);
}

// Remote Proxy (Feign Client)
@FeignClient(url = "https://viacep.com.br/ws")
public interface ViaCepClient {

    @GetMapping("/{cep}/json")
    ViaCepResponse buscarCep(@PathVariable("cep") String cep);
}

// Adapter que atua como Proxy
@Service
public class CepServiceProxy implements CepService {

    private final ViaCepClient client;

    public CepServiceProxy(ViaCepClient client) {
        this.client = client;
    }

    @Override
    public EnderecoDTO buscarEndereco(String cep) {
        ViaCepResponse response = client.buscarCep(cep);
        return converter(response);
    }

    private EnderecoDTO converter(ViaCepResponse response) {
        return EnderecoDTO.builder()
            .logradouro(response.getLogradouro())
            .bairro(response.getBairro())
            .cidade(response.getLocalidade())
            .estado(response.getUf())
            .cep(response.getCep())
            .build();
    }
}
```

### Anti-Padrões a Evitar

1. **Proxy sem propósito**: Use apenas quando necessário
2. **Proxy complexo demais**: Mantenha proxies simples
3. **Proxy que esconde funcionalidades**: Mantenha transparência
4. **Proxy sem logging**: Difícil debugar sem logs

## Consequências

### Positivas

- ✅ Controle de acesso a objetos
- ✅ Lazy loading de recursos caros
- ✅ Adição de comportamentos (logging, caching)
- ✅ Transparência para o cliente

### Negativas

- ❌ Indireção adicional
- ❌ Complexidade no sistema
- ❌ Dificuldade em debugar
- ❌ Overhead de performance

## Status de Implementação

✅ **COMPLETO**

- Padrão amplamente adotado no projeto
- Spring AOP usado para proxies
- Spring Security para controle de acesso
- Feign para remote proxies
- Lazy loading em entidades JPA

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Proxy

2. **Refactoring Guru - Proxy**
   - URL: https://refactoring.guru/design-patterns/proxy
   - Exemplos detalhados em Java

3. **Baeldung - Proxy Pattern in Java**
   - URL: https://www.baeldung.com/java-proxy-pattern
   - Exemplos práticos em Java

4. **Spring AOP**
   - URL: https://docs.spring.io/spring-framework/reference/core/aop.html
   - Implementação de proxies via AOP

5. **Spring Security**
   - URL: https://docs.spring.io/spring-security/reference/
   - Controle de acesso via proxies

6. **ADR-028: JWT para Autenticação**
   - ADR complementar sobre segurança
