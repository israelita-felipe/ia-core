---
adr: ADR-097
title: core-097:-adotar-tdd-guiado-por-test-cases-em-changes-openspec
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-097
title: "CORE-097: Adotar TDD guiado por Test-Cases em changes OpenSpec"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# CORE-097: Adotar TDD guiado por Test-Cases em changes OpenSpec

## Status

Aceito

## Contexto e Problema

Os Test-Cases de uma change OpenSpec expressam cenários de comportamento, mas podem ficar apenas como documentação ou ser convertidos em testes depois da implementação. Isso reduz a rastreabilidade entre requisito, teste executável e código, e deixa agentes de código tentados a validar apenas exemplos que já conhecem.

O ia-core já define padrões de testes automatizados em CORE-012 e exige artefatos de domínio antes da implementação. É necessário estabelecer como usar esses artefatos para produzir testes primeiro e implementar o comportamento em ciclos curtos, sem alterar silenciosamente o contrato da change.

## Drivers de Decisão

- Manter CDU, RN e Test-Cases como fontes rastreáveis da intenção funcional.
- Encontrar divergências entre entendimento e implementação antes de escrever código de produção.
- Aplicar TDD em pequenas fatias verticais, respeitando os padrões de testes e ferramentas do módulo.
- Reduzir o risco de uma implementação de agente que apenas se ajuste a exemplos visíveis.

## Decisão

Para mudanças funcionais especificadas em OpenSpec, os agentes e desenvolvedores **MUST** usar os cenários aprovados em `test-cases/` para orientar a criação de testes executáveis antes do código de produção, seguindo o ciclo **Red → Green → Refactor**.

Cada cenário deve ser rastreável a pelo menos um teste executável e, quando aplicável, às suas regras de negócio (`RN`) e caso de uso (`CDU`). A implementação deve avançar em fatias pequenas, mantendo coerência com `proposal.md`, `specs/`, `design.md`, `tasks.md`, CDU e RN. O teste verifica o comportamento esperado pelo artefato, não detalhes internos da solução.

Quando uma change produzir um script Flyway, o script gerado **MUST** ser idempotente conforme CORE-017. O teste/validação da migration **MUST** demonstrar, no dialeto de banco suportado, que reexecutar o SQL no estado final não altera esse estado nem duplica dados ou efeitos. A tabela de histórico do Flyway não conta como prova dessa propriedade.

Antes de implementar, o responsável **MUST** confirmar que os artefatos exigidos pela governança do projeto existem e estão aprovados. Se um artefato estiver ausente, incompleto ou em conflito com outro, deve interromper a implementação de produção e corrigir/revisar a change pelo workflow OpenSpec, obtendo a aprovação aplicável.

Os Test-Cases existentes são o conjunto inicial de aceitação, não uma prova de cobertura exaustiva. O responsável **SHOULD** derivar testes de borda e casos negativos do contrato já aprovado. Um novo comportamento ou mudança de critério exige atualizar os artefatos OpenSpec e obter aprovação; o teste não deve ser enfraquecido ou removido para acomodar a implementação.

## Opções Consideradas

1. **Manter testes após a implementação** — simples no curto prazo, mas posterga a descoberta de ambiguidades e rompe a rastreabilidade de intenção.
2. **Gerar testes apenas dos exemplos fornecidos** — cria cobertura inicial, porém pode levar agentes a sobreajustar a solução aos exemplos conhecidos.
3. **TDD guiado pelos artefatos, com verificação complementar do contrato (escolhida)** — conecta cenário aprovado, teste e implementação; ciclos curtos e casos derivados ajudam a encontrar lacunas sem redefinir requisitos por conta própria.

## Consequências

### Positivas

- Cada cenário aprovado passa a ter evidência executável e referência rastreável.
- Ambiguidades funcionais aparecem antes da implementação de produção.
- A validação fica alinhada aos padrões de teste do módulo e à change OpenSpec.

### Negativas

- O fluxo exige execução adicional de testes e pode aumentar o tempo inicial de uma mudança.
- Cenários de teste mal especificados ainda podem codificar expectativas incompletas; TDD não substitui revisão dos artefatos.
- Testes escritos primeiro não garantem qualidade se as asserções forem fracas ou espelharem a implementação.

## Confirmação

Uma implementação está conforme quando:

- os artefatos OpenSpec e de domínio obrigatórios foram validados antes do código de produção;
- os testes foram escritos e executados antes da implementação correspondente, com falha observável no ciclo Red quando o comportamento ainda não existia;
- todos os cenários aplicáveis estão ligados a testes e os testes relevantes passaram após a implementação e refatoração;
- se houver migration gerada, sua idempotência foi testada no banco/dialeto alvo, sem usar o histórico do Flyway como substituto dessa validação;
- a suíte pertinente foi executada e a change mantém rastreabilidade entre requisito, Test-Case, teste executável e código.

## Evidência e Limites

Os trabalhos abaixo orientam a decisão, mas não demonstram que TDD garante qualidade em qualquer contexto:

- Mathews e Nagappan, [*Test-Driven Development for Code Generation*](https://arxiv.org/abs/2402.13521) (2024), avaliaram geração de funções em MBPP e HumanEval e relataram melhores resultados quando testes eram fornecidos aos LLMs. O escopo é geração em benchmarks, não desenvolvimento de sistemas completos.
- Dieste et al., [*The role of slicing in test-driven development*](https://arxiv.org/abs/2407.13258) (2024), propõem ciclos TDD como fatias verticais pequenas descritas por contratos e relatam um experimento controlado na indústria; o artigo também observa incerteza sobre os fundamentos do método.
- Kato, [*GTDD: Generative Test-Driven Development for AI Coding Agents with Adversarial Testing*](https://arxiv.org/abs/2610.02952) (2026), alerta que agentes podem se adaptar a testes fixos e propõe geração de entradas novas por um agente de teste separado. Os resultados experimentais descritos se limitam a um armazenamento chave-valor com estado; a skill, portanto, trata testes complementares como verificação, não como requisito de adicionar agentes ou infraestrutura.

## Data

2026-10-27

## Referências

- CORE-012 — Testing Patterns.
- CORE-053 — CDU; CORE-054 — RN; CORE-066 — OpenSpec.
- [ADR/MADR: Markdown Architectural Decision Records](https://adr.github.io/madr/).
- Fontes arXiv listadas em **Evidência e Limites**.
