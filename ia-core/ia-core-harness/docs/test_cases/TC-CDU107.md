# TC-CDU107 - Consulta de Tokens

## Identificador
TC-CDU107

## CDU Relacionado
[UC-107](../use_cases/UC-107-consultar-tokens.md) - Consultar Tokens

## RN Relacionada
RN-JWT-006 - Consulta Restrita ao Titular

## Descrição
Verificar a consulta de status por `jti`, a listagem paginada com filtros e o isolamento entre titulares.

## Pré-condições
- Tokens registrados para dois titulares distintos
- Solicitante autenticado

## Dados de Teste
- titular A com 5 tokens (3 ativos, 1 revogado, 1 expirado)
- titular B com 2 tokens
- filtros: `status=ACTIVE`, faixa de `exp`, página 1 com tamanho 2

## Cenários de Teste

### Cenário 1 - Status por jti
**Dado** (Given) um `jti` do titular A
**Quando** (When) o titular A consulta o status
**Então** (Then) o sistema responde 200 com status, `exp` e `sub` do token

### Cenário 2 - Listagem paginada
**Dado** (Given) o titular A com filtros válidos
**Quando** (When) consulta a página 1 com tamanho 2
**Então** (Then) recebe 2 itens, total e número de páginas corretos

### Cenário 3 - Filtro por status
**Dado** (Given) o filtro `status=ACTIVE`
**Quando** (When) a listagem é consultada
**Então** (Then) apenas tokens ativos são retornados

### Cenário 4 - Isolamento entre titulares
**Dado** (Given) o titular A autenticado
**Quando** (When) tenta consultar um `jti` do titular B
**Então** (Then) o sistema responde 404 sem revelar dados do titular B

### Cenário 5 - jti inexistente
**Dado** (Given) um `jti` que não existe
**Quando** (When) o status é consultado
**Então** (Then) o sistema responde 404

### Cenário 6 - Filtro inválido
**Dado** (Given) um filtro com formato inválido
**Quando** (When) a listagem é consultada
**Então** (Then) o sistema responde 400 com detalhes de validação

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |
