# RN-LGPD-005-revocation

## Visao Geral
Regra de negocio RN-LGPD-005 do dominio LGPD (revocation) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-lgpd-service
- **Modulo**: ia-core-lgpd-*
- **Regra**: RN-LGPD-005

## Regra

### RN-LGPD-005 - Revocation
- **Nome**: Revocation
- **Descricao**: Garante que revocation seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-LGPD-005) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de revocation.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-LGPD-005).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
