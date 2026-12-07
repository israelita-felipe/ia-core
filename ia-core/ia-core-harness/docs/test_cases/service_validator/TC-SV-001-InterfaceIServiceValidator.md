# TC-SV-001 - Interface IServiceValidator

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-SV-001 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-SV-001 |
| RN Referência | RN-SV_001 |
| Status | Aprovado |

## Cenário de Teste

Validar que a interface IServiceValidator gerencia validadores dinâmicos e executa validações compostas.

## Pré-condições

1. Uma implementação de IServiceValidator<D> existe
2. Um tradutor (Translator) está disponível

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Implementar IServiceValidator<D> | Interface implementada |
| 2 | Registrar um validador via registry() | Validador adicionado ao conjunto |
| 3 | Executar validate(D object, ValidationResult result) | Validações executadas e erros acumulados |
| 4 | Verificar getTranslator() | Retorna o tradutor configurado |
| 5 | Usar try-with-resources com ValidatorRegistration | Validador removido automaticamente após uso |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| translator | Instância de Translator |
| hasValidator | Instância de HasValidation<D> |

## Resultado Esperado

- Os validadores são registrados e removidos dinamicamente
- As validações são executadas e erros acumulados
- O try-with-resources remove o validador automaticamente

## Rastreabilidade

- **CDU**: CDU-SV-001
- **RN**: RN-SV_001
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/validators/IServiceValidator.java:44`
- **Nível de confiança**: 🟢 CONFIRMED