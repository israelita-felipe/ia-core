# TC-ExtracaoConceitos-Engenharia

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-ExtracaoConceitos-Engenharia |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Orquestrador do harware |
| Change Fonte | adaptacao-conceitos-engenharia-harware |
| CDU Referência | CDU001-ExtracaoConceitosEngenharia |
| RN Referência | RN_ExtracaoConceitos |

## Cenários de Teste

---

### TC-001: Criação de state.json na raiz do projeto

**Cenário**: Verificar se o state.json é criado corretamente na raiz do projeto com todos os campos obrigatórios.

**Pré-condições**:
- Harness ia-core-harness instalado
- Nenhum state.json existente na raiz

**Passos**:
1. Executar task T-001 (criar state.json)
2. Verificar se o arquivo state.json existe na raiz do projeto
3. Verificar se contém os campos: projeto, versao, fase_atual, ultima_atualizacao, caminhos, extracao, tasks_openspec, provider_por_tarefa, aprovacao_code_review, rastreabilidade, personas, fluxo, checkpoints

**Resultado Esperado**:
- Arquivo state.json criado na raiz do projeto
- Todos os campos obrigatórios estão presentes
- `fase_atual` é `"descricao"`
- Nenhum arquivo do projeto alvo foi modificado

**Dados de Teste**:
- Caminho raiz: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia, RN-ENG-004

---

### TC-002: Criação de matrizes de rastreabilidade

**Cenário**: Verificar se as matrizes spec-código e código-spec são criadas corretamente.

**Pré-condições**:
- state.json existente na raiz
- Pasta `rastreabilidade/` não existente

**Passos**:
1. Executar task T-002 (criar matrizes de rastreabilidade)
2. Verificar se `rastreabilidade/spec-impact-matrix.md` existe
3. Verificar se `rastreabilidade/code-spec-matrix.md` existe
4. Verificar se ambas têm cabeçalho de tabela adequado

**Resultado Esperado**:
- Ambas as matrizes são criadas
- `spec-impact-matrix.md` tem colunas: Spec ID, Arquivo de Código, Linha, Nível de Confiança
- `code-spec-matrix.md` tem colunas: Arquivo de Código, Spec ID, Nível de Confiança

**Dados de Teste**:
- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/rastreabilidade/`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia, RN-ENG-003

---

### TC-003: Criação de docs/vision.md (AIUP)

**Cenário**: Verificar se o template de visão do produto é criado corretamente.

**Pré-condições**:
- Pasta `docs/` existente ou a ser criada

**Passos**:
1. Executar task T-003 (criar vision.md)
2. Verificar se `docs/vision.md` existe
3. Verificar se contém seções: Missão, Usuários Alvo, Objetivos, Escopo, Restrições

**Resultado Esperado**:
- Arquivo `docs/vision.md` criado
- Todas as seções obrigatórias estão presentes
- Conteúdo é template preenchível

**Dados de Teste**:
- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/docs/vision.md`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia

---

### TC-004: Criação de pasta de ADRs retroativos

**Cenário**: Verificar se a pasta `docs/architecture/decisions/retroativos/` é criada.

**Pré-condições**:
- Pasta `docs/architecture/decisions/` existente

**Passos**:
1. Executar task T-004 (criar pasta de ADRs retroativos)
2. Verificar se `docs/architecture/decisions/retroativos/` existe
3. Verificar se é um diretório vazio ou contém README explicativo

**Resultado Esperado**:
- Diretório `docs/architecture/decisions/retroativos/` existe
- Está vazio ou contém documentação explicativa

**Dados de Teste**:
- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/docs/architecture/decisions/retroativos/`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia

---

### TC-005: Criação de config.toml e plan.md

**Cenário**: Verificar se os arquivos de configuração e plano são criados na raiz.

**Pré-condições**:
- Nenhum config.toml ou plan.md existente na raiz

**Passos**:
1. Executar task T-005 (criar config.toml e plan.md)
2. Verificar se `config.toml` existe na raiz
3. Verificar se `plan.md` existe na raiz
4. Verificar se config.toml tem seções de configuração de extração
5. Verificar se plan.md tem plano de exploração editável

**Resultado Esperado**:
- Ambos os arquivos existem na raiz
- config.toml tem configuração válida
- plan.md tem estrutura de plano de exploração

**Dados de Teste**:
- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia

---

### TC-006: Validação de matrizes de rastreabilidade

**Cenário**: Verificar se o script de validação detecta inconsistências entre spec e código.

**Pré-condições**:
- Matrizes de rastreabilidade existentes
- Script `validate-rastreabilidade.py` criado

**Passos**:
1. Executar script `validate-rastreabilidade.py`
2. Verificar se o script executa sem erro
3. Verificar se gera relatório de validação
4. Verificar se especs sem código e código sem specs são identificados

**Resultado Esperado**:
- Script executa com sucesso
- Relatório de validação é gerado
- Inconsistências são identificadas e reportadas

**Dados de Teste**:
- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/scripts/validate-rastreabilidade.py`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia, RN-ENG-003

---

### TC-007: Health check do harness

**Cenário**: Verificar se o harness está saudável após todas as mudanças.

**Pré-condições**:
- Todas as tasks implementadas
- state.json atualizado
- Matrizes de rastreabilidade criadas

**Passos**:
1. Executar `bash scripts/harness-health.sh`
2. Verificar se o status é `HARNESS SAUDAVEL`
3. Verificar se configuração, skills, links e segredos estão OK

**Resultado Esperado**:
- Health check retorna `HARNESS SAUDAVEL`
- Todas as validações passam (Configuração, Skills, Links, Segredos)

**Dados de Teste**:
- Comando: `bash scripts/harness-health.sh /home/israel/git/ia-core-apps/ia-core/ia-core-harness`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia

---

### TC-008: Não destrutividade do projeto alvo

**Cenário**: Verificar que nenhum arquivo existente do projeto alvo foi modificado durante a extração.

**Pré-condições**:
- Projeto alvo com código existente
- Backup do estado original dos arquivos

**Passos**:
1. Executar todas as tasks de extração (T-001 a T-018)
2. Comparar estado dos arquivos do projeto alvo antes e depois
3. Verificar que nenhum arquivo existente foi modificado

**Resultado Esperado**:
- Nenhum arquivo existente do projeto alvo foi modificado
- Todas as escritas ficaram restritas a `docs/`, `openspec/`, `state.json`, `config.toml`, `plan.md`, `rastreabilidade/`

**Dados de Teste**:
- Projeto alvo: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia, RN-ENG-001

---

### TC-009: Nível de confiança nas especificações

**Cenário**: Verificar que toda afirmação na especificação tem nível de confiança definido.

**Pré-condições**:
- Especificações geradas a partir de código existente

**Passos**:
1. Revisar todas as especificações criadas
2. Verificar que cada afirmação tem campo `confianca` com valor `confirmado`, `inferido` ou `gap`
3. Verificar que afirmações com nível `gap` são marcadas para validação humana

**Resultado Esperado**:
- 100% das afirmações têm nível de confiança definido
- Afirmações com nível `gap` estão claramente identificadas

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia, RN-ENG-002

---

### TC-010: Migração de CDU/RN/TC para AIUP

**Cenário**: Verificar que após aprovação, CDU/RN/TC são migrados do OpenSpec para o AIUP.

**Pré-condições**:
- Change aprovada
- CDU em `openspec/changes/<change>/cdu/`
- RN em `openspec/changes/<change>/rn/`
- TC em `openspec/changes/<change>/test-cases/`

**Passos**:
1. Executar sincronização de rastreabilidade
2. Verificar que CDU foi copiado para `docs/use_cases/`
3. Verificar que RN foi copiado para `openspec/specs/<modulo>/specification/`
4. Verificar que TC foi copiado para `docs/test_cases/`
5. Verificar que pastas `cdu/`, `rn/`, `test-cases/` não existem mais no OpenSpec

**Resultado Esperado**:
- CDU, RN e TC estão no AIUP
- Pastas de origem no OpenSpec foram removidas
- `openspec/changes/<change>/` contém apenas `.openspec.yaml`, `proposal.md`, `spec.md`, `design.md`, `tasks.md`

**Referência CDU/RN**: CDU001-ExtracaoConceitosEngenharia, RN-ENG-005

---

## Critérios de Aceitação

- [ ] state.json criado na raiz com todos os campos obrigatórios
- [ ] Matrizes de rastreabilidade criadas e populadas
- [ ] docs/vision.md criado com template completo
- [ ] docs/architecture/decisions/retroativos/ criado
- [ ] config.toml e plan.md criados na raiz
- [ ] Script validate-rastreabilidade.py funcionando
- [ ] Health check passando (HARNESS SAUDAVEL)
- [ ] Nenhum arquivo do projeto alvo modificado
- [ ] 100% das afirmações com nível de confiança definido
- [ ] CDU/RN/TC migrados para AIUP após aprovação

## Rastreabilidade

- Change: adaptacao-conceitos-engenharia-harware
- CDU: CDU001-ExtracaoConceitosEngenharia
- RN: RN_ExtracaoConceitos
- Testes: TC-001 a TC-010