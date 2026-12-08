# Design: Gate obrigatório da metodologia de codificação

## Decisões

1. A regra canônica fica em `.agents/rules/coding-methodology-governance.md`, pois o instalador já replica regras para os adaptadores de agentes.
2. `AGENTS.md` anuncia o gate como convenção global; as personas de orquestração, codificação e revisão o referenciam diretamente para reduzir a chance de uma skill opcional ser ignorada.
3. AIUP é dono dos artefatos de domínio e da descrição da stack em `docs/`; OpenSpec é dono do fluxo e das tasks de implementação. Uma task OpenSpec não é evidência suficiente para iniciar ou aprovar código.
4. O percurso Reversa vira checklist de evidências (reconhecer, escavar, interpretar, gerar, revisar), não um novo agente ou um fluxo paralelo.
5. O health check valida presença e vinculação dos critérios documentais por um script Python pequeno, sem tentar inferir qualidade semântica do código.
6. Alethe mantém sua skill/regra global e a allowlist já configurada; nenhuma cópia local ou provider é adicionada.
7. `status.json` é o registro operacional por change/task; `state.json` permanece o estado global do AIUP. A ferramenta de progresso mantém os dois formatos sem substituir o estado global.
8. Um preflight executável valida CLI OpenSpec, referências/padrões/aprovação UC/RN/TC e sincronização tasks/status; falha bloqueia a implementação.
9. O health check testa a configuração/runner/worker Alethe sem disparar chamadas externas. O despacho usa apenas o runner global e aguarda resultados.
10. Arquivamento fica atrás de uma resposta explícita do usuário e do wrapper de arquivo; aprovação registrada não apaga o histórico.

## Fluxo de execução

`Reversa` → `UC/RN/TC criados e aprovados` → `OpenSpec planejado e status inicializado` → `preflight OpenSpec+AIUP` → `status in_progress` → `Alethe/Red-Green-Refactor` → `tasks.md+status.json done com evidência` → `revisão/testes` → `pergunta de autorização` → `archive wrapper`.

Se artefato, decisão ou evidência necessária faltar, o agente deve parar e solicitar a resolução apropriada; não deve preencher o gap por suposição.
