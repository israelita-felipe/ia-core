# RN-VIEW-003-privilege-manager

## Visao Geral
Regra de negocio RN-VIEW-003 do dominio VIEW (privilege manager) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-003

## Regra

### RN-VIEW-003 - Privilege manager
- **Nome**: Privilege manager
- **Descricao**: Garante que privilege manager seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-VIEW-003) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de privilege manager.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-003).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
