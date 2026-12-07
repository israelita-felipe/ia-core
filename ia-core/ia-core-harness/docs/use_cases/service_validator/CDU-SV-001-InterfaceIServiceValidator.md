# CDU-SV-001 - Interface IServiceValidator

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-SV-001 |
| Nome | Interface IServiceValidator |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-SV_001 |

## Descrição do Caso de Uso

Definir a interface que representa um validador de serviço. Responsável por gerenciar validadores dinâmicos, suporte a validações compostas e contextuais, acumulação de erros de múltiplas fontes e integração com Jakarta Validation e Business Rule Chain.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa validações de objetos de negócio | Primário |
| IServiceValidator | Define o contrato de validação | Primário |
| HasValidation | Indica que um objeto possui validação | Secundário |

## Pré-condições

1. Um tradutor (Translator) está disponível
2. O objeto a ser validado implementa Serializable

## Pós-condições

### Sucesso

- O validador está registrado e disponível para validação
- As validações são executadas e erros acumulados no ValidationResult

### Falha

- Uma ValidationException é lançada se houver erros de validação

## Fluxo Principal

**Given**: Uma implementação de IServiceValidator<D>

**When**: O método validate(D object, ValidationResult result) é chamado

**Then**:
- O tradutor é obtido para internacionalização de mensagens
- Os validadores registrados (HasValidation) são executados
- Os erros são acumulados no ValidationResult
- Se houver erros, uma ValidationException é lançada

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-SV_001 | Interface IServiceValidator |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| hasValidation | Set<HasValidation<D>> | Conjunto de validadores registrados |
| translator | Translator | Tradutor para internacionalização |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| getHasValidation | Set<HasValidation<D>> getHasValidation() |
| getTranslator | Translator getTranslator() |
| registry | ValidatorRegistration registry(HasValidation<D> hasValidator) |
| validate | default void validate(D object) throws ValidationException |
| validate | void validate(D object, ValidationResult result) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-SV_001

## Rastreabilidade

- **CDU**: CDU-SV-001
- **RN**: RN-SV_001
- **ADR**: ADR-202-padrao-service-validator.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/validators/IServiceValidator.java:44`