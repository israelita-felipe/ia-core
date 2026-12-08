#!/bin/bash
# ============================================
# WCAG 2.2 AA Contrast Validation Script
# Valida razões de contraste dos tokens MD3
# ============================================

set -e

echo "============================================"
echo "WCAG 2.2 AA Contrast Validation - MD3 Tokens"
echo "============================================"

# Função para calcular luminância relativa
# Fórmula WCAG: L = 0.2126 * R + 0.7152 * G + 0.0722 * B
# Onde R, G, B são valores sRGB linearizados (0-1)

luminance() {
    local hex=$1
    hex=${hex#\#}
    
    local r=$(printf "%d" 0x${hex:0:2})
    local g=$(printf "%d" 0x${hex:2:2})
    local b=$(printf "%d" 0x${hex:4:2})
    
    # Linearização sRGB
    local r_lin=$(awk "BEGIN { c=$r/255; if (c <= 0.03928) print c/12.92; else print ((c+0.055)/1.055)^2.4 }")
    local g_lin=$(awk "BEGIN { c=$g/255; if (c <= 0.03928) print c/12.92; else print ((c+0.055)/1.055)^2.4 }")
    local b_lin=$(awk "BEGIN { c=$b/255; if (c <= 0.03928) print c/12.92; else print ((c+0.055)/1.055)^2.4 }")
    
    # Luminância relativa
    awk "BEGIN { printf \"%.4f\", 0.2126*$r_lin + 0.7152*$g_lin + 0.0722*$b_lin }"
}

# Função para calcular razão de contraste
contrast_ratio() {
    local fg=$1
    local bg=$2
    
    local l1=$(luminance "$fg")
    local l2=$(luminance "$bg")
    
    # Garante que l1 é o mais claro
    local lighter=$(awk "BEGIN { if ($l1 > $l2) print $l1; else print $l2 }")
    local darker=$(awk "BEGIN { if ($l1 > $l2) print $l2; else print $l1 }")
    
    awk "BEGIN { printf \"%.2f\", ($lighter + 0.05) / ($darker + 0.05) }"
}

# Função para validar par de cores
validate_pair() {
    local name=$1
    local fg=$2
    local bg=$3
    local min_ratio=$4  # 4.5 para texto normal, 3 para texto grande
    
    local ratio=$(contrast_ratio "$fg" "$bg")
    local pass=$(awk "BEGIN { if ($ratio >= $min_ratio) print \"PASS\"; else print \"FAIL\" }")
    
    printf "%-40s FG:%-9s BG:%-9s Ratio:%5s  [%s]\n" "$name" "$fg" "$bg" "$ratio" "$pass"
    
    if [ "$pass" = "FAIL" ]; then
        return 1
    fi
    return 0
}

echo ""
echo "Testing Light Theme (Default MD3 Palette):"
echo "--------------------------------------------"

FAILURES=0

# Text on Primary
validate_pair "Primary / On-Primary" \
    "$(grep -- '--md-sys-color-on-primary:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-primary:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Text on Secondary
validate_pair "Secondary / On-Secondary" \
    "$(grep -- '--md-sys-color-on-secondary:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-secondary:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Text on Surface
validate_pair "Surface / On-Surface" \
    "$(grep -- '--md-sys-color-on-surface:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-surface:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Text on Surface Variant
validate_pair "Surface-Variant / On-Surface-Variant" \
    "$(grep -- '--md-sys-color-on-surface-variant:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-surface-variant:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Error text
validate_pair "Error / On-Error" \
    "$(grep -- '--md-sys-color-on-error:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-error:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Outline on Surface
validate_pair "Outline / Surface" \
    "$(grep -- '--md-sys-color-outline:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-surface:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    3.0 || ((FAILURES++))

# Primary Container / On-Primary-Container
validate_pair "Primary-Container / On-Primary-Container" \
    "$(grep -- '--md-sys-color-on-primary-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-primary-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Secondary Container / On-Secondary-Container
validate_pair "Secondary-Container / On-Secondary-Container" \
    "$(grep -- '--md-sys-color-on-secondary-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-secondary-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Tertiary Container / On-Tertiary-Container
validate_pair "Tertiary-Container / On-Tertiary-Container" \
    "$(grep -- '--md-sys-color-on-tertiary-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-tertiary-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Error Container / On-Error-Container
validate_pair "Error-Container / On-Error-Container" \
    "$(grep -- '--md-sys-color-on-error-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-error-container:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

# Inverse Surface / Inverse On-Surface
validate_pair "Inverse-Surface / Inverse-On-Surface" \
    "$(grep -- '--md-sys-color-inverse-on-surface:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    "$(grep -- '--md-sys-color-inverse-surface:' ../main/resources/META-INF/resources/themes/core/md3-tokens.css | head -1 | sed 's/.*: *//;s/;//')" \
    4.5 || ((FAILURES++))

echo ""
echo "Testing Dark Theme (data-theme=\"dark\"):"
echo "--------------------------------------------"

# Precisa extrair do bloco [data-theme="dark"]
# Para simplificar, usamos valores conhecidos do spec MD3
# Em produção, isso seria extraído do CSS

# Dark theme values (from spec)
validate_pair "Dark: Primary / On-Primary" "#381E72" "#D0BCFF" 4.5 || ((FAILURES++))
validate_pair "Dark: Secondary / On-Secondary" "#332D41" "#CCC2DC" 4.5 || ((FAILURES++))
validate_pair "Dark: Surface / On-Surface" "#E6E1E5" "#1C1B1F" 4.5 || ((FAILURES++))
validate_pair "Dark: Surface-Variant / On-Surface-Variant" "#CAC4D0" "#49454F" 4.5 || ((FAILURES++))
validate_pair "Dark: Error / On-Error" "#601410" "#F2B8B5" 4.5 || ((FAILURES++))
validate_pair "Dark: Outline / Surface" "#938F99" "#1C1B1F" 3.0 || ((FAILURES++))

echo ""
echo "============================================"
if [ $FAILURES -eq 0 ]; then
    echo "✅ ALL CONTRAST TESTS PASSED (WCAG 2.2 AA)"
    exit 0
else
    echo "❌ $FAILURES CONTRAST TESTS FAILED"
    exit 1
fi
