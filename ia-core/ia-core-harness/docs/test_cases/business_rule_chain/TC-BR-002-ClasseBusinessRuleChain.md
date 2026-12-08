# TC-BR-002 - Classe BusinessRuleChain

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-BR-002 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-BR-002 |
| RN Referência | RN-BR_002 |
| Status | Aprovado |

## Cenário de Teste

Validar que a cadeia de regras de negócio executa regras sequencialmente e acumula erros.

## Pré-condições

1. Uma BusinessRuleChain foi criada
2. Uma ou mais BusinessRule foram adicionadas à cadeia

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar uma BusinessRuleChain<T> | Cadeia vazia criada |
| 2 | Adicionar regras via addRule() | Regras adicionadas à cadeia |
| 3 | Executar validate(T object, ValidationResult result) | Regras executadas sequencialmente |
| 4 | Verificar se isApplicable() é chamado para cada regra | Regras não aplicáveis são puladas |
| 5 | Verificar se stopWhen() interrompe a execução | Execução parada quando condição atendida |
| 6 | Verificar se erros são acumulados no ValidationResult | Erros de múltiplas regras acumulados |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| rules | Lista de 3 BusinessRule |
| stopCondition | Função que retorna true após a primeira regra |
| expectedRuleCount | 3 |

## Resultado Esperado

- As regras são executadas sequencialmente
- Os erros são acumulados no ValidationResult
- A condição de parada interrompe a execução quando definida

## Rastreabilidade

- **CDU**: CDU-BR-002
- **RN**: RN-BR_002
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRuleChain.java:102`
- **Nível de confiança**: 🟢 CONFIRMED