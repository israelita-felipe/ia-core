# RN-HARNESS-003 - Roteamento pelo Alethe global

## Metadados
- ID: RN-HARNESS-003
- Nome: Roteamento pelo Alethe global
- Severidade: BLOQUEANTE
- Referência CDU: UC-075
- Versão: 1.0.0
- Status: Approved

## Regra
O harness MUST validar a configuração e a disponibilidade usando o runner Alethe global. A elegibilidade de providers MUST ser determinada pela policy global suportada e pelos providers que o runner reporta como instalados. O harness MUST NOT exigir o campo não suportado `workerAllowlist`, fixar provider/modelo por task ou despachar fora do Alethe.

No ambiente validado para esta change, Copilot é elegível quando consta na policy global e é reportado instalado pelo runner. Elegibilidade não significa que o provider ou modelo seja gratuito nem que seu preço seja conhecido; não faça essa afirmação sem fonte de preço autoritativa. A escolha de destino continua sob controle do Alethe.

## Critérios
- A validação consulta `doctor` e `policy show` do runner instalado.
- Uma policy inválida, runner ausente, saída ilegível ou interseção vazia entre providers configurados e instalados bloqueia o dispatch.
- Hints informativos do doctor, como ausência de orçamento padrão, não são tratados como erro quando a policy é válida.
- Nenhum provider/modelo é escolhido pelo brief da task.
- Elegibilidade de provider não é evidência de preço gratuito; preços só são afirmados com fonte autoritativa.

## Nível de confiança
🟢 CONFIRMED (em 2026-12-08, `doctor` e `policy show` reportaram `copilot` instalado e `backend=skill`; `scripts/validate_alethe.py:49-78` valida `providerOrder` contra `installedProviders`; `scripts/test_change_workflow.py:238-283` cobre caso válido, interseção vazia e JSON inválido).

## Rastreabilidade
- CDU: `docs/use_cases/UC-075-governanca-harness-agentes.md`
- TC: `docs/test_cases/TC-CDU075-harness-governance.md`
- Change OpenSpec: `openspec/changes/2026-12-08-harness-governance-agent-consolidation/`