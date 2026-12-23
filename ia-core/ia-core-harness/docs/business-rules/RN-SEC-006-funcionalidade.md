# RN-SEC-006-funcionalidade

## Visao Geral
Regra de negocio RN-SEC-006 do dominio SEC (funcionalidade) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-015 (docs/use_cases/UC-015-manter-security.md)
- **Service**: ia-core-sec-service
- **Modulo**: ia-core-sec-*
- **Regra**: RN-SEC-006

## Regra

### RN-SEC-006 - Funcionalidade
- **Nome**: Funcionalidade
- **Descricao**: Garante que funcionalidade seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-015

## Critérios
- O service consome a porta (-SEC-006) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de funcionalidade.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-SEC-006).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
