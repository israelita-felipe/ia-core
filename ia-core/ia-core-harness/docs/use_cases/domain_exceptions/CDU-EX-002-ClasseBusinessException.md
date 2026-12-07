# CDU-EX-002 - Classe BusinessException

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-EX-002 |
| Nome | Classe BusinessException |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-EX_002 |

## Descrição do Caso de Uso

Definir a exceção lançada quando ocorre uma violação de regra de negócio. Representa erros que indicam que uma operação não pode ser executada porque violaria uma regra de negócio estabelecida.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Lança exceção quando regra de negócio é violada | Primário |
| BusinessException | Exceção para violações de regra de negócio | Primário |

## Pré-condições

1. Uma mensagem de erro descritiva está disponível
2. Opcionalmente, um código de erro personalizado e causa estão disponíveis

## Pós-condições

### Sucesso

- Uma exceção de negócio é criada com código de erro "BUSINESS_RULE_VIOLATION" por padrão
- A mensagem descreve a violação de regra de negócio

## Fluxo Principal

**Given**: Uma mensagem de erro descrevendo a violação de regra de negócio

**When**: Uma BusinessException é instanciada

**Then**:
- O código de erro padrão "BUSINESS_RULE_VIOLATION" é usado
- A mensagem é armazenada
- Opcionalmente, um código de erro personalizado e causa são armazenados

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-EX_002 | Classe BusinessException |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| DEFAULT_MESSAGE | String | "Violação de regra de negócio" |
| DEFAULT_ERROR_CODE | String | "BUSINESS_RULE_VIOLATION" |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| BusinessException | BusinessException(String message) |
| BusinessException | BusinessException(String errorCode, String message) |
| BusinessException | BusinessException(String errorCode, String message, Throwable cause) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-EX_002

## Rastreabilidade

- **CDU**: CDU-EX-002
- **RN**: RN-EX_002
- **ADR**: ADR-203-padrao-excecoes-dominio.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/exception/BusinessException.java:46`