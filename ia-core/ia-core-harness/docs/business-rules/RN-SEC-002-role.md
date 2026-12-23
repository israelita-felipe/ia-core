# RN-SEC-002-role

## Visao Geral
Regra de negocio RN-SEC-002 do dominio SEC (role) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-sec-service
- **Modulo**: ia-core-sec-*
- **Regra**: RN-SEC-002

## Regra

### RN-SEC-002 - Role
- **Nome**: Role
- **Descricao**: Garante que role seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-SEC-002) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de role.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-SEC-002).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
