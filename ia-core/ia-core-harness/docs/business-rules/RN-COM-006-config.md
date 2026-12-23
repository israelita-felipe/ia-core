# RN-COM-006-config

## Visao Geral
Regra de negocio RN-COM-006 do dominio COM (config) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-003 (docs/use_cases/UC-003-manter-communication.md)
- **Service**: ia-core-com-service
- **Modulo**: ia-core-com-*
- **Regra**: RN-COM-006

## Regra

### RN-COM-006 - Config
- **Nome**: Config
- **Descricao**: Garante que config seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-003

## Critérios
- O service consome a porta (-COM-006) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de config.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-COM-006).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
