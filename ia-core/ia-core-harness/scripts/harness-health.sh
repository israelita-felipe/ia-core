#!/usr/bin/env bash
# Verifica estrutura, configuração, links e segredos sem encerrar nas falhas iniciais.
set -uo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="${1:-$(cd -- "$SCRIPT_DIR/.." && pwd)}"
FAILED=0

echo "=== HARNESS HEALTH CHECK: $ROOT ==="
# Diretórios opcionais do .agents são gerenciados pelo AIUP e não precisam existir
# OpenSpec fica na raiz do projeto, não em .agents

run_check() {
  local label="$1"
  shift
  echo "[$label]"
  if "$@"; then
    return 0
  fi
  echo "[FALHA] $label"
  FAILED=1
}

# --- Novos checks da change adaptacao-conceitos-engenharia-harware (tasks 1.6, 1.7) ---

run_check "state.json existe e JSON válido" bash -c '
  ROOT="$1"
  [ -f "$ROOT/state.json" ] && python3 -c "import json; json.load(open(\"$ROOT/state.json\", encoding=\"utf-8\"))"
' _ "$ROOT"

run_check "rastreabilidade/ existe com ambas as matrizes" bash -c '
  ROOT="$1"
  [ -d "$ROOT/rastreabilidade" ] \
    && [ -f "$ROOT/rastreabilidade/spec-impact-matrix.md" ] \
    && [ -f "$ROOT/rastreabilidade/code-spec-matrix.md" ]
' _ "$ROOT"

run_check "matrizes têm cabeçalhos válidos" bash -c '
  ROOT="$1"
  h1=$(grep -m1 "^| Spec ID |" "$ROOT/rastreabilidade/spec-impact-matrix.md")
  h2=$(grep -m1 "^| Arquivo de Código |" "$ROOT/rastreabilidade/code-spec-matrix.md")
  [ -n "$h1" ] && [ -n "$h2" ]
' _ "$ROOT"

run_check "docs/vision.md existe com seções AIUP" bash -c '
  ROOT="$1"
  [ -f "$ROOT/docs/vision.md" ] && grep -qE "^## [0-9]+\. " "$ROOT/docs/vision.md"
' _ "$ROOT"

run_check "docs/architecture/decisions/retroativos/ existe com README" bash -c '
  ROOT="$1"
  [ -f "$ROOT/docs/architecture/decisions/retroativos/README.md" ]
' _ "$ROOT"

run_check "config.toml existe e TOML válido" bash -c '
  ROOT="$1"
  [ -f "$ROOT/config.toml" ] && python3 -c "import tomllib; tomllib.load(open(\"$ROOT/config.toml\", \"rb\"))"
' _ "$ROOT"

run_check "plan.md existe" bash -c '
  ROOT="$1"
  [ -f "$ROOT/plan.md" ]
' _ "$ROOT"

run_check "scripts/validate-rastreabilidade.py existe e é executável" bash -c '
  ROOT="$1"
  [ -f "$ROOT/scripts/validate-rastreabilidade.py" ] && [ -x "$ROOT/scripts/validate-rastreabilidade.py" ]
' _ "$ROOT"

# --- Validação obrigatória de artefatos OpenSpec via CLI (antes de qualquer fluxo) ---
run_check "OpenSpec CLI validação de change ativa" bash -c '
  ROOT="$1"
  if [ -d "$ROOT/openspec/changes" ]; then
    changes_count=$(find "$ROOT/openspec/changes" -mindepth 1 -maxdepth 1 -type d ! -name archive | wc -l)
    if [ "$changes_count" -gt 0 ]; then
      for change in "$ROOT"/openspec/changes/*/; do
        change_name=$(basename "$change")
        [ "$change_name" = "archive" ] && continue
        [ -d "$change" ] || continue
        for artifact in .openspec.yaml proposal.md design.md tasks.md; do
          if [ ! -f "$change/$artifact" ]; then
            echo "  [FALHA] Change $change_name: artefato obrigatório ausente: $artifact"
            exit 1
          fi
        done
        if [ ! -f "$change/spec.md" ] && [ ! -d "$change/specs" ]; then
          echo "  [FALHA] Change $change_name: spec.md ou specs/ ausente"
          exit 1
        fi
        if [ -d "$change/cdu" ] || [ -d "$change/rn" ] || [ -d "$change/test-cases" ]; then
          echo "  [INFO] Change $change_name: artefatos de domínio (CDU/RN/TC) são responsabilidade do AIUP em docs/"
        fi
      done
      echo "  [OK] Todas as $changes_count change(s) ativa(s) têm artefatos OpenSpec completos"
    else
      echo "  [OK] Nenhuma change ativa em openspec/changes/"
    fi
  else
    echo "  [INFO] Diretório openspec/changes/ não existe"
  fi
' _ "$ROOT"

# --- Checks existentes da change ---

run_check "Configuração" python3 "$ROOT/scripts/validate-config.py" "$ROOT"
run_check "Gate metodológico de codificação" python3 "$ROOT/scripts/validate_engineering_governance.py" "$ROOT"
run_check "Runner e worker Alethe global" python3 "$ROOT/scripts/validate_alethe.py"
run_check "Prontidão OpenSpec + AIUP da change ativa" bash -c '
  ROOT="$1"
  state_file="$ROOT/state.json"
  [ -f "$state_file" ] || { echo "  [FALHA] state.json ausente"; exit 1; }
  active_change=$(python3 -c '\''import json,sys; state=json.load(open(sys.argv[1], encoding="utf-8")); tracking=state.get("change_tracking") if isinstance(state,dict) else None; valid=isinstance(tracking,dict) and tracking.get("schema_version")>=1 and isinstance(tracking.get("active_change"),str) and isinstance(tracking.get("changes"),dict); valid or sys.exit("state.json.change_tracking ausente ou inválido"); print(tracking["active_change"])'\'' "$state_file") || { echo "  [FALHA] state.json.change_tracking inválido"; exit 1; }
  [ -n "$active_change" ] || { echo "  [OK] Nenhuma change ativa em acompanhamento"; exit 0; }
  python3 "$ROOT/scripts/validate_change_readiness.py" "$active_change" --root "$ROOT"
' _ "$ROOT"
run_check "Skills" python3 "$ROOT/scripts/validate-skills.py" --check "$ROOT"
run_check "Links" bash "$ROOT/scripts/validate-symlinks.sh" "$ROOT"
run_check "Segredos" bash "$ROOT/scripts/scan-secrets.sh" "$ROOT"

# --- Aging/prune: detector de orfaos (change harness-aging-prune-apply) ---
# Modo relatorio: nao altera FAILED nem remove elementos.
echo "[Aging/prune: orfaos do harness]"
if [ -f "$ROOT/scripts/detect_harness_orphans.py" ]; then
  python3 "$ROOT/scripts/detect_harness_orphans.py" --root "$ROOT" 2>/dev/null \
    | grep -E "^Resumo:" || echo "  [INFO] detector executado sem resumo"
else
  echo "  [INFO] detect_harness_orphans.py ausente"
fi

if [ "$FAILED" -ne 0 ]; then
  echo "HARNESS COM FALHAS"
  exit 1
fi

if [ "${HARNESS_HEALTH_QUIET:-0}" != "1" ]; then
  echo "HARNESS SAUDAVEL"
fi
