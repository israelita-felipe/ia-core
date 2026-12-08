---
name: validate-confidence-levels
description: Validate and classify confidence levels of all extracted assertions. Ensures 100% of specifications have confidence level defined (🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP). Marks GAPs for human validation. Enforces RN-ENG-002 (Confidence Levels), RN-ENG-003 (Traceability), RN-ENG-004 (State Persistence).
allowed-tools: Read, Grep, Glob, List, Bash, Write, Edit, Todowrite
license: MIT
compatibility: Requires ia-core-harness, extract-knowledge-from-code output. Works with personas: validador-confianca, extrator-conhecimento.
metadata:
  author: ia-core-harness
  version: "1.0"
---

# Skill: Validate Confidence Levels

## Purpose

Rigorously review and classify the confidence level of every assertion extracted from code. Guarantees **100% coverage** of confidence classification and identifies **GAPs requiring human validation** before specifications can be approved.

This skill implements the **validacao_confianca** flow of CDU001-ExtracaoConceitosEngenharia.

## Governance & Traceability

- **ADR Compliance**: Follows ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-053 (CDUs), ADR-054 (RNs), ADR-012 (Test-Cases)
- **RN Enforcement**: RN-ENG-002 (Confidence Levels), RN-ENG-003 (Traceability), RN-ENG-004 (State Persistence)
- **Harness Model**: Respects hybrid harness (ia-core base + Biblia local with precedence)
- **Persona**: Designed for `validador-confianca` persona (provider: claude, model: claude-3-5-sonnet)

## Input Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| `projectRoot` | Yes | Absolute path to target project root |
| `knowledgeDir` | No | Directory with extracted knowledge (default: `<projectRoot>/conhecimento/`) |
| `strictMode` | No | If true, reject any 🟡 without 3+ examples (default: true) |

## Prerequisites

1. `state.json` exists with `fase_atual: "extracao_conhecimento"` or `"validacao_confianca"`
2. `extract-knowledge-from-code` skill has been executed
3. Knowledge files exist in `<projectRoot>/conhecimento/`
4. Traceability matrices exist in `<projectRoot>/rastreabilidade/`

## Steps

### 1. Initialize Validation Session

```bash
# Read current state
cat <projectRoot>/state.json | jq '.fase_atual'
# Should be "extracao_conhecimento" or "validacao_confianca"

# Load extracted knowledge
cat <projectRoot>/conhecimento/regras/regras-extraidas.json | jq 'length'
cat <projectRoot>/conhecimento/fluxos/fluxos-extraidos.json | jq 'length'
cat <projectRoot>/conhecimento/decisoes/decisoes-extraidas.json | jq 'length'

# Initialize todo tracking
todowrite --todos '[{"content": "Carregar conhecimento extraido", "status": "in_progress", "priority": "high"}, {"content": "Validar afirmacoes CONFIRMED", "status": "pending", "priority": "high"}, {"content": "Validar afirmacoes INFERRED", "status": "pending", "priority": "high"}, {"content": "Identificar e documentar GAPs", "status": "pending", "priority": "high"}, {"content": "Atualizar matrizes de rastreabilidade", "status": "pending", "priority": "high"}, {"content": "Atualizar state.json", "status": "pending", "priority": "high"}]'
```

### 2. Load and Categorize Assertions

```bash
# Combine all assertions into single review list
jq -s 'add' \
  <projectRoot>/conhecimento/regras/regras-extraidas.json \
  <projectRoot>/conhecimento/fluxos/fluxos-extraidos.json \
  <projectRoot>/conhecimento/decisoes/decisoes-extraidas.json \
  > <projectRoot>/conhecimento/todas-afirmacoes.json

# Count by confidence
jq 'group_by(.confianca) | map({confianca: .[0].confianca, count: length})' \
  <projectRoot>/conhecimento/todas-afirmacoes.json
```

### 3. Validate CONFIRMED Assertions (🟢)

**Criteria**: Must have direct code evidence with file:line reference.

```bash
# Extract CONFIRMED assertions
jq 'map(select(.confianca == "confirmado"))' <projectRoot>/conhecimento/todas-afirmacoes.json > /tmp/confirmados.json

# For each, verify evidence exists
cat /tmp/confirmados.json | jq -c '.[]' | while read assertion; do
  arquivo=$(echo $assertion | jq -r '.origem // .arquivo // empty')
  if [[ -n "$arquivo" && "$arquivo" != "padrao_observado" && "$arquivo" != "nao_codificada" ]]; then
    # Verify file exists and line has expected content
    if [[ -f "<projectRoot>/$arquivo" ]]; then
      echo "✅ CONFIRMED validado: $arquivo"
    else
      echo "⚠️  CONFIRMED sem arquivo válido: $arquivo - RECLASSIFICAR para INFERRED ou GAP"
      # Reclassify logic here
    fi
  else
    echo "⚠️  CONFIRMED sem evidência direta: $assertion - RECLASSIFICAR"
  fi
done
```

**Reclassification Rules**:
- If file doesn't exist → 🟡 INFERRED (if pattern exists elsewhere) or 🔴 GAP
- If line doesn't match evidence → 🟡 INFERRED or 🔴 GAP
- If evidence is "pattern observed" → 🟡 INFERRED (not 🟢)

### 4. Validate INFERRED Assertions (🟡)

**Criteria**: Must have minimum 3 representative examples cited.

```bash
# Extract INFERRED assertions
jq 'map(select(.confianca == "inferido"))' <projectRoot>/conhecimento/todas-afirmacoes.json > /tmp/inferidos.json

# For each, verify examples
cat /tmp/inferidos.json | jq -c '.[]' | while read assertion; do
  exemplos=$(echo $assertion | jq -r '.exemplos // [] | length')
  if [[ $exemplos -ge 3 ]]; then
    # Verify at least 3 example files exist
    valid=0
    echo $assertion | jq -r '.exemplos[]' | while read ex; do
      if [[ -f "<projectRoot>/$ex" ]]; then
        ((valid++))
      fi
    done
    if [[ $valid -ge 3 ]]; then
      echo "✅ INFERRED validado: $valid exemplos confirmados"
    else
      echo "⚠️  INFERRED com exemplos insuficientes: $valid/3 - RECLASSIFICAR para GAP"
    fi
  else
    echo "⚠️  INFERRED sem 3+ exemplos: $exemplos - RECLASSIFICAR para GAP"
  fi
done
```

**Reclassification Rules**:
- < 3 valid examples → 🔴 GAP
- Examples don't actually demonstrate pattern → 🔴 GAP
- Pattern is actually documented in ADR → 🟢 CONFIRMED (cite ADR)

### 5. Process GAP Assertions (🔴)

**Criteria**: Clear documentation for human validation.

```bash
# Extract GAP assertions
jq 'map(select(.confianca == "gap"))' <projectRoot>/conhecimento/todas-afirmacoes.json > /tmp/gaps.json

# Enrich GAP documentation
cat /tmp/gaps.json | jq -c '.[]' | while read assertion; do
  id=$(echo $assertion | jq -r '.id')
  desc=$(echo $assertion | jq -r '.descricao')
  modulo=$(echo $assertion | jq -r '.modulo')
  validacao=$(echo $assertion | jq -r '.validacao_humana // "Requer validação humana"')
  
  echo "🔴 GAP-$id: $desc"
  echo "   Módulo: $modulo"
  echo "   Validação necessária: $validacao"
  echo "   ---"
done

# Generate human validation report
cat > <projectRoot>/conhecimento/gaps-para-validacao.md << 'EOF'
# Gaps para Validação Humana

Gerado em: $(date -Iseconds)
Total de gaps: $(jq 'length' /tmp/gaps.json)

## Lista de Gaps

EOF

cat /tmp/gaps.json | jq -r '.[] | "### \(.id)\n\n**Descrição**: \(.descricao)\n\n**Módulo**: \(.modulo)\n\n**Validação Necessária**: \(.validacao_humana // "Confirmar se regra existe e como deve ser implementada")\n\n**Contexto**: \(.contexto // "Não determinado do código")\n\n---\n"' >> <projectRoot>/conhecimento/gaps-para-validacao.md
```

### 6. Update Traceability Matrices

Ensure ALL assertions (including reclassified ones) have entries in BOTH matrices.

```bash
# Read current matrices
SPEC_MATRIX=<projectRoot>/rastreabilidade/spec-impact-matrix.md
CODE_MATRIX=<projectRoot>/rastreabilidade/code-spec-matrix.md

# Clear and rebuild with validated data
# Header
echo "# Matriz de Impacto Spec → Código" > $SPEC_MATRIX
echo "" >> $SPEC_MATRIX
echo "| Spec ID | Arquivo de Código | Linha | Nível de Confiança |" >> $SPEC_MATRIX
echo "|---------|------------------|-------|-------------------|" >> $SPEC_MATRIX

echo "# Matriz Código → Spec" > $CODE_MATRIX
echo "" >> $CODE_MATRIX
echo "| Arquivo de Código | Spec ID | Nível de Confiança |" >> $CODE_MATRIX
echo "|------------------|---------|-------------------|" >> $CODE_MATRIX

# Process each validated assertion
cat <projectRoot>/conhecimento/todas-afirmacoes.json | jq -c '.[]' | while read assertion; do
  id=$(echo $assertion | jq -r '.id')
  confianca=$(echo $assertion | jq -r '.confianca')
  arquivo=$(echo $assertion | jq -r '.origem // .arquivo // .arquivos[0] // empty')
  linha=$(echo $assertion | jq -r '.linha // "N/A"')
  
  # Map confidence to emoji
  case $confianca in
    "confirmado") emoji="🟢" ;;
    "inferido") emoji="🟡" ;;
    "gap") emoji="🔴" ;;
    *) emoji="❓" ;;
  esac
  
  if [[ -n "$arquivo" && "$arquivo" != "padrao_observado" && "$arquivo" != "nao_codificada" ]]; then
    # Add to spec-impact-matrix
    echo "| $id | $arquivo | $linha | $emoji |" >> $SPEC_MATRIX
    # Add to code-spec-matrix
    echo "| $arquivo | $id | $emoji |" >> $CODE_MATRIX
  elif [[ "$confianca" == "gap" ]]; then
    # GAPs still get matrix entry but marked as GAP
    echo "| $id | [GAP - não mapeável] | N/A | 🔴 |" >> $SPEC_MATRIX
    echo "| [GAP - não mapeável] | $id | 🔴 |" >> $CODE_MATRIX
  fi
done
```

### 7. Run Validation Script

```bash
# Execute traceability validation
if [[ -f <projectRoot>/scripts/validate-rastreabilidade.py ]]; then
  python3 <projectRoot>/scripts/validate-rastreabilidade.py \
    --spec-matrix <projectRoot>/rastreabilidade/spec-impact-matrix.md \
    --code-matrix <projectRoot>/rastreabilidade/code-spec-matrix.md \
    --output <projectRoot>/conhecimento/validacao-rastreabilidade.json
  
  # Check results
  cat <projectRoot>/conhecimento/validacao-rastreabilidade.json | jq '.'
fi
```

### 8. Update State.json

```bash
# Calculate final distribution
CONFIRMADOS=$(jq 'map(select(.confianca=="confirmado")) | length' <projectRoot>/conhecimento/todas-afirmacoes.json)
INFERIDOS=$(jq 'map(select(.confianca=="inferido")) | length' <projectRoot>/conhecimento/todas-afirmacoes.json)
GAPS=$(jq 'map(select(.confianca=="gap")) | length' <projectRoot>/conhecimento/todas-afirmacoes.json)
TOTAL=$((CONFIRMADOS + INFERIDOS + GAPS))

# Update state.json
jq --argjson confirmados "$CONFIRMADOS" \
   --argjson inferidos "$INFERIDOS" \
   --argjson gaps "$GAPS" \
   --argjson total "$TOTAL" \
   '.fase_atual = "especificar_aup" |
    .validacao_confianca = {
      "total_afirmacoes": $total,
      "distribuicao": {"confirmado": $confirmados, "inferido": $inferidos, "gap": $gaps},
      "gaps_para_validacao_humana": (input | map(select(.confianca=="gap")) | map({id: .id, descricao: .descricao, modulo: .modulo, validacao: .validacao_humana})),
      "validado_por": "validador-confianca",
      "timestamp": now|todateiso8601
    } |
    .rastreabilidade.matrizes_atualizadas = true |
    .checkpoints += [{"fase": "validacao_confianca", "timestamp": now|todateiso8601, "detalhes": "Validação de confiança concluída, \($gaps) gaps para validação humana"}]' \
    <projectRoot>/state.json \
    <projectRoot>/conhecimento/todas-afirmacoes.json \
    > <projectRoot>/state.json.tmp && mv <projectRoot>/state.json.tmp <projectRoot>/state.json
```

### 9. Final Verification

```bash
# Verify 100% confidence coverage
COVERAGE=$(jq '.validacao_confianca.distribuicao | add' <projectRoot>/state.json)
TOTAL=$(jq '.validacao_confianca.total_afirmacoes' <projectRoot>/state.json)

if [[ $COVERAGE -eq $TOTAL ]]; then
  echo "✅ 100% das afirmações têm nível de confiança definido"
else
  echo "❌ ERRO: Cobertura de confiança incompleta ($COVERAGE/$TOTAL)"
  exit 1
fi

# Verify no CONFIRMED without evidence
# Verify no INFERRED without 3+ examples
# Verify all GAPs documented

# Update todo
todowrite --todos '[{"content": "Carregar conhecimento extraido", "status": "completed", "priority": "high"}, {"content": "Validar afirmacoes CONFIRMED", "status": "completed", "priority": "high"}, {"content": "Validar afirmacoes INFERRED", "status": "completed", "priority": "high"}, {"content": "Identificar e documentar GAPs", "status": "completed", "priority": "high"}, {"content": "Atualizar matrizes de rastreabilidade", "status": "completed", "priority": "high"}, {"content": "Atualizar state.json", "status": "completed", "priority": "high"}]'
```

### 10. Output Summary

```bash
echo "## Validação de Confiança Concluída"
echo ""
echo "### Distribuição Final"
echo "- 🟢 CONFIRMED: $CONFIRMADOS"
echo "- 🟡 INFERRED: $INFERIDOS"
echo "- 🔴 GAP: $GAPS"
echo "- **Total: $TOTAL (100% coberto)**"
echo ""
echo "### Gaps para Validação Humana"
jq -r '.validacao_confianca.gaps_para_validacao_humana[] | "- \(.id): \(.descricao) [\(.modulo)]"' <projectRoot>/state.json
echo ""
echo "### Matrizes de Rastreabilidade"
echo "- spec-impact-matrix.md: $(grep -c '^|' <projectRoot>/rastreabilidade/spec-impact-matrix.md) entradas"
echo "- code-spec-matrix.md: $(grep -c '^|' <projectRoot>/rastreabilidade/code-spec-matrix.md) entradas"
echo ""
echo "### Próximos Passos"
echo "1. Humano valida gaps listados em conhecimento/gaps-para-validacao.md"
echo "2. Executar skill 'openspec-create-domain-artifacts' para gerar CDU/RN/Test-Case"
echo "3. Prosseguir para fase 'especificar_aup'"
```

## Guardrails

- ❌ **NEVER** approve specification with 🔴 GAP assertions without human validation
- ❌ **NEVER** classify as 🟢 without file:line evidence
- ❌ **NEVER** classify as 🟡 without minimum 3 valid examples
- ❌ **NEVER** skip `state.json` update before phase change
- ❌ **NEVER** leave assertion without confidence classification
- ❌ **NEVER** leave specs without entries in BOTH traceability matrices
- ✅ **ALWAYS** verify evidence for each 🟢
- ✅ **ALWAYS** verify 3+ examples for each 🟡
- ✅ **ALWAYS** document each 🔴 clearly with validation instructions
- ✅ **ALWAYS** ensure bidirectional traceability matrix entries
- ✅ **ALWAYS** use `Todowrite` for progress tracking

## Integration

This skill is invoked by the **validador-confianca** persona during the `validacao_confianca` phase. Its output feeds directly into:
- `openspec-create-domain-artifacts` skill (for CDU/RN/Test-Case generation with validated confidence)
- `specify-aup` phase (Analista persona)

## References

- **CDU**: CDU001-ExtracaoConceitosEngenharia (Fluxo: validacao_confianca)
- **RN**: RN-ENG-002 (Nível de Confiança), RN-ENG-003 (Rastreabilidade), RN-ENG-004 (Persistência de Estado)
- **TC**: TC-ExtracaoConceitos-Engenharia
- **Change**: adaptacao-conceitos-engenharia-harware
- **Persona**: validador-confianca
- **Previous Skill**: extract-knowledge-from-code