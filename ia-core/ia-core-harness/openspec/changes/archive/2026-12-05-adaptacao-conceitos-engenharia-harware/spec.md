# Especificação — Adaptação de Conceitos de Engenharia ao ia-core-harness

## Versão
1.0.0

## Contexto

O ia-core-harness utiliza OpenSpec para especificar mudanças (proposal, design, spec, tasks) e AIUP para documentação de casos de uso e teste. No entanto, não há suporte para extração de especificações a partir de código existente, nem rastreabilidade persistida entre sessões.

## Requisitos Funcionais

### RF-001: Persistência de Estado entre Sessões
O sistema DEVE manter um arquivo `state.json` na raiz do projeto que registre:
- Fase atual do fluxo
- Última atualização
- Tasks OpenSpec pendentes e em andamento
- Provider por tarefa
- Aprovações de code review
- Matriz de rastreabilidade (specs sem código, código sem spec, testes sem spec, specs sem teste)
- Personas e seus provedores/modelos
- Checkpoints para retomada

### RF-002: Rastreabilidade Bidirecional
O sistema DEVE manter matrizes de rastreabilidade:
- `rastreabilidade/spec-impact-matrix.md`: qual especificação impacta qual arquivo de código
- `rastreabilidade/code-spec-matrix.md`: qual arquivo de código corresponde a qual especificação

### RF-003: Nível de Confiança nas Especificações
Toda afirmação na especificação DEVE ser classificada com um dos níveis:
- 🟢 CONFIRMED: extraída diretamente do código com arquivo e linha
- 🟡 INFERRED: deduzida de padrões, pode estar incorreta
- 🔴 GAP: não determinável do código, requer validação humana

### RF-004: Não Destrutividade
O extrator NUNCA DEVE modificar ou excluir arquivos existentes do projeto alvo. Toda escrita fica restrita a `docs/`, `openspec/`, `state.json`, `config.toml`, `plan.md`, `rastreabilidade/`.

### RF-005: Migração de CDU/RN/TC para AIUP
CDU, RN e TC DEVEM ser migrados do OpenSpec (`openspec/changes/<change>/cdu/`, `rn/`, `test-cases/`) para o AIUP:
- CDU → `docs/use_cases/`
- RN → `openspec/specs/<modulo>/specification/`
- TC → `docs/test_cases/`

### RF-006: Fluxo de Extração
O fluxo DEVE seguir as fases:
1. descricao
2. extracao_conhecimento
3. validacao_confianca
4. especificar_aup
5. gerar_openspec
6. implementar
7. code_review
8. sincronizar_rastreabilidade
9. aprovado

## Requisitos Não Funcionais

### RNF-001: Health Check
O harness DEVE passar no `harness-health.sh` com status HARNESS SAUDAVEL após a implementação.

### RNF-002: Cobertura de Rastreabilidade
Toda especificação gerada a partir de código existente DEVE ter entrada em ambas as matrizes de rastreabilidade.

### RNF-003: Controle de Sessão
O orquestrador DEVE pausar entre agentes e aguardar confirmação explícita (`CONTINUAR`) antes de avançar.

## Dependências

- openspec (CLI instalado)
- aiup (marketplace clonado em ~/.aiup/marketplace)
- alethe (workspace de skills)
- ia-core-harness (repositório atual)

## Rastreabilidade

- Change: adaptacao-conceitos-engenharia-harware
- CDU: CDU001-ExtracaoConceitosEngenharia
- RN: RN_ExtracaoConceitos
- TC: TC-ExtracaoConceitos-Engenharia