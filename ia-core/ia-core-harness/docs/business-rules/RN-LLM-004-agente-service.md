# RN-LLM-004-agente-service

## Visao Geral
Regra de negocio RN-LLM-004 do dominio LLM (agente service) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-002 (docs/use_cases/UC-002-manter-agente.md)
- **Service**: ia-core-llm-service
- **Modulo**: ia-core-llm-*
- **Regra**: RN-LLM-004

## Regra

### RN-LLM-004 - Agente service
- **Nome**: Agente service
- **Descricao**: Garante que agente service seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-002

## Critérios
- O service consome a porta (-LLM-004) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de agente service.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-LLM-004).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
