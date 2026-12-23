# RN-VIEW-009-agent-session-manager

## Visao Geral
Regra de negocio RN-VIEW-009 do dominio VIEW (agent session manager) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-018 (docs/use_cases/UC-018-orquestrar-sessao-agentes.md)
- **Service**: ia-core-view-service
- **Modulo**: ia-core-view-*
- **Regra**: RN-VIEW-009

## Regra

### RN-VIEW-009 - Agent session manager
- **Nome**: Agent session manager
- **Descricao**: Garante que agent session manager seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-018

## Critérios
- O service consome a porta (-VIEW-009) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de agent session manager.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-VIEW-009).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
