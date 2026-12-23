# RN-QUARTZ-002-periodicidade

## Visao Geral
Regra de negocio RN-QUARTZ-002 do dominio QUARTZ (periodicidade) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-011 (docs/use_cases/UC-011-manter-quartz.md)
- **Service**: ia-core-quartz-service
- **Modulo**: ia-core-quartz-*
- **Regra**: RN-QUARTZ-002

## Regra

### RN-QUARTZ-002 - Periodicidade
- **Nome**: Periodicidade
- **Descricao**: Garante que periodicidade seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-011

## Critérios
- O service consome a porta (-QUARTZ-002) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de periodicidade.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-QUARTZ-002).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
