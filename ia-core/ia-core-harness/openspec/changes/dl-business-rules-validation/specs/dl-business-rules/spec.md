# Spec Delta

## Purpose

Motor de regras de negócio baseado em Description Logic (OWL 2 DL): regras são cadastradas como axiomas OWL 2 em Manchester Syntax, organizadas por contexto em named graphs do Jena TDB, e DTOs são validados por reasoner Openllet (consistência, insatisfatibilidade e explicações), de forma integrada ao `IServiceValidator` existente.

## ADDED Requirements

### Requirement: DTOs anotados são mapeados para a TBox OWL
DTOs validados via DL MUST ser anotados com `@DlClass`, `@DlProperty` e `@DlContext`, e o `DtoToOwlMapper` MUST gerar a TBox a partir dessas anotações, preservando as restrições de datatype do OWL 2 declaradas nos DTOs.

#### Scenario: DTO anotado mapeado com sucesso
- **WHEN** um DTO anotado com `@DlClass`/`@DlProperty` é submetido ao `DtoToOwlMapper`
- **THEN** a TBox gerada contém a classe e as propriedades correspondentes aos campos do DTO
- **AND** as restrições de datatype OWL 2 declaradas são preservadas na TBox

#### Scenario: DTO sem anotação obrigatória
- **WHEN** um DTO sem as anotações obrigatórias é submetido à validação DL
- **THEN** a validação é rejeitada indicando a anotação ausente

### Requirement: Regras são persistidas por contexto com versionamento
O sistema MUST persistir contextos e regras nas tabelas `dl_context`, `dl_rule`, `dl_rule_version` e `dl_validation_log` (via Flyway), MUST exigir um contexto para toda regra e MUST versionar automaticamente cada alteração de axioma em `dl_rule_version`.

#### Scenario: Regra criada em um contexto
- **WHEN** uma regra é cadastrada informando um contexto existente
- **THEN** a regra é persistida em `dl_rule` vinculada ao contexto
- **AND** sua versão inicial é registrada em `dl_rule_version`

#### Scenario: Regra sem contexto
- **WHEN** uma regra é cadastrada sem contexto
- **THEN** o cadastro é rejeitado

#### Scenario: Alteração de axioma
- **WHEN** o axioma de uma regra existente é alterado
- **THEN** uma nova versão é registrada em `dl_rule_version` com o axioma anterior preservado

### Requirement: O CRUD de regras valida sintaxe e consistência
Antes de persistir uma regra, o sistema MUST validar a sintaxe Manchester com o parser da OWL API e MUST testar a consistência do axioma contra a ontologia do contexto, rejeitando axiomas malformados e axiomas que contradigam regras existentes.

#### Scenario: Axioma com sintaxe inválida
- **WHEN** um axioma Manchester malformado é enviado ao CRUD de regras
- **THEN** a requisição é rejeitada com erro de sintaxe
- **AND** nada é persistido

#### Scenario: Axioma contraditório
- **WHEN** um axioma sintaticamente válido torna inconsistente a ontologia do contexto
- **THEN** a requisição é rejeitada com conflito
- **AND** a ontologia do contexto permanece inalterada

#### Scenario: Axioma válido
- **WHEN** um axioma é sintaticamente válido e consistente com as regras do contexto
- **THEN** a regra é persistida
- **AND** a ontologia do contexto é atualizada com o novo axioma

### Requirement: Contextos são isolados em named graphs
O triple store MUST manter um grafo base (`context:base`) com a TBox e um named graph por contexto, e a composição para validação MUST usar `FROM NAMED <context:base>` e `FROM NAMED <context:ctx>`, injetando o indivíduo `:Now` na ABox antes do raciocínio.

#### Scenario: Validação em um contexto
- **WHEN** uma validação é executada no contexto `cadastro`
- **THEN** a ontologia composta contém apenas o grafo base e o grafo `context:cadastro`
- **AND** regras de outros contextos não influenciam o resultado

#### Scenario: Restrição temporal
- **WHEN** uma regra referencia `:Now`
- **THEN** o indivíduo `:Now` com o instante corrente é injetado na ABox antes da execução do reasoner

### Requirement: A validação segue o pipeline DTO → ABox → Compose → Reasoner → Resultado
`DlValidationService` MUST executar o pipeline DTO → ABox → Compose → Reasoner → Resultado, MUST produzir um `ValidationResult` com consistência, classes insatisfatíveis, explicações e bindings, e MUST lançar `ValidationException` quando a ontologia composta for inconsistente.

#### Scenario: DTO consistente
- **WHEN** um DTO que satisfaz as regras do contexto é validado
- **THEN** o `ValidationResult` é retornado como consistente
- **AND** nenhuma exceção é lançada

#### Scenario: DTO inconsistente
- **WHEN** um DTO viola uma regra do contexto
- **THEN** o `ValidationResult` contém as classes insatisfatíveis e as explicações legíveis
- **AND** `ValidationException` é lançada com o resultado

### Requirement: A validação integra-se ao IServiceValidator e é observável
`DlBusinessRuleValidator` MUST implementar `IServiceValidator`, resolvendo o `ValidationContext` por parâmetro explícito ou por `ValidationContextHolder` (ThreadLocal) sem substituir o `ServiceValidator` existente, e MUST registrar auditoria na chain of responsibility após o handler LGPD, expor métricas Prometheus (`dl_validation_total`, `dl_validation_duration_seconds`) e respeitar a feature flag `ia-core.dl.enabled`.

#### Scenario: Contexto via ThreadLocal
- **WHEN** o `ValidationContext` é definido no `ValidationContextHolder` antes da chamada ao service
- **THEN** o `DlBusinessRuleValidator` executa a validação DL no contexto informado
- **AND** o contexto é limpo ao final da requisição

#### Scenario: Auditoria assíncrona
- **WHEN** uma validação DL é executada
- **THEN** um registro é gravado em `dl_validation_log` de forma assíncrona pelo `DlAuditHandler`

#### Scenario: Feature flag desabilitada
- **WHEN** `ia-core.dl.enabled` está desabilitada
- **THEN** as validações DL não são executadas e o `ServiceValidator` existente permanece inalterado
