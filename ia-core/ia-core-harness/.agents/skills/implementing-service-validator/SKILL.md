---
name: implementing-service-validator
description: >-
  Implementing dynamic and composable validations in services using the Service Validator pattern
  to enable dynamic validator registration, temporary validations with try-with-resources,
  and integration with Jakarta Validation and Business Rules. Use when registering validators
  dynamically in a service, validating DTOs before persistence operations, accumulating errors
  from multiple validation sources, implementing temporary validations with automatic cleanup,
  or integrating Jakarta Validation with custom business rules.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - validation
  - service-validator
  - jakarta-validation
  - java
  - spring-boot
---

# Implementando Service Validator

Implementando validações dinâmicas e composíveis com limpeza automática e acumulação de erros.

## 💡 Quando Usar Esta Skill

- Ao registrar validadores dinamicamente em um serviço
- Ao validar DTOs antes de operações de persistência
- Ao acumular erros de múltiplas fontes de validação
- Ao implementar validações temporárias com limpeza automática
- Ao integrar Jakarta Validation com regras de negócio customizadas

## ⚡ Referência Rápida

**Interface Principal**: `IServiceValidator<D>` com métodos:

- `getHasValidation()`: Retorna conjunto de validadores
- `getTranslator()`: Retorna translator para i18n
- `validate(D, ValidationResult)`: Executa Jakarta + validadores registrados

**Registro Temporário**: `try (var reg = validator.registry(validator)) { ... }`

**Integração**: Combina Jakarta Validation, validadores registrados e BusinessRuleChain

**Acumulação de Erros**: Todos os erros coletados em `ValidationResult`

## 📝 Exemplos de Código

### Exemplo 1: Criando Service Validator

**Antes (Validação manual no serviço - ❌)**:

```java
@Service
public class PessoaService {
    public PessoaDTO save(PessoaDTO dto) {
        // Manual validations mixed with logic
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ValidationException("Nome é obrigatório");
        }
        if (dto.getEmail() != null && repository.existsByEmail(dto.getEmail())) {
            throw new ValidationException("Email já cadastrado");
        }
        if (!CpfValidator.isValid(dto.getCpf())) {
            throw new ValidationException("CPF inválido");
        }
        return mapper.toDTO(repository.save(mapper.toEntity(dto)));
    }
}
```

**Depois (Service Validator - ✅)**:

```java
@RequiredArgsConstructor
public class PessoaServiceValidator implements IServiceValidator<PessoaDTO> {
    private final Set<HasValidation<PessoaDTO>> validators = new HashSet<>();
    private final PessoaTranslator translator;

    @Override
    public Set<HasValidation<PessoaDTO>> getHasValidation() {
        return validators;
    }

    @Override
    public Translator getTranslator() {
        return translator;
    }

    @Override
    public void validate(PessoaDTO dto, ValidationResult result) {
        // Jakarta Validation (if configured)
        validateJakarta(dto, result);

        // Dynamically registered validators
        for (HasValidation<PessoaDTO> validator : validators) {
            validator.validate(dto, result);
        }
    }
}
```

### Exemplo 2: Configurando no ServiceConfig

```java
@Component
public class PessoaServiceConfig extends DefaultSecuredBaseServiceConfig<Pessoa, PessoaDTO> {
    @Getter
    private final PessoaServiceValidator validator;

    public PessoaServiceConfig(
            PlatformTransactionManager transactionManager,
            BaseEntityRepository<Pessoa> repository,
            BaseEntityMapper<Pessoa, PessoaDTO> mapper,
            SearchRequestMapper searchRequestMapper,
            Translator translator,
            CoreSecurityAuthorizationManager authorizationManager,
            
            LogOperationService logOperationService,
            List<IServiceValidator<PessoaDTO>> validators,
            PessoaServiceValidator validator) {
        super(transactionManager, repository, mapper, searchRequestMapper,
              translator, authorizationManager, 
              logOperationService, validators);
        this.validator = validator;
    }
}
```

### Exemplo 3: Usando no Serviço

```java
@Service
@Slf4j
public class PessoaService extends DefaultSecuredBaseService<Pessoa, PessoaDTO> {
    public PessoaService(PessoaServiceConfig config) {
        super(config);
    }

    @Override
    public PessoaDTO save(PessoaDTO dto) {
        log.debug("Salvando pessoa: {}", dto.getNome());
        
        // Execute all configured validations
        ((PessoaServiceConfig) getConfig()).getValidator().validate(dto);
        
        Pessoa entity = getConfig().getMapper().toEntity(dto);
        Pessoa saved = getRepository().save(entity);
        return getConfig().getMapper().toDTO(saved);
    }
}
```

### Exemplo 4: Registrando Validador Temporário

```java
// Specific validator for one operation
HasValidation<PessoaDTO> validadorEspecial = (dto, result) -> {
    if (dto.getTipo() == TipoPessoa.JURIDICA && dto.getCnpj() == null) {
        result.addError("cnpj", "CNPJ é obrigatório para pessoa jurídica");
    }
};

// Temporary registration - automatically removed when exiting block
try (var reg = validator.registry(validadorEspecial)) {
    validator.validate(dto);
    // validadorEspecial is active here
}
// validadorEspecial was automatically removed
```

### Exemplo 5: Validador com HasValidation

```java
public class CpfUnicoValidator implements HasValidation<PessoaDTO> {
    private final PessoaRepository repository;

    public CpfUnicoValidator(PessoaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validate(PessoaDTO dto, ValidationResult result) {
        if (dto.getCpf() != null && repository.existsByCpf(dto.getCpf())) {
            result.addError("cpf", "CPF já cadastrado");
        }
    }
}
```

### Exemplo 6: Registro Permanente de Validador

```java
// In ServiceConfig or validator constructor
public PessoaServiceValidator(PessoaRepository repository) {
    this.validators.add(new CpfUnicoValidator(repository));
    this.validators.add(new EmailFormatValidator());
    this.validators.add(new DataNascimentoValidator());
}
```

### Exemplo 7: Integração com BusinessRuleChain

```java
@Override
public void validate(PessoaDTO dto, ValidationResult result) {
    // Jakarta Validation
    validateJakarta(dto, result);

    // Registered validators
    for (HasValidation<PessoaDTO> validator : validators) {
        validator.validate(dto, result);
    }

    // Business Rule Chain (complex business rules)
    try {
        ruleChain.validate(dto);
    } catch (ValidationException e) {
        result.merge(e.getValidationResult());
    }
}
```

## 🔧 Referência de API

**Interface IServiceValidator<D>**:

```java
public interface IServiceValidator<D> {
    Set<HasValidation<D>> getHasValidation();
    Translator getTranslator();
    void validate(D dto, ValidationResult result);
}
```

**Interface HasValidation<D>**:

```java
@FunctionalInterface
public interface HasValidation<D> {
    void validate(D dto, ValidationResult result);
}
```

**Registry AutoCloseable**:

```java
try (var reg = validator.registry(validator)) {
    // validator is active
}
// validator automatically removed
```

**ValidationResult**:

- `addError(field, message)`: Adiciona erro de validação
- `merge(ValidationResult)`: Mescla outro resultado
- `getErrors()`: Obtém todos os erros
- `hasErrors()`: Verifica se existem erros

## 🏗️ Arquitetura

**Fluxo de Validação**:

1. Jakarta Validation executa primeiro
2. Validadores registrados executam sequencialmente
3. BusinessRuleChain executa (se configurado)
4. Todos os erros acumulados em ValidationResult
5. ValidationException lançada se existirem erros

**Tipos de Validador**:

- **Jakarta Validation**: Anotações padrão (@NotNull, @Size, etc.)
- **Validadores Registrados**: Implementações HasValidation customizadas
- **Regras de Negócio**: BusinessRuleChain para lógica complexa
- **Validadores Temporários**: Auto-fechamento com try-with-resources

**Padrões de Design**:

- Padrão Estratégia: Diferentes estratégias de validação
- Padrão Registro: Registro dinâmico de validadores
- Padrão Chain of Responsibility: Execução sequencial de validação

## ⚠️ Problemas Comuns

**Problema**: Validador não registrado **Solução**: Adicione ao conjunto de validadores no construtor ou ServiceConfig

**Problema**: Validador temporário não removido **Solução**: Use try-with-resources para limpeza automática

**Problema**: Erros não acumulados **Solução**: Use ValidationResult.merge () para múltiplas fontes

**Problema**: Jakarta Validation não executando **Solução**: Garanta que Jakarta Validation está configurado no
validador

**Problema**: Translator ausente **Solução**: Sempre implemente getTranslator () para suporte i18n

## 📚 References

- [ADR-019: Service Validator](/home/israel/git/ia-core-apps/ia-core/ADR/019-use-service-validator-pattern.md)
- [ADR-018: Business Rule Chain](/home/israel/git/ia-core-apps/ia-core/ADR/018-use-business-rule-chain-pattern.md)
- [ADR-003: Translator](/home/israel/git/ia-core-apps/ia-core/ADR/003-use-translator-for-i18n.md)
- [Jakarta Bean Validation](https://jakarta.ee/specifications/bean-validation/3.0/)
