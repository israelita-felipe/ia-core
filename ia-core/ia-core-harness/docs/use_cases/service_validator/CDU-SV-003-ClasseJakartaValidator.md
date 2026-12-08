# CDU-SV-003 - Classe JakartaValidator

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-SV-003 |
| Nome | Classe JakartaValidator |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-SV_003 |

## Descrição do Caso de Uso

Implementar o validador Jakarta nativo do Java para validação de objetos com anotações Jakarta Validation (@NotNull, @Size, @Email, etc.). Utiliza padrão Singleton para instanciação única do validador Jakarta.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa validações Jakarta em objetos | Primário |
| JakartaValidator | Validador Jakarta singleton | Primário |
| Validator (Jakarta) | Validador nativo do Jakarta Validation | Secundário |

## Pré-condições

1. Um tradutor (Translator) está disponível (ou null para usar CoreTranslator padrão)
2. O objeto a ser validado possui anotações Jakarta Validation

## Pós-condições

### Sucesso

- O validador Jakarta é inicializado (singleton)
- As violações de validação são convertidas para ValidationError no ValidationResult
- Cada violação gera um erro com propriedade, mensagem traduzida e severidade ERROR

## Fluxo Principal

**Given**: Um objeto com anotações Jakarta Validation

**When**: O método validate(T object, ValidationResult result) é chamado

**Then**:
- O validador Jakarta é obtido (singleton)
- O objeto é validado contra as anotações
- Cada ConstraintViolation é convertido para ValidationError
- O erro inclui propriedade, mensagem traduzida, severidade ERROR
- Erros são acumulados no ValidationResult

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-SV_003 | Classe JakartaValidator |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| INSTANCE | JakartaValidator<?> | Instância singleton |
| validator | Validator | Validador Jakarta nativo |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| get | static <T> JakartaValidator<T> get(Translator translator) |
| getValidator | Validator getValidator() |
| validate | void validate(T object, ValidationResult result) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-SV_003

## Rastreabilidade

- **CDU**: CDU-SV-003
- **RN**: RN-SV_003
- **ADR**: ADR-202-padrao-service-validator.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/validators/JakartaValidator.java:62`