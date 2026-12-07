# CDU-BR-002 - Classe BusinessRuleChain

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-BR-002 |
| Nome | Classe BusinessRuleChain |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-BR_002 |

## Descrição do Caso de Uso

Implementar o padrão Chain of Responsibility para regras de negócio. Permite compor múltiplas BusinessRule em uma cadeia, onde cada regra pode processar o objeto e passar para a próxima, processar e parar, ou encerrar com erro. A cadeia mantém a ordem de inserção e executa sequencialmente.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa cadeias de regras de negócio | Primário |
| BusinessRuleChain | Orquestra a execução sequencial das regras | Primário |
| BusinessRule | Regras individuais na cadeia | Secundário |

## Pré-condições

1. Uma ou mais BusinessRule foram criadas
2. As regras foram adicionadas à cadeia via addRule() ou addRules()

## Pós-condições

### Sucesso

- Todas as regras da cadeia são executadas sequencialmente
- Os erros são acumulados no ValidationResult
- Se uma condição de parada for definida, a execução pode ser interrompida

### Falha

- Uma ValidationException é lançada se houver erros de validação

## Fluxo Principal

**Given**: Uma BusinessRuleChain com regras adicionadas

**When**: O método validate(T object, ValidationResult result) é chamado

**Then**:
- Cada regra é executada sequencialmente
- Se a regra não for aplicável (isApplicable=false), ela é pulada
- Após cada regra, a condição de parada é verificada (se definida)
- Erros são acumulados no ValidationResult
- Se houver erros, uma ValidationException é lançada

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-BR_002 | Classe BusinessRuleChain |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| rules | List<BusinessRule<? super T>> | Lista de regras na cadeia |
| stopCondition | Function<T, Boolean> | Condição opcional de parada |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| addRule | BusinessRuleChain<T> addRule(BusinessRule<? super T> rule) |
| addRules | BusinessRuleChain<T> addRules(BusinessRule<? super T>... rules) |
| stopWhen | BusinessRuleChain<T> stopWhen(Function<T, Boolean> stopCondition) |
| validate | void validate(T object, ValidationResult result) |
| validateAndCollect | ValidationException validateAndCollect(T object) |
| create | static <T> BusinessRuleChain<T> create() |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-BR_002

## Rastreabilidade

- **CDU**: CDU-BR-002
- **RN**: RN-BR_002
- **ADR**: ADR-201-padrao-business-rule-chain.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRuleChain.java:102`