# CDU-SV-002 - Interface HasValidation

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-SV-002 |
| Nome | Interface HasValidation |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-SV_002 |

## Descrição do Caso de Uso

Definir a interface que indica que um objeto possui validação, indicado para realizar polimorfismo em classes de serviço. Permite criar validadores Jakarta, obter o tradutor e listar validadores registrados.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa validações em objetos que implementam HasValidation | Primário |
| HasValidation | Interface para objetos com validação | Primário |

## Pré-condições

1. Um tradutor (Translator) está disponível
2. O objeto a ser validado implementa Serializable

## Pós-condições

### Sucesso

- O validador Jakarta é criado e executado
- Os validadores registrados são executados
- Os erros são acumulados no ValidationResult

## Fluxo Principal

**Given**: Uma implementação de HasValidation<T>

**When**: O método validate(T object) é chamado

**Then**:
- O validador Jakarta é criado via createJakartaValidator()
- Se useJakartaValidation() for true, a validação Jakarta é executada
- Os validadores registrados (getValidators) são executados sequencialmente
- Os erros são acumulados e lançados como ServiceException se houver erros

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-SV_002 | Interface HasValidation |

## Estrutura de Dados

| Método | Retorno | Descrição |
|--------|---------|-----------|
| createJakartaValidator | JakartaValidator<T> | Cria validador Jakarta |
| getTranslator | Translator | Retorna o tradutor |
| getValidators | List<IServiceValidator<T>> | Retorna lista de validadores |
| registryValidators | List<ValidatorRegistration> | Registra múltiplos validadores |
| useJakartaValidation | boolean | Indica se usa validação Jakarta (default: true) |
| validate | void validate(T object) | Executa validação completa |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| createJakartaValidator | default JakartaValidator<T> createJakartaValidator() |
| getTranslator | Translator getTranslator() |
| getValidators | List<IServiceValidator<T>> getValidators() |
| registryValidators | default List<IServiceValidator.ValidatorRegistration> registryValidators(List<IServiceValidator<T>> validators) |
| useJakartaValidation | default boolean useJakartaValidation() → true |
| validate | default void validate(T object) throws ServiceException |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-SV_002

## Rastreabilidade

- **CDU**: CDU-SV-002
- **RN**: RN-SV_002
- **ADR**: ADR-202-padrao-service-validator.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/validators/HasValidation.java:61`