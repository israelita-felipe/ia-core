# RN-VIEW-017-quartz-job-feign-adapter

## Visao Geral
Regra de negocio RN-VIEW-017 do dominio VIEW (quartz job feign adapter) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-011 (docs/use_cases/UC-011-manter-quartz.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-017

## Regra

### RN-VIEW-017 - Quartz job feign adapter
- **Nome**: Quartz job feign adapter
- **Descricao**: Garante que quartz job feign adapter seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-011

## Critérios
- O service consome a porta (-VIEW-017) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de quartz job feign adapter.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-017).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
