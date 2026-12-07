# TC-EV-002 - Enum CrudOperationType

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: CDU-EV-002-EnumCrudOperationType (diretorio domain_events)

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | CDU-EV-002-EnumCrudOperationType |
| Modulo | ia-core-service |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-EV-002-001: Fluxo Principal - Valores do Enum CRUD

**Cenario:** Verificar que o enum CrudOperationType contem todos os valores esperados para operacoes CRUD.

**Pre-condicoes:**
- Modulo ia-core-service compilado
- Enum CrudOperationType disponível

**Passos:**
1. Listar todos os valores do enum CrudOperationType
2. Verificar que contem CREATE, UPDATE, DELETE, READ (ou equivalentes)
3. Verificar que cada valor tem um identificador unico

**Resultado Esperado:**
- Enum contem todos os valores de operacao CRUD esperados
- Cada valor e unico e bem definido
- Disponível para uso em eventos de dominio

**Referencia CDU:** CDU-EV-002-EnumCrudOperationType
**Regra de negocio:** RN-EVENTS

### TC-EV-002-002: Fluxo de Excecao - Valor Invalido

**Cenario:** Verificar o tratamento de valores invalidos para CrudOperationType.

**Pre-condicoes:**
- Modulo ia-core-service em execucao

**Passos:**
1. Tentar mapear uma string invalida para um valor do enum
2. Verificar que o sistema trata a invalidez adequadamente

**Resultado Esperado:**
- Erro lancado para valor invalido do enum
- Nenhuma operacao invalida executada
- Sistema permanece em estado consistente

**Referencia CDU:** CDU-EV-002-EnumCrudOperationType
**Regra de negocio:** RN-EVENTS
