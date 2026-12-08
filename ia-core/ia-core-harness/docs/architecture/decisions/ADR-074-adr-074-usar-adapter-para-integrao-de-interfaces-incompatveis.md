---
adr: ADR-074
title: adr-074:-usar-adapter-para-integração-de-interfaces-incompatíveis
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-074
title: "ADR-074: Usar Adapter para Integração de Interfaces Incompatíveis"
status: Aceito
deciders: Gamma, Helm, Johnson, Vlissides (GoF)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-074: Usar Adapter para Integração de Interfaces Incompatíveis

## Status

✅ Aceito

## Contexto

O projeto ia-core frequentemente precisa integrar componentes de terceiros, APIs externas ou sistemas legados que possuem interfaces incompatíveis com a arquitetura interna. O uso direto dessas interfaces causa acoplamento e dificulta manutenção.

## Decisão

Usar o padrão **Adapter** quando precisar integrar interfaces incompatíveis, permitindo que classes com interfaces incompatíveis trabalhem juntas. O Adapter atua como um intermediário que converte a interface de uma classe em outra interface esperada pelo cliente.

## Detalhes

### Definição

Adapter converte a interface de uma classe em outra interface que os clientes esperam. O padrão permite que classes com interfaces incompatíveis trabalhem juntas, o que de outra forma não seria possível devido à incompatibilidade de interfaces.

### Quando Usar

- Quando você precisa usar uma classe existente cuja interface não é compatível
- Quando você quer criar uma classe reutilizável que coopera com classes não relacionadas
- Quando você precisa usar várias subclasses existentes, mas é impraticável adaptar suas interfaces criando subclasses

### Estrutura

```
Target (interface)
    + request()

Adapter
    - adaptee: Adaptee
    + request()

Adaptee
    + specificRequest()

Client
```

### Tipos de Adapter

1. **Class Adapter**: Usa herança (não possível em Java para múltiplas heranças)
2. **Object Adapter**: Usa composição (recomendado em Java)

### Alternativas Consideradas

| Padrão | Prós | Contras |
|--------|------|---------|
| Adapter | Integração limpa, desacoplamento | Mais classes |
| Facade | Simplifica interface complexa | Não adapta, apenas simplifica |
| Bridge | Separa abstração de implementação | Mais complexo |
| Wrapper direto | Simples | Acoplamento alto |

### Critérios de Decisão

1. **Compatibilidade**: Interfaces são incompatíveis
2. **Reutilização**: Precisa reutilizar código existente
3. **Desacoplamento**: Cliente não deve conhecer implementação

## Implementação

### Exemplo Básico

```java
// Target interface
public interface PagamentoService {
    void processarPagamento(BigDecimal valor, String destinatario);
}

// Adaptee (interface externa)
public class StripePaymentGateway {
    public void makePayment(double amount, String recipient) {
        // Implementação específica do Stripe
    }
}

// Adapter
public class StripeAdapter implements PagamentoService {

    private final StripePaymentGateway gateway;

    public StripeAdapter(StripePaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void processarPagamento(BigDecimal valor, String destinatario) {
        double amount = valor.doubleValue();
        gateway.makePayment(amount, destinatario);
    }
}
```

### Exemplo com Spring

```java
// Target interface
public interface NotificacaoService {
    void enviar(String mensagem, String destinatario);
}

// Adaptee 1: Email externo
public class LegacyEmailService {
    public void sendEmail(String to, String subject, String body) {
        // Implementação legada
    }
}

// Adaptee 2: SMS externo
public class LegacySmsService {
    public void sendSms(String phone, String text) {
        // Implementação legada
    }
}

// Adapter para Email
@Service
public class EmailAdapter implements NotificacaoService {

    private final LegacyEmailService legacyService;

    public EmailAdapter(LegacyEmailService legacyService) {
        this.legacyService = legacyService;
    }

    @Override
    public void enviar(String mensagem, String destinatario) {
        legacyService.sendEmail(destinatario, "Notificação", mensagem);
    }
}

// Adapter para SMS
@Service
public class SmsAdapter implements NotificacaoService {

    private final LegacySmsService legacyService;

    public SmsAdapter(LegacySmsService legacyService) {
        this.legacyService = legacyService;
    }

    @Override
    public void enviar(String mensagem, String destinatario) {
        legacyService.sendSms(destinatario, mensagem);
    }
}
```

### Exemplo com MapStruct

```java
@Mapper(componentModel = "spring")
public interface PessoaExternalAdapter {

    @Mapping(target = "fullName", source = "nome")
    @Mapping(target = "emailAddress", source = "email")
    @Mapping(target = "phoneNumber", source = "telefone")
    ExternalPessoaDTO toExternal(PessoaDTO pessoa);

    @Mapping(target = "nome", source = "fullName")
    @Mapping(target = "email", source = "emailAddress")
    @Mapping(target = "telefone", source = "phoneNumber")
    PessoaDTO fromExternal(ExternalPessoaDTO external);
}
```

### Exemplo com API REST Externa

```java
// Target interface
public interface CepService {
    EnderecoDTO buscarEndereco(String cep);
}

// Adaptee: API externa via Feign
@FeignClient(url = "https://viacep.com.br/ws")
public interface ViaCepClient {

    @GetMapping("/{cep}/json")
    ViaCepResponse buscarCep(@PathVariable("cep") String cep);
}

// Adapter
@Service
public class ViaCepAdapter implements CepService {

    private final ViaCepClient client;

    public ViaCepAdapter(ViaCepClient client) {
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

1. **Adapter para tudo**: Use apenas quando interfaces são incompatíveis
2. **Adapter sem conversão real**: Se não converte, use Facade
3. **Adapter com lógica de negócio**: Deve apenas adaptar interfaces
4. **Adapter complexo demais**: Simplifique ou divida

## Consequências

### Positivas

- ✅ Integração limpa de componentes incompatíveis
- ✅ Desacoplamento entre cliente e implementação
- ✅ Reutilização de código existente
- ✅ Flexibilidade para trocar implementações

### Negativas

- ❌ Mais classes no projeto overhead
- ❌ Complexidade adicional
- ❌ Pode esconder problemas de design

## Status de Implementação

✅ **PARCIAL**

- Padrão documentado e definido
- Exemplos de implementação criados
- Integração com Spring documentada
- Aplicação em integrações de APIs externas

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Design Patterns: Elements of Reusable Object-Oriented Software**
   - Autores: Gamma, Helm, Johnson, Vlissides (GoF)
   - Capítulo sobre Adapter

2. **Refactoring Guru - Adapter**
   - URL: https://refactoring.guru/design-patterns/adapter
   - Exemplos detalhados em Java

3. **Baeldung - Adapter Pattern in Java**
   - URL: https://www.baeldung.com/java-adapter-pattern
   - Exemplos práticos em Java

4. **Spring Integration**
   - URL: https://spring.io/projects/spring-integration
   - Framework para integração de sistemas

5. **ADR-001: MapStruct**
   - ADR complementar para mapeamento de DTOs
