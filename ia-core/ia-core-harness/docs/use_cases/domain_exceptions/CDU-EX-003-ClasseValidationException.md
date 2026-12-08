# CDU-EX-003 - Classe ValidationException

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-EX-003 |
| Nome | Classe ValidationException |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-EX_003 |

## Descrição do Caso de Uso

Definir a exceção lançada quando ocorre um erro de validação de dados de entrada. Diferencia-se de BusinessException pois refere-se especificamente a validações de campos e dados de entrada.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Lança exceção quando dados de entrada são inválidos | Primário |
| ValidationException | Exceção para erros de validação | Primário |

## Pré-condições

1. Uma mensagem de erro está disponível
2. Opcionalmente, o nome do campo e o valor rejeitado estão disponíveis

## Pós-condições

### Sucesso

- Uma exceção de validação é criada com código de erro "VALIDATION_ERROR"
- O campo e valor rejeitado são armazenados se fornecidos

## Fluxo Principal

**Given**: Uma mensagem de erro de validação e opcionalmente campo e valor rejeitado

**When**: Uma ValidationException é instanciada

**Then**:
- O código de erro padrão "VALIDATION_ERROR" é usado
- O campo e valor rejeitado são armazenados se fornecidos
- O método getField() retorna o nome do campo
- O método getRejectedValue() retorna o valor rejeitado

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-EX_003 | Classe ValidationException |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| DEFAULT_MESSAGE | String | "Erro de validação" |
| DEFAULT_ERROR_CODE | String | "VALIDATION_ERROR" |
| field | String | Nome do campo que falhou na validação |
| rejectedValue | Object | Valor que falhou na validação |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| ValidationException | ValidationException(String message) |
| ValidationException | ValidationException(String field, Object rejectedValue, String message) |
| getField | String getField() |
| getRejectedValue | Object getRejectedValue() |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-EX_003

## Rastreabilidade

- **CDU**: CDU-EX-003
- **RN**: RN-EX_003
- **ADR**: ADR-203-padrao-excecoes-dominio.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/exception/ValidationException.java:58`