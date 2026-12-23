# RN-VIEW-015-modelo-mensagem-feign-adapter

## Visao Geral
Regra de negocio RN-VIEW-015 do dominio VIEW (modelo mensagem feign adapter) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-003 (docs/use_cases/UC-003-manter-communication.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-015

## Regra

### RN-VIEW-015 - Modelo mensagem feign adapter
- **Nome**: Modelo mensagem feign adapter
- **Descricao**: Garante que modelo mensagem feign adapter seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-003

## Critérios
- O service consome a porta (-VIEW-015) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de modelo mensagem feign adapter.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-015).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
