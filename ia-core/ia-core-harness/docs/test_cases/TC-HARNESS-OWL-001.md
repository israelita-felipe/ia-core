# TC-HARNESS-OWL-001 - Validação de Ontologia Estrutural

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-001.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-001 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-001-001: Ontologia carrega como OWL 2 DL válida

**Cenário:** Verificar que `harness-estrutura.owl` carrega sem erros no OWL API.

**Pré-condições:**
- Arquivo `harness-estrutura.owl` existe
- Módulo ia-core-llm-service disponível (OWL API + OpenLlet)

**Passos:**
1. Carregar `harness-estrutura.owl` via OWLOntologyManager
2. Verificar que não há exceção de parsing
3. Verificar que a ontologia está em OWL 2 DL (profilo SROIQ)

**Resultado Esperado:**
- Ontologia carregada com sucesso
- Nenhum erro de parsing
- Perfil OWL 2 DL detectado

**Referência RN:** HARNESS-OWL-001.1

### TC-HARNESS-OWL-001-002: Classes obrigatórias existem na ontologia

**Cenário:** Verificar que todas as classes obrigatórias estão definidas.

**Pré-condições:**
- Ontologia `harness-estrutura.owl` carregada

**Passos:**
1. Consultar classes: Persona, Skill, Fluxo, Fase, Checkpoint, Task, Mudanca, ArtefatoAIUP, ArtefatoOpenSpec, Configuracao, Estado, Rastreabilidade
2. Verificar que cada uma é owl:Class

**Resultado Esperado:**
- Todas as 12 classes existem como owl:Class
- Nenhuma classe obrigatória ausente

**Referência RN:** HARNESS-OWL-001.2

### TC-HARNESS-OWL-001-003: Propriedades objeto existem com domain/range

**Cenário:** Verificar que propriedades objeto relacionam estrutura corretamente.

**Pré-condições:**
- Ontologia `harness-estrutura.owl` carregada

**Passos:**
1. Consultar propriedades: temPersona, temSkill, pertenceAoFluxo, estaNaFase, temCheckpoint, geraTask, produzArtefato, dependeDe, versaoDe
2. Verificar que cada uma tem rdfs:domain e rdfs:range definidos

**Resultado Esperado:**
- Todas as propriedades existem como owl:ObjectProperty
- Cada uma tem domain e range definidos

**Referência RN:** HARNESS-OWL-001.3