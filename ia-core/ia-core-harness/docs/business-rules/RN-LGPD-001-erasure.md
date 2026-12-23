# RN-LGPD-001-erasure

## Visao Geral
Regra de negocio RN-LGPD-001 do dominio LGPD (erasure) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-lgpd-service
- **Modulo**: ia-core-lgpd-*
- **Regra**: RN-LGPD-001

## Regra

### RN-LGPD-001 - Erasure
- **Nome**: Erasure
- **Descricao**: Garante que erasure seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-LGPD-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de erasure.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-LGPD-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
