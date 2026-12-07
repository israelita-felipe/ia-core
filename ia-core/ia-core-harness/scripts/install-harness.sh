#!/usr/bin/env bash
# =============================================================================
# Script de instalação do ia-core-harness
# Modular por objetivo: cada seção instala/configura uma responsabilidade específica.
# Usa os scripts existentes em scripts/ para validação e health check.
# =============================================================================
set -uo pipefail

# -------------------------------------------------------------------------
# Argumentos de linha de comando (parametrização de CLIs opcionais)
# -------------------------------------------------------------------------
INSTALL_JUNIE=true
INSTALL_KILO=true
INSTALL_CLAUDE=false
INSTALL_CODEX=false
INSTALL_OPENCLAW=false
INSTALL_OPENCODE=false
INSTALL_SKILLS_NPX=false

while [[ $# -gt 0 ]]; do
  case "$1" in
    --with-claude)     INSTALL_CLAUDE=true   ; shift ;;
    --with-codex)      INSTALL_CODEX=true    ; shift ;;
    --with-openclaw)   INSTALL_OPENCLAW=true ; shift ;;
    --with-opencode)   INSTALL_OPENCODE=true ; shift ;;
    --with-skills-npx) INSTALL_SKILLS_NPX=true ; shift ;;
    --no-kilo)         INSTALL_KILO=false    ; shift ;;
    --no-junie)        INSTALL_JUNIE=false   ; shift ;;
    --help|-h)
      echo "Uso: $0 [opções]"
      echo ""
      echo "Opções:"
      echo "  --with-claude       Instalar Claude Code CLI"
      echo "  --with-codex        Instalar OpenAI Codex CLI"
      echo "  --with-openclaw     Registrar OpenClaw como CLI opcional (sem copiar Alethe)"
      echo "  --with-opencode     Instalar OpenCode CLI"
      echo "  --with-skills-npx   Instalar skills via npx install skills"
      echo "  --no-kilo           Não instalar Kilo CLI"
      echo "  --no-junie          Não instalar Junie CLI"
      echo "  --help, -h          Mostrar esta ajuda"
      exit 0
      ;;
    *)
      echo "Opção desconhecida: $1" >&2
      exit 1
      ;;
  esac
done

# -------------------------------------------------------------------------
# Variáveis de ambiente e caminhos
# -------------------------------------------------------------------------
HARNESS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
IA_CORE_DIR="${IA_CORE_DIR:-/home/israel/git/ia-core-apps/ia-core}"
BIBLIA_DIR="${BIBLIA_DIR:-/home/israel/git/gestor-igreja/Biblia}"
USER_HOME="${HOME}"
SCRIPTS_DIR="${HARNESS_DIR}/scripts"
if [[ -n "${XDG_CONFIG_HOME:-}" ]]; then
  ALETHE_CONFIG_DIR="${XDG_CONFIG_HOME}/alethe"
else
  ALETHE_CONFIG_DIR="${USER_HOME}/.config/alethe"
fi
ALETHE_SKILL_DIR="${USER_HOME}/.agents/skills/alethe"
ALETHE_ROUTING_READY=true

echo "============================================================"
echo "  Instalando ia-core-harness"
echo "============================================================"
echo ""

# -------------------------------------------------------------------------
# Objetivo 1: Verificar dependências básicas
# -------------------------------------------------------------------------
echo "[1/13] Verificando dependências básicas..."
for cmd in node npm git curl; do
  if ! command -v "$cmd" &>/dev/null; then
    echo "  ERRO: '$cmd' não encontrado. Instale antes de continuar."
    exit 1
  fi
done
echo "  OK: node $(node --version), npm $(npm --version), git $(git --version | head -1)"
echo ""

# -------------------------------------------------------------------------
# Objetivo 2: Verificar skills CLI (pré-requisito para npx skills add)
# -------------------------------------------------------------------------
echo "[2/14] Verificando skills CLI..."
# skills CLI funciona via npx, não precisa de instalação global
# Teste simples para verificar se npx skills funciona
if npx skills --version &>/dev/null; then
  echo "  OK: skills CLI disponível via npx"
else
  echo "  AVISO: skills CLI não disponível via npx. Os plugins AIUP podem não ser instalados."
  echo "  Isso geralmente indica problemas de conectividade ou Node.js desatualizado."
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 3: Configurar OpenSpec CLI via npx (sempre versão mais recente)
# -------------------------------------------------------------------------
echo "[3/14] Configurando OpenSpec CLI via npx (versão mais recente)..."

# Verificar se existe openspec global antigo e alertar
if command -v openspec &>/dev/null; then
  OPENSPEC_PATH=$(which openspec)
  OPENSPEC_CURRENT=$(openspec --version 2>/dev/null || echo "desconhecida")
  echo "  AVISO: OpenSpec global encontrado em: $OPENSPEC_PATH (versão: $OPENSPEC_CURRENT)"
  echo "  Recomendação: Remova a versão global para usar sempre npx @latest"
  echo "  Comando: sudo apt remove openspec (se instalado via apt)"
  echo ""
fi

# Verificar se npx funciona
if npx -y @fission-ai/openspec@latest --version >/dev/null 2>&1; then
  OPENSPEC_LATEST=$(npx -y @fission-ai/openspec@latest --version 2>/dev/null || echo "desconhecida")
  echo "  OK: OpenSpec disponível via npx (versão: $OPENSPEC_LATEST)"
  echo "  Para usar: npx @fission-ai/openspec@latest"
else
  echo "  ERRO: Não foi possível acessar OpenSpec via npx. Este é um pré-requisito para o harness."
  exit 1
fi

# Criar alias no .bashrc se não existir
BASHRC="${USER_HOME}/.bashrc"
if ! grep -q "alias openspec=" "$BASHRC" 2>/dev/null; then
  echo "" >> "$BASHRC"
  echo "# OpenSpec via npx (adicionado por ia-core-harness)" >> "$BASHRC"
  echo "alias openspec='npx -y @fission-ai/openspec@latest'" >> "$BASHRC"
  echo "  Alias adicionado ao ~/.bashrc: openspec -> npx @fission-ai/openspec@latest"
  echo "  Execute 'source ~/.bashrc' ou reinicie o terminal para aplicar."
else
  echo "  Alias openspec já existe em ~/.bashrc"
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 4: Instalar Alethe via npx skills add (canonical global installation)
# -------------------------------------------------------------------------
echo "[4/14] Instalando Alethe via npx skills add..."
if npx -y skills add Kc1t/alethe-orchestrate-skill --agent '*' -g -y 2>&1 | tail -3; then
  echo "  OK: Alethe orchestrate skill instalado via npx skills add"
else
  echo "  AVISO: Não foi possível instalar Alethe via npx skills add."
  echo "  Verifique conectividade e tente novamente."
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 5: Verificar configuração e skill globais do Alethe
# -------------------------------------------------------------------------
echo "[5/14] Verificando configuração e skill globais do Alethe..."
if [ -f "${ALETHE_CONFIG_DIR}/orchestrate.json" ]; then
  echo "  OK: configuração global encontrada em ${ALETHE_CONFIG_DIR}"
else
  echo "  ERRO: configuração global ausente: ${ALETHE_CONFIG_DIR}/orchestrate.json" >&2
  ALETHE_ROUTING_READY=false
fi
if [ -f "${ALETHE_SKILL_DIR}/SKILL.md" ]; then
  echo "  OK: skill global encontrada em ${ALETHE_SKILL_DIR}"
else
  echo "  ERRO: skill global ausente: ${ALETHE_SKILL_DIR}/SKILL.md" >&2
  ALETHE_ROUTING_READY=false
fi
echo "  Alethe não será instalado ou copiado para OpenClaw nem para pastas de provedores."
echo ""

# -------------------------------------------------------------------------
# Objetivo 5: Atualizar skills instaladas via npx
# -------------------------------------------------------------------------
echo "[5/15] Atualizando skills instaladas via npx skills update -g..."
if npx -y skills update -g 2>&1 | tail -3; then
  echo "  OK: skills atualizadas com sucesso"
else
  echo "  AVISO: Não foi possível atualizar skills via npx skills update -g."
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 6: Instalar AIUP plugins via npx skills add (stack do projeto)
# -------------------------------------------------------------------------
echo "[6/15] Instalando AIUP plugins via npx skills add..."
echo "  Stack do projeto: Spring Boot + Vaadin + jOOQ + Flyway"

# Lista de plugins AIUP relevantes para o stack do projeto
AIUP_PLUGINS=(
  "AI-Unified-Process/marketplace/aiup-core"
  "AI-Unified-Process/marketplace/aiup-spring-boot"
  "AI-Unified-Process/marketplace/aiup-vaadin"
  "AI-Unified-Process/marketplace/aiup-jooq"
  "AI-Unified-Process/marketplace/aiup-flyway"
)

for plugin in "${AIUP_PLUGINS[@]}"; do
  echo "  Instalando $plugin..."
  npx -y skills add "$plugin" --agent '*' -g -y 2>&1 | tail -3 || \
    echo "  AVISO: Não foi possível instalar $plugin automaticamente."
done

echo "  AIUP plugins instalados via npx skills add."
echo "  Nota: MCP servers não são instalados via npx skills add (são opcionais)."
echo ""

# -------------------------------------------------------------------------
# Objetivo 6: Instalar CLIs padrão (junie e kilo)
# -------------------------------------------------------------------------
echo "[7/15] Instalando CLIs padrão (junie, kilo)..."

if $INSTALL_JUNIE; then
  if command -v junie &>/dev/null; then
    echo "  Junie já instalado: $(which junie)"
  else
    echo "  Instalando Junie CLI..."
    npm install -g @jetbrains/junie@latest 2>&1 | tail -3 || \
      npx -y @jetbrains/junie --version >/dev/null 2>&1 && \
      echo "  Junie instalado via npx (fallback)" || \
      echo "  Junie não encontrado via npm. Instale manualmente."
  fi
else
  echo "  Junie pulado (--no-junie)"
fi

if $INSTALL_KILO; then
  if command -v kilo &>/dev/null; then
    echo "  Kilo já instalado: $(which kilo)"
  else
    echo "  Instalando Kilo CLI..."
    npm install -g @kilocode/cli@latest 2>&1 | tail -3 || \
      npx -y @kilocode/cli --version >/dev/null 2>&1 && \
      echo "  Kilo instalado via npx (fallback)" || \
      echo "  Kilo não encontrado via npm. Instale manualmente."
  fi
else
  echo "  Kilo pulado (--no-kilo)"
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 7: Instalar CLIs opcionais (parametrizados)
# -------------------------------------------------------------------------
echo "[8/15] Verificando CLIs opcionais..."

install_cli_optional() {
  local name="$1"
  local package="$2"
  local install_flag="$3"
  local manual_cmd="$4"

  if $install_flag; then
    if command -v "$name" &>/dev/null; then
      echo "  $name já instalado: $(which $name)"
    else
      echo "  Instalando $name CLI..."
      npm install -g "$package@latest" 2>&1 | tail -3 || \
        npx -y "$package" --version >/dev/null 2>&1 && \
        echo "  $name instalado via npx (fallback)" || \
        echo "  $name não encontrado via npm. $manual_cmd"
    fi
  else
    echo "  $name pulado (não solicitado). Use --with-$(echo "$name" | tr '[:upper:]' '[:lower:]') para instalar."
  fi
}

install_cli_optional "claude" "@anthropic-ai/claude-code" "$INSTALL_CLAUDE" "Instale via: npm install -g @anthropic-ai/claude-code"
install_cli_optional "codex" "@openai/codex" "$INSTALL_CODEX" "Instale via: npm install -g @openai/codex"
install_cli_optional "opencode" "@opencode-ai/opencode" "$INSTALL_OPENCODE" "Instale via: npm install -g @opencode-ai/opencode"
echo ""

# -------------------------------------------------------------------------
# Objetivo 8: Criar pastas globais de agentes no diretório do usuário
# -------------------------------------------------------------------------
echo "[9/15] Criando pastas globais de agentes..."
for dir in .kilo .claude .junie .codex .aiassistant .air; do
  TARGET="${USER_HOME}/${dir}"
  if [ ! -d "$TARGET" ]; then
    mkdir -p "$TARGET"
    echo "  Criado: $TARGET"
  else
    echo "  Existe: $TARGET"
  fi
done
echo ""

# -------------------------------------------------------------------------
# Objetivo 9: Copiar rules, skills, agents para pastas globais
# -------------------------------------------------------------------------
echo "[10/15] Copiando regras, skills e agentes para pastas globais..."

for dir in .kilo .claude .junie .codex .aiassistant .air; do
  TARGET="${USER_HOME}/${dir}"

  # Regras
  RULES_TARGET="${TARGET}/rules"
  mkdir -p "$RULES_TARGET"
  if [ -d "${HARNESS_DIR}/.agents/rules" ]; then
    cp -r "${HARNESS_DIR}/.agents/rules/"* "$RULES_TARGET/" 2>/dev/null && \
      echo "  Regras copiadas para: $RULES_TARGET" || \
      echo "  Nenhuma regra para copiar para: $RULES_TARGET"
  fi

  # Skills
  SKILLS_TARGET="${TARGET}/skills"
  mkdir -p "$SKILLS_TARGET"
  if [ -d "${HARNESS_DIR}/.agents/skills" ]; then
    COPIED_SKILL=false
    for SKILL_SOURCE in "${HARNESS_DIR}/.agents/skills/"*; do
      [ -e "$SKILL_SOURCE" ] || continue
      if [ "$(basename "$SKILL_SOURCE")" = "alethe" ]; then
        echo "  Skill Alethe ignorada; somente a instalação global é canônica."
        continue
      fi
      if cp -r "$SKILL_SOURCE" "$SKILLS_TARGET/" 2>/dev/null; then
        COPIED_SKILL=true
      fi
    done
    if $COPIED_SKILL; then
      echo "  Skills do harness copiadas para: $SKILLS_TARGET"
    else
      echo "  Nenhuma skill do harness para copiar para: $SKILLS_TARGET"
    fi
  fi

  # Agentes
  AGENTS_TARGET="${TARGET}/agents"
  mkdir -p "$AGENTS_TARGET"
  if [ -d "${HARNESS_DIR}/.agents/agents" ]; then
    cp -r "${HARNESS_DIR}/.agents/agents/"* "$AGENTS_TARGET/" 2>/dev/null && \
      echo "  Agentes copiados para: $AGENTS_TARGET" || \
      echo "  Nenhum agente para copiar para: $AGENTS_TARGET"
  fi
done
echo ""

# -------------------------------------------------------------------------
# Objetivo 10: Instalar skills via npx (se solicitado)
# -------------------------------------------------------------------------
if $INSTALL_SKILLS_NPX; then
  echo "[11/15] Instalando skills via npx install skills..."
  for dir in .kilo .claude .junie .codex .aiassistant .air; do
    TARGET="${USER_HOME}/${dir}"
    echo "  Executando npx install skills em $TARGET..."
    (cd "$TARGET" && npx -y install skills 2>&1 | tail -3 || \
      echo "  npx install skills não disponível para $dir")
  done
  echo ""
else
  echo "[10/14] Pulando instalação de skills via npx (use --with-skills-npx para habilitar)"
  echo ""
fi

# -------------------------------------------------------------------------
# Objetivo 11: Mesclar configuração MCP caso necessário
# -------------------------------------------------------------------------
echo "[12/15] Mesclando configuração MCP..."
for dir in .claude .junie .codex .aiassistant .air; do
  TARGET="${USER_HOME}/${dir}/mcp"
  if [ -f "${HARNESS_DIR}/.agents/mcp.json" ]; then
    mkdir -p "$TARGET"
    cp "${HARNESS_DIR}/.agents/mcp.json" "$TARGET/mcp.json" 2>/dev/null && \
      echo "  MCP configurado para: $TARGET" || true
  fi
done
echo ""

# -------------------------------------------------------------------------
# Objetivo 12: Verificar docs e openspec no root do projeto
# -------------------------------------------------------------------------
echo "[12/14] Verificando pastas docs e openspec no root do projeto..."
if [ -d "${HARNESS_DIR}/docs" ]; then
  echo "  OK: docs existe em ${HARNESS_DIR}/docs"
else
  echo "  Criando estrutura básica de docs..."
  mkdir -p "${HARNESS_DIR}/docs/architecture/decisions" \
           "${HARNESS_DIR}/docs/use_cases" \
           "${HARNESS_DIR}/docs/test_cases" \
           "${HARNESS_DIR}/docs/user_guide" \
           "${HARNESS_DIR}/docs/references"
fi
if [ -d "${HARNESS_DIR}/openspec" ]; then
  echo "  OK: openspec existe em ${HARNESS_DIR}/openspec"
else
  echo "  Criando estrutura básica de openspec..."
  mkdir -p "${HARNESS_DIR}/openspec/changes" \
           "${HARNESS_DIR}/openspec/specs" \
           "${HARNESS_DIR}/openspec/archive"
  echo "config_version: \"1\"" > "${HARNESS_DIR}/openspec/config.yaml"
fi

# Verificar/criar docs/vision.md (necessário para o fluxo AIUP)
if [ ! -f "${HARNESS_DIR}/docs/vision.md" ]; then
  echo "  Criando docs/vision.md (template para AIUP)..."
  cat > "${HARNESS_DIR}/docs/vision.md" <<'VISIONEOF'
# Visão do Produto

## Missão
Descrever aqui a missão do produto.

## Usuários Alvo
Descrever aqui os usuários alvo.

## Objetivos
- Objetivo 1
- Objetivo 2

## Escopo
Incluído: ...
Excluído: ...

## Restrições
- Restrição 1
- Restrição 2
VISIONEOF
  echo "  docs/vision.md criado."
else
  echo "  OK: docs/vision.md já existe."
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 13: Executar scripts existentes para validação/health
# -------------------------------------------------------------------------
echo "[14/15] Executando validações do harness (scripts existentes)..."

if [ -f "${SCRIPTS_DIR}/validate-config.py" ]; then
  echo "  Executando validate-config.py..."
  python3 "${SCRIPTS_DIR}/validate-config.py" "$HARNESS_DIR" 2>&1 || \
    echo "  AVISO: validate-config.py reportou problemas (verificar configurações)"
fi

if [ -f "${SCRIPTS_DIR}/validate-skills.py" ]; then
  echo "  Executando validate-skills.py --write..."
  python3 "${SCRIPTS_DIR}/validate-skills.py" --write "$HARNESS_DIR" 2>&1 || \
    echo "  AVISO: validate-skills.py reportou problemas (verificar skills)"
fi

if [ -f "${SCRIPTS_DIR}/validate-symlinks.sh" ]; then
  echo "  Executando validate-symlinks.sh..."
  bash "${SCRIPTS_DIR}/validate-symlinks.sh" "$HARNESS_DIR" 2>&1 || \
    echo "  AVISO: validate-symlinks.sh reportou problemas (verificar symlinks)"
fi

if [ -f "${SCRIPTS_DIR}/scan-secrets.sh" ]; then
  echo "  Executando scan-secrets.sh..."
  bash "${SCRIPTS_DIR}/scan-secrets.sh" "$HARNESS_DIR" 2>&1 || \
    echo "  AVISO: scan-secrets.sh reportou problemas (verificar segredos)"
fi
echo ""

# -------------------------------------------------------------------------
# Objetivo 14: Configurar paths dos projetos
# -------------------------------------------------------------------------
echo "[15/15] Configurando caminhos dos projetos..."
CONFIG_FILE="$HARNESS_DIR/config/projects.json"
mkdir -p "$(dirname "$CONFIG_FILE")"
cat > "$CONFIG_FILE" <<EOF
{
  "projetos": [
    {
      "nome": "ia-core",
      "caminho": "$IA_CORE_DIR",
      "tipo": "spring-boot",
      "modulos": [
        "ia-core-nlp",
        "ia-core-llm-service",
        "ia-core-llm-view",
        "ia-core-security-service",
        "ia-core-quartz-service"
      ]
    },
    {
      "nome": "Biblia",
      "caminho": "$BIBLIA_DIR",
      "tipo": "spring-boot-vaadin",
      "modulos": [
        "biblia-service",
        "biblia-view"
      ]
    }
  ],
  "harness": {
    "caminho": "$HARNESS_DIR",
    "estado": "$HARNESS_DIR/state.json"
  },
  "global": {
    "agentes_dir": "${USER_HOME}",
    "pastas": [
      ".kilo", ".claude", ".junie", ".codex", ".aiassistant", ".air"
    ],
    "copiado": {
      "rules": true,
      "skills": true,
      "agents": true,
      "mcp_merge": true
    },
    "clis": {
      "junie": $INSTALL_JUNIE,
      "kilo": $INSTALL_KILO,
      "claude": $INSTALL_CLAUDE,
      "codex": $INSTALL_CODEX,
      "openclaw": $INSTALL_OPENCLAW,
      "opencode": $INSTALL_OPENCODE
    },
    "skills_npx": $INSTALL_SKILLS_NPX,
    "aiup": {
      "installed_via": "npx_skills_add",
      "plugins": [
        "AI-Unified-Process/marketplace/aiup-core",
        "AI-Unified-Process/marketplace/aiup-spring-boot",
        "AI-Unified-Process/marketplace/aiup-vaadin",
        "AI-Unified-Process/marketplace/aiup-jooq",
        "AI-Unified-Process/marketplace/aiup-flyway"
      ]
    }
  }
}
EOF
echo "  Configuração salva em: $CONFIG_FILE"
echo ""

echo "============================================================"
echo "  Instalação concluída!"
echo "============================================================"
echo ""
echo "Resumo:"
echo "  - Pastas globais criadas: .kilo .claude .junie .codex .aiassistant .air"
echo "  - Artefatos locais do harness copiados para adapters; Alethe permanece global"
echo "  - skills CLI: verificado via npx (pré-requisito para plugins AIUP)"
echo "  - OpenSpec CLI: verificado/atualizado"
echo "  - Alethe: configuração e skill globais verificadas; nenhuma cópia local instalada"
echo "  - AIUP plugins instalados via npx skills add:"
echo "    - aiup-core (stack-independent)"
echo "    - aiup-spring-boot (Spring Boot)"
echo "    - aiup-vaadin (Vaadin UI)"
echo "    - aiup-jooq (jOOQ DSL)"
echo "    - aiup-flyway (migrações)"
echo "  - docs e openspec: verificados no root do projeto"
echo "  - docs/vision.md: verificado/criado"
echo "  - CLIs padrão instalados: junie=$INSTALL_JUNIE, kilo=$INSTALL_KILO"
echo "  - CLIs opcionais: claude=$INSTALL_CLAUDE, codex=$INSTALL_CODEX, opencode=$INSTALL_OPENCODE"
echo "  - Skills via npx: $INSTALL_SKILLS_NPX"
echo ""
echo "Próximos passos:"
echo "  1. Revise $CONFIG_FILE para ajustar caminhos se necessário"
echo "  2. Use o harness para orquestrar trabalho no ia-core"
echo ""

if ! $ALETHE_ROUTING_READY; then
  echo "ERRO: roteamento indisponível sem a configuração e a skill globais do Alethe." >&2
  exit 1
fi
