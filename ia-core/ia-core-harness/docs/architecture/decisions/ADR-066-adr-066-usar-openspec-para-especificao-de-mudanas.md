---
adr: ADR-066
title: adr-066:-usar-openspec-para-especificação-de-mudanças
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-066
title: "ADR-066: Usar OpenSpec para Especificação de Mudanças"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-066: Usar OpenSpec para Especificação de Mudanças

## Status

✅ Aceito

## Contexto e Problema

O projeto ia-core e seus módulos precisam de um processo estruturado para documentar, propor, revisar e implementar mudanças arquiteturais e funcionais. Atualmente, as decisões e especificações ficam dispersas em documentos Markdown, conversas e anotações, sem rastreabilidade formal entre proposta, design, tarefas e implementação.

Além disso, o projeto já segue padrões de ADR, Business Rule Chain, Service Validator e outras práticas do ia-core, mas falta um workflow padronizado para transformar uma ideia em artefatos executáveis antes da implementação.

## Drivers de Decisão

- Necessidade de rastrear decisões e mudanças ao longo do tempo.
- Falta de um repositório estruturado para proposal, specs, design e tasks.
- Dificuldade de manter coerência entre documentação e código implementado.
- Necessidade de revisão formal antes da implementação.
- Integração com ferramentas de IA para executar workflows de forma confiável.
- Redução de retrabalho por especificação incompleta ou ambígua.

## Decisão

A partir de agora, todas as mudanças de comportamento, estrutura ou funcionalidade do projeto ia-core e seus módulos devem ser especificadas usando o **OpenSpec** antes da implementação.

O OpenSpec será o repositório central de planejamento do projeto, contendo:

- `../../openspec`: diretório raiz com `config.yaml`, `changes/`, `specs/` e `archive/`.
- `changes/<nome>/`: diretórios de mudanças com `.openspec.yaml`, `proposal.md`, `design.md`, `tasks.md` e, quando aplicável, `specs/**/*.md`.
- Skills do OpenSpec instaladas em `../../.kilo/skills` para execução assistida por IA.

A decisão de implementar uma mudança só poderá começar após os artefatos de especificação estarem criados e validados.

## Opções Consideradas

### Opção A: Manter documentos avulsos em `docs/`

Pros:
- Sem curva de aprendizado.
- Flexibilidade total.

Contras:
- Sem estrutura padronizada.
- Falta de rastreabilidade entre proposal, design e tasks.
- Dificuldade de revisão e auditoria.
- Não escala para múltiplas mudanças simultâneas.

### Opção B: ADRs isolados para cada mudança

Pros:
- Formal e leve.
- Fácil de commitar.

Contras:
- ADR registra a decisão, mas não o plano de execução detalhado.
- Não captura requisitos funcionais/não funcionais de forma estruturada.
- Falta espaço para tarefas de implementação e verificação.

### Opção C: OpenSpec

Pros:
- Workflow completo: proposal → specs → design → tasks → implementation → archive.
- Estrutura versionada e rastreável.
- Suporte nativo a schemas e validação.
- Skills assistidas por IA para reduzir erros humanos.
- Separação clara entre planejamento e implementação.

Contras:
- Requer CLI e configuração inicial.
- Curva de aprendizado para a equipe.
- Overhead de manutenção dos artefatos.

## Consequências

### Positivas

- ✅ Especificação única fonte da verdade antes de codificar.
- ✅ Redução de ambiguidades e retrabalho.
- ✅ Histórico de decisões arquiteturais e funcionais.
- ✅ Integração com agentes de IA para criar, continuar e aplicar changes.
- ✅ Validação de conformidade antes da implementação.
- ✅ Facilita revisões por terceiros e auditoria.

### Negativas

- ❌ Overhead inicial para criar e manter artefatos.
- ❌ Dependência de ferramenta externa (`openspec` CLI).
- ❌ Maior rigor processual pode desacelerar mudanças pequenas.

## Mitigações

- Usar `/openspec-ff-change` para mudanças pequenas e bem compreendidas.
- Usar `/openspec-explore` para discussões prévias antes de formalizar.
- Manter o OpenSpec enxuto: remover ou arquivar changes concluídos.
- Automatizar sincronização de specs quando possível.

## Status de Implementação

🔄 Em Andamento

- OpenSpec CLI instalado no projeto.
- Skills do OpenSpec adicionadas em `../../.kilo/skills`.
- Estrutura inicial criada em `../../openspec`.
- Change `mcasp-conta-contabil` criado como referência inicial.
- Equipe deve adotar o fluxo para novas mudanças a partir desta data.

## Data

2026-08-10

## Revisores

- Israel Araújo (Architect)

## Referências

1. **OpenSpec** - https://github.com/Fission-AI/OpenSpec
2. **ADR-001 ia-core** - Padrão de ADR
3. **ADR-012 ia-core** - Testing Patterns
4. **ADR-018 ia-core** - Business Rule Chain Pattern
5. **ADR-019 ia-core** - Service Validator Pattern
