# RN-FLYWAY-001-execucao

## Visao Geral
Regra de negocio RN-FLYWAY-001 do dominio FLYWAY (execucao) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-006 (docs/use_cases/UC-006-manter-flyway.md)
- **Service**: ia-core-flyway-service
- **Modulo**: ia-core-flyway-*
- **Regra**: RN-FLYWAY-001

## Regra

### RN-FLYWAY-001 - Execucao
- **Nome**: Execucao
- **Descricao**: Garante que execucao seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-006

## Critérios
- O service consome a porta (-FLYWAY-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de execucao.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-FLYWAY-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
