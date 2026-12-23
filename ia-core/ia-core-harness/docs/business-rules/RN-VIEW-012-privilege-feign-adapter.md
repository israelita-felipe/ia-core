# RN-VIEW-012-privilege-feign-adapter

## Visao Geral
Regra de negocio RN-VIEW-012 do dominio VIEW (privilege feign adapter) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-012

## Regra

### RN-VIEW-012 - Privilege feign adapter
- **Nome**: Privilege feign adapter
- **Descricao**: Garante que privilege feign adapter seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-VIEW-012) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de privilege feign adapter.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-012).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
