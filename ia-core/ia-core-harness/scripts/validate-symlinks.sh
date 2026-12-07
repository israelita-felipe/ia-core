#!/usr/bin/env bash
# validate-symlinks.sh - Verifica se os symlinks do harness resolvem corretamente
# Uso: ./validate-symlinks.sh [raiz-do-projeto]
set -euo pipefail

ROOT="${1:-.}"
TOOL_DIRS=(.kilo .kilocode .devin .aiassistant .ai .windsurf .github .agents openspec)

if [ ! -d "$ROOT" ]; then
  echo "  [FALHA] Diretorio raiz inexistente: $ROOT" >&2
  exit 2
fi

echo "=== Validando symlinks do harness em: $ROOT ==="
BROKEN=0

for d in "${TOOL_DIRS[@]}"; do
  if [ ! -e "$ROOT/$d" ]; then
    continue
  fi
  while IFS= read -r -d '' link; do
    if ! test -e "$link" 2>/dev/null; then
      echo "  [BROKEN] $link"
      BROKEN=1
    fi
  done < <(find "$ROOT/$d" -type l -print0 2>/dev/null)
done

if [ "$BROKEN" -ne 0 ]; then
  echo "  [FALHA] Symlinks quebrados encontrados"
  exit 1
fi

echo "  [OK] Todos os symlinks resolvem corretamente"
echo ""
echo "=== Validacao concluida com sucesso ==="
