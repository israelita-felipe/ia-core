# RN-PA-001-dependencia-inward

## Visao Geral
Regra de negocio RN-PA-001 do dominio PA (dependencia inward) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-019 (docs/use_cases/UC-019-operacoescrudservico.md)
- **Service**: ia-core-pa-service
- **Modulo**: ia-core-pa-*
- **Regra**: RN-PA-001

## Regra

### RN-PA-001 - Dependencia inward
- **Nome**: Dependencia inward
- **Descricao**: Garante que dependencia inward seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-019

## Critérios
- O service consome a porta (-PA-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de dependencia inward.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- Os contratos de use case expressam capacidade: `ReadOnlyUseCase<D>` para leitura e `CrudUseCase<D>` para escrita.
- Os contratos de use case nao carregam o tipo da entidade (`BaseUseCase` nao existe).
- Consumidores genericos (controllers, managers, `CrudService`) dependem de `CrudUseCase<D>`/`ReadOnlyUseCase<D>`.
- A regra e coberta pelo test case correspondente (TC-PA-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
