# RN-OWL-002-sessao

## Visao Geral
Regra de negocio RN-OWL-002 do dominio OWL (sessao) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-010 (docs/use_cases/UC-010-manter-ontologia.md)
- **Service**: ia-core-owl-service
- **Modulo**: ia-core-owl-*
- **Regra**: RN-OWL-002

## Regra

### RN-OWL-002 - Sessao
- **Nome**: Sessao
- **Descricao**: Garante que sessao seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-010

## Critérios
- O service consome a porta (-OWL-002) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de sessao.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-OWL-002).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
