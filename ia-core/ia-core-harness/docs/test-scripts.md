# Scripts de Teste Unitário do Harness

Este documento descreve os scripts de teste unitário do ia-core-harness que validam funcionalidades críticas do orquestrador.

## Visão Geral

Os scripts de teste unitário localizados em `scripts/test-*.py` são testes offline que validam componentes do harness sem dependências externas. Eles não são referenciados diretamente no fluxo principal porque são executados sob demanda para validação de regressões.

## Scripts Disponíveis

### test-scan-secrets.py

**Propósito**: Testes de regressão para o scanner de segredos do harness.

**Funcionalidades testadas**:
- Detecção de tokens falsos (GitHub PAT, OpenAI, etc.)
- Verificação de que o scanner não vazia valores de fixtures no output
- Aceitação de referências a variáveis de ambiente (e.g., `${OPENROUTER_API_KEY}`)
- Rejeição de tokens em texto plano

**Execução**:
```bash
python3 scripts/test-scan-secrets.py
```

**Crítico para**: Garantir que o scanner de segredos não gere falsos positivos e não exponha valores sensíveis nos logs.

### test-validate-skills.py

**Propósito**: Testes para o validador de catálogo de skills.

**Funcionalidades testadas**:
- Geração de catálogo a partir de skills com frontmatter válido
- Validação de frontmatter (name, description, version, platforms, tags)
- Detecção de nome de skill que não corresponde ao diretório
- Detecção de skills sem descrição
- Detecção de links quebrados no catálogo (stale catalog)

**Execução**:
```bash
python3 scripts/test-validate-skills.py
```

**Crítico para**: Garantir que o catálogo de skills permanece consistente e válido após adições/remoções.

### test_alethe_routing_config.py

**Propósito**: Testes de contrato offline para a política de roteamento declarativa do Alethe.

**Funcionalidades testadas**:
- Configuração roteia através de Alethe global (XDG ou padrão)
- Apenas adaptadores/modelos free aprovados estão configurados
- Todo despacho requer tarefa classificada e brief
- Personas contêm apenas papel e fase (sem provider/model pins)
- Delegação aninhada é limitada a 1 nível e aguardada
- Metadados do harness não têm pins de provider/model
- Instalador verifica caminhos globais sem instalar cópias do Alethe

**Execução**:
```bash
python3 scripts/test_alethe_routing_config.py
```

**Crítico para**: Garantir que a configuração de roteamento do Alethe segue as políticas de governança e não introduz dependências diretas de providers.

### test_refresh_kilo_pricing.py

**Propósito**: Testes offline para atualização do preço do modelo free do Kilo.

**Funcionalidades testadas**:
- Atualização de modelo free a partir de catálogo mockado do Kilo
- Rejeição de catálogo inválido sem mutar arquivo de preço
- Preservação de outros modelos, billing e metadados existentes
- Resolução de caminhos de override XDG e padrão
- Conversão de valores per-token para per-million

**Execução**:
```bash
python3 scripts/test_refresh_kilo_pricing.py
```

**Crítico para**: Garantir que o script `refresh_kilo_pricing.py` atualiza corretamente os preços do Kilo sem corromper o arquivo de configuração.

## Executar Todos os Testes Unitários

```bash
python3 scripts/test-scan-secrets.py && \
python3 scripts/test-validate-skills.py && \
python3 scripts/test_alethe_routing_config.py && \
python3 scripts/test_refresh_kilo_pricing.py
```

## Integração com CI/CD

Estes testes podem ser integrados em pipelines de CI/CD para validar regressões antes de merges:

```yaml
- name: Run harness unit tests
  run: |
    cd ia-core/ia-core-harness
    python3 scripts/test-scan-secrets.py
    python3 scripts/test-validate-skills.py
    python3 scripts/test_alethe_routing_config.py
    python3 scripts/test_refresh_kilo_pricing.py
```

## Notas

- Estes scripts usam fixtures temporários e não modificam o harness
- São testes offline (não requerem conexão externa, exceto `test_refresh_kilo_pricing.py` que usa mocks)
- Devem ser executados após mudanças em:
  - `scan-secrets.sh`
  - `validate-skills.py`
  - `config.toml` (seção roteamento)
  - `refresh_kilo_pricing.py`
  - `.agents/skills/delegate-tasks-via-alethe/SKILL.md`
