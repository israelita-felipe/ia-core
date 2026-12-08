# Design — Adaptação de Conceitos de Engenharia ao ia-core-harness

## Visão Geral

Este documento descreve o design técnico para a adaptação de conceitos de engenharia ao ia-core-harness, integrando extração de especificações, rastreabilidade e progresso persistido ao fluxo AIUP + OpenSpec + Alethe.

## Arquitetura

### Componentes

| Componente | Responsabilidade | Localização |
|------------|-----------------|-------------|
| state.json | Estado persistido entre sessões | Raiz do projeto |
| config.toml | Configuração da extração | Raiz do projeto |
| plan.md | Plano de exploração | Raiz do projeto |
| rastreabilidade/spec-impact-matrix.md | Matriz spec → código | raiz/rastreabilidade/ |
| rastreabilidade/code-spec-matrix.md | Matriz código → spec | raiz/rastreabilidade/ |
| docs/vision.md | Visão do produto (AIUP) | raiz/docs/ |
| docs/use_cases/ | CDU migrados do OpenSpec | raiz/docs/use_cases/ |
| docs/test_cases/ | TC migrados do OpenSpec | raiz/docs/test_cases/ |
| docs/architecture/decisions/retroativos/ | ADRs extraídos do código | raiz/docs/architecture/decisions/retroativos/ |
| openspec/specs/<modulo>/specification/ | RNs migrados do OpenSpec | raiz/openspec/specs/<modulo>/specification/ |

### Fluxo de Dados

1. **Descoberta**: Explorador mapeia código existente → gera `state.json` com fase `extracao_conhecimento`
2. **Extração**: Extrator de Conhecimento extrai regras, fluxos, decisões → popula `conhecimento/` (temporário, synced para docs/ e openspec/)
3. **Validação**: Validador de Confiança classifica afirmações (🟢🟡🔴) → atualiza `state.json`
4. **Especificação AIUP**: Analista converte para CDU/TC → `docs/use_cases/`, `docs/test_cases/`
5. **Especificação OpenSpec**: Gerador OpenSpec cria spec.md, design.md, tasks.md → `openspec/changes/<change>/`
6. **Implementação**: Codificador implementa tasks via Alethe → código do projeto alvo
7. **Revisão**: CodeReview valida rastreabilidade e confiança → aprova ou rejeita
8. **Sincronização**: Sincronizador de Rastreabilidade atualiza matrizes → `rastreabilidade/`
9. **Consolidação**: CDU/RN/TC migrados para specs consolidadas → `openspec/specs/<modulo>/`

## Interface

### state.json

Campos principais:
- `fase_atual`: fase corrente do fluxo
- `extracao`: status da extração de conhecimento
- `tasks_openspec`: lista de tasks OpenSpec
- `rastreabilidade`: matrizes de rastreabilidade
- `personas`: personas e seus provedores/modelos
- `checkpoints`: histórico de checkpoints para retomada

### Matrizes de Rastreabilidade

`spec-impact-matrix.md`:
| Spec ID | Arquivo de Código | Linha | Nível de Confiança |
|---------|------------------|-------|-------------------|
| SPEC-001 | src/main/java/.../Service.java | 42 | 🟢 |

`code-spec-matrix.md`:
| Arquivo de Código | Spec ID | Nível de Confiança |
|------------------|---------|-------------------|
| src/main/java/.../Service.java | SPEC-001 | 🟢 |

## Integração com Agentes

| Persona | Ferramentas | Saída |
|---------|-------------|-------|
| Explorador | Read, Grep, Glob, List | state.json (fase: extracao_conhecimento) |
| Extrator de Conhecimento | Read, Grep, Glob | Regras, fluxos, decisões extraídas |
| Validador de Confiança | Read | state.json (nível de confiança atualizado) |
| Analista | Read, Write | docs/use_cases/, docs/test_cases/ |
| Gerador OpenSpec | Read, Write | openspec/changes/<change>/ |
| Codificador | Read, Write, Edit, Bash | Código do projeto alvo |
| CodeReview | Read | Aprovação ou rejeição |
| Arquiteto | Read | Validação de ADRs retroativos |
| Sincronizador de Rastreabilidade | Read, Write | rastreabilidade/ |

## Regras de Negócio

- **RB-001**: Toda escrita em código do projeto alvo é proibida para agentes de extração
- **RB-002**: Toda spec deve ter nível de confiança definido
- **RB-003**: Toda spec deve ter entrada em ambas as matrizes de rastreabilidade
- **RB-004**: CDU, RN e TC devem ser migrados para o AIUP após aprovação
- **RB-005**: state.json deve ser persistido antes de qualquer mudança de fase

## Rastreabilidade

- Change: adaptacao-conceitos-engenharia-harware
- Spec: spec.md
- CDU: CDU001-ExtracaoConceitosEngenharia
- RN: RN_ExtracaoConceitos
- TC: TC-ExtracaoConceitos-Engenharia