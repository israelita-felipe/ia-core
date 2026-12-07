# Design: Melhorias de Rastreabilidade e Governança SDD

## Abordagem Técnica

Esta change implementa melhorias de governança e rastreabilidade no harness ia-core-harness, focando em automação, documentação de legado e rastreamento de artefatos.

## Arquitetura da Solução

### 1. Automação de Confidence Report

**Script:** `scripts/generate_confidence_report.py`

**Funcionalidades:**
- Escaneia recursivamente `docs/use_cases/`, `docs/business-rules/`, `docs/test_cases/`
- Extrai marcações de confiança (🟢/🟡/🔴) usando regex
- Conta ocorrências por nível e por artefato
- Atualiza `docs/coverage/confidence-report.md` com distribuição e GAPs
- Sincroniza GAPs com `docs/open_questions.md` (adiciona novas questões se necessário)

**Integração:**
- Executado antes de `validate_change_readiness.py` no preflight de implementação
- Pode ser executado manualmente via `python3 scripts/generate_confidence_report.py`

**Dependências:**
- Python 3.9+
- pathlib, re, json (bibliotecas padrão)

### 2. Extração de ADRs Retroativos

**Skill:** `.agents/skills/extract-retroactive-adrs/SKILL.md`

**Processo:**
1. Identifica módulos sem specs em `docs/use_cases/`:
   - `ia-core-communication-*`
   - `ia-core-flyway-*`
   - `ia-core-quartz-*`
   - `ia-core-report`
   - `ia-core-resilience4j`
2. Para cada módulo, executa análise de código:
   - Busca padrões de design (Factory, Builder, Strategy, etc.)
   - Identifica decisões de framework (Spring Boot, Vaadin, Hibernate)
   - Detecta convenções de naming, error handling, logging
3. Gera ADR retroativo em `docs/architecture/decisions/retroativos/`:
   - Segue formato MADR
   - Inclui nível de confiança (🟢/🟡/🔴)
   - Rastreia arquivo de código e linha
4. Atualiza matrizes de rastreabilidade:
   - `rastreability/code-spec-matrix.md`
   - `rastreability/spec-impact-matrix.md`
5. Atualiza tabela de status em `docs/architecture/decisions/retroativos/README.md`

**Critérios de extração:**
- Padrões consistentes em 3+ arquivos → 🟢 CONFIRMED
- Padrões em 1-2 arquivos → 🟡 INFERRED
- Incerteza → 🔴 GAP (registrado em open_questions.md)

### 3. Traceabilidade Causal para Bugs

**Estrutura:** `rastreabilidade/bugs-traceability.md`

**Formato:**
```markdown
## BUG-001: [Título do Bug]

### Metadados
| Campo | Valor |
|-------|-------|
| Reportado em | 2026-12-07 |
| Severidade | Alta/Média/Baixa |
| Status | Open/In Progress/Fixed |

### Rastreabilidade Causal
| Artefato | ID | Caminho | Confiança |
|----------|-----|---------|-----------|
| Spec (UC) | UC-XXX | docs/use_cases/UC-XXX.md | 🟢 |
| Código | - | src/main/java/.../File.java:42 | 🟢 |
| Test | TC-XXX | docs/test_cases/TC-XXX.md | 🟢 |
| Fix | - | src/main/java/.../File.java:45 | 🟢 |

### Descrição
[Descrição do bug, sintomas, impacto]

### Fix Implementado
[Descrição da correção, código alterado]

### Validação
[Teste que verifica o fix, resultado esperado]
```

**Skill:** `.agents/skills/bug-traceability/SKILL.md`

**Funcionalidades:**
- Cria entrada de bug no formato acima
- Rastreia spec relacionada, código afetado, teste que falhou
- Documenta fix implementado
- Validação do fix

**Integração:**
- Invocado quando um bug é reportado
- Pode ser integrado ao fluxo de code review

### 4. Estágio Físico em state.json

**Script:** `scripts/update_physical_stage.py`

**Funcionalidades:**
- Escaneia `docs/use_cases/`, `docs/business-rules/`, `docs/test_cases/`
- Para cada artefato referenciado pela change ativa:
  - Verifica se existe (existe: true/false)
  - Obtém timestamp de modificação (modificado_em)
  - Obtém tamanho em bytes (tamanho_bytes)
  - Lê status do metadados (Approved/Draft/etc.)
- Atualiza seção `estagio_fisico` em `status.json`

**Estrutura em state.json:**
```json
{
  "changes": {
    "2026-12-07-melhorias-rastreabilidade-governanca-sdd": {
      "estagio_fisico": {
        "docs/use_cases/UC-068-confidence-report.md": {
          "existe": true,
          "modificado_em": "2026-12-07T11:00:00Z",
          "tamanho_bytes": 1234,
          "status": "Approved"
        }
      }
    }
  }
}
```

**Integração:**
- Executado automaticamente por `update_change_task.py` quando uma task é concluída
- Pode ser executado manualmente

### 5. Extração de Specs de UI via Visor

**Skill:** `.agents/skills/extract-ui-specs/SKILL.md`

**Processo:**
1. Identifica views Vaadin sem specs em `docs/ui/`:
   - Busca classes `@Route` em `ia-core-*-view/src/main/java/`
   - Compara com lista de specs existentes
2. Para cada view sem spec:
   - Usa ferramenta `/visordocs` (se disponível) ou análise de código
   - Extrai: campos, botões, grids, diálogos, validações, mensagens, navegação
3. Gera arquivo `docs/ui/<UC-ID>-<nome-view>.md`
4. Vincula ao UC correspondente (se existir) ou cria UC novo

**Formato de spec de UI:**
```markdown
# UC-XXX - [Nome da View]

## Identificador
UC-XXX

## Objetivo
[Descrição do propósito da view]

## Componentes
### Campos
- [Campo]: tipo, validação, tradução
- [Campo]: tipo, validação, tradução

### Botões
- [Botão]: ação, navegação
- [Botão]: ação, navegação

### Grids
- [Grid]: colunas, dados, ações

### Diálogos
- [Dialog]: campos, validações, ações

## Validações
- [Validação 1]: descrição
- [Validação 2]: descrição

## Mensagens
- [Mensagem]: contexto, tradução

## Navegação
- [Ação]: destino
- [Ação]: destino

## Nível de confiança
🟢 CONFIRMED (extraído de [arquivo:linha])

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Módulo | ia-core-*-view |
```

### 6. Extração de Specs de Banco de Dados

**Skill:** `.agents/skills/extract-database-specs/SKILL.md`

**Processo:**
1. Executa skill `reverse-engineer` para gerar entity model e ERD
2. Extrai DDL de migrations Flyway:
   - `ia-core-*/src/main/resources/db/migration/V*.sql`
3. Documenta:
   - Tabelas, colunas, tipos, constraints
   - Índices, chaves estrangeiras
   - Triggers (se existirem)
   - Procedures (se existirem)
4. Gera arquivo `docs/database/<entidade>.md`

**Formato de spec de banco:**
```markdown
# [Entidade]

## DDL
```sql
[DDL da tabela]
```

## Colunas
| Coluna | Tipo | Constraint | Descrição |
|--------|------|------------|-----------|
| [col] | [tipo] | [PK/FK/NOT NULL] | [desc] |

## Índices
| Índice | Colunas | Tipo | Descrição |
|--------|---------|------|-----------|
| [idx] | [cols] | [UNIQUE/BTREE] | [desc] |

## Chaves Estrangeiras
| FK | Tabela Ref | Coluna Ref | Ação |
|----|------------|-------------|------|
| [fk] | [table] | [col] | [CASCADE/RESTRICT] |

## Triggers
[Descrição de triggers se existirem]

## Procedures
[Descrição de procedures se existirem]

## Rastreabilidade
- UC: UC-XXX
- Migration: VXXX__descricao.sql

## Nível de confiança
🟢 CONFIRMED (extraído de migration)
```

### 7. Documentação em AGENTS.md

**Atualizações:**
- Adicionar seção "SDD Maturity Level" em "Conventions"
- Adicionar subseção "Separação de Responsabilidades" em "AIUP, OpenSpec e metodologia de codificação"
- Adicionar gate de confiança em `.agents/rules/coding-methodology-governance.md`

## Ordem de Implementação

1. **Fase 1: Infraestrutura de Rastreabilidade**
   - Script `generate_confidence_report.py`
   - Script `update_physical_stage.py`
   - Atualização de `coding-methodology-governance.md`

2. **Fase 2: Documentação de Legado**
   - Skill `extract-retroactive-adrs`
   - Execução em módulos sem specs
   - Atualização de matrizes de rastreabilidade

3. **Fase 3: Traceabilidade de Bugs**
   - Estrutura `bugs-traceability.md`
   - Skill `bug-traceability`

4. **Fase 4: Specs de UI e Banco**
   - Skill `extract-ui-specs`
   - Skill `extract-database-specs`
   - Execução em views e migrations

5. **Fase 5: Documentação**
   - Atualização de `AGENTS.md`
   - Atualização de relatório de avaliação

## Dependências

- Python 3.9+ para scripts
- Skill `reverse-engineer` já existente
- Ferramenta `/visordocs` (opcional, fallback para análise de código)
- OpenQuestions skill já existente

## Riscos e Mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Extração de ADRs retroativos gerar muitos falsos positivos | Média | Média | Revisão manual antes de aprovar ADRs |
| Script de estágio físico ser lento em repositórios grandes | Baixa | Baixa | Cache de timestamps, execução incremental |
| Specs de UI via Visor não disponível | Média | Média | Fallback para análise de código |
| Bugs traceability não ser adotado pela equipe | Média | Alta | Integração com fluxo de code review |

## Critérios de Sucesso

- Confidence report gerado automaticamente com dados reais
- Pelo menos 5 ADRs retroativos extraídos e aprovados
- Estrutura de bugs-traceability criada e documentada
- Estágio físico rastreado para todos os artefatos da change
- Pelo menos 3 specs de UI extraídas
- Pelo menos 2 specs de banco extraídas
- AGENTS.md atualizado com seções de SDD maturity
- Todos os scripts testados e com testes unitários
