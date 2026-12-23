# Spec Delta

## Purpose

Ontologia OWL 2 DL de raciocínio temporal sobre eventos de auditoria do ia-core: intervalos, instantes, eventos, sequências e durações, com os 13 relacionamentos da Álgebra de Allen, validação SHACL, geração automática de eventos a partir de `LogOperation` e `LgpdAuditAccess`, consultas SPARQL temporais, linha do tempo por entidade e validação de prazos de compliance.

## ADDED Requirements

### Requirement: Ontologia temporal-audit.owl

A ontologia `temporal-audit.owl` MUST definir, na URI base `http://ia-core.org/audit/temporal#`, as classes temporais (`:IntervaloTemporal`, `:InstanteTemporal`, `:EventoTemporal`, `:SequenciaEventos`, `:Duracao`, `:TipoEvento`), os tipos de evento e as propriedades de tempo, com `:EventoTemporal` como subclasse de `:InstanteTemporal`.

#### Scenario: Evento temporal tipado
- **WHEN** um `:EventoTemporal` é criado
- **THEN** ele possui `:ocorreEm` com um `xsd:dateTime`
- **AND** possui `:temTipo` apontando para um dos tipos `:CRIACAO`, `:ATUALIZACAO`, `:EXCLUSAO`, `:CONSULTA`, `:ACESSO_LGPD`, `:REVOGACAO_CONSENTIMENTO` ou `:SOLICITACAO_TITULAR`
- **AND** as propriedades `:temInicio`, `:temFim`, `:temDuracao`, `:precede`, `:sucedidoPor` e `:temIntervalo` estão disponíveis na ontologia

#### Scenario: Intervalo com início e fim
- **WHEN** um `:IntervaloTemporal` é registrado
- **THEN** `:temInicio` e `:temFim` estão preenchidos
- **AND** `:temDuracao` é derivável do intervalo

### Requirement: Álgebra de Allen completa

A ontologia MUST suportar os 13 relacionamentos de Allen entre `:EventoTemporal` (`:antesDe`, `:depoisDe`, `:encontra`, `:encontradoPor`, `:sobrepoe`, `:sobrepostoPor`, `:inicia`, `:iniciadoPor`, `:termina`, `:terminadoPor`, `:contem`, `:contidoEm`, `:igualA`). O `AllenAlgebraReasoner` MUST inferir esses relacionamentos a partir dos timestamps usando o raciocinador Openllet.

#### Scenario: Eventos consecutivos
- **WHEN** dois eventos possuem timestamps em que o fim de um coincide com o início do outro
- **THEN** o reasoner infere `:encontra` entre eles

#### Scenario: Evento dentro de janela
- **WHEN** um evento ocorre dentro do intervalo de uma janela de manutenção
- **THEN** o reasoner infere `:contidoEm` entre o evento e o intervalo

### Requirement: Validação SHACL das constraints temporais

A ontologia MUST definir as shapes `:IntervaloValidoShape` (início antes do fim, ambos obrigatórios), `:PrecedenciaNaoCiclicaShape` (precedência não cíclica) e `:EventoTemporalShape` (`:ocorreEm` obrigatório). As regras de negócio TEMP-001 a TEMP-005 MUST ser validadas: início antes do fim, precedência acíclica, evento com timestamp, duração positiva e `:CRIACAO` precedendo `:ATUALIZACAO` na mesma entidade.

#### Scenario: Intervalo inválido
- **WHEN** um `:IntervaloTemporal` possui fim anterior ao início
- **THEN** a validação SHACL reporta violação de `:IntervaloValidoShape`

#### Scenario: Precedência cíclica
- **WHEN** a cadeia de `:precede` forma um ciclo
- **THEN** a validação SHACL reporta violação de `:PrecedenciaNaoCiclicaShape`

### Requirement: Geração automática de eventos temporais

O `TemporalEventGenerator` MUST escutar eventos de persistência de `LogOperation` e `LgpdAuditAccess` e criar indivíduos `:EventoTemporal` com `:ocorreEm` e `:temTipo` correspondentes, ligados ao evento de origem por `prov:wasDerivedFrom`. Para eventos relacionados da mesma entidade, o gerador MUST produzir os relacionamentos de Allen correspondentes (por exemplo, criação → atualização → exclusão).

#### Scenario: Evento derivado de LogOperation
- **WHEN** uma `LogOperation` é persistida
- **THEN** um `:EventoTemporal` é criado com `:ocorreEm` igual ao timestamp da operação
- **AND** o evento é ligado à origem por `prov:wasDerivedFrom`

#### Scenario: Sequência de eventos da entidade
- **WHEN** uma entidade acumula criação, atualização e exclusão
- **THEN** os eventos temporais correspondentes são relacionados pela Álgebra de Allen em ordem cronológica

### Requirement: Consultas SPARQL temporais e linha do tempo

O `TemporalQueryService` MUST oferecer consultas pré-definidas para eventos em um intervalo de tempo, eventos que precedem um evento, eventos que se sobrepõem a um intervalo, duração entre criação e exclusão e sequência de eventos de uma entidade. O `TimelineGenerator` MUST gerar a linha do tempo de uma entidade ordenada por `:ocorreEm`, incluindo tipos de evento e relacionamentos de Allen.

#### Scenario: Consulta por intervalo
- **WHEN** a consulta de eventos em intervalo é executada para dezembro de 2026
- **THEN** apenas eventos com `:ocorreEm` dentro do intervalo são retornados
- **AND** o resultado é ordenado por timestamp

#### Scenario: Linha do tempo da entidade
- **WHEN** a linha do tempo de uma entidade é solicitada
- **THEN** os eventos aparecem ordenados por `:ocorreEm`
- **AND** cada evento traz seu tipo e relacionamentos de Allen

### Requirement: Validação de compliance temporal

O `TemporalComplianceValidator` MUST validar os prazos de compliance sobre a ontologia temporal: geração de ROPA a cada 12 meses, renovação de consentimento a cada 24 meses e retenção conforme `:temDuracao`. O resultado MUST ser um `ComplianceReport` com as violações encontradas e os prazos próximos do vencimento.

#### Scenario: ROPA vencido
- **WHEN** o último ROPA registrado tem mais de 12 meses
- **THEN** o relatório contém uma violação de prazo de ROPA

#### Scenario: Prazo próximo
- **WHEN** um consentimento vence nos próximos dias
- **THEN** ele é listado nos prazos próximos do relatório
