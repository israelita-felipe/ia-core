# RN-OWL-001-axioma

## Visao Geral
Regra de negocio RN-OWL-001 do dominio OWL (axioma) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-009 (docs/use_cases/UC-009-manter-owl.md)
- **Service**: ia-core-owl-service
- **Modulo**: ia-core-owl-*
- **Regra**: RN-OWL-001

## Regra

### RN-OWL-001 - Axioma
- **Nome**: Axioma
- **Descricao**: Garante que axioma seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-009

## Critérios
- O service consome a porta (-OWL-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de axioma.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-OWL-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
