# RN-LLM-002-agente

## Visao Geral
Regra de negocio RN-LLM-002 do dominio LLM (agente) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-002 (docs/use_cases/UC-002-manter-agente.md)
- **Service**: ia-core-llm-service
- **Modulo**: ia-core-llm-*
- **Regra**: RN-LLM-002

## Regra

### RN-LLM-002 - Agente
- **Nome**: Agente
- **Descricao**: Garante que agente seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-002

## Critérios
- O service consome a porta (-LLM-002) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de agente.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-LLM-002).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
