# RN-JWT-006 - Consulta Restrita ao Titular

## Visão Geral
A consulta de token por status ou listagem deve ser restrita ao titular do token ou a administrador autorizado.

## Referência
- **CDU**: UC-107 - Consultar Tokens
- **Casos de teste**: TC-CDU107
- **Módulo**: ia-core-security-service

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-JWT-006 |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-107 |
| Change | token-storage-management |

## Regra
### RN-JWT-006 - Consulta Restrita ao Titular
- **Nome**: Consulta restrita ao titular
- **Descrição**: Nenhum token de outro titular pode ser exposto por `GET /auth/tokens/{jti}/status` ou `GET /auth/tokens` sem permissão administrativa.

## Critérios
- A listagem deve filtrar pelo `sub` do solicitante, salvo perfil administrativo.
- Consulta de `jti` de outro titular deve responder 404, sem revelar existência; a listagem deve ser filtrada pelo `sub` do solicitante, salvo perfil administrativo.
- A resposta deve ser paginada e usar DTOs, nunca a entidade.
- Filtros inválidos devem responder 400 com detalhes de validação.
- Os perfis autorizados dependem de OQ-JWT-007.

**Severidade**: ERRO
**Referência CDU**: UC-107-consultar-tokens

## Padrão de Implementação
`TokenManagementController` em `ia-core-rest` com DTOs e `ProblemDetail` (RFC 9457).

## Referências
- RFC 9457 (Problem Details)
- ADR-002: Specification para Filtros
- Nível de confiança: 🟡 INFERRED (derivado do design; implementação pendente)
