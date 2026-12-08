# TC-CDU014 - CDU014-Manter-Scheduler

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: CDU/CDU014-Manter-Scheduler/README.md

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | CDU014-Manter-Scheduler |
| Módulo | ia-core |
| Versão | 1.0 |
| Status | Proposed |

## Cenários de Teste

### TC-CDU014-001: Fluxo Principal - CDU014-Manter-Scheduler

**Cenário:** Verificar o fluxo principal do caso de uso CDU014-Manter-Scheduler.

**Pré-condições:**
- Sistema ia-core em execução
- Usuário autenticado (quando aplicável)

**Passos:**
1. Acessar a funcionalidade de CDU014-Manter-Scheduler
2. Executar o fluxo principal descrito no CDU/CDU014-Manter-Scheduler/README.md
3. Verificar que a operação é concluída com sucesso

**Resultado Esperado:**
- A operação é concluída conforme especificado no CDU
- Nenhum erro é lançado

**Referência CDU:** CDU014-Manter-Scheduler

### TC-CDU014-002: Fluxo de Exceção - CDU014-Manter-Scheduler

**Cenário:** Verificar o tratamento de exceções no caso de uso CDU014-Manter-Scheduler.

**Pré-condições:**
- Sistema ia-core em execução

**Passos:**
1. Tentar executar CDU014-Manter-Scheduler com dados inválidos ou ausentes
2. Verificar que o sistema trata a exceção adequadamente

**Resultado Esperado:**
- Exceção é tratada com mensagem clara
- Sistema permanece em estado consistente

**Referência CDU:** CDU014-Manter-Scheduler
