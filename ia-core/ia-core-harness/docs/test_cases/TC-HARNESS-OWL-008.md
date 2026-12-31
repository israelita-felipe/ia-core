# TC-HARNESS-OWL-008 - Estado Físico dos Artefatos (G-011)

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-008.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-008 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-008-001: state.json tem seção stagio_fisico

**Cenário:** Verificar que state.json inclui detecção de estado físico dos artefatos docs/.

**Pré-condições:**
- state.json existente
- Pasta docs/ com subpastas

**Passos:**
1. Verificar se state.json tem seção stagio_fisico
2. Verificar que artefatos docs/use_cases/, docs/business-rules/, docs/test_cases/, etc. são detectados
3. Verificar estado (existe/nao_encontrado)

**Resultado Esperado:**
- Seção stagio_fisico presente em state.json
- Cada artefato docs/ tem estado físico detectado
- Artefatos ausentes marcados como nao_encontrado

**Referência RN:** HARNESS-OWL-008.1

### TC-HARNESS-OWL-008-002: Próximo passo sugerido baseado em arquivos

**Cenário:** Verificar que o próximo passo do fluxo é sugerido com base em existência de arquivos.

**Pré-condições:**
- state.json com stagio_fisico
- Scripts/scripts/detect_estado_fisico.py disponível

**Passos:**
1. Executar detect_estado_fisico.py
2. Verificar que próximo passo é sugerido baseado em arquivos presentes/ausentes

**Resultado Esperado:**
- Próximo passo sugerido baseado em estado físico dos arquivos
- Não baseado apenas em metadados de status

**Referência RN:** HARNESS-OWL-008.2