# CDU-BR-001 - Interface BusinessRule

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-BR-001 |
| Nome | Interface BusinessRule |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-BR_001 |

## Descrição do Caso de Uso

Definir a interface que representa uma Regra de Negócio do sistema. Cada regra possui código único (formato DOMÍNIO_001), nome, descrição e tradutor para internacionalização. As regras podem ser compostas usando o padrão Chain of Responsibility via BusinessRuleChain.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Desenvolvedor | Implementa regras de negócio específicas | Primário |
| BusinessRuleChain | Orquestra a execução das regras | Secundário |

## Pré-condições

1. Um tradutor (Translator) está disponível
2. O objeto a ser validado implementa Serializable

## Pós-condições

### Sucesso

- A regra de negócio está implementada com código único, nome, descrição e tradutor
- A regra pode ser adicionada a uma BusinessRuleChain

### Falha

- A regra não implementa corretamente a interface
- O código de registro não segue o formato DOMÍNIO_001

## Fluxo Principal

**Given**: Uma classe implementando BusinessRule<T>

**When**: O sistema verifica a conformidade com a interface

**Then**:
- O método getCode() retorna um código único no formato DOMÍNIO_001
- O método getName() retorna o nome da regra
- O método getDescription() retorna a descrição detalhada
- O método getTranslator() retorna o tradutor
- O método validate(T object, ValidationResult result) executa a validação
- O método isApplicable(T object) determina se a regra é aplicável

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-BR_001 | Interface BusinessRule |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| code | String | Código único no formato DOMÍNIO_001 |
| name | String | Nome da regra para exibição |
| description | String | Descrição detalhada da regra |
| translator | Translator | Tradutor para internacionalização |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| getCode | String getCode() |
| getName | String getName() |
| getDescription | String getDescription() |
| getTranslator | Translator getTranslator() |
| isApplicable | default boolean isApplicable(T object) → true |
| validate | void validate(T object, ValidationResult result) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-BR_001

## Rastreabilidade

- **CDU**: CDU-BR-001
- **RN**: RN-BR_001
- **ADR**: ADR-201-padrao-business-rule-chain.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRule.java:37`