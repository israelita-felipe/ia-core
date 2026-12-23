# RN-LLM-003-sessao

## Visao Geral
Regra de negocio RN-LLM-003 do dominio LLM (sessao) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-018 (docs/use_cases/UC-018-orquestrar-sessao-agentes.md)
- **Service**: ia-core-llm-service
- **Modulo**: ia-core-llm-*
- **Regra**: RN-LLM-003

## Regra

### RN-LLM-003 - Sessao
- **Nome**: Sessao
- **Descricao**: Garante que sessao seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-018

## Critérios
- O service consome a porta (-LLM-003) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de sessao.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-LLM-003).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
