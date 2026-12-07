---
name: managing-architecture-decision-records
description: >-
  Managing Architecture Decision Records (ADRs) by identifying architectural patterns,
  creating new ADRs for technical decisions, and updating existing documentation.
  Use when identifying new architectural patterns, creating ADRs for technical decisions,
  updating existing ADRs, conducting architectural audits, onboarding developers,
  or documenting architectural changes during refactoring.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - architecture
  - documentation
  - adr
  - patterns
  - java
  - spring-boot
---

# Gerenciando Architecture Decision Records

Gerenciando ADRs para manter documentação arquitetural sincronizada com o código real,
garantindo que decisões técnicas sejam documentadas e acessíveis.

**Importante**: Esta skill se aplica aos módulos do **ia-core**, que funcionam como bibliotecas/framework e não podem compor uma aplicação por si só. Esses módulos são base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de desenvolvimento. Uma aplicação real é composta pela combinação de múltiplos módulos ia-core mais código específico do domínio da aplicação.

## 💡 Quando Usar Esta Skill

- Ao identificar novos padrões arquiteturais no código
- Ao criar um novo ADR para uma decisão técnica
- Ao atualizar um ADR existente com novas informações
- Ao conduzir auditorias de conformidade arquitetural
- Ao integrar novos desenvolvedores que precisam entender decisões
- Ao refatorar código e documentar mudanças arquiteturais

## ⚡ Referência Rápida

**Localização do ADR**: `/home/israel/git/ia-core-apps/ia-core/ADR/`

**Padrões Principais a Documentar**:
- MapStruct (@Mapper), Specification (SearchSpecification), Translator (classes *Translator)
- BaseEntity, Domain Events (BaseServiceEvent), EntityGraph (@NamedEntityGraph)
- ServiceConfig (extends *ServiceConfig), MVVM (ViewModel), Pagination
- Exception Handling, Testing, Logging, Javadoc, Lombok, Java 21

**Seções do Modelo ADR**: Status, Contexto, Decisão, Alternativas, Detalhes de Implementação, Consequências, Status de Implementação, Data, Revisores, Referências

**Checklist de Validação**: Título claro, Status definido, Contexto descrito, Decisão justificada, Alternativas consideradas, Exemplos incluídos, Consequências listadas, Status de implementação atualizado, Data preenchida, Revisores listados, Referências válidas, Numeração sequencial, README atualizado

## 📝 Exemplos de Código

### Exemplo 1: Criando um Novo ADR

```markdown
# ADR-040: Using Cache with Spring Cache Abstraction

## Status
✅ Aceito

## Contexto
The system needs to improve performance for frequent queries that don't change often,
such as lists of countries, states, and global configurations.

## Decisão
Use Spring Cache Abstraction with Caffeine implementation for local caching.

### Alternativas Consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| Caffeine (local) | - Rápido<br>- Simples | - Não distribuído |
| Redis (distribuído) | - Compartilhado | - Infra adicional |
| Sem cache | - Simplicidade | - Performance ruim |

## Implementação

```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("paises", "estados");
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.MINUTES));
        return cacheManager;
    }
}

@Service
public class PaisService {
    
    @Cacheable("paises")
    public List<PaisDTO> findAll() {
        return repository.findAll().stream()
            .map(mapper::toDTO)
            .toList();
    }
    
    @CacheEvict(value = "paises", allEntries = true)
    public PaisDTO save(PaisDTO dto) {
        // ...
    }
}
```

## Consequências

### Positivas
- ✅ Performance improved by 80% for cacheable queries
- ✅ Reduced database load
- ✅ Simple configuration with annotations

### Negativas
- ❌ Local cache not shared between instances
- ❌ Manual invalidation needed in some cases

## Status de Implementação
🔄 Em Andamento

## Data
2024-04-15
```

### Exemplo 2: Escaneando por Padrões

```bash
# List project modules
ls -la /home/israel/git/ia-core-apps/ia-core/

# Search for MapStruct Mappers
grep -r "@Mapper" --include="*.java" .

# Search for Specifications
grep -r "implements Specification" --include="*.java" .

# Search for Translators
grep -r "Translator" --include="*.java" . | grep "public final class"

# Search for BaseEntity
grep -r "extends BaseEntity" --include="*.java" .

# Search for Domain Events
grep -r "BaseServiceEvent" --include="*.java" .

# Search for EntityGraph
grep -r "@NamedEntityGraph" --include="*.java" .
```

### Exemplo 3: Tabela de Identificação de Padrões

| Padrão | Indicador | ADR Relacionado |
|---------|-----------|-------------|
| MapStruct | `@Mapper(componentModel = "spring")` | ADR-001 |
| Specification | `SearchSpecification`, `FilterRequest` | ADR-002 |
| Translator | Classes `*Translator` com constantes i18n | ADR-003 |
| ServiceConfig | `extends *ServiceConfig` | ADR-004 |
| Domain Events | `BaseServiceEvent`, `@EventListener` | ADR-005 |
| EntityGraph | `@NamedEntityGraph`, `@EntityGraph` | ADR-006 |
| BaseEntity | `extends BaseEntity` | ADR-007 |
| MVVM | `ViewModel`, `ViewModelConfig`, `PageView` | ADR-008 |
| Pagination | `ListBaseController`, `SearchRequestDTO` | ADR-009 |

## 🔧 Referência de API

**Nomenclatura de Arquivo ADR**: `XXX-titulo-do-padrao.md` (ex: `040-use-cache-para-performance.md`)

**Numeração ADR**: Sequencial com zeros à esquerda (001, 002, 003...)

**Comandos Principais**:
```bash
# List existing ADRs
ls -la /home/israel/git/ia-core-apps/ia-core/ADR/

# Find next ADR number
ls /home/israel/git/ia-core-apps/ia-core/ADR/*.md | grep -oP '^\d+' | sort -n | tail -1

# Search ADRs by keyword
grep -ri "mapstruct\|mapper" /home/israel/git/ia-core-apps/ia-core/ADR/
```

## 🏗️ Arquitetura

**Estrutura do ADR**:
- Contexto: Problema que motivou a decisão
- Decisão: O que foi decidido e por quê
- Alternativas: Opções consideradas com prós/contras
- Implementação: Detalhes técnicos com exemplos de código
- Consequências: Impactos positivos e negativos
- Status: Progresso da implementação

**Critérios de Identificação de Padrão**:
1. Recorrente: Aparece em múltiplas localizações de código
2. Impacto técnico: Afeta performance, segurança ou manutenibilidade
3. Decisão envolvida: Alternativas foram consideradas
4. Comunicação necessária: Outros desenvolvedores devem saber
5. Reutilizável: Pode ser aplicado em outros contextos

## ⚠️ Problemas Comuns

**Problema**: ADRs duplicados para o mesmo padrão
**Solução**: Pesquise ADRs existentes por título e conteúdo antes de criar novos

**Problema**: Lacunas na numeração de ADR
**Solução**: Sempre verifique o último número usado antes de criar um novo ADR

**Problema**: Status de implementação ausente
**Solução**: Sempre atualize a seção "Status de Implementação" quando o progresso mudar

**Problema**: Referências desatualizadas
**Solução**: Revise e atualize referências periodicamente, especialmente quando links externos mudam

## 📚 References

- [ADR-001: MapStruct](/home/israel/git/ia-core-apps/ia-core/ADR/001-use-mapstruct-for-mapping.md)
- [ADR-002: Specification](/home/israel/git/ia-core-apps/ia-core/ADR/002-use-specification-for-filtering.md)
- [ADR-003: Translator](/home/israel/git/ia-core-apps/ia-core/ADR/003-use-translator-for-i18n.md)
- [ADR-016: Best Practices](/home/israel/git/ia-core-apps/ia-core/ADR/016-best-practices-adr.md)
- [Michael Nygard's ADR Format](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions)
