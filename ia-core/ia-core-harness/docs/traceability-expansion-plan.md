# Plano de Expansão de Matrizes de Rastreabilidade

## Estado Atual

As matrizes de rastreabilidade (`rastreabilidade/spec-impact-matrix.md` e `rastreabilidade/code-spec-matrix.md`) cobrem atualmente:

- **22 regras mapeadas** (todas CONFIRMED)
- **Módulos cobertos**: ia-core-service, ia-core-model, ia-core-llm-service-model
- **Cobertura**: ~60% dos módulos analisados (37 módulos no total)

### Regras Atualmente Mapeadas

| Categoria | Regras | Módulos |
|-----------|--------|---------|
| Contexto | RN-CTX_001 a RN-CTX_006 | ia-core-service |
| Business Rules | RN-BR_001, RN-BR_002 | ia-core-service |
| Service Validators | RN-SV_001 a RN-SV_004 | ia-core-service |
| Exceptions | RN-EX_001 a RN-EX_004 | ia-core-model |
| Events | RN-EV_001, RN-EV_002 | ia-core-service |
| Identity | RN-ID_001, RN-ID_002 | ia-core-model |
| Specification | RN-SP_001 | ia-core-model |
| Mappers | RN-MAPPER | ia-core-llm-service-model |

## Módulos Não Mapeados

### Alta Prioridade (Core)

- ia-core-security-service
- ia-core-security-model
- ia-core-communication-service
- ia-core-llm-service
- ia-core-rest
- ia-core-view

### Média Prioridade (Funcional)

- ia-core-quartz-service
- ia-core-quartz-model
- ia-core-nlp
- ia-core-grammar
- ia-core-report

### Baixa Prioridade (Infraestrutura)

- ia-core-flyway
- ia-core-test

## Plano de Expansão

### Fase 1: Módulos Core (Prioridade Alta)

**Objetivo**: Mapear regras de negócio críticas dos módulos core

**Módulos**:
1. ia-core-security-service
   - Regras de autenticação
   - Regras de autorização
   - Regras de refresh token
   - Regras de role management

2. ia-core-security-model
   - Entidades de segurança
   - Enums de permissão

3. ia-core-llm-service
   - Regras de orquestração de agentes
   - Regras de sessão LLM
   - Regras de tools

**Entregáveis**:
- +15-20 regras mapeadas
- Cobertura de ~75% dos módulos core

### Fase 2: Módulos Funcionais (Prioridade Média)

**Objetivo**: Mapear regras de módulos funcionais

**Módulos**:
1. ia-core-quartz-service
2. ia-core-communication-service
3. ia-core-nlp
4. ia-core-grammar

**Entregáveis**:
- +10-15 regras mapeadas
- Cobertura de ~85% dos módulos funcionais

### Fase 3: Camadas REST e View (Prioridade Média)

**Objetivo**: Mapear regras de validação e binding

**Módulos**:
1. ia-core-rest
   - Validadores de endpoint
   - Exception handlers

2. ia-core-view
   - Regras de binding Vaadin
   - Regras de navegação

**Entregáveis**:
- +10-15 regras mapeadas
- Cobertura de ~80% das camadas de entrada

### Fase 4: Infraestrutura (Prioridade Baixa)

**Objetivo**: Mapear regras de infraestrutura

**Módulos**:
1. ia-core-flyway
2. ia-core-test

**Entregáveis**:
- +5-10 regras mapeadas
- Cobertura completa de infraestrutura

## Metodologia de Extração

Para cada módulo:

1. **Identificar classes com lógica de negócio**:
   - Services
   - Validators
   - Business Rules
   - Specifications
   - Event Handlers

2. **Extrair regras implícitas**:
   - Validações em código
   - Constraints
   - Invariantes
   - Fluxos de controle

3. **Classificar nível de confiança**:
   - 🟢 CONFIRMED: Código claro com linha específica
   - 🟡 INFERRED: Padrões deduzidos
   - 🔴 GAP: Não determinável (requer validação humana)

4. **Atualizar matrizes**:
   - Adicionar entrada em `spec-impact-matrix.md`
   - Adicionar entrada em `code-spec-matrix.md`
   - Validar com `scripts/validate-rastreabilidade.py`

## Critérios de Sucesso

- **Cobertura**: 80% dos módulos analisados com pelo menos 1 regra mapeada
- **Confiança**: >70% das regras classificadas como CONFIRMED
- **Consistência**: 0 GAPs críticos (GAPs podem existir para código legado)
- **Validação**: `validate-rastreabilidade.py` passa sem erros

## Próximos Passos

1. Executar Fase 1 (Módulos Core)
2. Validar matrizes após cada fase
3. Documentar GAPs em `docs/open_questions.md`
4. Atualizar `state.json` com progresso

## Notas

- Esta expansão deve ser feita como uma change OpenSpec separada
- A persona `extrator-conhecimento` deve ser usada para extração
- A persona `validador-confianca` deve classificar as regras extraídas
- A persona `sincronizador-rastreabilidade` deve atualizar as matrizes
