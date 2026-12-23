# Refinamento das changes de ontologia

> Escopo: `ia-core-ontology-agent-orchestration`, `ia-core-ontology-harness-governance`, `ia-core-ontology-llm-bridge`, `ia-core-ontology-temporal-reasoning`, `owl-audit-lgpdaudit`, `owl-audit-logoperation`.
> `dl-business-rules-validation` também usa OWL 2 DL, mas não está neste lote.
> Verificação feita contra o código de `/home/israel/git/ia-core-apps/ia-core` (2026-12-21) e a revisão de literatura da skill `owl-learning`.

## 1. Verificação de arquitetura (transversal)

Legenda: 🟢 confirmado no código · 🟡 parcial · 🔴 divergente.

| ID | Finding | Evidência real no código | Impacto | Recomendação |
|----|---------|--------------------------|---------|--------------|
| A-01 | Infra OWL já existe | `ia-core-llm-service/src/main/java/com/ia/core/owl/` tem `DefaultOwlService`, `OWLReasoningService`, `OpenlletReasonerService`, `OwlAxiomToFatoradoMapper`, `AxiomVectorPair`; `owlapi 5.5.1` e `openllet 2.6.5` no `pom.xml` pai | `NeuroSymbolicMapper` (llm-bridge) e serviços equivalentes nas demais changes duplicariam o que existe | Reusar `com.ia.core.owl.*`; extrair para um módulo compartilhado |
| A-02 | Jena, SHACL, SPARQL e PROV-O não são dependências | Nenhum `pom.xml` declara Jena/SHACL; só OWL API e Openllet | As 6 changes dependem de libs ausentes; adicionar dependência exige aprovação (AGENTS.md) | Decidir o stack mínimo (ver seção 5) |
| A-03 | `ia-core-harness` não é módulo Java | Não existe `ia-core-harness/src` | harness-governance declara `ia-core-harness/src/main/resources/ontology/...` e pacote `com.ia.core.harness.governance.*`, impossíveis hoje | Mover para um módulo Java (ex.: `ia-core-service` ou novo `ia-core-ontology`) |
| A-04 | Dependência de camada invertida | `ia-core-security-service/pom.xml` não depende de `ia-core-llm-service`; o núcleo OWL está no módulo LLM | As changes de auditoria (security) precisariam depender do módulo LLM para raciocinar | Extrair `ia-core-owl` (ou colocar em `ia-core-service`) e consumir de security sem acoplar a LLM |
| A-05 | Pacotes propostos colidem com os existentes | Existem `com.ia.core.security.service.lgpd.*` e `com.ia.core.security.service.log.operation.*` (com `port`/`adapter`); as changes propõem `...service.audit.lgpd.*` e `...service.audit.logoperation.*` | Dois modelos paralelos para o mesmo domínio | Reusar os pacotes existentes (`service.lgpd`, `service.log.operation`) |
| A-06 | Sobreposição temporal | `ia-core-ontology-temporal-reasoning` e `owl-audit-logoperation` geram OWL a partir de `LogOperation` e modelam Allen duas vezes (13 relações em PT vs 7 `allen:` em EN) | Ontologias e geradores duplicados, divergência garantida | Um dono único (temporal-reasoning) consumido pelo logoperation |
| A-07 | Named graphs inconsistentes | `<http://ia-core.org/agent/orchestration>`, `<http://ia-core.org/harness/governance>`, `<http://ia-core.org/audit/temporal>`, `<lgpd:events>`, `<tenant:{id}:logoperation:events>` | Isolamento multi-tenant e consultas cruzadas imprevisíveis | Padronizar um esquema único (ex.: `urn:ia-core:{tenant}:{domínio}:{grafo}`) |
| A-08 | Dependência entre changes implícita | llm-bridge reusa `harness-governance.owl`, `lgpd-core.owl`, `audit-core.owl`, produzidas por outras changes | Nenhuma ordem de entrega garantida (as `dependencies` antigas foram removidas do `.openspec.yaml`) | Registrar `x-dependencies` e documentar a ordem no proposal |
| A-09 | Erro de nome de tabela | `LGD_AUDIT_OWL_SYNC` (falta o P) em owl-audit-lgpdaudit | Migration e mapeamento JPA inconsistentes | `LGPD_AUDIT_OWL_SYNC` |

Resumo: **3 divergências fortes** (A-03, A-04, A-05), **2 de consistência entre changes** (A-06, A-08) e o restante de governança de dependências.

## 2. Verificação de definições (transversal)

| ID | Finding | Detalhe | Recomendação |
|----|---------|---------|--------------|
| D-01 | Allen em dois vocabulários | temporal-audit usa nomes PT (`antesDe`, `encontra`, ...) sem namespace; logoperation usa `allen:before` (7 de 13, sem inversas) | Uma ontologia temporal canônica, 13 relações com inversas, namespace único (idealmente W3C Time: `time:intervalBefore` etc.) |
| D-02 | SHACL × OWL sem regra de precedência | SHACL é closed-world/validação de dados; OWL 2 DL é open-world/entailment. As specs misturam "SHACL + reasoner" sem dizer qual é normativo | Definir: SHACL valida ABox (dados obrigatórios/consistência local); Openllet valida a TBox; uma regra nunca pode ser implementada só nos dois com semânticas opostas |
| D-03 | "Matriz fatorada" indefinida | `NeuroSymbolicMapper` mapeia "axiomas OWL → representação matricial fatorada", mas `AxiomVectorPair` já define esse par no código | Reusar a definição existente e documentar dim/ordem dos vetores |
| D-04 | Raciocínio temporal em OWL 2 DL | SROIQ não tem operadores temporais nativos; Openllet não entailed relações de Allen | Materializar Allen por regras (SWRL/SPARQL CONSTRUCT) e tratar o reasoner só para consistência da TBox |
| D-05 | Estados e prioridades | `IDLE/BUSY/ERROR/OFFLINE` e `BAIXA/MEDIA/...` listados como "classes" no escopo | Declarar como indivíduos de `EstadoAgente`/`Prioridade`, com `owl:oneOf` se fechado |
| D-06 | Idioma das classes | Mistura PT/EN (`Agente`, `FerramentaLlm` vs `Module`, `LegalBasis`, `Contract`) | Definir idioma do namespace (sugestão: termos técnicos em EN, `rdfs:label` em PT) |
| D-07 | Vocabulário controlado LGPD | `LegalBasis` deve ser indivíduo de vocabulário fechado do Art. 7º, não string livre | Manter enum de indivíduos + SHACL `sh:in` |
| D-08 | Multi-tenancy | `tenantIsolationLevel` NONE/SCHEMA/NAMED_GRAPH/DATABASE sem semântica definida | Definir o que cada nível exige do armazenamento e do auth |
| D-09 | PROV-O parcial | Só logoperation e lgpdaudit citam PROV-O; temporal gera eventos sem proveniência | Reusar PROV-O como base de linhagem em todas as ontologias de auditoria |

## 3. Alinhamento com o estado da arte (literatura da skill `owl-learning`)

| Tema | Estado da arte | Como as changes estão | O que fazer |
|------|----------------|-----------------------|-------------|
| Engenharia de ontologia com LLM | Mateiu & Groza (2023, arXiv 2307.16699): NL→OWL com supervisão humana; Lippolis et al. (2025, arXiv 2503.05388): Ontogenia, geração dirigida por Competency Questions com verificação por reasoner, benchmark contra engenheiros novatos | Nenhuma change define CQs nem um ciclo de verificação reasoner na criação da ontologia | Adotar CQ-first e o loop LLM→reasoner→refino no harness-governance/agentes |
| RAG ontológico | OG-RAG (2024, arXiv 2412.15235): hypergraph grounded na ontologia, +55% recall, +40% correção | llm-bridge faz NL→SPARQL, não recuperação grounded | Avaliar hybrid: SPARQL + recuperação por hypergraph |
| Neuro-simbólico | Surveys 2302.07200 (taxonomia de Kautz) e 2308.04814 (desafios SROIQ) | llm-bridge não declara onde se posiciona (Symbolic[Neuro]? Neuro:Symbolic?) | Declarar o padrão por componente |
| Raciocínio sobre OWL 2 DL | Baobab (2026, arXiv 2608.17741): compilação em SDD, reasoning shortcuts; NeurOWL (2026, arXiv 2607.15776): LLM prevê axiomas ausentes; 2504.07640: LLM→reasoner→refino | `OntologyGuardrail` + `LlmReasonerLoop` está na direção de 2504.07640 | Documentar limites: Openllet materializa, não explica ausência; explicar por justificativas |
| Embeddings | BoxEL (2201.09919), Box²EL (2301.11118), ELBE (2202.14018), survey 2406.10964 | "matriz fatorada" não é um embedding geométrico | Se o objetivo é similitude, usar box embeddings em EL++; se é feature, manter `AxiomVectorPair` |
| Camadas lógicas | LNN (2006.13155), NLRL (1907.00878), correspondência categórica (2508.11647) | Não há camada neural; o mapeamento é só representacional | Deixar claro que não é rede lógica, só features |
| Temporal | Allen 1983 + W3C Time Ontology | Duas modelagens incompatíveis | Uma ontologia temporal, materialização por regras |
| LGPD + proveniência | LGPD art. 7, 11, 30, 33-34, 37; PROV-O | lgpdaudit cobre bem o escopo legal, mas armazena dados pessoais em triplas | Pseudonimizar e aplicar minimização/retenção ao triple store |

Onde as changes estão **à frente** da prática comum: multi-tenancy por named graph e coexistência relacional↔ontológico com tabela de sync são boas decisões de engenharia.

## 4. Fluxo completo por change (panorama)

### 4.1 ia-core-ontology-agent-orchestration

**Entrada:** configuração de agentes/workers (Alethe) + tarefa submetida.
1. **Bootstrap** - `AgentOntologyLoader` carrega `agent-orchestration.owl` no named graph; Openllet materializa a TBox.
2. **ABox de runtime** - agentes, capacidades, ferramentas, prioridades e estados são assertados a partir da configuração.
3. **Submissão** - chega uma `Tarefa` com capacidades requeridas, prioridade e condição.
4. **Match** - `AgentCapabilityMatcher` consulta (SPARQL) agentes com `requerCapacidade ⊑ temCapacidade` e ferramentas disponíveis.
5. **Planejamento** - `TaskPlanner` gera `PlanoExecucao` com `PassoPlano` e `CondicaoPlano`.
6. **Roteamento** - `AgentRouter` escolhe o agente por passo (estado, prioridade, capacidade).
7. **Delegação** - `DelegationRuleEngine` valida `delegarPara` (AGT-003: não OFFLINE).
8. **Transição** - `StateTransitionValidator` valida `IDLE→BUSY→IDLE/ERROR` com SHACL e consistência com o reasoner.
9. **Execução** - worker executa; `Decisao` com resultado é registrada.
10. **Atualização** - ABox recebe novo estado, passo concluído e evento de auditoria.
11. **Falhas** - violação SHACL rejeita a transição; agente vai a `ERROR`; replanejamento.
**Saída:** plano, roteamento por passo e linha do tempo de estados.
**Pontos a fechar:** fonte da ABox (runtime vs config), concorrência na reserva do agente (dois planos pegando o mesmo agente), identidade do agente vinda de Alethe.

### 4.2 ia-core-ontology-harness-governance

**Entrada:** o conjunto de módulos Maven e seus metadados.
1. **Enumeração** - ler `pom.xml` dos módulos e gerar indivíduos `Module` (artifactId, versão, dependências declaradas).
2. **Carga** - `HarnessGovernanceOntologyLoader` carrega `harness-governance.owl`; reasoner infere tipos (`SecurityModule` etc.).
3. **Validação de dependências** - `ModuleDependencyValidator`: SHACL (ciclos, versão, criticality, tenancy, equipe conhecida) + reasoner (classes insatisfatíveis quando duas criticality incompatíveis).
4. **Ordem de deploy** - `DeployOrderCalculator`: ordenação topológica por `dependsOn`; `startupOrder` só desempata (se `startupOrder` violar a topologia, a topologia vence e o conflito é reportado).
5. **Registro em runtime** - `ModuleRegistry` registra os módulos ativos.
6. **Consultas** - `GovernanceSparqlService` responde dependentes, ordem, críticos sem health check, multi-tenancy.
7. **Relatório CI** - violações geram relatório; falha de build apenas com flag.
**Saída:** ordem de deploy, relatório de violações e catálogo de módulos.
**Pontos a fechar:** onde o código mora (harness não tem `src/`), parsing do Maven model, drift de versão.

### 4.3 ia-core-ontology-llm-bridge

**Entrada:** pergunta em linguagem natural (usuário/sistema) + contexto de tenant.
1. **Contexto** - `OntologyAugmentedPrompt` monta o prompt com classes/propriedades relevantes e CQs.
2. **NL→SPARQL** - `LlmToSparqlTranslator` gera a consulta.
3. **Validação da consulta** - sintaxe SPARQL + vocabulário da ontologia + consulta somente-leitura (sem `SERVICE`, `LOAD`, `INSERT`) antes de executar (BRIDGE-001).
4. **Execução** - Jena TDB executa e retorna resultados.
5. **Formatação** - `SparqlToLlmFormatter` converte para o LLM.
6. **Guardrail** - `OntologyGuardrail` valida a resposta contra a ontologia com o reasoner (consistência/entailment); se inconsistente, `LlmReasonerLoop` devolve a explicação ao LLM e repete (limite de ciclos) (BRIDGE-002/004).
7. **CoT** - `ChainOfThoughtOrchestrator` valida cada passo antes do próximo (BRIDGE-003).
8. **Mapeamento** - `NeuroSymbolicMapper` produz representação vetorial/fatorada dos axiomas usados (reusar `AxiomVectorPair`).
9. **Resposta** - devolve resposta validada + consulta + axiomas/justificativas usadas.
**Falhas:** SPARQL inválido (pede correção), consulta proibida (rejeita), reasoner timeout (degrada para resposta sem validação, marcada), limite de ciclos (resposta parcial).
**Pontos a fechar:** segurança do SPARQL (allowlist), definição da "matriz fatorada", grounding via OG-RAG.

### 4.4 ia-core-ontology-temporal-reasoning

**Entrada:** registros persistidos de `LogOperation`/`LgpdAuditAccess` (event-driven).
1. **Geração** - `TemporalEventGenerator` converte cada registro em `EventoTemporal` com `InstanteTemporal`/`IntervaloTemporal`, `temInicio`, `temFim` e tipo (`CRIACAO`, `ATUALIZACAO`, `ACESSO_LGPD`...).
2. **Persistência** - grava no named graph do tenant.
3. **Allen** - `AllenAlgebraReasoner` materializa as 13 relações entre intervalos (regras, não entailment DL).
4. **Consistência** - SHACL: início < fim, precedência acíclica, timestamp obrigatório; reasoner para a TBox.
5. **Consulta** - `TemporalQueryService`: eventos em intervalo, sequência, duração, antecedentes.
6. **Compliance** - `TemporalComplianceValidator`: prazos de ROPA, consentimento e retenção.
7. **Linha do tempo** - `TimelineGenerator` monta a timeline por entidade.
**Saída:** timeline, janelas e alertas de prazo.
**Pontos a fechar:** dono único vs logoperation, retenção/anonymização, volume.

### 4.5 owl-audit-lgpdaudit

**Entrada:** gravação de `LgpdAuditAccess`/`LgpdConsent` no relacional.
1. **Evento** - `LgpdOwlSyncService` recebe o evento de gravação.
2. **Geração** - `LgpdOwlGenerator` cria axiomas (evento, controller, titular, base legal, categorias, finalidade, consentimento, retenção, escopo).
3. **Persistência** - `LgpdOwlRepository` grava no named graph; status em `LGPD_AUDIT_OWL_SYNC`.
4. **Validação** - `LgpdShaclValidator`: base legal do Art. 7º, sensível exige consentimento explícito ou interesse vital (art. 11), consentimento vigente, finalidade, transferência com adequação, minimização.
5. **Consentimento** - `ConsentOwlSync` reflete concessão, revogação, expiração e escopo.
6. **ROPA** - `RopaGenerator` gera o relatório do Art. 30 via SPARQL.
7. **Direitos do titular** - `LgpdDataSubjectRightsService` registra pedido (acesso, eliminação, portabilidade, retificação) e status; eliminação propaga ao triple store preservando linhagem PROV-O.
8. **Transferência internacional** - `LgpdInternationalTransferValidator` verifica mecanismo de adequação.
9. **Falha** - violação SHACL marca a sincronização como falha e alerta; retry idempotente.
**Saída:** grafo LGPD validado, ROPA e atendimento de direitos.
**Pontos a fechar:** typo da tabela, pacote, retenção/minimização no triple store, PII.

### 4.6 owl-audit-logoperation

**Entrada:** gravação de `LogOperation` (relacional + JSON LOB).
1. **Evento** - `LogOperationOwlSyncService` consome a gravação (assíncrono, idempotente).
2. **Geração** - `LogOperationOwlGenerator` cria ABox: operação, ator, tipo, entidade, estados antigo/novo, timestamps.
3. **Proveniência** - liga `prov:Activity`, `prov:Entity`, `prov:Agent`, `prov:wasGeneratedBy`, `prov:wasDerivedFrom`.
4. **Estados** - `EntityState` com versão, `validFrom`/`validTo`, soft delete e motivo.
5. **Allen** - relações temporais entre operações (ver 4.4 para o conflito de vocabulário).
6. **Consultas** - `LogOperationOwlQueryService`: linhagem, janela, anomalia UPDATE sem CREATE, entidades por usuário, soft delete.
7. **Axiomas** - `LogOperationOwlAxiomGenerator` gera axiomas Manchester a partir do `AuditContext`.
8. **Multi-tenant** - `<tenant:{id}:logoperation:events>`.
**Saída:** grafo auditável consultável por SPARQL.
**Pontos a fechar:** pacote, schema do JSON LOB → triplas, volume e retenção.

## 5. Decisões tomadas (2026-12-21)

| # | Decisão | Consequência |
|---|---------|--------------|
| 1 | **Núcleo OWL permanece em `ia-core-llm-service`** | As changes de auditoria (em `ia-core-security-service`) passam a depender do módulo LLM para reusar o núcleo, ou duplicam a infraestrutura. A-04 deixa de ser erro e vira risco aceito que precisa constar no design. |
| 2 | **Stack faseado** | Fase 1: OWL API + Openllet (já no projeto). Fase 2: Jena TDB, SPARQL e SHACL. Cada spec deve dizer o que a Fase 1 entrega sem TDB/SPARQL. |
| 3 | **Artefato temporal compartilhado** | `temporal-audit.owl` é a ontologia temporal canônica (dona: `ia-core-ontology-temporal-reasoning`); `owl-audit-logoperation` e as demais reusam suas classes e as 13 relações de Allen, sem redefinir. |
| 4 | **Named graph padrão** `urn:ia-core:{tenant}:{domínio}:{grafo}` | Substitui `<http://ia-core.org/...>`, `<lgpd:events>` e `<tenant:{id}:...>` nos 6 specs. |
| 5 | **SHACL é complementar** | A semântica normativa é OWL 2 DL; SHACL valida ABox/dados e não substitui o reasoner. |

## 6. O que foi propagado

Aplicado nos `spec.md` das 6 changes: named graph padrão, correção `LGPD_AUDIT_OWL_SYNC`, pacotes alinhados aos existentes (`service.lgpd`, `service.log.operation`, `...agente...`), harness-governance movido para `ia-core-service`, Allen compartilhado em logoperation, e notas de stack faseado/SHACL complementar/estados como indivíduos.

Pendente de propagação para `design.md` e `tasks.md` de cada change: fases do stack, dependência de módulo do núcleo OWL (decisão 1) e fluxo completo por change.

