---
adr: ADR-068
title: adr-068:-adotar-princípios-de-clean-code
status: Aceito
deciders: Robert C. Martin (Uncle Bob)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-068
title: "ADR-068: Adotar Princípios de Clean Code"
status: Aceito
deciders: Robert C. Martin (Uncle Bob)
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-068: Adotar Princípios de Clean Code

## Status

✅ Aceito

## Contexto

O projeto ia-core é um framework modular que serve como base para múltiplas aplicações. Para garantir qualidade, manutenibilidade e colaboração eficaz entre desenvolvedores, é necessário adotar princípios de código limpo que promovam legibilidade, simplicidade e organização.

## Decisão

Adotar **Clean Code** como padrão de desenvolvimento, seguindo os princípios de Robert C. Martin (Uncle Bob) e adaptando-os para o contexto Java/Spring do projeto ia-core.

## Detalhes

### Princípios Fundamentais

1. **KISS (Keep It Simple, Stupid)**: Código deve ser simples e direto
2. **DRY (Don't Repeat Yourself)**: Evitar duplicação de código
3. **YAGNI (You Aren't Gonna Need It)**: Não implementar funcionalidades não necessárias
4. **SOLID**: Princípios de design orientado a objetos
5. **Significativo**: Nomes de variáveis, métodos e classes devem expressar intenção

### Regras de Nomenclatura

#### Classes
- **Substantivos** ou **frases nominais**
- **PascalCase** (CamelCase com primeira letra maiúscula)
- **Evitar** palavras genéricas: `Manager`, `Processor`, `Data`, `Info`
- **Exemplos**: `PessoaService`, `PessoaValidator`, `PessoaBusinessRule`

#### Métodos
- **Verbos** ou **frases verbais**
- **camelCase** (primeira letra minúscula)
- **Deve** expressar ação e intenção
- **Exemplos**: `criarPessoa()`, `validarDados()`, `calcularTotal()`

#### Variáveis
- **camelCase**
- **Deve** expressar propósito e conteúdo
- **Evitar** abreviações não óbvias
- **Exemplos**: `pessoaDTO`, `totalItens`, `listaEnderecos`

#### Constantes
- **UPPER_SNAKE_CASE**
- **Deve** ser final e static
- **Exemplos**: `MAX_TENTATIVAS`, `DEFAULT_TIMEOUT`, `STATUS_ATIVO`

### Regras de Métodos

#### Tamanho
- **Máximo**: 20 linhas (ideal: 10-15)
- **Exceção**: Métodos de configuração ou builders podem ter mais

#### Responsabilidade
- **Deve** fazer apenas uma coisa
- **Deve** ter um nível de abstração consistente
- **Deve** ser facilmente testável

#### Parâmetros
- **Ideal**: 0-2 parâmetros
- **Máximo**: 3 parâmetros
- **Acima de 3**: Considerar objeto parâmetro (DTO/Request)

#### Retorno
- **Preferir** retorno explícito sobre void quando há resultado
- **Evitar** múltiplos retornos em um método
- **Usar** Optional para valores que podem ser nulos

### Regras de Classes

#### Tamanho
- **Máximo**: 300 linhas (ideal: 150-200)
- **Exceção**: Classes de configuração ou enums extensos

#### Responsabilidade
- **Deve** ter uma única razão para mudar (SRP)
- **Deve** ser coesa (métodos relacionados)
- **Evitar** classes "God Object"

#### Estrutura
- **Ordem recomendada**:
  1. Constantes estáticas
  2. Campos de instância
  3. Construtores
  4. Métodos públicos
  5. Métodos privados auxiliares

### Regras de Comentários

#### Quando Usar
- **Para explicar PORQUÊ**, não o que
- **Para documentar algoritmos complexos**
- **Para avisar sobre comportamentos não óbvios**
- **Para documentar APIs públicas (Javadoc)**

#### Quando Não Usar
- **Para comentar código óbvio**
- **Para comentar código morto (remover o código)**
- **Para marcar TODO (usar issue tracker)**
- **Para compensar nomes ruins (melhorar os nomes)**

### Regras de Formatação

#### Indentação
- **Tamanho**: 4 espaços (não tabs)
- **Consistência**: Todo o projeto deve usar o mesmo padrão

#### Linhas
- **Comprimento máximo**: 120 caracteres
- **Linhas em branco**: Uma entre métodos, duas entre seções

#### Imports
- **Ordenação**: Java padrão, estáticos separados
- **Sem wildcards**: Evitar `import java.util.*`

### Alternativas Consideradas

| Abordagem | Prós | Contras |
|-----------|------|---------|
| Clean Code | Legível, manutenível, profissional | Curva de aprendizado |
| Código Funcional | Conciso, imutável | Curva de aprendizado em Java |
| Código Procedural | Simples, direto | Difícil de manter em larga escala |

### Critérios de Decisão

1. **Legibilidade**: Código deve ser facilmente lido e entendido
2. **Manutenibilidade**: Código deve ser fácil de modificar
3. **Testabilidade**: Código deve ser fácil de testar
4. **Colaboração**: Código deve facilitar trabalho em equipe

## Implementação

### Exemplos de Código Limpo

#### Bom Exemplo

```java
@Service
public class PessoaService {

    private static final int MAX_TENTATIVAS = 3;
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final PessoaRepository repository;
    private final PessoaValidator validator;
    private final PessoaMapper mapper;

    public PessoaService(PessoaRepository repository,
                         PessoaValidator validator,
                         PessoaMapper mapper) {
        this.repository = repository;
        this.validator = validator;
        this.mapper = mapper;
    }

    public PessoaDTO criar(PessoaDTO dto) {
        validator.validarCriacao(dto);
        Pessoa pessoa = mapper.toEntity(dto);
        pessoa = repository.save(pessoa);
        return mapper.toDTO(pessoa);
    }

    public Optional<PessoaDTO> buscarPorId(Long id) {
        return repository.findById(id)
                         .map(mapper::toDTO);
    }

    public List<PessoaDTO> listarAtivos() {
        return repository.findByStatus(PessoaStatus.ATIVO)
                         .stream()
                         .map(mapper::toDTO)
                         .toList();
    }
}
```

#### Ruim Exemplo

```java
@Service
public class PessoaService {

    @Autowired
    private PessoaRepository rep;

    public PessoaDTO criar(PessoaDTO dto) {
        // Validação
        if (dto.getNome() == null || dto.getNome().isEmpty()) {
            throw new RuntimeException("Nome inválido");
        }

        // Salvar
        Pessoa p = new Pessoa();
        p.setNome(dto.getNome());
        p.setStatus("ATIVO");
        rep.save(p);

        // TODO: Adicionar mais validações
        return dto;
    }
}
```

### Anti-Padrões a Evitar

1. **Nomes Genéricos**: `Manager`, `Processor`, `Data`, `Info`
2. **Métodos Longos**: Mais de 20 linhas com múltiplas responsabilidades
3. **Números Mágicos**: Valores numéricos sem explicação
4. **Código Morto**: Código comentado ou não utilizado
5. **Deep Nesting**: Muitos níveis de indentação (mais de 3)
6. **Flag Arguments**: Booleanos que alteram comportamento
7. **Duplicação**: Código repetido em múltiplos lugares

### Integração com ADRs Existentes

- **ADR-010**: Padrões de Nomenclatura (complementar)
- **ADR-014**: Javadoc Standards (documentação)
- **ADR-011**: Exception Handling Patterns (tratamento de erros)
- **ADR-012**: Testing Patterns (testabilidade)

## Consequências

### Positivas

- ✅ Código mais legível e compreensível
- ✅ Facilidade de manutenção e evolução
- ✅ Melhor colaboração entre desenvolvedores
- ✅ Redução de bugs e erros
- ✅ Testabilidade aprimorada
- ✅ Consistência em todo o projeto

### Negativas

- ❌ Curva de aprendizado inicial
- ❌ Mais tempo para escrever código inicialmente
- ❌ Requer disciplina constante
- ❌ Pode parecer "excessivo" em projetos pequenos

## Status de Implementação

✅ **EM ANDAMENTO**

- Princípios definidos e documentados
- Exemplos de código limpo criados
- Code review guidelines (ADR-035) alinhadas
- Integração com ADRs de nomenclatura e documentação

## Data

2026-09-15

## Revisores

- Architect
- Tech Lead

## Referências

1. **Clean Code by Robert C. Martin**
   - Autor: Robert C. Martin (Uncle Bob)
   - Livro definitivo sobre código limpo

2. **Clean Code: A Handbook of Agile Software Craftsmanship**
   - Autor: Robert C. Martin
   - Capítulos detalhados sobre cada princípio

3. **Clean Coders - Clean Code Videos**
   - URL: https://cleancoders.com/
   - Série de vídeos sobre código limpo

4. **Baeldung - Clean Code in Java**
   - URL: https://www.baeldung.com/clean-code
   - Exemplos práticos em Java

5. **Refactoring Guru - Clean Code Principles**
   - URL: https://refactoring.guru/clean-code
   - Guia visual dos princípios

6. **ADR-010: Padrões de Nomenclatura**
   - ADR complementar sobre convenções de nomes

7. **ADR-014: Javadoc Standards**
   - ADR complementar sobre documentação

8. **ADR-035: Code Review Guidelines**
   - ADR complementar sobre processo de revisão
