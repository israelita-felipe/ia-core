# TC-BR-001 - Interface BusinessRule

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-BR-001 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-BR-001 |
| RN Referência | RN-BR_001 |
| Status | Aprovado |

## Cenário de Teste

Validar que a interface BusinessRule implementa todos os métodos obrigatórios.

## Pré-condições

1. Uma classe implementa BusinessRule<T>
2. Um tradutor (Translator) está disponível

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Implementar uma classe BusinessRule<T> | Classe implementa a interface |
| 2 | Implementar getCode() | Retorna código no formato DOMÍNIO_001 |
| 3 | Implementar getName() | Retorna nome da regra |
| 4 | Implementar getDescription() | Retorna descrição detalhada |
| 5 | Implementar getTranslator() | Retorna tradutor |
| 6 | Implementar validate(T object, ValidationResult result) | Executa validação e acumula erros |
| 7 | Implementar isApplicable(T object) | Retorna true por padrão |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| code | "USR_001" |
| name | "Regra de Validação de Usuário" |
| description | "Valida que o usuário atende aos critérios de negócio" |

## Resultado Esperado

- A interface BusinessRule está implementada corretamente
- Todos os métodos obrigatórios estão presentes
- O código segue o formato DOMÍNIO_001

## Rastreabilidade

- **CDU**: CDU-BR-001
- **RN**: RN-BR_001
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRule.java:37`
- **Nível de confiança**: 🟢 CONFIRMED