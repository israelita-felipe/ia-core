# RN-PA-002-archunit

## Visao Geral
Regra de negocio RN-PA-002 do dominio PA (archunit) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-019 (docs/use_cases/UC-019-operacoescrudservico.md)
- **Service**: ia-core-pa-service
- **Modulo**: ia-core-pa-*
- **Regra**: RN-PA-002

## Regra

### RN-PA-002 - Archunit
- **Nome**: Archunit
- **Descricao**: Garante que archunit seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-019

## Critérios
- O service consome a porta (-PA-002) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de archunit.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-PA-002).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
