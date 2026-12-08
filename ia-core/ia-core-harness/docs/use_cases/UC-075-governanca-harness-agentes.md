# UC-075 - Governança do fluxo e catálogo de agentes do harness

## Identificador
UC-075

## Objetivo
Manter o fluxo de implementação do harness consistente com a fonte de progresso em `state.json`, a configuração global real do Alethe e uma persona canônica de implementação.

## Rastreabilidade
- Fonte: solicitação explícita de consolidação dos perfis e correção dos gates do harness
- Artefato OpenSpec: change `2026-12-08-harness-governance-agent-consolidation`
- RN vinculados: RN-HARNESS-002, RN-HARNESS-003, RN-HARNESS-004
- TC vinculado: TC-CDU075

## Atores
- Orquestrador/desenvolvedor do harness
- Agente Codificador
- Alethe global
- Revisor de governança

## Pré-condições
- `state.json` é a fonte canônica do estado do projeto e contém `change_tracking`.
- A configuração global do Alethe e seu runner estão disponíveis para validação.
- Os requisitos da change e as decisões de persona foram aprovados.

## Pós-condições
- O progresso das tasks OpenSpec fica em `state.json.change_tracking`, preservando os demais dados do estado.
- A validação Alethe usa o schema e os providers reportados pelo runner global, sem exigir `workerAllowlist`.
- `codificador.md` reúne as responsabilidades de implementação e especialização Java/ia-core; os perfis redundantes deixam de existir.
- Regras, skills, testes e validadores refletem essas fontes canônicas.

## Fluxo principal
1. Identificar a change e seus artefatos AIUP aprovados.
2. Inicializar e atualizar o progresso da change dentro de `state.json.change_tracking`.
3. Validar o runner Alethe, a policy global e a disponibilidade de pelo menos um provider permitido e instalado.
4. Encaminhar a implementação pela persona canônica `codificador.md`, respeitando Reversa, AIUP, OpenSpec, TDD e Alethe.
5. Validar as referências de governança e sincronizar as tasks, evidências e checkboxes.

## Fluxos alternativos
- **A1 - Nenhuma change ativa:** manter `active_change` vazio e não inferir uma change ativa a partir de arquivos históricos.
- **A2 - Provider elegível disponível:** considerar apenas a interseção entre a ordem de providers da policy global e os providers reportados como instalados pelo Alethe; a escolha continua sendo do Alethe.

## Fluxos de exceção
- **EX-1 - Estado ausente ou inválido:** falhar sem escrita parcial e indicar que `state.json.change_tracking` precisa ser corrigido.
- **EX-2 - Policy/runner inválido ou sem provider elegível instalado:** bloquear o dispatch sem fallback fora do Alethe.
- **EX-3 - Artefato AIUP ausente ou não aprovado:** interromper antes de implementar.

## Regras de negócio
- RN-HARNESS-002: progresso das changes em `state.json.change_tracking`.
- RN-HARNESS-003: roteamento delegado à policy e ao runner global Alethe.
- RN-HARNESS-004: persona única de implementação em `codificador.md`.

## Casos de teste
- TC-CDU075: validação do estado, roteamento Alethe e catálogo canônico de agentes.

## Nível de confiança
🟢 CONFIRMED (o schema `change_tracking` está em `state.json` nas linhas 857-861; a decisão de persona e remoção dos perfis foi confirmada explicitamente pelo usuário; o runner global reporta providers instalados via `doctor` e `probe`).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Change OpenSpec | 2026-12-08-harness-governance-agent-consolidation |