# RN-SEC-001-usuario

## Visao Geral
Regra de negocio RN-SEC-001 do dominio SEC (usuario) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-sec-service
- **Modulo**: ia-core-sec-*
- **Regra**: RN-SEC-001

## Regra

### RN-SEC-001 - Usuario
- **Nome**: Usuario
- **Descricao**: Garante que usuario seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-SEC-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de usuario.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-SEC-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
