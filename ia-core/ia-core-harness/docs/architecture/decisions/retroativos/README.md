# ADRs Retroativos — Decisões Arquiteturais Extraídas

## Propósito

Esta pasta armazena **ADRs (Architecture Decision Records) retroativos** — decisões arquiteturais que foram tomadas implicitamente no código existente e que são identificadas durante o processo de **Extração de Conceitos de Engenharia** (CDU001).

Diferente dos ADRs prospectivos (em `docs/architecture/decisions/`), que documentam decisões *antes* da implementação, os ADRs retroativos documentam decisões *já implementadas* que foram descobertas através de análise de código.

---

## Formato

Cada ADR retroativo segue o padrão **MADR (Markdown Architecture Decision Records)**:

```markdown
# ADR-XXX: Título da Decisão

## Status
[Proposto | Aceito | Rejeitado | Substituído | Obsoleto]

## Contexto
[Qual era a situação que exigiu a decisão?]

## Decisão
[O que foi decidido?]

## Consequências
[Quais são as implicações (positivas e negativas)?]

## Rastreabilidade
- **Arquivo(s) de código**: [caminho/arquivo.java:linha]
- **Spec ID**: [SPEC-XXX]
- **Nível de Confiança**: [🟢 CONFIRMED | 🟡 INFERRED | 🔴 GAP]
- **Change**: [adaptacao-conceitos-engenharia-harware]
- **CDU**: [CDU001-ExtracaoConceitosEngenharia]
- **RN**: [RN_ExtracaoConceitos]
```

### Numeração

- Use numeração sequencial: `ADR-001`, `ADR-002`, etc.
- Não conflite com ADRs prospectivos existentes (que vão até ADR-102)
- Sugestão: iniciar em `ADR-200` para ADRs retroativos

---

## Processo de Criação

Conforme **CDU001-ExtracaoConceitosEngenharia** (Fluxo: `extracao_conhecimento`):

1. **Extrator de Conhecimento** analisa código existente
2. Identifica padrões que indicam decisões arquiteturais implícitas:
   - Escolha de framework/biblioteca sem documentação
   - Padrões de projeto implementados consistentemente
   - Decisões de estrutura de pacotes/módulos
   - Convenções de naming, error handling, logging
   - Configurações de segurança, performance, observabilidade
3. Documenta cada decisão como candidato a ADR retroativo com **nível de confiança** (RN-ENG-002)
4. **Arquiteto** valida cada candidato:
   - 🟢 CONFIRMED: Decisão explícita no código (comentários, docs, config)
   - 🟡 INFERRED: Padrão consistente mas não documentado
   - 🔴 GAP: Incerto, requer investigação adicional
5. ADRs validados (🟢 ou 🟡) são salvos nesta pasta
6. **Sincronizador de Rastreabilidade** registra em `rastreabilidade/spec-impact-matrix.md` e `rastreabilidade/code-spec-matrix.md`

---

## Rastreabilidade Obrigatória

Conforme **RN-ENG-003** (Rastreabilidade Bidirecional Obrigatória):

- **Todo ADR retroativo DEVE ter entrada em ambas as matrizes**:
  - `rastreabilidade/spec-impact-matrix.md`: Spec ID → Arquivo de Código
  - `rastreabilidade/code-spec-matrix.md`: Arquivo de Código → Spec ID
- **Nível de confiança DEVE ser registrado** (RN-ENG-002)
- **Referência ao CDU/RN/TC** deve constar no ADR

---

## Exemplos de Decisões a Extrair

| Categoria | Exemplos de Decisões Implícitas |
|-----------|--------------------------------|
| **Arquitetura** | Clean Architecture, MVVM, Modularidade, Separação de camadas |
| **Frameworks** | Spring Boot, Vaadin, Hibernate, MapStruct, Lombok |
| **Padrões** | Repository, Factory, Builder, Strategy, Chain of Responsibility |
| **Dados** | TSID para IDs, @SuperBuilder, @Version, Soft Delete, Auditoria |
| **Segurança** | JWT, OAuth2, RBAC, Criptografia, Rate Limiting |
| **Observabilidade** | OpenTelemetry, Structured Logging, Health Checks, Metrics |
| **Testes** | JUnit 5, Mockito, Testcontainers, Cucumber, Cobertura 85% |
| **API** | REST + GraphQL, Versionamento por URL, OpenAPI/Swagger |
| **IA/LLM** | ia-core-llm-service, Ollama local, Tools, Agents, RAG |
| **Build/Deploy** | Maven, Docker, Flyway, CI/CD, Feature Flags |

---

## Status Atual

| ADR ID | Título | Status | Confiança | Arquivo Código | Spec ID |
|--------|--------|--------|-----------|----------------|---------|
| *(aguardando extracao)* | - | - | - | - | - |

---

## Referências

- **CDU**: `CDU001-ExtracaoConceitosEngenharia` (Fluxo: `extracao_conhecimento`, `especificar_aup`)
- **RN**: `RN_ExtracaoConceitos` (RN-ENG-001 a RN-ENG-008)
- **TC**: `TC-ExtracaoConceitos-Engenharia` (TC-004)
- **Change**: `adaptacao-conceitos-engenharia-harware`
- **State**: `state.json` (fase `extracao_conhecimento`)
- **Matrizes**: `rastreabilidade/spec-impact-matrix.md`, `rastreabilidade/code-spec-matrix.md`
- **Padrão MADR**: https://adr.github.io/madr/
- **ADRs Prospectivos**: `docs/architecture/decisions/` (ADR-001 a ADR-102)

---

> **Nota**: Esta pasta é populada dinamicamente durante a fase `extracao_conhecimento`. ADRs retroativos validados tornam-se parte da documentação arquitetural oficial do projeto e podem referenciar ou ser referenciados por ADRs prospectivos futuros.