---
name: visor-ui-spec-extractor
description: >
  Extrai specs de UI (screenshots via Visor e tokens de design) para views Vaadin
  que não têm especificação correspondente. Vincula cada spec ao UC correspondente.
category: governance
when_to_use: Ative quando houver views Vaadin sem specs de UI correspondentes em docs/ui/.
tools:
  - Read
  - Grep
  - Glob
  - List
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "ui-spec-extractor"
  argument-hint: "[módulo vaadin] | [uc vinculado]"
  fase: "governanca"
  rede: "ia-core-harness"
  permissions:
    read: allow
    glob: allow
    grep: allow
    list: allow
---

# Skill: Extrator de Specs de UI via Visor

## Objetivo

Extrair specs de UI (screenshots via Visor e tokens de design) para views Vaadin que não têm especificação correspondente. Vincula cada spec ao UC correspondente.

## Quando usar

Ative esta skill quando:
- Existem views Vaadin sem specs de UI correspondentes em docs/ui/
- Precisa extrair tokens de design (cores, tipografia, espaçamento) de views existentes
- Precisa vincular specs de UI aos CDUs correspondentes

## Fluxo de Execução

1. **Identificar views Vaadin sem specs:** Escanear módulos de view (ia-core-*-view) para identificar views Vaadin (@Route) que não têm specs de UI correspondentes em docs/ui/.
2. **Extrair screenshots via Visor:** Para cada view sem spec, usar o Visor para capturar screenshots da view renderizada.
3. **Extrair tokens de design:** Extrair tokens de design (cores, tipografia, espaçamento) de cada view.
4. **Criar specs de UI:** Criar arquivos de especificação de UI em docs/ui/ vinculados aos UC correspondentes.
5. **Validar:** Verificar que cada spec de UI tem screenshot e tokens de design.

## Estrutura de Especificação de UI

Cada spec de UI deve conter:

```markdown
# Especificação de UI - <Nome da View>

## Identificador
UC-XXX-<Nome da View>

## Descrição
Descrição da view e seu propósito.

## Rastreabilidade
- CDU vinculado: UC-XXX
- View Java: caminho completo da classe Java
- Rota Vaadin: @Route valor

## Captura de Tela (Visor)
- Arquivo: docs/ui/screenshots/<nome-da-view>.png
- Data da captura: <data>
- Viewport: <largura>x<altura>

## Tokens de Design
| Token | Valor | Descrição |
|-------|-------|-----------|
| --cor-primaria | #hex | Cor primária da view |
| --fonte-titulo | valor | Fonte usada em títulos |
| --espacamento-padrao | valor | Espaçamento padrão |

## Componentes
| Componente | Tipo | Propriedades Principais |
|------------|------|--------------------------|
| <nome> | <tipo> | <propriedades> |

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Versão | 1.0 |
| Data | <data> |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
```

## Exemplo de Uso

```python
# Exemplo de uso do extrator de specs de UI
extractor = UISpecExtractor()
views_sem_spec = extractor.identificar_views_sem_spec()
for view in views_sem_spec:
    screenshot = extractor.capturar_screenshot(view)
    tokens = extractor.extrair_tokens_design(view)
    spec = extractor.criar_spec_ui(view, screenshot, tokens)
    spec.salvar('docs/ui/')
```

## Referências

- Skill: visor (capturas de tela via Visor)
- Diretório: docs/ui/
- Diretório: docs/design-system/
- CDU vinculado: docs/use_cases/

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
