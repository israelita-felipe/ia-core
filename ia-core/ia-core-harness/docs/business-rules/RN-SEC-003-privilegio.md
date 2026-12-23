# RN-SEC-003-privilegio

## Visao Geral
Regra de negocio RN-SEC-003 do dominio SEC (privilegio) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-sec-service
- **Modulo**: ia-core-sec-*
- **Regra**: RN-SEC-003

## Regra

### RN-SEC-003 - Privilegio
- **Nome**: Privilegio
- **Descricao**: Garante que privilegio seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-SEC-003) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de privilegio.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-SEC-003).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
