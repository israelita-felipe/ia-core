# CDU-CTX-001 - Contexto Imutável Após Persistência

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-CTX-001 |
| Nome | Contexto Imutável Após Persistência |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-CTX_001 |

## Descrição do Caso de Uso

Garantir que o contexto de execução não possa ser modificado após a persistência da entidade. Após o salvamento, o modelo e a entidade salva devem manter os mesmos identificador e versão.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa operações de negócio que persistem entidades | Primário |
| ServiceExecutionContext | Contém o estado da execução | Secundário |

## Pré-condições

1. O contexto de execução foi criado com um DTO de entrada
2. O modelo foi convertido a partir do DTO
3. A entidade foi persistida no banco de dados
4. A entidade salva foi retornada pelo repositório

## Pós-condições

### Sucesso

- O contexto não permite modificações no modelo após a persistência
- Qualquer tentativa de modificação é detectada e reportada como erro

### Falha

- O contexto permite modificações após persistência, causando inconsistência de dados
- Erro de integridade de dados no banco de dados

## Fluxo Principal (Given-When-Then)

### Fluxo 1: Validação de Imutabilidade Após Persistência

**Given**: Um ServiceExecutionContext com modelo e entidade salva persistidos

**When**: Uma tentativa de modificar o modelo após a persistência é feita

**Then**:
- O sistema detecta a diferença entre o ID do model e o ID da savedEntity
- O sistema detecta a diferença entre a versão do model e a versão da savedEntity
- Um erro de validação é adicionado ao ValidationResult
- A operação é bloqueada

## Fluxos Alternativos

### AF-001: Contexto Cancelado Após Persistência

**Given**: Um contexto foi cancelado após persistência

**When**: Uma tentativa de salvar a entidade cancelada é feita

**Then**:
- O sistema detecta que savedEntity não é nulo mas o contexto está cancelado
- Um erro de validação é adicionado ao ValidationResult com o motivo do cancelamento
- A operação de persistência é bloqueada

## Regras de Negócio

| ID | Regra | Descrição |
|----|-------|-----------|
| CTX_001 | Contexto Imutável Após Persistência | Garante que o contexto não possa ser modificado após a persistência |

## Estrutura de Dados

| Entidade | Atributos | Descrição |
|----------|-----------|-----------|
| ServiceExecutionContext | toSave, model, savedEntity, result, cancelled, cancelReason, isUpdate | Contexto de execução da operação de serviço |

## Contratos de Interface

| Método | Assinatura | Descrição |
|--------|------------|-----------|
| validate | void validate(T object, ValidationResult result) | Executa a validação da regra de negócio |
| getCode | String getCode() | Retorna o código único da regra (CTX_001) |

## Requisitos Especiais

- **Não destrutivo**: Não modifica arquivos existentes do projeto alvo
- **Nível de confiança**: 🟢 CONFIRMED (código existente)
- **Rastreabilidade**: Referencia CDU001-ExtracaoConceitosEngenharia

## Rastreabilidade

- **CDU**: CDU-CTX-001
- **RN**: RN-CTX_001
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/ContextoImutavelAposPersistenciaRule.java:46`