---
name: harness-preflight-check
description: >
  Verifica a integridade do harness ia-core-harness antes de iniciar o diálogo com o usuário.
  Confirma se o harness está instalado, se a configuração é válida, se as skills estão íntegras,
  se os symlinks resolvem e se não há segredos expostos. Reporta atualizações necessárias ou
  configuração inválida.
category: configuration
when_to_use: Execute no início de cada sessão de trabalho com o harness para garantir que o ambiente está saudável antes de qualquer operação.
tools:
  - Read
  - Grep
  - Glob
  - List
  - Bash
schema_version: "1"
protocol: persona
readonly: true
metadata:
  version: "1.0.0"
  persona: "harness-preflight-check"
  argument-hint: "[caminho raiz do projeto] | [modo: check|full]"
  fase: "preflight"
  rede: "ia-core-harness"
  permissions:
    bash: allow
    read: allow
    grep: allow
    glob: allow
    list: allow
---

# Harness Preflight Check

## Propósito

Validar que o harness ia-core-harness está íntegro e configurado corretamente **antes de iniciar qualquer diálogo ou operação com o usuário**. Se houver configuração inválida, skills desatualizadas, symlinks quebrados ou segredos expostos, o agente deve reportar e aguardar correção antes de prosseguir.

## Quando Usar

- **No início de cada sessão** de trabalho com o harness
- **Antes de delegar qualquer tarefa** para subagentes
- **Após mudanças** em `.agents/`, `config/`, ou dependências do harness
- **Quando o usuário reportar** comportamento inesperado do harness

## Etapas de Validação

### Etapa 1 — Verificar instalação do harness

Confirma que o `install-harness.sh` foi executado e a configuração existe:

```
[OK] install-harness.sh existe em: ia-core-harness/scripts/install-harness.sh
[OK] config/projects.json existe e é válido
[OK] .agents/estado-projeto.json existe (ou será criado na primeira execução)
```

### Etapa 2 — Validar configuração JSON (`validate-config.py`)

Executa `python3 scripts/validate-config.py <root>` para verificar:
- `package.json` válido e presente em `.agents/`
- Dependências com versões exatas (semver)
- Nenhuma divergência de versão entre manifestos
- `package-lock.json` sincronizado (se existir)
- `mcp.json` sem headers `Authorization` versionados
- Pacotes MCP via `npx` com versão exata (não `@latest`)

### Etapa 3 — Validar skills (`validate-skills.py --check`)

Executa `python3 scripts/validate-skills.py --check <root>` para verificar:
- Toda skill tem `name` e `description` no frontmatter
- `name` bate com o nome do diretório
- `version` usa semver válido (quando presente)
- `platforms` e `tags` são listas YAML não vazias (quando presentes)
- `README.md` do catálogo está sincronizado com o inventory de skills

### Etapa 4 — Validar symlinks (`validate-symlinks.sh`)

Executa `bash scripts/validate-symlinks.sh <root>` para verificar:
- Nenhum symlink quebrado (dangling) em: `.kilo`, `.kilocode`, `.devin`, `.aiassistant`, `.ai`, `.windsurf`, `.github`, `.agents`, `openspec`

### Etapa 5 — Varredura de segredos (`scan-secrets.sh`)

Executa `bash scripts/scan-secrets.sh <root>` para verificar:
- Nenhum token GitHub (`github_pat_`, `ghp_`)
- Nenhum token OpenAI/OpenRouter (`sk-or-v1-`, `sk-`)
- Nenhum token GitLab (`glpat-`)
- Referências a variáveis de ambiente (`${VAR}`) são aceitas

## Resultado Esperado

### Sucesso (tudo válido)

```
[PREFLIGHT] HARNESS SAUDAVEL
  - Instalacao: OK
  - Configuracao: OK
  - Skills: OK (N skills validadas)
  - Symlinks: OK
  - Segredos: OK
```

### Falha (configuração inválida ou atualização necessária)

```
[PREFLIGHT] HARNESS COM FALHAS
  - Instalacao: FALHA (install-harness.sh nao executado)
  - Configuracao: FALHA (package.json invalido ou dependencias sem versao exata)
  - Skills: FALHA (README desatualizado - execute validate-skills.py --write)
  - Symlinks: FALHA (N symlinks quebrados)
  - Segredos: FALHA (segredos em texto plano detectados)

ACAO NECESSARIA: Corrija os itens acima antes de iniciar o dialogo.
```

## Guardrails

- ❌ **Não inicie o diálogo com o usuário** se houver falhas críticas (configuração inválida, symlinks quebrados, segredos expostos)
- ❌ **Não delegue tarefas** para subagentes enquanto o preflight estiver com falhas
- ❌ **Não modifique** scripts de validação sem aprovação explícita
- ✅ **Sempre reporte** o resultado do preflight ao usuário antes de prosseguir
- ✅ **Sugira comandos de correção** específicos para cada falha encontrada

## Comandos de Correção Sugeridos

| Falha | Comando |
|-------|---------|
| Configuração inválida | `python3 scripts/validate-config.py <root>` |
| README de skills desatualizado | `python3 scripts/validate-skills.py --write <root>` |
| Symlinks quebrados | Recriar ou remover symlinks inválidos |
| Segredos expostos | Remover tokens hardcoded, usar variáveis de ambiente |
| Harness não instalado | `bash scripts/install-harness.sh` |

## Arquivos Relacionados

- **Script de instalação**: `scripts/install-harness.sh`
- **Validador de config**: `scripts/validate-config.py`
- **Validador de skills**: `scripts/validate-skills.py`
- **Validador de symlinks**: `scripts/validate-symlinks.sh`
- **Scanner de segredos**: `scripts/scan-secrets.sh`
- **Health check agregado**: `scripts/harness-health.sh`