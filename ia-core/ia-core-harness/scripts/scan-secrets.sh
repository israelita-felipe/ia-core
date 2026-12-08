#!/usr/bin/env bash
# scan-secrets.sh - Varredura de segredos em texto plano em arquivos do harness
# Uso: ./scan-secrets.sh [raiz-do-projeto]
set -euo pipefail

ROOT="${1:-.}"
PATTERNS=(
  'github_pat_[A-Za-z0-9_]+'
  'sk-or-v1-[A-Za-z0-9-]+'
  'sk-[A-Za-z0-9]{20,}'
  'ghp_[A-Za-z0-9]{36,}'
  'glpat-[A-Za-z0-9-]{20,}'
)

if [ ! -d "$ROOT" ]; then
  echo "  [FALHA] Diretorio raiz inexistente: $ROOT" >&2
  exit 2
fi

echo "=== Varredura de segredos em: $ROOT ==="
FOUND=0

for pattern in "${PATTERNS[@]}"; do
  while IFS= read -r -d '' file; do
    echo "  [SECRETO] $file (formato detectado)"
    FOUND=1
  done < <(
    grep -rIlZ -E \
      --exclude-dir=.git \
      --exclude-dir=node_modules \
      --exclude-dir=target \
      -e "$pattern" "$ROOT" 2>/dev/null
  )
done

if [ "$FOUND" -eq 0 ]; then
  echo "  [OK] Nenhum segredo em texto plano encontrado"
else
  echo "  [FALHA] Segredos em texto plano encontrados"
  exit 1
fi

echo ""
echo "=== Varredura concluida com sucesso ==="
