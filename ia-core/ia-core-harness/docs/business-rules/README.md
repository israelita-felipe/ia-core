# Regras de Negócio (Business Rules)

Este diretório contém as regras de negócio extraídas do código existente do ia-core, seguindo o padrão AIUP (AI Unified Process).

## Estrutura

Cada regra de negócio tem seu próprio diretório com um arquivo README.md documentando a regra.

## Regras Extraídas

| ID | Nome | Código | Severidade | Referência CDU |
|----|------|--------|------------|----------------|
| CTX_001 | Contexto Imutável Após Persistência | CTX_001 | ERRO | CDU001 |
| CTX_002 | Cancelamento Impede Persistência | CTX_002 | ERRO | CDU001 |
| CTX_003 | IsUpdate Verifica ID do Modelo | CTX_003 | ERRO | CDU001 |
| CTX_004 | Dados do Contexto Consistentes | CTX_004 | ERRO | CDU001 |
| CTX_005 | GetToSave Retorna DTO Original | CTX_005 | AVISO | CDU001 |
| CTX_006 | CancelReason Informado | CTX_006 | AVISO | CDU001 |
| RN-HARNESS-001 | Gate obrigatório da metodologia de codificação | RN-HARNESS-001 | BLOQUEANTE | UC-055 |

## Padrão de Documentação

Cada regra de negócio segue o padrão:

```markdown
# RN - Nome da Regra

## Metadados
- ID: CTX_XXX
- Nome: Nome da Regra
- Código: CTX_XXX
- Severidade: ERRO/AVISO/INFORMATIVO
- Referência CDU: CDU001-ExtracaoConceitosEngenharia
- Versão: 1.0.0

## Descrição
Descrição detalhada da regra de negócio.

## Contexto
Contexto em que a regra se aplica.

## Regras
1. Primeira regra específica
2. Segunda regra específica

## Implementação
Referência à classe Java que implementa a regra.

## Casos de Teste
Referência aos casos de teste que validam a regra.
```

## Referências

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **Change**: adaptacao-conceitos-engenharia-harware
- **ADRs**: docs/architecture/decisions/retroativos/
- **Nível de Confiança**: 🟢 CONFIRMED (extraídos de código existente)