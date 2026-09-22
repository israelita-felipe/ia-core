# Skills KiloCode - Skills de IA Padronizadas

**Importante**: Estas skills se aplicam aos módulos do **ia-core**, que funcionam como bibliotecas/framework e não podem compor uma aplicação por si só. Esses módulos são base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de desenvolvimento. Uma aplicação real é composta pela combinação de múltiplos módulos ia-core mais código específico do domínio da aplicação.

## 📚 O que são Skills de IA?

Skills de IA são pacotes de conhecimento padronizados seguindo os [AI Skill Standards](https://skillseekersweb.com/docs/reference/ai-skill-standards). Cada skill fornece:

- **YAML frontmatter** com metadados (nome, descrição, versão, plataformas, tags)
- **Nomenclatura em gerúndio** (verbo + -ing) em kebab-case
- **Descrição em terceira pessoa** com cláusula "o quê + quando"
- **Estrutura padrão**: Quando Usar, Referência Rápida, Exemplos de Código, Referência de API, Arquitetura, Problemas Comuns, Referências
- **Eficiência de tokens**: <5.000 tokens para conteúdo principal
- **Compatibilidade multiplataforma**: Funciona com Claude, Gemini, OpenAI e Markdown

## 🎯 Skills Disponíveis

### Arquitetura & Documentação

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|--------|
| [managing-architecture-decision-records](managing-architecture-decision-records/SKILL.md) | Gerenciando ADRs para decisões arquiteturais | Todos | ✅ Padronizado |
| [refactoring-with-architecture-decision-records](refactoring-with-architecture-decision-records/SKILL.md) | Refatorando código usando ADRs como guia | ADR-001 a ADR-039 | ✅ Padronizado |
| [generating-skills-from-architecture-decision-records](generating-skills-from-architecture-decision-records/SKILL.md) | Gerando skills de IA a partir de ADRs | Todos | ✅ Padronizado |

### Desenvolvimento & Padrões

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|--------|
| [implementing-business-rule-chain](implementing-business-rule-chain/SKILL.md) | Regras de negócio composíveis | ADR-018, ADR-003, ADR-011 | ✅ Padronizado |
| [implementing-service-validator](implementing-service-validator/SKILL.md) | Validações dinâmicas de serviço | ADR-019, ADR-018, ADR-003, ADR-011 | ✅ Padronizado |

### Padrões de Entidade

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|--------|
| [using-tsid-for-entity-identity](using-tsid-for-entity-identity.md) | TSID para IDs de entidade distribuídos | ADR-015, ADR-007, ADR-020 | ✅ Padronizado |
| [using-superbuilder-for-jpa-entities](using-superbuilder-for-jpa-entities/SKILL.md) | Builder com herança para JPA | ADR-020, ADR-007, ADR-021, ADR-015 | ✅ Padronizado |
| [using-has-version-for-entity-versioning](using-has-version-for-entity-versioning/SKILL.md) | Controle de versão com optimistic locking | ADR-026, ADR-007, ADR-020 | ✅ Padronizado |
| [implementing-dto-campos-constants](implementing-dto-campos-constants/SKILL.md) | Constantes CAMPOS para acesso type-safe a campos | ADR-040 | ✅ Padronizado |

### Qualidade de Código

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|--------|
| [identifying-and-fixing-logic-errors](identifying-and-fixing-logic-errors/SKILL.md) | Identificando e corrigindo erros de lógica | ADR-011, ADR-012, ADR-013, ADR-016 | ✅ Padronizado |
| [writing-javadoc-documentation](writing-javadoc-documentation.md) | Escrevendo Javadoc seguindo padrões | ADR-014 | ✅ Padronizado |
| [implementing-internationalization-with-translator](implementing-internationalization-with-translator/SKILL.md) | Padrão Translator para i18n | ADR-003, ADR-011, ADR-014 | ✅ Padronizado |

### Integração & APIs Externas

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|--------|
| [using-mcp-with-spring-ai-tools](using-mcp-with-spring-ai-tools.md) | MCP com anotações @Tool e @ToolParam | ADR-048 | ✅ Padronizado |
| [documenting-openapi-swagger-for-rest-controllers](documenting-openapi-swagger-for-rest-controllers/SKILL.md) | Documentação OpenAPI/Swagger para REST | ADR-024 | ✅ Padronizado |
| [implementing-resilience-with-resilience4j](implementing-resilience-with-resilience4j/SKILL.md) | Padrões de resiliência com Resilience4j | ADR-025, ADR-047 | ✅ Padronizado |


### Especificação & Workflow

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|---------|
| [openspec-new-change](openspec-new-change/SKILL.md) | Iniciar um novo change passo a passo | ADR-066 | ✅ Padronizado |
| [openspec-apply-change](openspec-apply-change/SKILL.md) | Implementar tarefas de um change | ADR-066 | ✅ Padronizado |
| [openspec-archive-change](openspec-archive-change/SKILL.md) | Arquivar um change concluído | ADR-066 | ✅ Padronizado |
| [openspec-bulk-archive-change](openspec-bulk-archive-change/SKILL.md) | Arquivar múltiplos changes em lote | ADR-066 | ✅ Padronizado |
| [openspec-continue-change](openspec-continue-change/SKILL.md) | Continuar um change existente | ADR-066 | ✅ Padronizado |
| [openspec-explore](openspec-explore/SKILL.md) | Modo de exploração/thinking partner | ADR-066 | ✅ Padronizado |
| [openspec-ff-change](openspec-ff-change/SKILL.md) | Fast-forward na criação de artifacts | ADR-066 | ✅ Padronizado |
| [openspec-onboard](openspec-onboard/SKILL.md) | Onboarding guiado do workflow | ADR-066 | ✅ Padronizado |
| [openspec-propose](openspec-propose/SKILL.md) | Propor change com todos os artifacts | ADR-066 | ✅ Padronizado |
| [openspec-sync-specs](openspec-sync-specs/SKILL.md) | Sincronizar delta specs com main specs | ADR-066 | ✅ Padronizado |
| [openspec-update-change](openspec-update-change/SKILL.md) | Atualizar artifacts de um change | ADR-066 | ✅ Padronizado |
| [openspec-verify-change](openspec-verify-change/SKILL.md) | Verificar implementação vs artifacts | ADR-066 | ✅ Padronizado |

### Análise & Métricas

| Skill | Descrição | ADRs Relacionados | Status |
|-------|-------------|--------------|--------|
| [analyzing-function-points](../../.kilocode/skills/analyzing-function-points.md) | Análise de Pontos de Função por SISP v3.0 | ADR-041 | ✅ Padronizado |

## 🚀 Como Usar Skills

### Para Desenvolvedores

1. **Identifique o padrão** que você precisa aplicar
2. **Abra a skill correspondente** (ex: managing-architecture-decision-records.md)
3. **Siga a Referência Rápida** para visão geral de 30 segundos
4. **Use os Exemplos de Código** como referência
5. **Valide com a seção Problemas Comuns**

### Para Assistentes de IA

Skills são otimizadas para leitura por IA:

- Use a skill apropriada como **contexto** para geração de código
- Siga os **Exemplos de Código** para padrões
- Aplique a seção **Problemas Comuns** para evitar armadilhas
- Referencie **links de ADR** para decisões arquiteturais

### Para Code Review

Use a skill relacionada como **critério de revisão**:

1. Identifique qual skill se aplica ao código
2. Verifique se os padrões da **Referência Rápida** foram seguidos
3. Valide com a seção **Exemplos de Código**
4. Se houver desvios, referencie a skill na revisão

## 📋 Mapeamento ADR → Skill

### Padrões de Arquitetura (ADR-001 a ADR-013)

| ADR | Nome | Referenciado em |
|-----|------|---------------|
| ADR-001 | MapStruct | refactoring-with-architecture-decision-records |
| ADR-002 | Specification | refactoring-with-architecture-decision-records |
| ADR-003 | Translator | refactoring-with-architecture-decision-records, implementing-business-rule-chain, implementing-service-validator, implementing-internationalization-with-translator |
| ADR-066 | ServiceConfig | refactoring-with-architecture-decision-records |
| ADR-005 | Domain Events | refactoring-with-architecture-decision-records |
| ADR-006 | EntityGraph | refactoring-with-architecture-decision-records |
| ADR-007 | BaseEntity | refactoring-with-architecture-decision-records, using-tsid-for-entity-identity, using-superbuilder-for-jpa-entities, using-has-version-for-entity-versioning |
| ADR-008 | MVVM | refactoring-with-architecture-decision-records |
| ADR-009 | Pagination | refactoring-with-architecture-decision-records |
| ADR-010 | Nomenclature | refactoring-with-architecture-decision-records |
| ADR-011 | Exception Handling | refactoring-with-architecture-decision-records, identifying-and-fixing-logic-errors, implementing-business-rule-chain, implementing-service-validator |
| ADR-012 | Testing | refactoring-with-architecture-decision-records, identifying-and-fixing-logic-errors |
| ADR-013 | Logging | refactoring-with-architecture-decision-records, identifying-and-fixing-logic-errors |

### Padrões de Modelo (ADR-014 a ADR-026)

| ADR | Nome | Referenciado em |
|-----|------|---------------|
| ADR-014 | Javadoc | writing-javadoc-documentation, todas as skills |
| ADR-015 | TSID | using-tsid-for-entity-identity, using-superbuilder-for-jpa-entities |
| ADR-018 | Business Rule Chain | implementing-business-rule-chain, refactoring-with-architecture-decision-records, implementing-service-validator |
| ADR-019 | Service Validator | implementing-service-validator, refactoring-with-architecture-decision-records |
| ADR-020 | SuperBuilder | using-superbuilder-for-jpa-entities, using-tsid-for-entity-identity, using-has-version-for-entity-versioning |
| ADR-021 | Lombok | refactoring-with-architecture-decision-records, using-superbuilder-for-jpa-entities |
| ADR-022 | Java 21 | refactoring-with-architecture-decision-records |
| ADR-023 | Builder Pattern | refactoring-with-architecture-decision-records |
| ADR-024 | API Versioning | documenting-openapi-swagger-for-rest-controllers |
| ADR-025 | Resilience4j | implementing-resilience-with-resilience4j |
| ADR-026 | HasVersion | using-has-version-for-entity-versioning, using-superbuilder-for-jpa-entities |

### ADRs Adicionais

| ADR | Nome | Referenciado em |
|-----|------|---------------|
| ADR-040 | CAMPOS Pattern | implementing-dto-campos-constants |
| ADR-041 | Function Point Analysis | analyzing-function-points |
| ADR-047 | Resilience4j Skill | implementing-resilience-with-resilience4j |
| ADR-048 | MCP with Spring AI | using-mcp-with-spring-ai-tools |

## 🔧 Adicionando Novas Skills

### Passo a Passo

1. **Identifique um novo padrão** não documentado como skill
2. **Verifique se existe um ADR relacionado**
3. **Siga o formato AI Skill Standards**:
   - YAML frontmatter com nome, descrição, versão, plataformas, tags
   - Nomenclatura em gerúndio (verbo + -ing) em kebab-case
   - Descrição em terceira pessoa com "o quê + quando"
   - Seções padrão: Quando Usar, Referência Rápida, Exemplos de Código, Referência de API, Arquitetura, Problemas Comuns, Referências
4. **Crie o arquivo** em kebab-case: `new-skill.md`
5. **Atualize este README** com a entrada da nova skill

### Modelo Padrão

```markdown
---
name: skill-name
description: >-
  [O que faz]. Use quando [gatilhos/cenários específicos].
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - tag1
  - tag2
---

# Título da Skill

[Elevator pitch de 1-2 frases]

## 💡 Quando Usar Esta Skill
[3-5 cenários específicos com frases de gatilho]

## ⚡ Referência Rápida
[Visão geral de 30 segundos, padrões mais comuns]

## 📝 Exemplos de Código
[Exemplos reais, testados, prontos para copiar e colar]

## 🔧 Referência de API
[APIs principais, assinaturas, parâmetros]

## 🏗️ Arquitetura
[Padrões principais, decisões de design, trade-offs]

## ⚠️ Problemas Comuns
[Problemas conhecidos, soluções alternativas, armadilhas]

## 📚 Referências
[Links para documentação mais detalhada]
```

## 📖 Convenções

### Nomenclatura de Arquivos

- Use **kebab-case**: `new-skill.md`
- Use **forma de gerúndio** (verbo + -ing): `managing-architecture-decision-records.md`
- Seja **descritivo**: `implementing-resilience-with-resilience4j.md`, não `skill1.md`
- Máximo de **64 caracteres** para o nome no YAML frontmatter

### Estrutura de Seção

```markdown
## Título da Seção
Descrição ou contexto

### Subseção
Detalhes adicionais

#### Exemplo
Código ou exemplo específico
```

### Exemplos de Código

- Use **exemplos completos e testados** prontos para copiar e colar
- Inclua **imports** quando necessário
- Adicione **anotações breves** explicando o quê/por quê
- Torne os exemplos **progressivos** (básico → intermediário → avançado)

### Seção de Problemas Comuns

- Liste **problemas conhecidos** com soluções
- Forneça **soluções alternativas** para armadilhas
- Inclua **dicas de solução de problemas**

## 🤖 Otimização para IA (AI Skill Standards)

Skills seguem os [AI Skill Standards](https://skillseekersweb.com/docs/reference/ai-skill-standards):

### Seções Obrigatórias

1. **YAML Frontmatter**: nome, descrição, versão, plataformas, tags
2. **Título**: Elevator pitch de 1-2 frases
3. **Quando Usar**: 3-5 cenários específicos com frases de gatilho
4. **Referência Rápida**: Visão geral de 30 segundos com padrões mais comuns
5. **Exemplos de Código**: Exemplos reais, testados, prontos para copiar e colar
6. **Referência de API**: APIs principais, assinaturas, parâmetros
7. **Arquitetura**: Padrões principais, decisões de design, trade-offs
8. **Problemas Comuns**: Problemas conhecidos, soluções alternativas, armadilhas
9. **Referências**: Links para documentação mais detalhada

### Orçamento de Tokens

- **Carregamento de metadados**: ~100 tokens (YAML frontmatter + descrição)
- **Instruções completas**: <5.000 tokens (SKILL.md principal sem referências)
- **Recursos agrupados**: Carregar sob demanda apenas

### Filosofia de Design

- **Revelação Progressiva**: Carregar informações apenas quando necessário
- **Economia de Contexto**: Cada token compete com o histórico da conversa
- **Portabilidade Multiplataforma**: Design para o padrão aberto de Agent Skills

## 📞 Links Rápidos

- [Documentação ADRs](../../ia-core/ADR/)
- [ADR-001: MapStruct](../../ia-core/ADR/001-use-mapstruct-for-mapping.md)
- [ADR-007: BaseEntity](../../ia-core/ADR/007-use-baseentity-for-entity-standardization.md)
- [ADR-014: Javadoc Padrões](../../ia-core/ADR/014-javadoc-standards.md)
- [ADR-016: Best Practices](../../ia-core/ADR/016-best-practices-adr.md)

## 📊 Métricas de Cobertura

**Skills Padronizadas Criadas**: 28 skills

- ✅ 3 skills de arquitetura & documentação
- ✅ 2 skills de desenvolvimento & padrões
- ✅ 4 skills de padrões de entidade
- ✅ 3 skills de qualidade de código
- ✅ 3 skills de integração & APIs externas
- ✅ 12 skills de especificação & workflow
- ✅ 1 skill de análise & métricas

**Skills Seguindo AI Skill Standards**: Todas as 16 skills agora usam o formato padronizado com:
- YAML frontmatter
- Nomenclatura em gerúndio
- Descrições em terceira pessoa
- Estrutura de seção padrão
- Conteúdo eficiente em tokens (<5.000 tokens)

## 🎓 Exemplos de Uso

### Exemplo 1: Implementar Novo CRUD

```
1. Abrir skill: refactoring-with-architecture-decision-records.md
2. Seguir Referência Rápida para visão geral do padrão
3. Aplicar padrões: MapStruct, BaseEntity, Lombok, Translator, etc.
4. Validar com seção Problemas Comuns
```

### Exemplo 2: Refatorar Código Legado

```
1. Abrir skill: identifying-and-fixing-logic-errors.md
2. Identificar erros de lógica usando checklist de red flags
3. Usar Exemplos de Código como referência para correções
4. Validar com seção Problemas Comuns
```

### Exemplo 3: Usar IA para Gerar Código

```
1. Fornecer IA com skill relevante como contexto
2. Descrever o que precisa ser gerado
3. IA usa Exemplos de Código como referência
4. IA gera código seguindo os padrões
5. Validar com seção Problemas Comuns
```

## 🎓 Exemplos de Uso

### Exemplo 1: Implementar Novo CRUD

```
1. Abrir skill: crud-fullstack.md
2. Seguir passo a passo (Model → DTO → Mapper → Repository → Service → Controller → View)
3. Aplicar padrões: MapStruct, BaseEntity, Lombok, Translator, etc.
4. Validar com checklist no final
```

### Exemplo 2: Refatorar Código Legado

```
1. Abrir skill: adr-refactoring.md
2. Identificar desvios dos padrões
3. Usar exemplos antes/depois como referência
4. Aplicar refatoração gradualmente
5. Validar com código review usando skill como critério
```

### Exemplo 3: Usar IA para Gerar Código

```
1. Fornecer IA com skill relevante como contexto
2. Descrever o que deve ser gerado
3. IA usa exemplos da skill como referência
4. IA gera código seguindo os padrões
5. Validar código com checklist da skill
```

## ✨ Atualizações Recentes

### Versão 2.0 (2025-01-XX) - Migração para AI Skill Standards

- ✅ Todas as 16 skills migradas para o formato AI Skill Standards
- ✅ YAML frontmatter adicionado a todas as skills
- ✅ Nomenclatura em gerúndio aplicada (verbo + -ing)
- ✅ Descrições em terceira pessoa com "o quê + quando"
- ✅ Estrutura de seção padrão implementada
- ✅ Eficiência de tokens verificada (<5.000 tokens cada)
- ✅ README atualizado com novo formato padronizado
- ✅ Compatibilidade multiplataforma garantida (Claude, Gemini, OpenAI, Markdown)

### Versão 1.1 (2026-04-30)

- ✅ ADR-014 atualizado com melhores práticas de Javadoc
- ✅ README criado com mapeamento completo
- ✅ 9 skills documentadas e otimizadas para IA
- ✅ Exemplos de código melhorados
- ⏳ Integração KiloCode em andamento

## 📝 Licença & Autoria

Todas as skills são baseadas em ADRs do projeto ia-core e mantidas como documentação interna.

**Autores**: Equipe de Arquitetura - ia-core-apps
**Período de Revisão**: Anual (próxima: 2026-04-30)
**Padrão**: AI Skill Standards (https://skillseekersweb.com/docs/reference/ai-skill-standards)

