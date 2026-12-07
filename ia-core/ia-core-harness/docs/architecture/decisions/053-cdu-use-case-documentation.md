---
status: accepted
date: 2026-12-05
decision-makers:
  - Equipe de Arquitetura
consulted:
  - Time de Desenvolvimento
informed:
  - Todos os desenvolvedores do harness
---

# ADR-053: Usar CDU para Documentação de Casos de Uso

## Status

✅ Aceito

## Contexto e Problema

Os CDUs (Casos de Uso de Domínio) são documentos importantes que descrevem o fluxo e as regras de negócio de um domínio de conhecimento. Cada CDU subsidia informações e restrições para elaboração dos casos de teste. Atualmente, o harness ia-core-harness não possui um padrão formalizado para estrutura e conteúdo de CDUs, o que dificulta a criação de casos de teste e a rastreabilidade entre requisitos e implementação.

## Drivers de Decisão

- Padronização na estrutura e conteúdo dos CDUs
- CDUs devem subsidiar casos de teste de forma consistente
- Centralização de CDUs para reutilização entre mudanças
- Rastreabilidade entre casos de uso e testes

## Opções Consideradas

### Opção A: CDUs dispersos em cada change (sem padrão centralizado)

**Prós:**
- Simplicidade inicial
- Flexibilidade por change

**Contras:**
- Falta de reutilização entre mudanças
- Dificuldade de manutenção
- Rastreabilidade prejudicada

### Opção B: Estrutura centralizada de CDUs no OpenSpec

**Prós:**
- Facilita reutilização de CDUs entre mudanças
- Centraliza documentação de casos de uso
- Melhora rastreabilidade entre casos de uso e testes
- Estrutura padronizada com metadados, atores, fluxos, regras

**Contras:**
- Overhead de manutenção da estrutura centralizada

## Resultado da Decisão

Adotar padrão formal para documentação de CDUs no harness ia-core-harness, centralizados no OpenSpec.

### Estrutura de Diretórios

```
openspec/changes/<change>/cdu/
├── CDU001-NomeDoCasoDeUso/
│   └── README.md
├── CDU002-OutroCasoDeUso/
│   └── README.md
└── ...
```

### Padrão de Nomenclatura

- CDU seguido de número sequencial de 3 dígitos
- Nome descritivo em kebab-case
- Exemplo: `CDU001-GerenciamentoUsuarios`

### Estrutura Obrigatória do CDU

1. **Metadados**: Nome, Versão, Data, Autor, Status, Módulos Alvo
2. **Descrição do Caso de Uso**: Objetivos, Escopo (Incluído/Excluído)
3. **Atores**: Tabela (Ator, Descrição, Tipo: Primário/Secundário)
4. **Pré-condições**: Estado do sistema antes do caso de uso
5. **Pós-condições**: Sucesso e Falha
6. **Fluxo Principal**: Given-When-Then (Dado-Quando-Então)
7. **Fluxos Alternativos**: Se aplicável
8. **Fluxos de Exceção**: Se aplicável
9. **Regras de Negócio**: Tabela com ID, Regra, Tipo, Aplicação
10. **Estrutura de Dados**: Entidades e relacionamentos
11. **Contratos de Interface**: Endpoints REST / métodos de serviço
12. **Requisitos Especiais**: Performance, Segurança, Conformidade
13. **Referências**: ADRs, CDUs relacionados, documentação técnica

Cada regra de negócio no CDU MUST usar o formato `[<PREFIXO>_<NNN>]` (ex: `[LGP_001]`, `[PES_001]`).

## Consequências

### Positivas

- CDUs mais completos e consistentes
- Melhor integração com casos de teste
- Regras de negócio reutilizáveis entre CDUs
- Melhor comunicação entre equipe

### Negativas

- Tempo adicional para documentação inicial
- Curva de aprendizado para nova estrutura

## Confirmação de Implementação

- A skill `openspec-create-domain-artifacts` gera CDUs seguindo este padrão
- O `openspec-specialist` valida a estrutura dos CDUs antes de aprovação

## Referências

1. BusinessAnalystMentor - Use Case Specification Guideline: https://businessanalystmentor.com/use-case-specification-guidelines/
2. ADR-054: RN para Regras de Negócio
3. ADR-012: Padrões de Teste Automatizado
4. ADR-066: Usar OpenSpec para Especificação de Mudanças