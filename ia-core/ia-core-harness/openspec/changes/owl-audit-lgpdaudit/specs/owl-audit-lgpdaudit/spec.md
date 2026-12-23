# Spec Delta

## Purpose

Representação ontológica (OWL 2 DL) dos eventos de tratamento de dados pessoais da auditoria LGPD: vocabulário controlado em `lgpd-core.owl`, validação SHACL de conformidade, ROPA automático (Art. 30) via SPARQL, sincronização de consentimentos, linhagem PROV-O com `LogOperation` e serviços de direitos do titular e de transferência internacional.

## ADDED Requirements

### Requirement: A ontologia LGPD define o vocabulário controlado do domínio
A ontologia `lgpd-core.owl` MUST definir as classes do domínio LGPD (evento de auditoria, base legal, categoria de dado pessoal, finalidade, consentimento, controlador, titular, transferência internacional, mecanismo de adequação, direito e solicitação do titular) e as propriedades que relacionam eventos, consentimentos e transferências, usando indivíduos das taxonomias em vez de strings livres.

#### Scenario: Evento de auditoria gerado
- **WHEN** um evento LGPD é representado na ontologia
- **THEN** sua base legal é um indivíduo de `:LegalBasis` e sua categoria de dado é um indivíduo de `:PersonalDataCategory`
- **AND** as propriedades `:hasController`, `:hasDataSubject`, `:hasPurpose` e `:hasRetentionPeriod` são usadas
- **AND** nenhuma string livre é usada nesses valores

#### Scenario: Consentimento representado
- **WHEN** um consentimento é representado na ontologia
- **THEN** o indivíduo `:Consent` usa `:hasScope`, `:hasExpiry`, `:grantedAt` e `:isRevoked`

#### Scenario: Categoria de dado sensível
- **WHEN** um evento referencia `:HEALTH_DATA` ou `:BIOMETRIC_DATA`
- **THEN** o reasoner infere que a categoria também é `:SensitiveData`

### Requirement: SHACL valida a conformidade LGPD dos eventos
O sistema MUST validar eventos e consentimentos contra SHACL shapes que impõem base legal válida do Art. 7º, consentimento explícito ou interesse vital para dados sensíveis (Art. 11), consentimento vigente e não revogado, finalidade declarada, mecanismo de adequação em transferência internacional e descrição explícita dos dados afetados (minimização).

#### Scenario: Base legal inválida
- **WHEN** um evento tem base legal fora das previstas no Art. 7º
- **THEN** a validação SHACL produz uma violação

#### Scenario: Dado sensível com base legal incompatível
- **WHEN** um evento trata dado sensível com base legal diferente de `:EXPLICIT_CONSENT` ou `:VITAL_INTEREST`
- **THEN** a validação SHACL produz uma violação do Art. 11

#### Scenario: Consentimento expirado ou revogado
- **WHEN** um consentimento tem `:hasExpiry` no passado ou `:isRevoked true`
- **THEN** a validação SHACL produz uma violação

#### Scenario: Transferência internacional sem mecanismo
- **WHEN** um evento possui `:hasInternationalTransfer` sem mecanismo de adequação
- **THEN** a validação SHACL produz uma violação

### Requirement: Eventos LGPD são gerados e sincronizados para o triple store
Cada `LgpdAuditAccess` persistido MUST gerar o indivíduo `:LgpdEvent_{id}` em Manchester Syntax e MUST ser sincronizado de forma assíncrona para o named graph do tenant, persistindo em `lgpd_audit_owl_sync` o status (`PENDING`, `SYNCED`, `FAILED`) e o hash do axioma para idempotência, com job de reconciliação que corrige divergências.

#### Scenario: Evento persistido
- **WHEN** um `LgpdAuditAccess` é persistido
- **THEN** os axiomas do evento são gravados no triple store
- **AND** o registro de sync passa a `SYNCED` com o `owl_individual_iri` do evento

#### Scenario: Falha na sincronização
- **WHEN** a gravação no triple store falha
- **THEN** o registro de sync passa a `FAILED` com o erro registrado
- **AND** a reconciliação agendada tenta novamente

#### Scenario: Reprocessamento idempotente
- **WHEN** o mesmo evento é sincronizado novamente
- **THEN** o hash do axioma impede a duplicação de triplas

### Requirement: O ROPA é gerado automaticamente via SPARQL
O sistema MUST gerar o relatório ROPA (Art. 30) por consulta SPARQL parametrizada por controlador, período e categoria de dado, retornando controlador, finalidade, base legal, categoria de dado, destinatário, período de retenção, transferência internacional e categoria de titular.

#### Scenario: ROPA por controlador e período
- **WHEN** o relatório ROPA é solicitado para um controlador e um intervalo de datas
- **THEN** a consulta SPARQL retorna os eventos LGPD correspondentes com as colunas do Art. 30

#### Scenario: Filtro por categoria de dado
- **WHEN** o relatório é filtrado por categoria de dado
- **THEN** apenas os eventos que tratam daquela categoria são retornados

### Requirement: Consentimentos são sincronizados como indivíduos OWL
Cada `LgpdConsent` MUST ser sincronizado como o indivíduo `:Consent_{id}` com escopo, expiração, data de concessão e estado de revogação, atualizado por eventos de mudança e por reconciliação agendada que marca consentimentos expirados ou revogados.

#### Scenario: Consentimento criado ou alterado
- **WHEN** um `LgpdConsent` é persistido ou alterado
- **THEN** o indivíduo `:Consent_{id}` correspondente é atualizado no triple store com vigência e escopo

#### Scenario: Consentimento expirado
- **WHEN** a reconciliação agendada identifica um consentimento com `:hasExpiry` no passado
- **THEN** o indivíduo é atualizado com `:isRevoked true`

#### Scenario: Consentimento revogado
- **WHEN** um consentimento é revogado
- **THEN** o indivíduo recebe `:isRevoked true` e `:revokedAt` com o timestamp da revogação

### Requirement: Linhagem, direitos do titular e transferências internacionais são consultáveis
O sistema MUST expor consultas e serviços para a linhagem PROV-O (`prov:wasDerivedFrom` entre `:LgpdAuditEvent` e `:LogOperation`), para os direitos do titular (acesso, eliminação, portabilidade e retificação via `:DataSubjectRequest` com tipo e status) e para as transferências internacionais com mecanismo de adequação.

#### Scenario: Linhagem LGPD ↔ LogOperation
- **WHEN** a linhagem de uma entidade é consultada
- **THEN** a resposta correlaciona os eventos LGPD aos `LogOperation` de origem via `prov:wasDerivedFrom`

#### Scenario: Solicitação de direito do titular
- **WHEN** uma solicitação de eliminação é registrada
- **THEN** um `:DataSubjectRequest` é criado com tipo, data e status pendente
- **AND** a solicitação é consultável por titular e tipo

#### Scenario: Transferência internacional registrada
- **WHEN** uma transferência internacional é registrada com mecanismo de adequação
- **THEN** o indivíduo `:InternationalTransfer` referencia o mecanismo informado
