# code-quality-review Specification

## Purpose

Define os padrões de revisão de clean code e Javadoc do ecossistema ia-core-*: checklist por classe, análise automatizada por Checkstyle e script próprio, revisão de cada módulo com relatório antes/depois e build verde, e consolidação final de métricas.

## Requirements

### Requirement: Checklist padronizado de revisão por classe

O sistema SHALL manter um checklist versionado que cubra as regras de Javadoc (JD-001..JD-007) e de clean code (CC-001..CC-010), com registro por classe revisada contendo violações encontradas e ações tomadas.

#### Scenario: Checklist completo
- **WHEN** um revisor inicia a revisão de uma classe
- **THEN** o checklist contém todas as regras JD/CC aplicáveis
- **AND** o registro da classe é preenchido com violações e ações

#### Scenario: Regra sem aplicabilidade
- **WHEN** uma regra não se aplica à classe
- **THEN** é marcada `N/A` com justificativa no registro

### Requirement: Análise automatizada de qualidade

O sistema SHALL prover configuração de Checkstyle e um script de análise que reporte, por módulo `ia-core-*`: classes e métodos públicos sem Javadoc, métodos com mais de 30 linhas, números mágicos, imports wildcard/não usados, código comentado e `catch` genéricos.

#### Scenario: Relatório por módulo
- **WHEN** o script de análise é executado
- **THEN** produz relatório em texto e em JSON com contagens por módulo
- **AND** identifica os arquivos com mais violações

#### Scenario: Heurística com falso positivo
- **WHEN** uma heurística aponta um falso positivo
- **THEN** a exceção é documentada no relatório do módulo

### Requirement: Revisão de módulo com relatório e build verde

Cada módulo `ia-core-*` SHALL ser revisado com relatório antes/depois em `docs/reviews/`, violações de severidade Alta zeradas ou justificadas, e o build (`./mvnw clean install`) verde ao final da fase.

#### Scenario: Módulo concluído
- **WHEN** um módulo é marcado como concluído no `tasks.md`
- **THEN** existe relatório com métricas antes/depois
- **AND** o build do reactor permanece verde

#### Scenario: Exceção algorítmica
- **WHEN** uma violação exige refatoração de risco (ex.: bit manipulation de codec)
- **THEN** a exceção é justificada no relatório e encaminhada para change dedicada

### Requirement: Métricas finais consolidadas

A revisão SHALL consolidar as métricas antes/depois (cobertura de Javadoc, violações por tipo) e as lições aprendidas em `docs/reviews/`.

#### Scenario: Relatório final
- **WHEN** todas as fases são concluídas
- **THEN** o relatório final publica métricas por módulo e recomendações
- **AND** todas as tasks da change estão concluídas com evidência
