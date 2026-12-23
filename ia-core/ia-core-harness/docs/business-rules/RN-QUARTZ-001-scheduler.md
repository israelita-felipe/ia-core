# RN-QUARTZ-001-scheduler

## Visao Geral
Regra de negocio RN-QUARTZ-001 do dominio QUARTZ (scheduler) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-011 (docs/use_cases/UC-011-manter-quartz.md)
- **Service**: ia-core-quartz-service
- **Modulo**: ia-core-quartz-*
- **Regra**: RN-QUARTZ-001

## Regra

### RN-QUARTZ-001 - Scheduler
- **Nome**: Scheduler
- **Descricao**: Garante que scheduler seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-011

## Critérios
- O service consome a porta (-QUARTZ-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de scheduler.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-QUARTZ-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
