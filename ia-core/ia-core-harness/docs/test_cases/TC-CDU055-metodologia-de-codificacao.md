# TC-CDU055 - Gate de metodologia de codificação

## Metadados
- CDU vinculado: UC-055
- Regra de negócio: RN-HARNESS-001
- Módulo: ia-core-harness
- Change: `2026-12-05-gate-codificacao-metodologia`
- Status: Approved

## Cenário 1: implementação com evidência completa
**Dado** uma task OpenSpec aprovada, artefatos AIUP relevantes, stack/ADRs
identificados e Alethe global válido quando houver delegação  
**Quando** o implementador registra evidências Reversa, executa TDD conforme a
stack e entrega resultados para revisão  
**Então** o revisor verifica os critérios metodológicos, testes/checks e diff
antes de aprovar a task.

## Cenário 2: task sem evidência de domínio
**Dado** uma task sem referência a requisitos AIUP necessários ou com regra/
decisão bloqueante ausente  
**Quando** o implementador inicia a análise  
**Então** nenhum código é alterado e o artefato/decisão faltante é encaminhado ao
workflow responsável.

## Cenário 3: delegação fora do Alethe global
**Dado** uma tarefa que requer worker  
**Quando** o brief não tem classificação, escolhe provider/modelo diretamente,
permite aninhamento ilimitado ou autoriza commit do worker  
**Então** o despacho é rejeitado até que cumpra a política Alethe.

## Cenário 4: remoção do gate metodológico
**Dado** uma instalação sem a regra canônica ou sem vínculo em uma persona
obrigatória  
**Quando** `scripts/harness-health.sh` é executado contra a raiz do harness  
**Então** retorna código diferente de zero e identifica o gate metodológico como
falha.

## Cenário 5: task concluída atualiza o progresso em tempo real
**Dado** uma task registrada como `in_progress` em `state.json.change_tracking` e ainda aberta em `tasks.md`

**Quando** o implementador conclui a task com evidência usando `update_change_task.py`

**Então** `state.json.change_tracking` registra `done` e a checkbox correspondente em `tasks.md` passa a concluída; divergência bloqueia a prontidão.

## Cenário 6: artefato AIUP inválido bloqueia a implementação
**Dado** uma change que referencia UC/RN/TC ausente, inválido ou não aprovado  
**Quando** `validate_change_readiness.py` é executado antes do código  
**Então** retorna falha identificando o artefato e a implementação não inicia.

## Cenário 7: arquivamento exige consentimento
**Dado** todas as tasks concluídas e as validações/testes finais aprovados  
**Quando** o usuário ainda não aprovou explicitamente o arquivamento  
**Então** `archive_change.py` recusa a operação e mantém a change ativa.

## Cenário 8: Alethe sem worker elegível
**Dado** runner global ausente, política inválida ou nenhum worker permitido disponível  
**Quando** o preflight Alethe é executado  
**Então** reporta bloqueio e não usa worker/provider direto como fallback.

---
*Documento canônico AIUP; OpenSpec changes devem referenciar este arquivo.*
