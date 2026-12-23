# RN-REST-004-configuracao-controller

## Visao Geral
Regra de negocio RN-REST-004 do dominio REST (configuracao controller) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-019 (docs/use_cases/UC-019-operacoescrudservico.md)
- **Service**: ia-core-rest-service
- **Modulo**: ia-core-rest-*
- **Regra**: RN-REST-004

## Regra

### RN-REST-004 - Configuracao controller
- **Nome**: Configuracao controller
- **Descricao**: Garante que configuracao controller seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-019

## Critérios
- O service consome a porta (-REST-004) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de configuracao controller.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-REST-004).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
