---
adr: ADR-067
title: adr-067:-adotar-clean-architecture
status: Aceito
deciders: Robert C. Martin (Uncle Bob)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-067
title: "ADR-067: Adotar Clean Architecture"
status: Aceito
deciders: Robert C. Martin (Uncle Bob)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-067: Adotar Clean Architecture

## Status

✅ Aceito

## Contexto

O projeto ia-core é um framework modular que serve como base para construção de aplicações empresariais. Para garantir manutenibilidade, testabilidade e evolução a longo prazo, é necessário adotar uma arquitetura que promova separação clara de responsabilidades, independência de frameworks e facilidade de testes.

## Decisão

Adotar **Clean Architecture** como princípio arquitetural fundamental para o projeto ia-core, adaptando os conceitos de Uncle Bob para o contexto de módulos Java/Spring.

## Detalhes

### Princípios Fundamentais

1. **Regra de Dependência**: Dependências apontam para dentro. O código interno não sabe nada sobre o código externo.
2. **Separação em Camadas**: Model, Service, REST, View como camadas distintas com direção de dependência clara.
3. **Independência de Frameworks**: O núcleo do negócio não depende de frameworks específicos (Spring, Vaadin, etc.).
4. **Testabilidade**: As regras de negócio podem ser testadas sem UI, banco de dados, servidor web ou qualquer elemento externo.
5. **Independência de Banco de Dados**: O núcleo do negócio não está acoplado a um banco de dados específico.

### Estrutura de Camadas no ia-core

```
┌─────────────────────────────────────────┐
│          View Layer (Vaadin)            │  ← UI, MVVM
├─────────────────────────────────────────┤
│          REST Layer (Spring MVC)        │  ← Endpoints HTTP
├─────────────────────────────────────────┤
│          Service Layer                  │  ← Regras de Negócio
├─────────────────────────────────────────┤
│          Model Layer                    │  ← Entidades, DTOs
└─────────────────────────────────────────┘
```

### Direção de Dependência

- **View** depende de **REST** e **Service**
- **REST** depende de **Service** e **Model**
- **Service** depende de **Model**
- **Model** não depende de nenhuma camada superior

### Alternativas Consideradas

| Arquitetura | Prós | Contras |
|-------------|------|---------|
| Clean Architecture | Separação clara, testável, evolutiva | Curva de aprendizado inicial |
| Layered Architecture Tradicional | Simples, comum | Acoplamento entre camadas |
| Hexagonal Architecture | Ports & Adapters claros | Complexidade adicional |
| Onion Architecture | Similar à Clean Architecture | Terminologia diferente |

### Critérios de Decisão

1. **Manutenibilidade**: Código organizado em camadas com responsabilidades claras
2. **Testabilidade**: Regras de negócio isoladas de infraestrutura
3. **Evolução**: Facilidade de substituir frameworks sem afetar o núcleo
4. **Reutilização**: Módulos podem ser reutilizados em diferentes contextos

## Implementação

### Regras por Camada

#### Model Layer (ia-core-*-model)
- **Responsabilidade**: Entidades de domínio, DTOs, Enums, Interfaces
- **Dependências**: Apenas bibliotecas de domínio (JPA, Jakarta Validation)
- **Proibido**: Dependência de Service, REST, View, Spring MVC
- **Exemplo**: `Pessoa`, `PessoaDTO`, `PessoaStatus`

#### Service Layer (ia-core-*-service)
- **Responsabilidade**: Lógica de negócio, validações, orquestração
- **Dependências**: Model, repositories, eventos externos
- **Proibido**: Dependência de REST, View, componentes UI
- **Exemplo**: `PessoaService`, `PessoaValidator`, `PessoaBusinessRule`

#### REST Layer (ia-core-*-rest)
- **Responsabilidade**: Endpoints HTTP, mapeamento request/response
- **Dependências**: Service, Model (DTOs)
- **Proibido**: Lógica de negócio, acesso direto a banco
- **Exemplo**: `PessoaController`, `PessoaRequestDTO`, `PessoaResponseDTO`

#### View Layer (ia-core-*-view)
- **Responsabilidade**: Interface usuário, componentes UI
- **Dependências**: Service, Model (DTOs), REST
- **Proibido**: Lógica de negócio, acesso direto a banco
- **Exemplo**: `PessoaView`, `PessoaViewModel`, `PessoaForm`

### Exemplo de Implementação

```java
// Model Layer - Entidade (sem dependência de Service/REST/View)
@Entity
@Table(name = "pessoa")
@SuperBuilder
public class Pessoa extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    private PessoaStatus status;

    // Métodos de domínio
    public void ativar() {
        this.status = PessoaStatus.ATIVO;
    }

    public void inativar() {
        this.status = PessoaStatus.INATIVO;
    }
}

// Service Layer - Lógica de negócio (sem dependência de REST/View)
@Service
public class PessoaService {

    private final PessoaRepository repository;
    private final PessoaValidator validator;

    public PessoaDTO criar(PessoaDTO dto) {
        validator.validarCriacao(dto);
        Pessoa pessoa = mapper.toEntity(dto);
        pessoa = repository.save(pessoa);
        return mapper.toDTO(pessoa);
    }
}

// REST Layer - Endpoint (sem lógica de negócio)
@RestController
@RequestMapping("/api/v1/pessoas")
public class PessoaController {

    private final PessoaService service;

    @PostMapping
    public ResponseEntity<PessoaResponseDTO> criar(@RequestBody @Valid PessoaRequestDTO request) {
        PessoaDTO dto = service.criar(mapper.toDTO(request));
        return ResponseEntity.ok(mapper.toResponseDTO(dto));
    }
}

// View Layer - Componente UI (sem lógica de negócio)
@Route("pessoas")
public class PessoaView extends VerticalLayout {

    private final PessoaService service;

    public PessoaView(PessoaService service) {
        this.service = service;
        // Componentes UI apenas
    }
}
```

### Anti-Padrões a Evitar

1. **Lógica de Negócio em Controllers**: Controllers devem apenas orquestrar chamadas ao service
2. **Acesso Direto a Banco em View/REST**: Sempre passar pela camada Service
3. **Dependência Circular**: Camadas superiores nunca devem depender de inferiores
4. **Entidades JPA Expostas**: Sempre usar DTOs nas camadas REST/View
5. **Validações em Múltiplas Camadas**: Centralizar validações no Service com Business Rule Chain

## Consequências

### Positivas

- ✅ Separação clara de responsabilidades entre camadas
- ✅ Testabilidade isolada de cada camada
- ✅ Facilidade de substituir frameworks (ex: Vaadin → Angular)
- ✅ Reutilização de módulos em diferentes contextos
- ✅ Manutenibilidade e evolução a longo prazo
- ✅ Independência de banco de dados e frameworks

### Negativas

- ❌ Curva de aprendizado inicial para equipe
- ❌ Mais classes e arquivos (boilerplate adicional)
- ❌ Overhead de mapeamento entre camadas
- ❌ Complexidade inicial para projetos pequenos

## Status de Implementação

✅ **COMPLETO**

- Estrutura modular implementada (model, service, rest, view)
- Direção de dependência estabelecida
- ADRs complementares criados para padrões específicos
- Exemplos de implementação em todos os módulos

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Clean Architecture by Robert C. Martin**
   - URL: https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html
   - Artigo original definindo os princípios

2. **Clean Architecture: A Craftsman's Guide to Software Structure**
   - Autor: Robert C. Martin (Uncle Bob)
   - Livro completo sobre o tema

3. **Microsoft - Clean Architecture**
   - URL: https://learn.microsoft.com/en-us/dotnet/architecture/modern-web-apps-azure/common-clean-architecture-solution-principles
   - Guia prático de implementação

4. **Baeldung - Guide to Clean Architecture in Java**
   - URL: https://www.baeldung.com/clean-architecture
   - Exemplos práticos em Java

5. **Herberto Graça - Clean Architecture Series**
   - URL: https://herbertograca.com/2017/09/14/series-on-architecture-and-design/
   - Série detalhada sobre arquitetura limpa

6. **ADR-008: Arquitetura MVVM com ViewModel**
   - ADR complementar sobre padrão MVVM na camada View
