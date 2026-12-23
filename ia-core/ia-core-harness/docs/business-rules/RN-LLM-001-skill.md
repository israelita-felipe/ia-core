# RN-LLM-001-skill

## Visao Geral
Regra de negocio RN-LLM-001 do dominio LLM (skill) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-016 (docs/use_cases/UC-016-manter-skill.md)
- **Service**: ia-core-llm-service
- **Modulo**: ia-core-llm-*
- **Regra**: RN-LLM-001

## Regra

### RN-LLM-001 - Skill
- **Nome**: Skill
- **Descricao**: Garante que skill seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-016

## Critérios
- O service consome a porta (-LLM-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de skill.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-LLM-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
