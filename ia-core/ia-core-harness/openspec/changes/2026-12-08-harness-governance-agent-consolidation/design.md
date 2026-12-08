# Design: Governança do estado, Alethe e personas do harness

## Contexto

`state.json` já contém `change_tracking` (schema versão 1), mas os scripts de ciclo usam um `status.json` separado. O Alethe global instalado reporta `backend=skill`, a ordem de providers e os providers instalados; o ambiente atual só reporta Copilot. O validador local exige `workerAllowlist`, campo desconhecido pelo runner. Os perfis `code-implementer`, `codificador` e `java-ia-core-especialista` duplicam implementação e governança, incluindo destinos Alethe fixos que conflitam com a seleção global.

## Decisões

1. `state.json.change_tracking` será a única fonte de progresso por change. As gravações deverão manter a seção de estado integral e falhar de forma fechada quando a estrutura estiver inválida.
2. `validate_alethe.py` consultará `doctor` e `policy show` do runner global. A elegibilidade será a interseção entre `providerOrder` da policy e `installedProviders` do doctor; hints informativos não serão tratados como falha, mas policy inválida/saída inválida/interseção vazia bloquearão o dispatch.
3. O runner global permanece responsável pela seleção de provider/modelo. Copilot será aceito quando constar na policy e estiver instalado; o chamador não fixará provider/modelo nem presumirá que o destino seja gratuito. A capability `free-provider-routing` continua responsável pela fonte de preço dos modelos gratuitos, enquanto `global-alethe-routing` define elegibilidade global.
4. `.agents/agents/codificador.md` será a persona única. Seu conteúdo integrará o papel de implementação, as orientações específicas de Java/ia-core e os gates metodológicos, sem instruções duplicadas ou incompatíveis.
5. Os dois perfis redundantes serão removidos, sem stubs ou aliases. Validadores e documentação passarão a exigir apenas o perfil canônico.
6. A change histórica de segurança e o estado de arquivamento existente serão preservados.

## Componentes afetados

- `scripts/update_change_task.py`, `scripts/validate_change_readiness.py`, `scripts/archive_change.py`, `scripts/harness-health.sh` e seus testes.
- `scripts/validate_alethe.py` e verificações de governança.
- `.agents/agents/`, `.agents/rules/`, `.agents/skills/`, `AGENTS.md` e referências operacionais relacionadas.
- `rastreabilidade/bugs/` e `rastreabilidade/bugs-traceability.md` para o registro causal do defeito; sem mudança de UI.
- Deltas OpenSpec para `global-alethe-routing`, estado de change e catálogo de agentes do harness; a capability de preços dos modelos gratuitos permanece independente.

## Estratégia de validação

- Red/Green para persistência e leitura de `change_tracking`, com teste que prova preservação dos demais campos.
- Casos válidos e negativos para a policy/doctor Alethe, incluindo provider instalado, policy inválida e ausência de interseção.
- Validar que os perfis redundantes foram removidos e que o perfil canônico satisfaz a governança.
- Executar readiness, health check do harness, validações de artefatos e `openspec validate`.