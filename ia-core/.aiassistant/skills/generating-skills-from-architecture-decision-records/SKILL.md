---
name: generating-skills-from-architecture-decision-records
description: >-
  Generating AI skills based on patterns identified in Architecture Decision Records (ADRs)
  to transform architectural documentation into practical guides for developers and AI assistants.
  Use when a new ADR is created and needs to be transformed into a practical skill,
  an existing ADR needs to be updated in the corresponding skill, creating a skill for
  a pattern not documented as an ADR, consolidating multiple ADRs into a single skill,
  generating code examples for a skill, or creating validation checklists for patterns.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - skill-generation
  - adr
  - documentation
  - architecture
  - java
  - spring-boot
---

# Gerando Skills a partir de Architecture Decision Records

Gerando skills de IA a partir de ADRs para transformar documentação arquitetural em guias práticos e acionáveis.

**Importante**: Esta skill se aplica aos módulos do **ia-core**, que funcionam como bibliotecas/framework e não podem compor uma aplicação por si só. Esses módulos são base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de desenvolvimento. Uma aplicação real é composta pela combinação de múltiplos módulos ia-core mais código específico do domínio da aplicação.

## 💡 Quando Usar Esta Skill

- Quando um novo ADR é criado e precisa ser transformado em uma skill prática
- Quando um ADR existente precisa ser atualizado na skill correspondente
- Ao criar uma skill para um padrão não documentado como ADR
- Ao consolidar múltiplos ADRs em uma única skill
- Ao gerar exemplos de código para uma skill
- Ao criar checklists de validação para padrões

## ⚡ Referência Rápida

**Localização do ADR**: `/home/israel/git/ia-core-apps/ia-core/ADR/`
**Localização das Skills**: `/home/israel/git/gestor-igreja/Biblia/.kilocode/skills/`

**Mapeamento ADR → Skill**:
| Seção do ADR | Seção da Skill |
|-------------|---------------|
| Contexto | Descrição / Quando Usar |
| Decisão | Descrição / Passo a Passo |
| Alternativas | Passo a Passo (comparação antes/depois) |
| Exemplos de Código | Exemplos de Código |
| Consequências | Quando Usar (limitações) |
| Status de Implementação | Checklist |
| Referências | Referências |

**Quando um ADR Pode Gerar uma Skill**:
1. Acionável: Pode ser aplicado diretamente ao código
2. Exemplos claros: Exemplos de código disponíveis
3. Critérios de validação: Checklist verificável existe
4. Recorrente: Aplicável em múltiplas situações
5. Impacto significativo: Melhora qualidade ou produtividade

**Tipos de Skill**:
| Tipo | Exemplo | ADRs Relacionados |
|------|---------|--------------|
| Refatoração | adr-refactoring | Todos os ADRs |
| CRUD Fullstack | crud-fullstack | ADR-001 a ADR-024 |
| Padrão Específico | mapstruct-mapper | ADR-001 |
| Arquitetura | mvvm-pattern | ADR-008 |
| Segurança | jwt-auth | ADR-028 |
| Performance | entitygraph-optimization | ADR-006 |
| Testes | testing-patterns | ADR-012 |

## 📝 Exemplos de Código

### Exemplo 1: Gerando Skill para MapStruct (ADR-001)

```markdown
# MapStruct Mapper - Creating Mappers with MapStruct

## Description
Skill for creating DTO ↔ Entity mappers using MapStruct, following the pattern defined in ADR-001. Enables type-safe mapping with compile-time code generation.

## When to Use
- When a JPA entity and corresponding DTO exist
- When manual mapping code exists between objects
- When creating a new CRUD
- When refactoring manual mappers

## Patterns Applied

| ADR | Pattern | Description |
|-----|---------|-------------|
| ADR-001 | MapStruct | DTO ↔ Entity mapping |
| ADR-007 | BaseEntity | Entities extend BaseEntity |
| ADR-021 | Lombok | Boilerplate reduction |

## Step by Step

### 1. Create the Mapper Interface

#### Before (Manual - ❌)
```java
public class PessoaMapper {
    public PessoaDTO toDTO(Pessoa pessoa) {
        PessoaDTO dto = new PessoaDTO();
        dto.setId(pessoa.getId());
        dto.setNome(pessoa.getNome());
        dto.setCpf(pessoa.getCpf());
        return dto;
    }
    
    public Pessoa toEntity(PessoaDTO dto) {
        Pessoa pessoa = new Pessoa();
        pessoa.setId(dto.getId());
        pessoa.setNome(dto.getNome());
        pessoa.setCpf(dto.getCpf());
        return pessoa;
    }
}
```

#### After (MapStruct - ✅)
```java
package com.ia.biblia.service.pessoa.mapper;

import com.ia.biblia.model.pessoa.Pessoa;
import com.ia.biblia.service.pessoa.dto.PessoaDTO;
import com.ia.core.model.BaseEntityMapper;
import org.mapstruct.Mapper;

/**
 * Mapper for conversion between Pessoa and PessoaDTO.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Mapper(componentModel = "spring")
public interface PessoaMapper extends BaseEntityMapper<Pessoa, PessoaDTO> {
    
    @Override
    PessoaDTO toDTO(Pessoa entity);
    
    @Override
    Pessoa toEntity(PessoaDTO dto);
}
```

### 2. Configure Relationships

When the entity has relationships:

```java
@Mapper(componentModel = "spring", uses = { EnderecoMapper.class })
public interface PessoaMapper extends BaseEntityMapper<Pessoa, PessoaDTO> {
    
    @Mapping(target = "enderecos", source = "enderecos")
    @Override
    PessoaDTO toDTO(Pessoa entity);
    
    @Override
    Pessoa toEntity(PessoaDTO dto);
}
```

### 3. Use the Mapper in Service

```java
@Service
@Slf4j
public class PessoaService extends DefaultSecuredBaseService<Pessoa, PessoaDTO> {
    
    public PessoaService(PessoaServiceConfig config) {
        super(config);
    }
    
    public PessoaDTO buscarPorId(Long id) {
        log.debug("Buscando pessoa com id: {}", id);
        Pessoa pessoa = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Pessoa", id));
        return getConfig().getMapper().toDTO(pessoa);
    }
}
```

## Checklist

- [ ] Mapper is an interface (not a class)
- [ ] Uses `@Mapper(componentModel = "spring")`
- [ ] Extends `BaseEntityMapper<Entity, DTO>`
- [ ] Methods `toDTO` and `toEntity` defined
- [ ] Complete Javadoc with `@author` and `@since`
- [ ] `uses` configured for related mappers
- [ ] `@Mapping` used for custom mappings
- [ ] Unit tests for the mapper

## References

- [ADR-001: MapStruct](/home/israel/git/ia-core-apps/ia-core/ADR/001-use-mapstruct-for-mapping.md)
- [MapStruct Documentation](https://mapstruct.org/documentation/stable/reference/html/)
```

### Exemplo 2: Gerando Skill para Padrão Specification (ADR-002)

```markdown
# Specification Pattern - Dynamic Filters

## Description
Skill for implementing dynamic filters and flexible queries using Specification Pattern (JPA Criteria API), following the pattern defined in ADR-002.

## When to Use
- When implementing search with filters in a CRUD
- When multiple filter combinations exist
- When avoiding repository methods for each combination
- When refactoring manual dynamic queries

## Patterns Applied

| ADR | Pattern | Description |
|-----|---------|-------------|
| ADR-002 | Specification | Dynamic filters with Criteria API |
| ADR-003 | Translator | Internationalization of labels |
| ADR-009 | Pagination | Pagination with ListBaseController |

## Step by Step

### 1. Create the SearchRequest

#### Before (Specific methods - ❌)
```java
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    List<Pessoa> findByNome(String nome);
    List<Pessoa> findByTipo(TipoPessoa tipo);
    List<Pessoa> findByNomeAndTipo(String nome, TipoPessoa tipo);
}
```

#### After (Specification - ✅)
```java
package com.ia.biblia.service.pessoa.dto;

import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.FilterProperty;
import com.ia.core.model.filter.FilterRequestDTO;
import com.ia.core.model.filter.OperatorDTO;
import com.ia.core.service.dto.SearchRequestDTO;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Search request for Pessoa with dynamic filters.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PessoaSearchRequest extends SearchRequestDTO {
    
    private static final Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();
    
    protected PessoaSearchRequest() {
        createFilters(filterMap, PessoaTranslator.NOME,
                      PessoaDTO.CAMPOS.NOME, FieldType.STRING,
                      OperatorDTO.LIKE, OperatorDTO.EQUAL);
        createFilters(filterMap, PessoaTranslator.TIPO,
                      PessoaDTO.CAMPOS.TIPO, FieldType.ENUM,
                      OperatorDTO.EQUAL, OperatorDTO.IN);
    }
    
    @Override
    public Map<FilterProperty, Collection<FilterRequestDTO>> getAvaliableFilters() {
        return filterMap;
    }
}
```

### 2. Use in Controller

```java
@PostMapping("/search")
public ResponseEntity<Page<PessoaDTO>> search(
        @Valid @RequestBody PessoaSearchRequest request) {
    Page<PessoaDTO> page = getService().findAll(request.toSearchRequest());
    return ResponseEntity.status(HttpStatus.OK).body(page);
}
```

## Checklist

- [ ] SearchRequest extends `SearchRequestDTO`
- [ ] Filters defined with `createFilters`
- [ ] Appropriate operators for each field
- [ ] Correct FieldType for each data type
- [ ] Translator used for filter labels
- [ ] CAMPOS constants defined in DTO

## References

- [ADR-002: Specification](/home/israel/git/ia-core-apps/ia-core/ADR/002-use-specification-for-filtering.md)
```

## 🔧 Referência de API

**Estrutura do Modelo de Skill**:
```markdown
# Nome da Skill

## Descrição
[O que faz]. Use quando [gatilhos/cenários específicos].

## Quando Usar
- Situação 1
- Situação 2
- Situação 3

## Padrões Aplicados

| ADR | Padrão | Descrição |
|-----|--------|-----------|

## Passo a Passo

### 1. Nome do Passo
Descrição com exemplos de código antes/depois

## Checklist
- [ ] Item 1
- [ ] Item 2

## Referências
- [ADR-XXX](caminho)
```

**Nomenclatura de Arquivo**: kebab-case, descritivo (ex: `mapstruct-mapper.md`)

## 🏗️ Arquitetura

**Processo de Geração**:
1. **Ler ADR**: Extrair Contexto, Decisão, Alternativas, Exemplos
2. **Identificar aplicabilidade**: Verificar se o ADR é acionável
3. **Determinar tipo**: Refatoração, CRUD, Específico, Arquitetura, etc.
4. **Estruturar skill**: Aplicar modelo padrão
5. **Preencher seções**: Descrição, Quando Usar, Padrões, Passos, Exemplos
6. **Criar checklist**: Itens verificáveis
7. **Adicionar referências**: Links para ADRs e documentação externa

**Estratégia de Agrupamento**:
Múltiplos ADRs podem ser consolidados quando:
- São complementares (ex: CRUD usa MapStruct + Specification + Translator)
- Aplicados juntos no mesmo contexto
- Compartilhar uma skill evita duplicação

## ⚠️ Problemas Comuns

**Problema**: ADR muito teórico, sem exemplos de código
**Solução**: Adicionar exemplos práticos do código do projeto

**Problema**: Skill muito longa (>5000 tokens)
**Solução**: Dividir em múltiplas skills ou usar revelação progressiva

**Problema**: Descrição em primeira pessoa
**Solução**: Usar terceira pessoa: "Construindo X" não "Vou construir X"

**Problema**: Cláusula "quando usar" ausente
**Solução**: Sempre incluir cenários de gatilho específicos

**Problema**: Sem checklist de validação
**Solução**: Adicionar itens de checklist verificáveis

**Problema**: Referências desatualizadas
**Solução**: Verificar se todos os links são válidos e relevantes

## 📚 References

- [ADR-001: MapStruct](/home/israel/git/ia-core-apps/ia-core/ADR/001-use-mapstruct-for-mapping.md)
- [ADR-002: Specification](/home/israel/git/ia-core-apps/ia-core/ADR/002-use-specification-for-filtering.md)
- [ADR-003: Translator](/home/israel/git/ia-core-apps/ia-core/ADR/003-use-translator-for-i18n.md)
- [ADR-008: MVVM](/home/israel/git/ia-core-apps/ia-core/ADR/008-mvvm-architecture-with-viewmodel.md)
- [AI Skill Standards](https://skillseekersweb.com/docs/reference/ai-skill-standards)
