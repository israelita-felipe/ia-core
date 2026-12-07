# CDU-SV-004 - Classe ServiceValidator

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-SV-004 |
| Nome | Classe ServiceValidator |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-SV_004 |

## Descrição do Caso de Uso

Implementar a classe abstrata que representa o validador de serviço. Responsável por gerenciar as funcionalidades relacionadas a ServiceValidator, incluindo gerenciamento de BusinessRuleChain e validadores HasValidation.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa validações com BusinessRuleChain e HasValidation | Primário |
| ServiceValidator | Classe abstrata de validador de serviço | Primário |
| BusinessRuleChain | Cadeia de regras de negócio | Secundário |

## Pré-condições

1. Um tradutor (Translator) não nulo está disponível
2. Uma lista opcional de BusinessRule pode ser fornecida

## Pós-condições

### Sucesso

- O validador de serviço está inicializado com tradutor e regras de negócio
- As validações são executadas via BusinessRuleChain se houver regras
- Os erros são acumulados no ValidationResult sem lançar exceção

## Fluxo Principal

**Given**: Uma implementação de ServiceValidator<T> com tradutor e regras de negócio

**When**: O método validate(T object, ValidationResult result) é chamado

**Then**:
- Se houver regras de negócio, uma BusinessRuleChain é criada e executada
- Os erros são acumulados no ValidationResult
- O chamador deve verificar result.hasErrors() se necessário
- Nenhuma ValidationException é lançada diretamente (acumulação de erros)

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-SV_004 | Classe ServiceValidator |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| hasValidation | Set<HasValidation<T>> | Conjunto de serviços com validação |
| translator | Translator | Tradutor da aplicação |
| businessRules | List<BusinessRule<T>> | Lista de regras de negócio |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| registry | ValidatorRegistration registry(HasValidation<T> hasValidator) |
| validate | void validate(T object, ValidationResult result) |
| addRule | protected ServiceValidator<T> addRule(BusinessRule<T> rule) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-SV_004

## Rastreabilidade

- **CDU**: CDU-SV-004
- **RN**: RN-SV_004
- **ADR**: ADR-202-padrao-service-validator.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/validators/ServiceValidator.java:76`