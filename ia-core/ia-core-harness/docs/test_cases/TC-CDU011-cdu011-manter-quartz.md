# TC-CDU011 - CDU011-Manter-Quartz

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: CDU/CDU011-Manter-Quartz/README.md

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | CDU011-Manter-Quartz |
| Módulo | ia-core |
| Versão | 1.0 |
| Status | Proposed |

## Cenários de Teste

### TC-CDU011-001: Fluxo Principal - CDU011-Manter-Quartz

**Cenário:** Verificar o fluxo principal do caso de uso CDU011-Manter-Quartz.

**Pré-condições:**
- Sistema ia-core em execução
- Usuário autenticado (quando aplicável)

**Passos:**
1. Acessar a funcionalidade de CDU011-Manter-Quartz
2. Executar o fluxo principal descrito no CDU/CDU011-Manter-Quartz/README.md
3. Verificar que a operação é concluída com sucesso

**Resultado Esperado:**
- A operação é concluída conforme especificado no CDU
- Nenhum erro é lançado

**Referência CDU:** CDU011-Manter-Quartz

### TC-CDU011-002: Fluxo de Exceção - CDU011-Manter-Quartz

**Cenário:** Verificar o tratamento de exceções no caso de uso CDU011-Manter-Quartz.

**Pré-condições:**
- Sistema ia-core em execução

**Passos:**
1. Tentar executar CDU011-Manter-Quartz com dados inválidos ou ausentes
2. Verificar que o sistema trata a exceção adequadamente

**Resultado Esperado:**
- Exceção é tratada com mensagem clara
- Sistema permanece em estado consistente

**Referência CDU:** CDU011-Manter-Quartz
