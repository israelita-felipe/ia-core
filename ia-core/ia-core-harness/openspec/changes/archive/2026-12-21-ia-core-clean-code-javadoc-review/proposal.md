# Proposal: Revisão de Clean Code e Javadoc em todos os módulos ia-core-*

## Why

### Problema Atual
O ecossistema `ia-core-*` possui mais de 30 módulos Maven com milhares de classes Java, mas não há um padrão unificado de:
- **Javadoc**: muitas classes públicas, métodos e campos carecem de javadoc ou possuem javadoc incompleto/inconsistente
- **Clean Code**: métodos longos, classes com muitas responsabilidades, variáveis com nomes não descritivos, mágic numbers, código duplicado
- **Imports**: imports não organizados, imports não utilizados, imports com wildcard (*)
- **Código morto**: classes, métodos e campos não utilizados que não foram removidos
- **Nomenclatura**: convenções de命名 inconsistentes entre módulos (ex: algumas classes usam sufixo `Manager`, outras `Service`, outras `Handler` sem critério claro)
- **Documentação de decisão**: não há registro de por que certas decisões de design foram tomadas

### Oportunidade
Aplicar clean code e javadoc padronizado traz benefícios imediatos:
- **Manutenibilidade**: código mais fácil de ler, entender e modificar
- **Onboarding**: novos desenvolvedores entendem o código mais rapidamente
- **Qualidade**: menos bugs por código mais claro e bem documentado
- **Rastreabilidade**: javadoc serve como documentação técnica que acompanha o código
- **Revisão de código**: checklist padronizado acelera PR reviews

## What Changes

### Escopo
Todas as classes Java públicas em todos os módulos listados no `.openspec.yaml` (30+ módulos do ecossistema ia-core-*).

### Regras de Clean Code

| Regra | Descrição | Severidade |
|-------|-----------|------------|
| CC-001 | Classes com responsabilidade única (SRP) | Alta |
| CC-002 | Métodos com no máximo 30 linhas | Alta |
| CC-003 | Parâmetros de método no máximo 4 | Média |
| CC-004 | Não usar mágic numbers | Média |
| CC-005 | Variáveis com nomes descritivos (em português ou inglês, consistente) | Média |
| CC-006 | Não deixar código comentado (código morto) | Alta |
| CC-007 | Imports organizados (ordem alfabética, sem wildcard) | Baixa |
| CC-008 | Remover imports não utilizados | Baixa |
| CC-009 | Tratamento de exceções específico (não `catch Exception`) | Alta |
| CC-010 | Camadas bem definidas (Controller → Service → Repository) | Alta |

### Regras de Javadoc

| Regra | Descrição | Severidade |
|-------|-----------|------------|
| JD-001 | Toda classe pública deve ter javadoc com `@author` e `@since` | Alta |
| JD-002 | Todo método público deve ter javadoc com `@param`, `@return`, `@throws` | Alta |
| JD-003 | Todo campo público deve ter javadoc | Média |
| JD-004 | Javadoc deve descrever o propósito, não apenas repetir o nome | Alta |
| JD-005 | Usar `@see` para referências a classes relacionadas | Média |
| JD-006 | Usar `@deprecated` com motivo e versão de remoção | Média |
| JD-007 | Javadoc em português (consistente com a documentação do projeto) | Alta |

### Checklist de Revisão por Classe

Para cada classe revisada, marcar:
- [ ] Classe tem javadoc com propósito claro?
- [ ] `@author` e `@since` preenchidos?
- [ ] Todos os métodos públicos têm javadoc?
- [ ] Todos os parâmetros têm `@param`?
- [ ] `@return` preenchido (se aplicável)?
- [ ] `@throws` documentado (se aplicável)?
- [ ] Nomes de classes seguem convenção (CamelCase, sufixo apropriado)?
- [ ] Nomes de métodos seguem convenção (camelCase, verbo no infinitivo)?
- [ ] Nomes de variáveis são descritivos?
- [ ] Não há mágic numbers?
- [ ] Não há código comentado/morto?
- [ ] Imports organizados e sem não utilizados?
- [ ] Métodos têm no máximo 30 linhas?
- [ ] Parâmetros no máximo 4?
- [ ] Tratamento de exceções específico?
- [ ] Classe tem responsabilidade única?

## Impact

| Módulo | Classes estimadas | Impacto |
|--------|-------------------|---------|
| ia-core-model | ~150 | Javadoc em entidades, DTOs, enums |
| ia-core-service | ~200 | Javadoc em serviços de negócio |
| ia-core-security-service | ~180 | Javadoc em handlers, validadores, configs |
| ia-core-llm-service | ~220 | Javadoc em serviços OWL, LLM, agentes |
| ia-core-communication-service | ~120 | Javadoc em serviços de comunicação |
| ia-core-quartz-service | ~80 | Javadoc em jobs, schedulers |
| ia-core-flyway-service | ~40 | Javadoc em migrações |
| Outros (23 módulos) | ~600 | Javadoc em views, REST, modelos, testes |
| **Total** | **~1.590 classes** | **Revisão completa de clean code e javadoc** |

### Bancos de Dados
- Nenhuma alteração de schema necessária
- Nenhuma tabela JPA nova

### Migração
- Não há migração de dados
- Apenas alterações de código-fonte (comentários e estrutura)

## Referências
- **Clean Code** — Robert C. Martin
- **Effective Java** — Joshua Bloch
- **Oracle Java Code Conventions** — Convenções de código Java
- **Javadoc Guidelines** — Oracle Javadoc documentation guide
