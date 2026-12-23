# RN-VIEW-018-agent-session-feign-adapter

## Visao Geral
Regra de negocio RN-VIEW-018 do dominio VIEW (agent session feign adapter) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-018 (docs/use_cases/UC-018-orquestrar-sessao-agentes.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-018

## Regra

### RN-VIEW-018 - Agent session feign adapter
- **Nome**: Agent session feign adapter
- **Descricao**: Garante que agent session feign adapter seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-018

## Critérios
- O service consome a porta (-VIEW-018) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de agent session feign adapter.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-018).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
