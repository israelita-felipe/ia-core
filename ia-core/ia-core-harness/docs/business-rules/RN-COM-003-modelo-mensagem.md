# RN-COM-003-modelo-mensagem

## Visao Geral
Regra de negocio RN-COM-003 do dominio COM (modelo mensagem) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-003 (docs/use_cases/UC-003-manter-communication.md)
- **Service**: ia-core-com-service
- **Modulo**: ia-core-com-*
- **Regra**: RN-COM-003

## Regra

### RN-COM-003 - Modelo mensagem
- **Nome**: Modelo mensagem
- **Descricao**: Garante que modelo mensagem seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-003

## Critérios
- O service consome a porta (-COM-003) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de modelo mensagem.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-COM-003).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
