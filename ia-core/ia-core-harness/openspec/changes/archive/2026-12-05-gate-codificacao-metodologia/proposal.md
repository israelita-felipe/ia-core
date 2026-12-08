# Proposal: Gate obrigatório da metodologia de codificação

## Why

O harness registra o fluxo OpenSpec, AIUP, Reversa e Alethe em documentos distintos, mas o agente de implementação pode tratar a task OpenSpec como processo completo e ignorar a exploração do código existente, os artefatos AIUP, a stack e a revisão metodológica. Há instruções contraditórias sobre onde ficam CDU/RN/TC e sobre escrever testes antes ou depois do código.

## What Changes

- Definir uma regra obrigatória e transversal para implementação, correção e refatoração, integrando Reversa, AIUP e Alethe sem substituir OpenSpec.
- Aplicar a regra aos agentes de orquestração, implementação e revisão; exigir que o revisor rejeite implementações sem evidências do gate.
- Alinhar a governança e as skills para que AIUP mantenha requisitos, casos de uso, regras de negócio, casos de teste e stack; OpenSpec mantenha o plano/change de implementação.
- Adicionar validação executável no health check para detectar remoção ou desassociação da regra.
- Registrar início/conclusão/evidência de cada task em `status.json`, sincronizando sua checkbox em `tasks.md`.
- Exigir UC/RN/TC AIUP aprovados e estruturalmente válidos, além de validação OpenSpec, antes do código.
- Validar disponibilidade do runner Alethe global e exigir aprovação explícita do usuário antes de arquivar a change.

## Capabilities

### New Capabilities
- `coding-methodology-gate`: validação obrigatória da metodologia antes e depois de alterar código.

## Impact

Afeta instruções canônicas do harness, personas de agente, skills de ciclo e scripts de validação. Não altera runtime nem dependências do ia-core.
