# RN-COM-004-contato-mensagem

## Visao Geral
Regra de negocio RN-COM-004 do dominio COM (contato mensagem) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-003 (docs/use_cases/UC-003-manter-communication.md)
- **Service**: ia-core-com-service
- **Modulo**: ia-core-com-*
- **Regra**: RN-COM-004

## Regra

### RN-COM-004 - Contato mensagem
- **Nome**: Contato mensagem
- **Descricao**: Garante que contato mensagem seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-003

## Critérios
- O service consome a porta (-COM-004) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de contato mensagem.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-COM-004).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
