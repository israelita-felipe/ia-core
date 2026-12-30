# RN-READ-AUDIT-EXIBICAO-Exibicao-Leituras-Auditoria

ID: RN-READ-AUDIT-EXIBICAO

## Visao Geral

Define que operacoes de leitura (READ) de DTOs anotados devem ser exibidas na pagina de auditoria do usuario no menu de segurança, ao lado das operacoes de gravacao (INSERT/UPDATE/DELETE) ja exibidas via LogOperation.

## Referencia

- **CDU**: UC-077 (Gerenciar Auditoria de Acesso a Dados Pessoais), UC-090 (Consolidacao da Auditoria LGPD na Cadeia de Handlers)
- **Service**: `ia-core-security-service`, `ia-core-security-view`
- **Modulo**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-view`
- **Regra**: READ-AUDIT-EXIBICAO-001

## Regra

### READ-AUDIT-EXIBICAO-001 - Exibicao de leituras na pagina de auditoria do usuario

- **Nome**: Exibicao de operacoes de leitura na pagina de auditoria do usuario
- **Descricao**: A pagina de auditoria do usuario (menu de segurança) deve exibir operacoes de leitura (find/findAll) gravadas como `LgpdAuditAccess` com `operacao=READ`, ao lado das operacoes de gravacao existentes via `LogOperation`.
- **Severidade**: MEDIA
- **Referencia CDU**: UC-077-Gerenciar-Auditoria-Acesso, UC-090-Consolidacao-Auditoria-LGPD

## Critérios

- Existe serviço/caso de uso para buscar leituras de auditoria por usuario (`LgpdReadAuditUseCase.findReadByUserId`)
- Existe endpoint REST `GET /audit/read/user/{userId}` para consultar leituras por usuario
- A view de auditoria do usuario (`AuditOperationListViewModel`) carrega leituras junto com operacoes de gravacao
- Leituras exibidas incluem: usuario, operacao (READ), dados afetados (`dataAffected` = canonical name do DTO auditado), contexto de execucao (`getFunctionalityTypeName()` montado pelo servico), IP de origem e timestamp
- Nao duplica a trilha tecnica: `LogOperationReadHandler`/`LogOperationListHandler` gravam READ com payload no contexto tecnico e `LgpdAuditReadHandler` grava o registro de conformidade LGPD no contexto sem payload (`newValue = null`), correlacionado pelo `logOperationId` propagado
- Nao substitui `LogOperation` por `LgpdAuditAccess` (coexistência)
- Projeto compila com `mvn -DskipTests compile` e testes de auditoria passam

## Padrao de implementacao

Caso de uso `LgpdReadAuditUseCase` injeta `LgpdAuditAccessRepositoryPort`, busca por `userId`, filtra por `operacao == OperationType.READ`, mapeia para `LgpdReadAuditDTO`. Controller REST expõe endpoint. View consome via Feign adapter e exibe na tabela de auditoria.

## Referencias

- Classe: `com.ia.core.security.service.audit.read.LgpdReadAuditUseCase`
- Classe: `com.ia.core.security.service.model.lgpd.LgpdReadAuditDTO`
- Classe: `com.ia.core.security.service.audit.read.LgpdReadAuditController`
- Classe: `com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort`
- Classe: `com.ia.core.security.service.lgpd.LgpdAuditAccess`
- Classe: `com.ia.core.security.view.log.operation.list.AuditOperationListViewModel`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.1 |
| Modulo | ia-core-security-service, ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-security-view-read-audit; lgpd-read-audit; ia-core-auditoria-contexto-fluente |
