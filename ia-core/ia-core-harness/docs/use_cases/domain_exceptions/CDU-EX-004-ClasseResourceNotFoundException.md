# CDU-EX-004 - Classe ResourceNotFoundException

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-EX-004 |
| Nome | Classe ResourceNotFoundException |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-EX_004 |

## Descrição do Caso de Uso

Definir a exceção lançada quando um recurso solicitado não é encontrado no sistema. Usada para indicar que uma operação tentou acessar um recurso que não existe ou foi removido do banco de dados.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Lança exceção quando recurso não é encontrado | Primário |
| ResourceNotFoundException | Exceção para recursos não encontrados | Primário |

## Pré-condições

1. Um tipo de recurso e identificador estão disponíveis
2. Opcionalmente, uma mensagem personalizada está disponível

## Pós-condições

### Sucesso

- Uma exceção de recurso não encontrado é criada com código de erro "RESOURCE_NOT_FOUND"
- O tipo e identificador do recurso são armazenados

## Fluxo Principal

**Given**: Um tipo de recurso e identificador

**When**: Uma ResourceNotFoundException é instanciada

**Then**:
- O código de erro padrão "RESOURCE_NOT_FOUND" é usado
- A mensagem segue o formato "Recurso não encontrado: [tipo] com ID '[id]'"
- O tipo e identificador do recurso são armazenados

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-EX_004 | Classe ResourceNotFoundException |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| DEFAULT_MESSAGE | String | "Recurso não encontrado" |
| DEFAULT_ERROR_CODE | String | "RESOURCE_NOT_FOUND" |
| resourceId | String | Identificador do recurso não encontrado |
| resourceType | String | Tipo do recurso não encontrado |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| ResourceNotFoundException | ResourceNotFoundException(String resourceType, String resourceId) |
| ResourceNotFoundException | ResourceNotFoundException(String message) |
| getResourceId | String getResourceId() |
| getResourceType | String getResourceType() |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-EX_004

## Rastreabilidade

- **CDU**: CDU-EX-004
- **RN**: RN-EX_004
- **ADR**: ADR-203-padrao-excecoes-dominio.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/exception/ResourceNotFoundException.java:59`