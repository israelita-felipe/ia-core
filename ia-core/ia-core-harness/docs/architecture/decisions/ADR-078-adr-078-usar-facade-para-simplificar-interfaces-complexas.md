---
adr: ADR-078
title: adr-078:-usar-facade-para-simplificar-interfaces-complexas
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-078
title: "ADR-078: Usar Facade para Simplificar Interfaces Complexas"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-078: Usar Facade para Simplificar Interfaces Complexas

## Status

✅ Aceito

## Contexto

O projeto ia-core possui subsistemas complexos com múltiplas classes e interfaces. Expor essas interfaces diretamente aos clientes causa acoplamento alto e dificulta uso e manutenção.

## Decisão

Usar o padrão **Facade** quando precisar fornecer uma interface simplificada para um subsistema complexo, reduzindo acoplamento e facilitando uso do sistema.

## Detalhes

### Definição

Facade fornece uma interface unificada para um conjunto de interfaces em um subsistema. O padrão define uma interface de nível mais alto que torna o subsistema mais fácil de usar.

### Quando Usar

- Quando você quer fornecer uma interface simples para um subsistema complexo
- Quando há muitas dependências entre clientes e classes de implementação de uma abstração
- Quando você quer dividir um subsistema em camadas

### Estrutura

```
Facade
    + operation()

SubsystemClassA
    + operationA()

SubsystemClassB
    + operationB()

SubsystemClassC
    + operationC()
```

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Facade | Simplifica interface, reduz acoplamento | Pode esconder funcionalidades |
| Adapter | Adapta interfaces incompatíveis | Não simplifica, apenas adapta |
| Mediator | Coordena comunicação | Mais complexo |
| Proxy | Controla de acesso | Foco em controle, não simplificação |

### Critérios de Decisão

1. **Complexidade**: Subsistema é complexo com muitas interfaces
2. **Simplicidade**: Cliente precisa de interface simples
3. **Desacoplamento**: Reduzir dependências entre cliente e subsistema

## Implementação

### Exemplo Básico

```java
// Subsystem classes
public class DatabaseService {
    public void conectar() {
        System.out.println("Conectando ao banco de dados");
    }

    public void desconectar() {
        System.out.println("Desconectando do banco de dados");
    }

    public void executarQuery(String query) {
        System.out.println("Executando query: " + query);
    }
}

public class CacheService {
    public void inicializar() {
        System.out.println("Inicializando cache");
    }

    public void limpar() {
        System.out("Limpando cache");
    }

    public void put(String key, Object value) {
        System.out.println("Cache put: " + key);
    }
}

public class LogService {
    public void iniciar() {
        System.out.println("Iniciando logging");
    }

    public void log(String mensagem) {
        System.out.println("LOG: " + mensagem);
    }

    public void parar() {
        System.out.println("Parando logging");
    }
}

// Facade
public class SistemaFacade {

    private final DatabaseService databaseService;
    private final CacheService cacheService;
    private final LogService logService;

    public SistemaFacade() {
        this.databaseService = new DatabaseService();
        this.cacheService = new CacheService();
        this.logService = new LogService();
    }

    public void inicializarSistema() {
        logService.iniciar();
        cacheService.inicializar();
        databaseService.conectar();
        logService.log("Sistema inicializado");
    }

    public void salvarDados(String query, String key, Object value) {
        databaseService.executarQuery(query);
        cacheService.put(key, value);
        logService.log("Dados salvos");
    }

    public void finalizarSistema() {
        databaseService.desconectar();
        cacheService.limpar();
        logService.parar();
        logService.log("Sistema finalizado");
    }
}
```

### Exemplo com Spring

```java
// Subsystem services
@Service
public class EmailService {
    public void enviarEmail(String destinatario, String assunto, String corpo) {
        // Implementação de envio de email
    }
}

@Service
public class SmsService {
    public void enviarSms(String telefone, String mensagem) {
        // Implementação de envio de SMS
    }
}

@Service
public class PushService {
    public void enviarPush(String dispositivo, String titulo, String corpo) {
        // Implementação de envio de push
    }
}

@Service
public class TemplateService {
    public String gerarTemplate(String tipo, Map<String, Object> dados) {
        // Gera template de mensagem
        return "Mensagem gerada";
    }
}

// Facade
@Service
public class NotificacaoFacade {

    private final EmailService emailService;
    private final SmsService smsService;
    private final PushService pushService;
    private final TemplateService templateService;

    public NotificacaoFacade(EmailService emailService,
                            SmsService smsService,
                            PushService pushService,
                            TemplateService templateService) {
        this.emailService = emailService;
        this.smsService = smsService;
        this.pushService = pushService;
        this.templateService = templateService;
    }

    public void enviarNotificacaoEmail(String destinatario, String tipo, Map<String, Object> dados) {
        String corpo = templateService.gerarTemplate(tipo, dados);
        emailService.enviarEmail(destinatario, tipo, corpo);
    }

    public void enviarNotificacaoSms(String telefone, String tipo, Map<String, Object> dados) {
        String corpo = templateService.gerarTemplate(tipo, dados);
        smsService.enviarSms(telefone, corpo);
    }

    public void enviarNotificacaoPush(String dispositivo, String tipo, Map<String, Object> dados) {
        String corpo = templateService.gerarTemplate(tipo, dados);
        pushService.enviarPush(dispositivo, tipo, corpo);
    }

    public void enviarNotificacaoMultipla(NotificacaoRequest request) {
        // Envia por múltiplos canais
        if (request.isEnviarEmail()) {
            enviarNotificacaoEmail(request.getEmail(), request.getTipo(), request.getDados());
        }
        if (request.isEnviarSms()) {
            enviarNotificacaoSms(request.getTelefone(), request.getTipo(), request.getDados());
        }
        if (request.isEnviarPush()) {
            enviarNotificacaoPush(request.getDispositivo(), request.getTipo(), request.getDados());
        }
    }
}
```

### Exemplo com Integração de APIs

```java
// Subsystem services
@Service
public class CepService {
    public EnderecoDTO buscarEndereco(String cep) {
        // Busca endereço por CEP
        return new EnderecoDTO();
    }
}

@Service
public class PessoaService {
    public PessoaDTO criarPessoa(PessoaDTO pessoa) {
        // Cria pessoa
        return pessoa;
    }
}

@Service
public class EnderecoService {
    public EnderecoDTO criarEndereco(EnderecoDTO endereco) {
        // Cria endereço
        return endereco;
    }
}

// Facade
@Service
public class CadastroFacade {

    private final CepService cepService;
    private final PessoaService pessoaService;
    private final EnderecoService enderecoService;

    public CadastroFacade(CepService cepService,
                         PessoaService pessoaService,
                         EnderecoService enderecoService) {
        this.cepService = cepService;
        this.pessoaService = pessoaService;
        this.enderecoService = enderecoService;
    }

    public PessoaDTO cadastrarPessoaComEndereco(CadastroRequest request) {
        // Busca endereço pelo CEP
        EnderecoDTO enderecoCep = cepService.buscarEndereco(request.getCep());

        // Cria endereço completo
        EnderecoDTO endereco = new EnderecoDTO();
        endereco.setCep(request.getCep());
        endereco.setLogradouro(request.getLogradouro());
        endereco.setNumero(request.getNumero());
        endereco.setComplemento(request.getComplemento());
        endereco.setBairro(enderecoCep.getBairro());
        endereco.setCidade(enderecoCep.getCidade());
        endereco.setEstado(enderecoCep.getEstado());
        endereco = enderecoService.criarEndereco(endereco);

        // Cria pessoa com endereço
        PessoaDTO pessoa = new PessoaDTO();
        pessoa.setNome(request.getNome());
        pessoa.setEmail(request.getEmail());
        pessoa.setTelefone(request.getTelefone());
        pessoa.setEnderecoId(endereco.getId());
        pessoa = pessoaService.criarPessoa(pessoa);

        return pessoa;
    }
}
```

### Exemplo com Operações Complexas

```java
@Service
public class PedidoFacade {

    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;
    private final ClienteService clienteService;
    private final PagamentoService pagamentoService;
    private final PedidoService pedidoService;
    private final NotificacaoService notificacaoService;

    public PedidoDTO processarPedido(PedidoRequest request) {
        // 1. Validar cliente
        ClienteDTO cliente = clienteService.buscarPorId(request.getClienteId());

        // 2. Validar produtos e estoque
        for (ItemPedidoRequest item : request.getItens()) {
            ProdutoDTO produto = produtoService.buscarPorId(item.getProdutoId());
            if (!estoqueService.verificarDisponibilidade(produto.getId(), item.getQuantidade())) {
                throw new EstoqueInsuficienteException(produto.getNome());
            }
        }

        // 3. Calcular total
        BigDecimal total = calcularTotal(request.getItens());

        // 4. Processar pagamento
        PagamentoDTO pagamento = pagamentoService.processar(
            cliente.getId(),
            total,
            request.getMetodoPagamento()
        );

        // 5. Criar pedido
        PedidoDTO pedido = pedidoService.criarPedido(request, pagamento.getId());

        // 6. Atualizar estoque
        for (ItemPedidoRequest item : request.getItens()) {
            estoqueService.baixarEstoque(item.getProdutoId(), item.getQuantidade());
        }

        // 7. Enviar notificação
        notificacaoService.enviarConfirmacaoPedido(cliente.getEmail(), pedido.getId());

        return pedido;
    }

    private BigDecimal calcularTotal(List<ItemPedidoRequest> itens) {
        // Implementação de cálculo
        return BigDecimal.ZERO;
    }
}
```

### Anti-Padrões a Evitar

1. **Facade que faz tudo**: Mantenha facades focados
2. **Facade sem valor**: Se não simplifica, não use
3. **Facade que esconde funcionalidades importantes**: Mantenha acesso quando necessário
4. **Facade com lógica de negócio complexa**: Delegar para services

## Consequências

### Positivas

- ✅ Interface simplificada para subsistemas complexos
- ✅ Redução de acoplamento entre cliente e subsistema
- ✅ Facilita uso e manutenção
- ✅ Pode reduzir dependências externas

### Negativas

- ❌ Pode esconder funcionalidades do subsistema
- ❌ Mais uma camada no sistema
- ❌ Pode tornar o sistema menos flexível
- ❌ Overhead para subsistemas simples

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em serviços complexos

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Facade

2. **Refactoring Guru - Facade**
   - URL: https://refactoring.guru/design-patterns/facade
   - Exemplos detalhados em Java

3. **Baeldung - Facade Pattern in Java**
   - URL: https://www.baeldung.com/java-facade-pattern
   - Exemplos práticos em Java

4. **Spring @Service Layer**
   - URL: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html
   - Implementação de facades via services

5. **ADR-074: Adapter**
   - ADR complementar para integração de interfaces
