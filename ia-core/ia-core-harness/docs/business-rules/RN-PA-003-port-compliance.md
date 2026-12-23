# RN-PA-003-port-compliance

## Visao Geral
Regra de negocio RN-PA-003 do dominio PA (port compliance) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-pa-service
- **Modulo**: ia-core-pa-*
- **Regra**: RN-PA-003

## Regra

### RN-PA-003 - Port compliance
- **Nome**: Port compliance
- **Descricao**: Garante que port compliance seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-PA-003) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de port compliance.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-PA-003).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
