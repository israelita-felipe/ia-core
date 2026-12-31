# TC-HARNESS-OWL-004 - Delegação via Alethe Governada por Ontologia

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-004.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-004 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-004-001: Classificação de tarefa antes do despacho

**Cenário:** Verificar que cada tarefa é classificada (baixa/media/alta/critica) antes do despacho Alethe.

**Pré-condições:**
- Tarefa a ser despachada
- Ontologia carregada com classe ClassificacaoTarefa

**Passos:**
1. Classificar a tarefa como `baixa`, `media`, `alta` ou `critica`
2. Registrar classificação na ontologia
3. Despachar via Alethe global apenas após classificação

**Resultado Esperado:**
- Classificação registrada antes do despacho
- Tarefa não despachada sem classificação
- Classificação incluída no brief do worker

**Referência RN:** HARNESS-OWL-004.1

### TC-HARNESS-OWL-004-002: Especialização do worker derivada da ontologia

**Cenário:** Verificar que a especialização do worker vem da ontologia.

**Pré-condições:**
- Tipo de tarefa definido (exploração, implementação, validação, execução)
- Ontologia com mapeamento tipo → especialização

**Passos:**
1. Consultar ontologia para especialização adequada ao tipo de tarefa
2. Verificar que navigator é usado para exploração, editor para implementação, etc.

**Resultado Esperado:**
- Especialização correta selecionada
- Mapeamento tipo→especialização respeitado

**Referência RN:** HARNESS-OWL-004.2

### TC-HARNESS-OWL-004-003: Workers não fazem commit

**Cenário:** Verificar que workers via Alethe não fazem commit.

**Pré-condições:**
- Worker Alethe executando task
- Repositorio com alterações pendentes

**Passos:**
1. Executar task via worker
2. Verificar que nenhum commit é feito pelo worker
3. Verificar que commit é feito apenas por humano ou processo separado

**Resultado Esperado:**
- Nenhum commit pelo worker
- Commit apenas após aprovação humana

**Referência RN:** HARNESS-OWL-004.5