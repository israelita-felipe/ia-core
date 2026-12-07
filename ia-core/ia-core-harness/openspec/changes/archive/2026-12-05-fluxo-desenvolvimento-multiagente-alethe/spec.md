# Spec: Fluxo de Desenvolvimento Multiagente via Alethe

## Escopo da Especificação

Este documento detalha os requisitos funcionais e não-funcionais para o fluxo de desenvolvimento multiagente orquestrado por Alethe, que integra Reversa (exploração de código), AI Unified Process (CDU/TC/RN em `docs/`) e OpenSpec (tasks de implementação em `openspec/changes/`).

**Separação de responsabilidades**:
- **AI Unified Process (AIUP)**: responsável por CDU, Casos de Teste e Business Rules (RN), gerenciados em `docs/use_cases/`, `docs/test_cases/` e `docs/business-rules/`
- **OpenSpec**: responsável apenas por tasks de implementação de código, gerenciados em `openspec/changes/`
- **Harness**: orquestra o fluxo entre AIUP e OpenSpec via Alethe

## Requisitos Funcionais

### RF-001: Exploração de Código
O sistema DEVE permitir que a persona Explorador leia o código do ia-core e extraia:
- Estrutura de pastas e módulos
- Linguagens e frameworks utilizados
- Dependências e pontos de entrada
- Lógica de negócio implícita
- Regras de negócio e ADRs retroativos

### RF-002: Extração de Conhecimento com Nível de Confiança
O sistema DEVE permitir que a persona Extrator de Conhecimento extraia conceitos de engenharia (regras de negócio implícitas, fluxos de controle, decisões arquiteturais retroativas) a partir do código existente, com nível de confiança (CONFIRMED, INFERRED, GAP).

### RF-003: Validação de Confiança
O sistema DEVE permitir que a persona Validador de Confiança valide as regras extraídas, classificando cada afirmação com nível de confiança e exigindo validação humana para GAPs.

### RF-004: Elicitação de Requisitos (AIUP)
O sistema DEVE permitir que a persona Analista gere:
- Casos de uso (CDU) em `docs/use_cases/`
- Casos de teste (TC) em `docs/test_cases/`
- Business Rules (RN) em `docs/business-rules/`

CDU, TC e RN são artefatos do AIUP e NÃO são responsabilidade do OpenSpec.

### RF-005: Geração de Tasks OpenSpec
O sistema DEVE permitir que a persona Gerador OpenSpec converta requisitos aprovados em:
- Tasks de implementação de código em `openspec/changes/<change>/tasks.md`
- Flyway idempotentes (quando aplicável)

CDU, RN e TC permanecem sob responsabilidade do AIUP.

### RF-006: Implementação via Alethe
O sistema DEVE permitir que a persona Codificador implemente tasks OpenSpec no ia-core via Alethe, com:
- Dry-run obrigatório para orquestração não solicitada
- Rastreabilidade de briefs
- Proibição de commit por workers

### RF-007: Code Review
O sistema DEVE permitir que a persona CodeReview avalie o código após implementação mínima, verificando:
- Cumprimento dos requisitos
- Padrões estabelecidos
- Testes passando
- Aprovação ou rejeição da task

### RF-008: Sincronização de Rastreabilidade
O sistema DEVE permitir que a persona Sincronizador de Rastreabilidade atualize as matrizes de rastreabilidade entre specs, código e testes em `rastreabilidade/`.

### RF-009: Multiagente e Delegação
O sistema DEVE permitir que a persona Orquestrador (Alethe):
- Escolha provider/modelo baseado na complexidade da tarefa
- Delegue tarefas independentes em paralelo
- Mantenha o estado atualizado em `state.json`

### RF-010: Persistência de Estado
O sistema DEVE persistir o estado do projeto em `state.json` na raiz do harness, incluindo:
- Fase atual do desenvolvimento
- Tasks OpenSpec pendentes/concluídas
- Provider e modelo atribuídos a cada tarefa
- Status de aprovação do code review
- Configuração de personas

## Requisitos Não-Funcionais

### RNF-001: Não Destrutivo
O harness NUNCA modifica arquivos existentes no repositório ia-core. Todas as gravações ficam restritas ao próprio harness e aos artefatos OpenSpec gerados.

### RNF-002: Rastreabilidade
Cada mudança de código DEVE refletir uma task OpenSpec marcada como concluída. O progresso deve ser verificável via state.json.

### RNF-003: TDD Obrigatório
Cada task DEVE seguir o ciclo Red→Green→Refactor.

### RNF-004: Validação de Flyway
Scripts Flyway DEVEM ser idempotentes quando houver mudança de banco.

### RNF-005: Sem Commit sem Testes
Não é permitido commitar código sem testes passando.

### RNF-006: Separação AIUP/OpenSpec
CDU, Casos de Teste e Business Rules (RN) são de responsabilidade do AIUP em `docs/`. O OpenSpec gerencia apenas tasks de implementação de código.

## Critérios de Aceitação

- [ ] O harness instala todos os CLIs necessários (kilo, junie, claude, codex, openspec, aiup, alethe)
- [ ] O estado do projeto é persistido em `state.json`
- [ ] Cada fase do fluxo tem sua persona responsável definida
- [ ] O code review é gate obrigatório entre tarefas
- [ ] Tasks OpenSpec são marcadas como concluídas após aprovação
- [ ] O ia-core não é modificado diretamente pelo harness
- [ ] CDU/TC/RN permanecem em `docs/` (responsabilidade do AIUP)
- [ ] Tasks de implementação permanecem em `openspec/changes/` (responsabilidade do OpenSpec)

## Referências

- ADR CORE-098: Ciclo de Implementação de Agentes
- ADR CORE-102: Separação OpenSpec/AUP
- Reversa: `.reversa/state.json`
- AIUP: `docs/use_cases/`, `docs/test_cases/`, `docs/business-rules/`
- OpenSpec: `openspec/changes/` (apenas tasks de implementação)
- Rastreabilidade: `rastreabilidade/`
