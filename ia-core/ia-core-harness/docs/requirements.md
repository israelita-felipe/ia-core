# Requisitos do Projeto ia-core

Este documento contém os requisitos funcionais e não-funcionais do projeto ia-core, extraídos dos casos de uso (CDU) originais e migrados para o padrão AI Unified Process.

## Requisitos Funcionais

Os requisitos funcionais estão organizados por caso de uso em `docs/use_cases/UC-XXX-*.md`. Cada UC corresponde a um CDU original do projeto ia-core.

| UC | Título | CDU Original | Status |
|----|--------|--------------|--------|
| UC-076 | Conversação Chat | CDU001 | Em Revisão |
| UC-077 | Manter Agente | CDU002 | Em Revisão |
| UC-078 | Manter Communication | CDU003 | Em Revisão |
| UC-079 | Manter Ferramenta | CDU004 | Em Revisão |
| UC-080 | Manter Ferramenta LLM | CDU005 | Em Revisão |
| UC-081 | Manter Flyway | CDU006 | Em Revisão |
| UC-082 | Manter Grammar | CDU007 | Em Revisão |
| UC-083 | Manter NLP | CDU008 | Em Revisão |
| UC-009 | Manter OWL | CDU009 | Em Revisão |
| UC-010 | Manter Ontologia | CDU010 | Em Revisão |
| UC-011 | Manter Quartz | CDU011 | Em Revisão |
| UC-012 | Manter REST | CDU012 | Em Revisão |
| UC-013 | Manter Report | CDU013 | Em Revisão |
| UC-014 | Manter Scheduler | CDU014 | Em Revisão |
| UC-015 | Manter Security | CDU015 | Em Revisão |
| UC-016 | Manter Skill | CDU016 | Em Revisão |
| UC-017 | Manter Template | CDU017 | Em Revisão |
| UC-018 | Orquestrar Sessão Agentes | CDU018 | Em Revisão |
| UC-019 | Operações CRUD Serviço | CDU019 | Em Revisão |
| UC-020 | Contexto Execução Serviço | CDU020 | Em Revisão |
| UC-021 | Anotações Transacionais | CDU021 | Em Revisão |
| UC-022 | Gerenciamento Views | CDU022 | Em Revisão |
| UC-023 | Conversores Dados | CDU023 | Em Revisão |
| UC-024 | Diálogos Confirmação | CDU024 | Em Revisão |
| UC-025 | Gerenciamento DTOs | CDU025 | Em Revisão |
| UC-026 | Tratamento Exceções Serviço | CDU026 | Em Revisão |
| UC-027 | Filtragem Dinâmica | CDU027 | Em Revisão |
| UC-028 | Utilitários JSON | CDU028 | Em Revisão |
| UC-029 | Internacionalização | CDU029 | Em Revisão |
| UC-030 | Manter Família | CDU030 | Em Revisão |
| UC-031 | Manter Pessoa | CDU031 | Em Revisão |
| UC-032 | Manter Evento | CDU032 | Em Revisão |
| UC-033 | Manter Escala | CDU033 | Em Revisão |
| UC-034 | Manter Conta | CDU034 | Em Revisão |
| UC-035 | Manter Despesa | CDU035 | Em Revisão |
| UC-036 | Manter Receita | CDU036 | Em Revisão |
| UC-037 | Manter Livro | CDU037 | Em Revisão |
| UC-038 | Manter Calendário | CDU038 | Em Revisão |
| UC-039 | Manter Inscrição | CDU039 | Em Revisão |
| UC-040 | Manter Patrocínio | CDU040 | Em Revisão |
| UC-041 | Manter Oração | CDU041 | Em Revisão |
| UC-042 | Manter Livro Bíblia | CDU042 | Em Revisão |
| UC-043 | Manter Grammar | CDU043 | Em Revisão |
| UC-044 | Manter NLP | CDU044 | Em Revisão |
| UC-045 | Apresentar Ajuda Online | CDU045 | Em Revisão |
| UC-046 | Manter Resilience | CDU046 | Em Revisão |
| UC-102 | Emitir Token | novo | Aprovado |
| UC-103 | Revogar Token | novo | Aprovado |
| UC-105 | Rotacionar Token | novo | Aprovado |
| UC-106 | Validar Token Offline | novo | Aprovado |
| UC-107 | Consultar Tokens | novo | Aprovado |

## Requisitos Não-Funcionais

| ID | Requisito | Métrica |
|----|-----------|---------|
| NFR-JWT-001 | Validação de token com baixa latência | Cache hit < 1 ms; fallback ao banco < 50 ms |
| NFR-JWT-002 | Revogação propagada aos componentes | < 1 s em single-node; limitada pelo TTL em multi-nó sem Redis |

## Regras de Negócio

As regras de negócio estão documentadas em `docs/architecture/decisions/RN-XXX-*.md`:

| RN | Título | CDU Relacionado | Status |
|----|--------|-----------------|--------|
| RN-001 | Anotações Transacionais | CDU021 | Ativo |
| RN-002 | Contexto Execução Serviço | CDU020 | Ativo |
| RN-003 | Conversação Chat | CDU001 | Ativo |
| RN-004 | Filtragem Dinâmica | CDU027 | Ativo |
| RN-005 | Gerenciamento Views | CDU022 | Ativo |
| RN-006 | Internacionalização | CDU029 | Ativo |
| RN-007 | Manter Agente | CDU002 | Ativo |
| RN-008 | Manter Communication | CDU003 | Ativo |
| RN-009 | Manter Ferramenta | CDU004 | Ativo |
| RN-010 | Manter Ferramenta LLM | CDU005 | Ativo |
| RN-011 | Manter Grammar | CDU043 | Ativo |
| RN-012 | Manter NLP | CDU044 | Ativo |
| RN-013 | Manter Ontologia | CDU010 | Ativo |
| RN-014 | Manter OWL | CDU009 | Ativo |
| RN-015 | Manter Report | CDU013 | Ativo |
| RN-016 | Manter Resilience | CDU046 | Ativo |
| RN-017 | Manter REST | CDU012 | Ativo |
| RN-018 | Manter Scheduler | CDU014 | Ativo |
| RN-019 | Manter Security | CDU015 | Ativo |
| RN-020 | Manter Template | CDU017 | Ativo |
| RN-021 | Operações CRUD Serviço | CDU019 | Ativo |
| RN-022 | Orquestrar Sessão Agentes | CDU018 | Ativo |
| RN-023 | Periodicidade | CDU011 | Ativo |
| RN-024 | Skills | CDU016 | Ativo |
| RN-025 | Tratamento Exceções Serviço | CDU026 | Ativo |

## Rastreabilidade

- Cada UC em `docs/use_cases/` corresponde a um CDU original
- Cada RN em `docs/architecture/decisions/` corresponde a uma regra de negócio original
- Os artefatos OpenSpec correspondem às changes de implementação
- Os testes correspondem aos TC em `docs/test_cases/`
