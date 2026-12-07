---
status: accepted
date: 2026-12-05
decision-makers:
  - Equipe de Arquitetura
consulted:
  - Time de Desenvolvimento
informed:
  - Todos os desenvolvedores do harness
---

# ADR-066: Usar OpenSpec para Especificação de Mudanças

## Status

✅ Aceito

## Contexto e Problema

O harness ia-core-harness e seus módulos precisam de um processo estruturado para documentar, propor, revisar e implementar mudanças arquiteturais e funcionais. As decisões e especificações ficam dispersas em documentos Markdown, conversas e anotações, sem rastreabilidade formal entre proposta, design, tarefas e implementação.

## Drivers de Decisão

- Necessidade de rastrear decisões e mudanças ao longo do tempo
- Falta de repositório estruturado para proposal, specs, design e tasks
- Dificuldade de manter coerência entre documentação e código implementado
- Necessidade de revisão formal antes da implementação
- Integração com ferramentas de IA para executar workflows de forma confiável

## Opções Consideradas

### Opção A: Documentos avulsos em `docs/`

**Prós:**
- Sem curva de aprendizado
- Flexibilidade total

**Contras:**
- Sem estrutura padronizada
- Falta de rastreabilidade entre proposal, design e tasks
- Dificuldade de revisão e auditoria

### Opção B: ADRs isolados para cada mudança

**Prós:**
- Formal e leve

**Contras:**
- ADR registra a decisão, mas não o plano de execução detalhado
- Não captura requisitos funcionais de forma estruturada

### Opção C: OpenSpec

**Prós:**
- Workflow completo: proposal → specs → design → tasks → implementation → archive
- Estrutura versionada e rastreável
- Suporte nativo a schemas e validação
- Skills assistidas por IA para reduzir erros humanos

**Contras:**
- Requer CLI e configuração inicial
- Curva de aprendizado

## Resultado da Decisão

Todas as mudanças de comportamento, estrutura ou funcionalidade do harness ia-core-harness MUST ser especificadas usando o **OpenSpec** antes da implementação.

O OpenSpec será o repositório central de planejamento, contendo:

- `openspec/`: diretório raiz com `config.yaml`, `changes/`, `specs/` e `archive/`
- `changes/<nome>/`: `.openspec.yaml`, `proposal.md`, `design.md`, `tasks.md`, `cdu/`, `rn/`, `test-cases/`
- Skills do OpenSpec instaladas em `.agents/skills/` para execução assistida por IA

A decisão de implementar uma mudança só poderá começar após os artefatos de especificação estarem criados e validados.

## Consequências

### Positivas

- Especificação única fonte da verdade antes de codificar
- Redução de ambiguidades e retrabalho
- Histórico de decisões arquiteturais e funcionais
- Integração com agentes de IA para criar, continuar e aplicar changes
- Validação de conformidade antes da implementação

### Negativas

- Overhead inicial para criar e manter artefatos
- Dependência de ferramenta externa (OpenSpec CLI)

## Confirmação de Implementação

- OpenSpec CLI instalado no projeto
- Skills do OpenSpec adicionadas em `.agents/skills/`
- Estrutura inicial criada em `openspec/`
- O `harness-preflight-check` valida a integridade do OpenSpec antes de iniciar o diálogo

## Referências

1. OpenSpec: https://github.com/Fission-AI/OpenSpec
2. ADR-053: CDU para Documentação de Casos de Uso
3. ADR-054: RN para Regras de Negócio
4. ADR-102: Separação de Responsabilidades entre AUP e OpenSpec