# Design: Revisão de Clean Code e Javadoc em todos os módulos ia-core-*

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **Módulos ia-core-*** | 30+ módulos Maven, ~1.590 classes Java |
| **Javadoc** | Inconsistente: algumas classes têm javadoc completo, outras não têm nada |
| **Clean Code** | Métodos longos, mágic numbers, código comentado, imports desorganizados |
| **Nomenclatura** | Inconsistente entre módulos (sufixos variados sem critério claro) |
| **Ferramentas** | Checkstyle, SpotBugs não configurados consistentemente em todos os módulos |
| **Checklist de revisão** | Não existe checklist padronizado para revisão de código |

## Goals / Non-Goals

**Goals:**
1. Adicionar javadoc padronizado em todas as classes públicas, métodos públicos e campos públicos
2. Aplicar regras de clean code (SRP, métodos curtos, sem mágic numbers, sem código morto)
3. Organizar imports (ordem alfabética, sem wildcard, remover não utilizados)
4. Padronizar convenções de命名 entre todos os módulos
5. Criar checklist de revisão de clean code e javadoc
6. Criar métricas de qualidade de código (cobertura de javadoc, número de violações)

**Non-Goals:**
- Refatorar arquitetura de classes (apenas melhorar documentação e limpeza)
- Mudar comportamento de métodos (apenas javadoc e formatação)
- Adicionar novos testes unitários (apenas revisar existentes)
- Substituir ferramentas de build (Maven permanece)

## Decisions

### D-01: Idioma do Javadoc
**Decisão:** Javadoc em português do Brasil, consistente com a documentação existente no projeto.
**Justificativa:** O projeto já usa português em comentários e documentação; manter consistência.

### D-02: Abordagem de Revisão
**Decisão:** Revisão classe por classe com checklist padronizado, priorizando classes públicas e APIs públicas.
**Justificativa:** Classes privadas e internas podem ter javadoc simplificado; foco no que é exposto para outros desenvolvedores.

### D-03: Prioridade de Módulos
**Decisão:** Revisar na ordem: módulos de modelo (model) → serviço (service) → REST → view → segurança → LLM → outros.
**Justificativa:** Módulos de modelo e serviço são a base; alterações neles impactam todos os outros.

### D-04: Ferramentas de Apoio
**Decisão:** Usar Checkstyle para validação automática de imports e formatação; SpotBugs para detecção de código morto.
**Justificativa:** Automatiza verificações repetitivas; o foco humano fica nas decisões de design e javadoc.

### D-05: Sufixos de Classe
**Decisão:** Padronizar sufixos por camada:
- `*Service` — camada de serviço de negócio
- `*Repository` — camada de persistência
- `*Controller` — camada REST
- `*View` — camada de interface (Vaadin)
- `*Handler` — handlers de eventos/cadeia de responsabilidade
- `*Validator` — validadores de negócio
- `*Config` — classes de configuração
- `*DTO` — objetos de transferência de dados
- `*Exception` — exceções customizadas
- `*Mapper` — conversores de entidade ↔ DTO

### D-06: Formato de Javadoc
**Decisão:** Todo javadoc de classe pública segue o formato:

```java
/**
 * Descrição clara do propósito da classe.
 *
 * @author Nome do Autor
 * @since Versão
 * @see ClasseRelacionada
 */
```

Todo método público segue o formato:

```java
/**
 * Descrição do que o método faz.
 *
 * @param parametro descrição do parâmetro
 * @return descrição do retorno (se não void)
 * @throws ExcecaoQuando ocorre
 * @see MetodoRelacionado
 */
```

## Components

### Checklist de Revisão (CCJD-Checklist.md)
Arquivo markdown com checklist por classe a ser preenchido durante a revisão.

### Regras de Nomenclatura (NamingConvention.md)
Documento com convenções de命名 por camada e tipo de classe.

### Configuração Checkstyle
Arquivo `checkstyle.xml` para validação automática de imports, formatação e命名.

### Script de Análise
Script para contar classes sem javadoc, métodos longos, mágic numbers, etc.

## Impact

| Módulo | Ação Principal |
|--------|---------------|
| Todos os 30+ módulos | Revisar javadoc e clean code em classes públicas |
| Módulos de modelo | Javadoc em entidades, DTOs, enums |
| Módulos de serviço | Javadoc em serviços, repositórios, validadores |
| Módulos de segurança | Javadoc em handlers, filtros, configurações |
| Módulos de LLM | Javadoc em serviços OWL, agentes, ferramentas |
| Módulos de comunicação | Javadoc em serviços de envio, templates |
| Módulos de Quartz | Javadoc em jobs, schedulers, triggers |
| Módulos de Flyway | Javadoc em scripts de migração |
| Módulos de view | Javadoc em componentes Vaadin, view models |

### Recursos
- **Checklist**: `docs/reviews/clean-code-javadoc-checklist.md`
- **Convenções**: `docs/reviews/naming-convention.md`
- **Checkstyle**: `checkstyle/checkstyle.xml` (raiz de cada módulo)
- **Script**: `scripts/analyze-code-quality.py`

### Banco de Dados
- Nenhuma alteração necessária

## Referências
- **Clean Code** — Robert C. Martin
- **Effective Java** — Joshua Bloch (3ª edição)
- **Oracle Java Code Conventions** — https://www.oracle.com/java/technologies/javase/codeconventions-contents.html
- **Javadoc Guidelines** — https://www.oracle.com/technical-resources/articles/java/javadoc-tool.html
- **Checkstyle** — https://checkstyle.sourceforge.io/
