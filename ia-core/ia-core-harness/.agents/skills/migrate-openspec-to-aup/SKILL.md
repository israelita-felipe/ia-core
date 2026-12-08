---
name: migrate-openspec-to-aup
description: >-
  Migra artefatos de domínio legados encontrados no OpenSpec para a estrutura
  canônica do AIUP em docs/. Use somente para migração explicitamente solicitada;
  após validação, docs/ é a fonte de verdade e OpenSpec apenas referencia os artefatos.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - aup
  - openspec
  - migration
  - documentation
  - traceability
  - use-cases
  - test-cases
  - user-guide
---

# Migração OpenSpec → AUP (AI Unified Process)

## Propósito

Migrar artefatos de domínio legados do OpenSpec para a estrutura AIUP em `docs/`, estabelecendo a separação de responsabilidades:

- **AIUP** (`docs/`): fonte canônica para requisitos, use cases/CDUs, business rules/RNs, test cases e stack.
- **OpenSpec** (`openspec/changes/`): proposal, spec, design, tasks, verificação e arquivamento; referencia artefatos AIUP sem duplicá-los.

## Quando Usar

- Ao migrar explicitamente conteúdo legado que ainda exista em OpenSpec para os artefatos canônicos AIUP.
- Ao estabelecer rastreabilidade bidirecional entre docs/ e openspec/.

## Pré-requisitos

1. O repositório tem changes OpenSpec em `openspec/changes/` com estrutura `cdu/`, `rn/`, `test-cases/`.
2. O diretório `docs/` existe ou será criado em `docs/use_cases/`, `docs/test_cases/`, `docs/user_guide/`.
3. Confirme a estrutura e as convenções AIUP vigentes antes de migrar; não presuma que ADR legado prevalece sobre a governança atual.

## Passos da Migração

### 1. Criar estrutura de pastas AUP

```bash
mkdir -p docs/use_cases docs/test_cases docs/user_guide
```

### 2. Migrar CDU → docs/use_cases/

Para cada change em `openspec/changes/<change>/` que tenha pasta `cdu/`:

a. Para cada CDU em `cdu/<CDU-Nome>/README.md`:
   - Criar `docs/use_cases/<CDU-Nome>.md`
   - Copiar o conteúdo do README.md
   - Adicionar cabeçalho "Fonte" referenciando o OpenSpec original:
     ```markdown
     ## Fonte
     Este caso de uso é mantido no AI Unified Process (AUP). A especificação de codificação reside no OpenSpec:
     - **OpenSpec**: openspec/changes/<change>/cdu/<CDU-Nome>/README.md
     - **Change**: <change>
     ```

b. Adicionar seção "Documentação AUP" no README.md original do OpenSpec (referência bidirecional):
   ```markdown
   ## Documentação AUP
   - docs/use_cases/<CDU-Nome>.md
   ```

### 3. Migrar test-cases → docs/test_cases/

Para cada change que tenha pasta `test-cases/`:

a. Para cada TC em `test-cases/<TC-Nome>.md`:
   - Criar `docs/test_cases/<TC-Nome>.md`
   - Copiar o conteúdo do arquivo
   - Adicionar cabeçalho "Fonte" referenciando o OpenSpec original

b. Adicionar referência bidirecional no arquivo original do OpenSpec.

### 4. Criar guias de usuário → docs/user_guide/

Para cada domínio principal (ex: DF-e, NLP, Financeiro):
   - Criar `docs/user_guide/GUIA_<ATOR>_<DOMINIO>.md`
   - Basear no conteúdo dos CDU correspondentes
   - Incluir seção "Referências" linkando para CDU e OpenSpec

### 5. Criar README de navegação em docs/

- `docs/use_cases/README.md` — lista de CDU com links para OpenSpec
- `docs/test_cases/README.md` — lista de TC com links para OpenSpec
- `docs/user_guide/README.md` — lista de guias com públicos-alvo

## Rastreabilidade Obrigatória

Cada arquivo em `docs/` deve conter:
- Cabeçalho "Origem histórica" com link para o artefato OpenSpec legado, quando disponível
- Seção de referências aos CDU/RN relacionados

Cada change OpenSpec deve conter referências aos artefatos AIUP canônicos aplicáveis, sem duplicá-los.

## Exemplo de Rastreabilidade

```
docs/use_cases/CDU001-TiposVersoesDocumentoDFE.md
  → Fonte: openspec/changes/dfe-tipos-versoes-documento/cdu/CDU001-TiposVersoesDocumentoDFE/README.md

openspec/changes/dfe-tipos-versoes-documento/cdu/CDU001-TiposVersoesDocumentoDFE/README.md
  → Documentação AUP: docs/use_cases/CDU001-TiposVersoesDocumentoDFE.md
```

## O Que NÃO Fazer

- ❌ Não apagar ou modificar artefatos do OpenSpec (apenas adicionar referência à doc AUP).
- ❌ Não criar docs/ sem link de volta para o OpenSpec.
- ❌ Não tratar OpenSpec como fonte de verdade de domínio após a migração.
- ❌ Não gerar código apenas a partir de OpenSpec: consulte os requisitos, regras, testes e stack canônicos em `docs/`.
- ❌ Não duplicar artefatos entre docs/ e OpenSpec; manter links e rastreabilidade.

## Arquivos Relacionados

- **ADR-102 / CORE-102:** Separação de Responsabilidades entre AUP e OpenSpec
- **ADR-053 / CORE-053:** CDU para Documentação de Casos de Uso
- **ADR-054 / CORE-054:** RN para Regras de Negócio
- **ADR-066 / CORE-066:** OpenSpec para Especificação de Mudanças
- **Skill openspec-implementation-cycle:** Ciclo de implementação OpenSpec-driven
