# TC-CTX-001 - Contexto Imutável Após Persistência

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-CTX-001 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-CTX-001 |
| RN Referência | RN-CTX_001 |
| Status | Aprovado |

## Cenário de Teste

Validar que o contexto de execução não pode ser modificado após a persistência da entidade.

## Pré-condições

1. Um ServiceExecutionContext foi criado com um DTO de entrada
2. Um modelo foi convertido a partir do DTO
3. A entidade foi persistida no banco de dados
4. A entidade salva foi retornada pelo repositório
5. O contexto tem model e savedEntity definidos

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar um ServiceExecutionContext com DTO de entrada | Contexto criado com sucesso |
| 2 | Converter o DTO para modelo de entidade | Modelo populado com dados do DTO |
| 3 | Persistir a entidade no repositório | Entidade salva com ID gerado |
| 4 | Definir savedEntity no contexto com a entidade persistida | Contexto tem model e savedEntity |
| 5 | Modificar o modelo após a persistência | Modificação detectada |
| 6 | Executar a validação da regra CTX_001 | Erro de validação adicionado ao ValidationResult |
| 7 | Verificar se o erro menciona "Modelo não pode ser modificado após persistência" | Mensagem de erro correta |
| 8 | Verificar se a severidade do erro é ERROR | Severidade correta |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| toSave | DTO de entrada válido |
| model | Entidade com ID gerado (ex: 12345) |
| savedEntity | Entidade salva com mesmo ID (12345) |
| modifiedModel | Entidade com ID diferente (ex: 67890) |
| expectedError | "Modelo não pode ser modificado após persistência" |
| expectedSeverity | ERROR |

## Resultado Esperado

- A validação detecta a modificação do modelo após a persistência
- Um erro de validação é adicionado ao ValidationResult
- A operação é bloqueada para evitar inconsistência de dados

## Rastreabilidade

- **CDU**: CDU-CTX-001
- **RN**: RN-CTX_001
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/ContextoImutavelAposPersistenciaRule.java:46`
- **Nível de confiança**: 🟢 CONFIRMED