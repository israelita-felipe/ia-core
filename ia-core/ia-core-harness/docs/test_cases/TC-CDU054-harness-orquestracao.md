# TC-CDU054 - Harness de Orquestracao Multiagente

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-054-Harness-de-Orquestracao-Multiagente

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-054-Harness-de-Orquestracao-Multiagente |
| Modulo | ia-core-harness |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-CDU054-001: Fluxo Principal - Atualizacao de state.json

**Cenario:** Verificar que o state.json eh atualizado com checkpoint da fase especificar_aup.

**Pre-condicoes:**
- state.json existente no repositorio ia-core-harness
- Panorama de codigo (panorama_codigo) populado

**Passos:**
1. Ler o state.json atual
2. Verificar que fase_atual esta como "especificar_aup"
3. Adicionar checkpoint T-009 com descricao da tarefa do Analista
4. Atualizar contadores de CDU/TC/RN criados
5. Salvar o state.json atualizado

**Resultado Esperado:**
- state.json contem checkpoint T-009
- fase_atual mantida como "especificar_aup"
- Contadores de CDU/TC/RN atualizados

**Referencia CDU:** UC-054-Harness-de-Orquestracao-Multiagente
**Regra de negocio:** RN-CONFIG

### TC-CDU054-002: Fluxo de Excecao - state.json Invalido

**Cenario:** Verificar o tratamento quando o state.json esta ausente ou invalido.

**Pre-condicoes:**
- Repositorio ia-core-harness acessível

**Passos:**
1. Tentar ler um state.json ausente ou com JSON invalido
2. Verificar que o sistema trata a falha adequadamente

**Resultado Esperado:**
- Erro claro reportado sobre state.json ausente ou invalido
- Nenhuma atualizacao parcial feita em estado corrompido
- Sistema permanece em estado consistente

**Referencia CDU:** UC-054-Harness-de-Orquestracao-Multiagente
**Regra de negocio:** RN-CONFIG
