---
name: implementing-business-rule-chain
description: >-
  Implementing reusable and composable business rules using the Business Rule Chain pattern
  to combine multiple validation rules with sequential execution, conditional stopping,
  and error accumulation. Use when validating complex business rules, when rules need to be
  reusable across different services, when accumulating multiple validation errors,
  when needing conditional stopping in validation chains, or when requiring rule traceability
  via unique codes.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - validation
  - business-rules
  - chain-of-responsibility
  - java
  - spring-boot
---

# Implementando Cadeia de Regras de Negócio

Implementando regras de negócio reutilizáveis e composíveis com execução sequencial e acumulação de erros.

## 💡 Quando Usar Esta Skill

- Ao validar regras de negócio complexas
- Quando regras precisam ser reutilizáveis em diferentes serviços
- Ao acumular múltiplos erros de validação
- Ao precisar de parada condicional em cadeias de validação
- Ao exigir rastreabilidade de regras através de códigos únicos

## ⚡ Referência Rápida

**Interface Principal**: `BusinessRule<T>` com métodos:
- `getCode()`: Retorna código único (formato: `DOMAIN_XXX`)
- `getName()`: Retorna nome legível da regra
- `getDescription()`: Retorna descrição detalhada
- `getTranslator()`: Retorna translator para i18n
- `isApplicable(T)`: Retorna quando a regra se aplica
- `validate(T, ValidationResult)`: Executa validação

**Criação de Cadeia**: `BusinessRuleChain.<T>.create().addRule(rule).stopWhen(condition)`

**Execução**: `chain.validate(dto)` lança `ValidationException` se existirem erros

**Formato de Código de Regra**: `DOMAIN_XXX` (ex: `PESSOA_001`, `PESSOA_002`)

## 📝 Exemplos de Código

### Exemplo 1: Criando uma Regra de Negócio

**Antes (Validação inline - ❌)**:
```java
public class PessoaService {
    public PessoaDTO save(PessoaDTO dto) {
        // Inline validation - not reusable
        if (pessoaRepository.existsByEmail(dto.getEmail())) {
            throw new ValidationException("Email já cadastrado");
        }
        if (!isValidCpf(dto.getCpf())) {
            throw new ValidationException("CPF inválido");
        }
        return repository.save(mapper.toEntity(dto));
    }
}
```

**Depois (Regra separada - ✅)**:
```java
@RequiredArgsConstructor
public class EmailUnicoRule implements BusinessRule<PessoaDTO> {
    private final PessoaRepository repository;

    @Override
    public String getCode() {
        return "PESSOA_001";
    }

    @Override
    public String getName() {
        return "Email deve ser único";
    }

    @Override
    public String getDescription() {
        return "Valida se o email informado não está cadastrado em outra pessoa";
    }

    @Override
    public Translator getTranslator() {
        return PessoaTranslator.getInstance();
    }

    @Override
    public boolean isApplicable(PessoaDTO dto) {
        return dto != null && dto.getEmail() != null;
    }

    @Override
    public void validate(PessoaDTO dto, ValidationResult result) {
        if (repository.existsByEmail(dto.getEmail())) {
            result.addError("email", getTranslator().get(PessoaTranslator.ERROR.EMAIL_DUPLICATED));
        }
    }
}
```

### Exemplo 2: Criando Cadeia de Regras

```java
public final class PessoaRuleChain {
    private PessoaRuleChain() {
        // Utility class
    }

    public static BusinessRuleChain<PessoaDTO> createChain(PessoaRepository repository) {
        return BusinessRuleChain.<PessoaDTO>create()
            .addRule(new EmailUnicoRule(repository))
            .addRule(new CpfValidoRule())
            .addRule(new DataNascimentoRule())
            .stopWhen(dto -> dto.getEmail() == null);
    }
}
```

### Exemplo 3: Executando Cadeia no Serviço

```java
@Service
@Slf4j
public class PessoaService extends DefaultSecuredBaseService<Pessoa, PessoaDTO> {
    private final BusinessRuleChain<PessoaDTO> ruleChain;

    public PessoaService(PessoaServiceConfig config) {
        super(config);
        this.ruleChain = PessoaRuleChain.createChain(config.getPessoaRepository());
    }

    @Override
    public PessoaDTO save(PessoaDTO dto) {
        log.debug("Salvando pessoa com email: {}", dto.getEmail());
        
        // Execute rule chain before saving
        ruleChain.validate(dto);
        
        Pessoa entity = getConfig().getMapper().toEntity(dto);
        Pessoa saved = getRepository().save(entity);
        return getConfig().getMapper().toDTO(saved);
    }
}
```

### Exemplo 4: Regra com Condição de Aplicabilidade

```java
public class MaiorIdadeRule implements BusinessRule<PessoaDTO> {
    @Override
    public String getCode() {
        return "PESSOA_002";
    }

    @Override
    public String getName() {
        return "Pessoa deve ser maior de idade";
    }

    @Override
    public boolean isApplicable(PessoaDTO dto) {
        // Only applies if birth date is provided
        return dto != null && dto.getDataNascimento() != null;
    }

    @Override
    public void validate(PessoaDTO dto, ValidationResult result) {
        long idade = ChronoUnit.YEARS.between(dto.getDataNascimento(), LocalDate.now());
        if (idade < 18) {
            result.addError("dataNascimento", 
                getTranslator().get(PessoaTranslator.ERROR.MENOR_IDADE));
        }
    }
}
```

### Exemplo 5: Cadeia com Parada Condicional

```java
BusinessRuleChain<PessoaDTO> chain = BusinessRuleChain.<PessoaDTO>create()
    .addRule(new NomeObrigatorioRule())
    .addRule(new EmailUnicoRule(repository))
    .addRule(new CpfValidoRule())
    // Stop if email is null (doesn't make sense to validate duplicate email)
    .stopWhen(dto -> dto.getEmail() == null);

// Execute - throws ValidationException if errors exist
chain.validate(pessoaDTO);
```

### Exemplo 6: Coletando Erros Sem Exceção

```java
// validateAndCollect returns exception or null
ValidationException ex = ruleChain.validateAndCollect(dto);
if (ex != null) {
    // Log errors without interrupting flow
    log.warn("Erros de validação: {}", ex.getValidationResult().getErrors());
    // Decide what to do...
}
```

## 🔧 Referência de API

**Interface BusinessRule<T>**:
```java
public interface BusinessRule<T> {
    String getCode();
    String getName();
    String getDescription();
    Translator getTranslator();
    boolean isApplicable(T dto);
    void validate(T dto, ValidationResult result);
}
```

**Builder BusinessRuleChain<T>**:
- `create()`: Inicia builder de cadeia
- `addRule(BusinessRule<T>)`: Adiciona regra à cadeia
- `stopWhen(Predicate<T>)`: Adiciona parada condicional
- `validate(T)`: Executa e lança em caso de erro
- `validateAndCollect(T)`: Executa e retorna exceção

**ValidationResult**:
- `addError(field, message)`: Adiciona erro de validação
- `getErrors()`: Obtém todos os erros
- `hasErrors()`: Verifica se existem erros

## 🏗️ Arquitetura

**Estrutura da Regra**:
1. **Código**: Identificador único (DOMAIN_XXX)
2. **Nome**: Descrição legível
3. **Descrição**: Explicação detalhada
4. **Translator**: Para mensagens de erro i18n
5. **Aplicabilidade**: Quando a regra deve ser executada
6. **Validação**: Lógica de validação real

**Fluxo de Execução da Cadeia**:
1. Verifica se a regra é aplicável
2. Se aplicável, executa validação
3. Adiciona erros ao ValidationResult
4. Verifica condição de parada
5. Continua ou para baseado na condição
6. Lança ValidationException se existirem erros

**Padrão de Design**: Chain of Responsibility com parada condicional

## ⚠️ Problemas Comuns

**Problema**: Código de regra não único
**Solução**: Use formato `DOMAIN_XXX` com números incrementais

**Problema**: Sem verificação de aplicabilidade
**Solução**: Sempre implemente `isApplicable()` para evitar validações desnecessárias

**Problema**: Translator ausente
**Solução**: Sempre retorne translator para mensagens de erro i18n

**Problema**: Cadeia muito longa
**Solução**: Divida em múltiplas cadeias ou use parada condicional

**Problema**: Erros não acumulados
**Solução**: Use `validateAndCollect()` para coletar todos os erros antes de lançar

## 📚 References

- [ADR-018: Business Rule Chain](/home/israel/git/ia-core-apps/ia-core/ADR/018-use-business-rule-chain-pattern.md)
- [ADR-003: Translator](/home/israel/git/ia-core-apps/ia-core/ADR/003-use-translator-for-i18n.md)
- [ADR-011: Exception Handling](/home/israel/git/ia-core-apps/ia-core/ADR/011-exception-handling-patterns.md)
- [Chain of Responsibility Pattern](https://refactoring.guru/design-patterns/chain-of-responsibility)
