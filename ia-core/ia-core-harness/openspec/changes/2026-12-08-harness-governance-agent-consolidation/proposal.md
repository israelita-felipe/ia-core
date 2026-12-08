# Proposal: Corrigir governança do harness e consolidar personas

## Por que

O harness ainda valida uma chave `workerAllowlist` que o Alethe instalado rejeita, enquanto a policy global válida usa `providerOrder` e o runner expõe os providers instalados por `doctor`/`probe`. Em paralelo, scripts e instruções de ciclo OpenSpec esperam um `status.json` separado, embora o estado canônico já tenha `change_tracking` dentro de `state.json`. As três personas de implementação também se sobrepõem e apresentam regras conflitantes.

## O que muda

- Migrar readiness, atualização de tasks, arquivamento, health check e testes para `state.json.change_tracking`, preservando os outros campos do estado.
- Validar Alethe pela CLI/schema global instalado, usando a policy suportada e a interseção com providers instalados; separar a elegibilidade global da especificação de preços dos modelos gratuitos. Copilot será elegível conforme decisão explícita do usuário, sem fixar destino em cada task nem declarar preço sem fonte autoritativa.
- Consolidar `code-implementer.md` e `java-ia-core-especialista.md` em `.agents/agents/codificador.md` e remover os perfis antigos, conforme escolha explícita do usuário.
- Atualizar regras, skills, validadores e documentação que dependam dos arquivos removidos ou dos formatos antigos.
- Registrar a rastreabilidade causal do defeito no diretório `rastreabilidade/bugs/` e manter `rastreabilidade/bugs-traceability.md` atualizado; o plano visual será N/A por não haver superfície de UI.

## Fora de escopo

- Não alterar nem arquivar a change histórica `2026-12-07-bugfix-seguranca-ia-core`.
- Não criar um campo `workerAllowlist` não suportado nem modificar a policy global atual, que foi validada pelo doctor.
- Não alterar módulos de produção Java do framework ia-core.