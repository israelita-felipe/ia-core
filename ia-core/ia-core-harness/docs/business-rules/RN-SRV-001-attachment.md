# RN-SRV-001-attachment

## Visao Geral
Regra de negocio RN-SRV-001 do dominio SRV (attachment) do ia-core, aplicada na camada de servico e nos ports/adapters de persistencia.

## Referencia
- **CDU**: UC-019 (docs/use_cases/UC-019-operacoescrudservico.md)
- **Service**: ia-core-srv-service
- **Modulo**: ia-core-srv-*
- **Regra**: RN-SRV-001

## Regra

### RN-SRV-001 - Attachment
- **Nome**: Attachment
- **Descricao**: Garante que attachment seja tratado pelo contrato de porta (RepositoryPort/UseCase) sem que o dominio conheca a implementacao de infraestrutura.
- **Severidade**: ALTA
- **Referencia CDU**: UC-019

## Critérios
- O service consome a porta (-SRV-001) e nao o repositorio JPA diretamente.
- A porta expoe os metodos de negocio de attachment.
- O adapter JPA implementa a porta.
- Dependencias do dominio apontam para dentro (sem importar JPA/Spring MVC/Vaadin).
- A view consome o UseCase em vez de implementa-lo.
- A regra e coberta pelo test case correspondente (TC-SRV-001).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
