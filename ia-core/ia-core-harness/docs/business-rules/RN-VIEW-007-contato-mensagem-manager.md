# RN-VIEW-007-contato-mensagem-manager

## Visao Geral
Regra de negocio RN-VIEW-007 do dominio VIEW (contato mensagem manager) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-003 (docs/use_cases/UC-003-manter-communication.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-007

## Regra

### RN-VIEW-007 - Contato mensagem manager
- **Nome**: Contato mensagem manager
- **Descricao**: Garante que contato mensagem manager seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-003

## Critérios
- O service consome a porta (-VIEW-007) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de contato mensagem manager.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-007).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
