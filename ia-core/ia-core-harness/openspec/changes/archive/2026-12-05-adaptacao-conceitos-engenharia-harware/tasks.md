# Tasks — Adaptação de Conceitos de Engenharia ao ia-core-harness

Lista de tarefas de implementação para a change `adaptacao-conceitos-engenharia-harware`. Cada task está vinculada a um CDU/TC e deve ser executada via Alethe.

## Tarefas

- [ ] 1.1 Criar state.json na raiz do projeto
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: descricao)
  - RN: RN_ExtracaoConceitos (RB-005)
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Criação de state.json)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 1.2 Criar pasta rastreabilidade/ com matrizes spec-código e código-spec
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: extracao_conhecimento)
  - RN: RN_ExtracaoConceitos (RB-003)
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Criação de matrizes de rastreabilidade)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 1.3 Criar docs/vision.md template (AIUP)
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: especificar_aup)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Criação de visão do produto)
  - Provedor: claude | Modelo: claude-3-5-sonnet | Dry-run: obrigatório

- [ ] 1.4 Criar docs/architecture/decisions/retroativos/ para ADRs extraídos
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: extracao_conhecimento)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Pasta de ADRs retroativos)
  - Provedor: claude | Modelo: claude-3-5-sonnet | Dry-run: obrigatório

- [ ] 1.5 Criar config.toml e plan.md na raiz do projeto
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: descricao)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Configuração e plano)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 1.6 Criar script validate-rastreabilidade.py
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: sincronizar_rastreabilidade)
  - RN: RN_ExtracaoConceitos (RB-003)
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Validação de matrizes)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 1.7 Atualizar harness-health.sh para validar nova estrutura
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: sincronizar_rastreabilidade)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Health check atualizado)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 2.1 Criar persona Extrator de Conhecimento
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: extracao_conhecimento)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Persona de extração)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 2.2 Criar persona Validador de Confiança
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: validacao_confianca)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Persona de validação)
  - Provedor: claude | Modelo: claude-3-5-sonnet | Dry-run: obrigatório

- [ ] 2.3 Criar persona Sincronizador de Rastreabilidade
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: sincronizar_rastreabilidade)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Persona de sincronização)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 2.4 Criar skill extract-knowledge-from-code
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: extracao_conhecimento)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Skill de extração)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 2.5 Criar skill validate-confidence-levels
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: validacao_confianca)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Skill de validação de confiança)
  - Provedor: claude | Modelo: claude-3-5-sonnet | Dry-run: obrigatório

- [ ] 2.6 Criar skill sync-traceability-matrices
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: sincronizar_rastreabilidade)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Skill de sincronização)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 3.1 Adaptar code-implementer para usar matriz de rastreabilidade
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: implementar)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Implementação com rastreabilidade)
  - Provedor: codex | Modelo: codex | Dry-run: obrigatório

- [ ] 3.2 Adaptar code-review para validar rastreabilidade e confiança
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: code_review)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Revisão com rastreabilidade)
  - Provedor: claude | Modelo: claude-3-5-sonnet | Dry-run: obrigatório

- [ ] 3.3 Adaptar arquiteto para validar decisões retroativas
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: especificar_aup)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Validação de ADRs retroativos)
  - Provedor: claude | Modelo: claude-3-5-sonnet | Dry-run: obrigatório

- [ ] 3.4 Atualizar install-harness.sh para copiar novas personas e skills
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: gerar_openspec)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Instalação de novas personas)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

- [ ] 3.5 Executar health check completo
  - CDU: CDU001-ExtracaoConceitosEngenharia (Fluxo: aprovado)
  - RN: RN_ExtracaoConceitos
  - TC: TC-ExtracaoConceitos-Engenharia (Cenário: Health check final)
  - Provedor: kilo | Modelo: kilo-auto | Dry-run: obrigatório

## Regras de Execução

- Todas as tasks requerem dry-run antes da execução real
- Workers NÃO fazem commit (apenas deixam o código pronto para revisão)
- Cada task está vinculada a um CDU e TC
- Provedor e modelo são definidos por tarefa
- Ordem de execução segue o fluxo de fases definido em state.json

## Rastreabilidade

- Change: adaptacao-conceitos-engenharia-harware
- CDU: CDU001-ExtracaoConceitosEngenharia
- RN: RN_ExtracaoConceitos
- TC: TC-ExtracaoConceitos-Engenharia