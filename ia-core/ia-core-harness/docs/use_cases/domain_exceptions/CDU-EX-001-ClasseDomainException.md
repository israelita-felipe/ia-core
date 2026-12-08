# CDU-EX-001 - Classe DomainException

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-EX-001 |
| Nome | Classe DomainException |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-EX_001 |

## Descrição do Caso de Uso

Definir a classe base abstrata para todas as exceções do domínio da aplicação. Fornece estrutura comum para tratamento de erros com código de erro padronizado, mensagem descritiva e causa original.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Lança exceções de domínio para erros de negócio | Primário |
| DomainException | Classe base para exceções de domínio | Primário |

## Pré-condições

1. Uma mensagem de erro está disponível
2. Opcionalmente, uma causa original (Throwable) está disponível

## Pós-condições

### Sucesso

- Uma exceção de domínio é criada com código de erro, mensagem e causa
- O código de erro é derivado automaticamente do nome da classe (CamelCase → SNAKE_CASE)

### Falha

- O código de erro não pode ser nulo ou vazio

## Fluxo Principal

**Given**: Uma mensagem de erro e opcionalmente uma causa

**When**: Uma exceção de domínio é instanciada

**Then**:
- O código de erro é determinado automaticamente do nome da classe
- A mensagem e causa são armazenadas
- O método getErrorCode() retorna o código de erro

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-EX_001 | Classe DomainException |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| errorCode | String | Código de erro associado à exceção |
| serialVersionUID | long | ID de serialização (1L) |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| DomainException | DomainException(String message) |
| DomainException | DomainException(String message, Throwable cause) |
| DomainException | DomainException(String errorCode, String message) |
| DomainException | DomainException(String errorCode, String message, Throwable cause) |
| getErrorCode | String getErrorCode() |
| determineErrorCode | private String determineErrorCode() |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-EX_001

## Rastreabilidade

- **CDU**: CDU-EX-001
- **RN**: RN-EX_001
- **ADR**: ADR-203-padrao-excecoes-dominio.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/exception/DomainException.java:45`