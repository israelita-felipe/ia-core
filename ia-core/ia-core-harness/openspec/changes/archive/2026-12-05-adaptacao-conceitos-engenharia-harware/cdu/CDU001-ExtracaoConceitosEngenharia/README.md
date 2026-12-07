# CDU001 — Extração de Conceitos de Engenharia

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU001 |
| Nome | Extração de Conceitos de Engenharia |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Orquestrador do harware |
| Status | Proposto |
| Módulos Alvo | ia-core-harness, biblia |
| Change Fonte | adaptacao-conceitos-engenharia-harware |

## Descrição do Caso de Uso

Extrair conceitos de engenharia (regras de negócio implícitas, fluxos de controle, decisões arquiteturais retroativas) a partir de código existente, sem modificá-lo, e converter em especificações operacionais consumíveis por agentes de IA, com rastreabilidade bidirecional spec ↔ código ↔ teste e nível de confiança em cada afirmação.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Explorador | Mapeia estrutura do código existente | Primário |
| Extrator de Conhecimento | Extrai regras, fluxos, decisões implícitas | Primário |
| Validador de Confiança | Classifica nível de confiança (🟢🟡🔴) | Primário |
| Analista | Converte extrações em CDU/TC AIUP | Primário |
| Gerador OpenSpec | Cria spec.md, design.md, tasks.md | Primário |
| Codificador | Implementa tasks via Alethe | Secundário |
| CodeReview | Aprova ou rejeita implementação | Secundário |
| Arquiteto | Valida decisões arquiteturais retroativas | Secundário |
| Sincronizador de Rastreabilidade | Atualiza matrizes spec-código | Secundário |
| Orquestrador | Coordena o fluxo completo | Primário |

## Pré-condições

1. Código existente está disponível no projeto alvo
2. Harness ia-core-harness está instalado e saudável (HARNESS SAUDAVEL)
3. AIUP marketplace está clonado em ~/.aiup/marketplace
4. OpenSpec CLI está instalado

## Pós-condições

### Sucesso
- state.json criado na raiz do projeto com fase `aprovado`
- Matrizes de rastreabilidade criadas em `rastreabilidade/`
- CDU migrados para `docs/use_cases/`
- TC migrados para `docs/test_cases/`
- RN migrados para `openspec/specs/<modulo>/specification/`
- Health check passando (HARNESS SAUDAVEL)

### Falha
- Nenhum arquivo do projeto alvo modificado
- state.json mantém fase anterior
- Erro reportado com detalhes

## Fluxo Principal (Given-When-Then)

### Fluxo 1: Descrição e Configuração Inicial

**Given**: Projeto alvo com código existente e harness instalado

**When**: Orquestrador inicia a change `adaptacao-conceitos-engenharia-harware`

**Then**:
- `state.json` é criado na raiz do projeto com fase `descricao`
- `config.toml` e `plan.md` são criados na raiz
- `docs/vision.md` template é criado

### Fluxo 2: Extração de Conhecimento

**Given**: `state.json` com fase `descricao`

**When**: Extrator de Conhecimento analisa o código existente

**Then**:
- Estrutura de superfície é mapeada (pastas, linguagens, frameworks, dependências, pontos de entrada)
- Módulos são analisados (algoritmos, fluxos de controle, estruturas de dados)
- Regras de negócio implícitas são extraídas com nível de confiança
- Decisões arquiteturais retroativas são identificadas

### Fluxo 3: Validação de Confiança

**Given**: Conhecimento extraído pelo Extrator

**When**: Validador de Confiança revisa cada afirmação

**Then**:
- Cada afirmação recebe nível: 🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP
- Afirmações com nível 🔴 são marcadas para validação humana
- `state.json` é atualizado com fase `validacao_confianca`

### Fluxo 4: Especificação AIUP

**Given**: Conhecimento validado

**When**: Analista converte extrações em CDU e TC

**Then**:
- CDU são criados em `docs/use_cases/`
- TC são criados em `docs/test_cases/`
- Rastreabilidade spec-código é registrada em `rastreabilidade/`

### Fluxo 5: Especificação OpenSpec

**Given**: CDU e TC criados no AIUP

**When**: Gerador OpenSpec cria artefatos de mudança

**Then**:
- `openspec/changes/adaptacao-conceitos-engenharia-harware/` é populado
- spec.md, design.md, tasks.md são criados
- `state.json` é atualizado com fase `gerar_openspec`

### Fluxo 6: Implementação

**Given**: tasks.md definido no OpenSpec

**When**: Codificador implementa via Alethe

**Then**:
- Código é implementado seguindo tasks.md
- Testes são criados para cada TC
- `state.json` é atualizado com fase `implementar`

### Fluxo 7: Revisão de Código

**Given**: Código implementado

**When**: CodeReview valida rastreabilidade e confiança

**Then**:
- Código é aprovado ou rejeitado
- Se rejeitado, retorna para implementação com correções
- Se aprovado, `state.json` é atualizado com fase `code_review`

### Fluxo 8: Sincronização de Rastreabilidade

**Given**: Implementação aprovada

**When**: Sincronizador de Rastreabilidade atualiza matrizes

**Then**:
- `rastreabilidade/spec-impact-matrix.md` é atualizado
- `rastreabilidade/code-spec-matrix.md` é atualizado
- `state.json` é atualizado com fase `sincronizar_rastreabilidade`

### Fluxo 9: Aprovação Final

**Given**: Rastreabilidade sincronizada

**When**: Orquestrador valida todos os artefatos

**Then**:
- `state.json` é atualizado com fase `aprovado`
- Health check passa (HARNESS SAUDAVEL)
- Change é pronta para arquivamento

## Fluxos Alternativos

### AF-001: Falha na Extração de Conhecimento

**Given**: Extrator de Conhecimento não consegue extrair regras de um módulo

**When**: Módulo não tem padrões reconhecíveis

**Then**:
- Módulo é marcado como gap (🔴) na matriz de rastreabilidade
- Fluxo continua com próximo módulo
- Gap é documentado para validação humana posterior

### AF-002: Rejeição na CodeReview

**Given**: CodeReview rejeita a implementação

**When**: Código não atende aos requisitos de rastreabilidade ou confiança

**Then**:
- Codificador recebe feedback com problemas identificados
- Fluxo retorna para `implementar` com correções
- `state.json` é atualizado para refletir a regressão

### AF-003: Interrupção de Sessão

**Given**: Sessão é interrompida em qualquer fase

**When**: Orquestrador retoma a sessão

**Then**:
- `state.json` é lido para identificar a última fase e checkpoint
- Fluxo retoma a partir do último ponto salvo
- Nenhum dado é perdido

## Fluxos de Exceção

### EF-001: Código do Projeto Alvo Modificado Acidentalmente

**Given**: Qualquer agente tenta modificar arquivo do projeto alvo

**When**: Operação de escrita é detectada em arquivo existente fora de `docs/`, `openspec/`, `rastreabilidade/`

**Then**:
- Operação é bloqueada
- Alerta é gerado para o Orquestrador
- `state.json` registra a tentativa de violação

## Regras de Negócio

| ID | Regra | Tipo | Aplicação |
|----|-------|------|-----------|
| RB-001 | Toda escrita em código do projeto alvo é proibida para agentes de extração | Obrigatória | Todos os agentes de extração |
| RB-002 | Toda spec deve ter nível de confiança definido | Obrigatória | Todas as especificações |
| RB-003 | Toda spec deve ter entrada em ambas as matrizes de rastreabilidade | Obrigatória | Todas as especificações |
| RB-004 | CDU, RN e TC devem ser migrados para o AIUP após aprovação | Obrigatória | Gerador OpenSpec, Sincronizador |
| RB-005 | state.json deve ser persistido antes de qualquer mudança de fase | Obrigatória | Orquestrador |

## Estrutura de Dados

### state.json

```json
{
  "projeto": "ia-core",
  "versao": "1.0.0",
  "fase_atual": "descricao",
  "checkpoint": null,
  "rastreabilidade": {
    "specs_sem_codigo": [],
    "codigo_sem_spec": [],
    "testes_sem_spec": [],
    "specs_sem_teste": []
  }
}
```

### Matriz spec-impact-matrix.md

\| Spec ID | Arquivo de Código | Linha | Nível de Confiança |

### Matriz code-spec-matrix.md

\| Arquivo de Código | Spec ID | Nível de Confiança |

## Contratos de Interface

Nenhum contrato de interface externo é necessário para esta change. Toda comunicação interna usa arquivos Markdown e JSON.

## Requisitos Especiais

- **Não destrutividade**: Código do projeto alvo nunca é modificado
- **Rastreabilidade obrigatória**: Toda spec deve ter entrada em ambas as matrizes
- **Nível de confiança**: Toda afirmação deve ser classificada (🟢🟡🔴)
- **Retomada segura**: state.json permite retomar após interrupção
- **Controle de sessão**: Orquestrador aguarda `CONTINUAR` entre agentes

## Rastreabilidade

- Change: adaptacao-conceitos-engenharia-harware
- RN: RN_ExtracaoConceitos
- TC: TC-ExtracaoConceitos-Engenharia
- Especificação: spec.md
- Design: design.md