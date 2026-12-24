# Design drift report

Drift entre o design system documentado e o uso real nos módulos view.
Rastreabilidade: T-045, UC-085, RN-VIEW-001 (VIW_023), TC-CDU085-005, D-15.

- Data: 2026-12-23
- Código: `/home/israel/git/ia-core-apps/ia-core`
- Catálogo: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/docs/design-system/spec/components.yaml`
- Tokens: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/docs/design-system/spec/tokens.json`
- Baseline: `/home/israel/git/ia-core-apps/ia-core/ia-core-harness/config/design-drift-baseline.txt`
- Comando: `python3 ia-core-harness/scripts/detect_design_drift.py` ou `./mvnw -Pview-drift validate`

## Resumo por módulo

| Módulo | Java (main/test) | Componentes | Tokens | Classes CSS |
|---|---|---|---|---|
| `ia-core-communication-view` | 45/7 | 3 (2 tipos) | 0 | 2 |
| `ia-core-flyway-view` | 8/2 | 0 (0 tipos) | 0 | 0 |
| `ia-core-llm-view` | 48/23 | 13 (5 tipos) | 2 | 4 |
| `ia-core-quartz-view` | 39/18 | 14 (5 tipos) | 0 | 1 |
| `ia-core-security-view` | 128/27 | 15 (8 tipos) | 0 | 5 |
| `ia-core-view` | 217/67 | 187 (40 tipos) | 49 | 29 |

## Detalhe por módulo

### `ia-core-communication-view`

- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-communication-view`
- Java: 45 arquivo(s) em `src/main`, 7 em `src/test`
- Componentes do catálogo: 3 instanciação(ões) de 2 tipo(s) - `confirm-dialog` x2, `div` x1
- Tokens `--ia-*` referenciados: 0
- Classes CSS usadas: 2

### `ia-core-flyway-view`

- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-flyway-view`
- Java: 8 arquivo(s) em `src/main`, 2 em `src/test`
- Componentes do catálogo: 0 instanciação(ões) de 0 tipo(s)
- Tokens `--ia-*` referenciados: 0
- Classes CSS usadas: 0

### `ia-core-llm-view`

- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-llm-view`
- Java: 48 arquivo(s) em `src/main`, 23 em `src/test`
- Componentes do catálogo: 13 instanciação(ões) de 5 tipo(s) - `headings` x4, `horizontal-layout` x3, `pre` x3, `span` x2, `vertical-layout` x1
- Tokens `--ia-*` referenciados: 2
- Classes CSS usadas: 4

### `ia-core-quartz-view`

- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-quartz-view`
- Java: 39 arquivo(s) em `src/main`, 18 em `src/test`
- Componentes do catálogo: 14 instanciação(ões) de 5 tipo(s) - `flex-layout` x2, `form-layout` x1, `headings` x1, `native-label` x4, `span` x6
- Tokens `--ia-*` referenciados: 0
- Classes CSS usadas: 1

### `ia-core-security-view`

- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-security-view`
- Java: 128 arquivo(s) em `src/main`, 27 em `src/test`
- Componentes do catálogo: 15 instanciação(ões) de 8 tipo(s) - `avatar` x1, `checkbox-group` x2, `dialog` x2, `flex-layout` x2, `headings` x1, `login-form` x4, `span` x1, `vertical-layout` x2
- Tokens `--ia-*` referenciados: 0
- Classes CSS usadas: 5

### `ia-core-view`

- Caminho: `/home/israel/git/ia-core-apps/ia-core/ia-core-view`
- Java: 217 arquivo(s) em `src/main`, 67 em `src/test`
- Componentes do catálogo: 187 instanciação(ões) de 40 tipo(s) - `app-layout` x1, `badge` x1, `button` x26, `card` x1, `checkbox` x2, `checkbox-group` x2, `combo-box` x7, `confirm-dialog` x4, `date-picker` x2, `date-time-picker` x1, `details` x1, `dialog` x4, `div` x22, `flex-layout` x7, `form-layout` x5, `grid` x4, `headings` x2, `horizontal-layout` x5, `hr` x1, `html` x1, `icon` x2, `iframe` x1, `image` x1, `input` x1, `integer-field` x1, `list-box` x1, `native-label` x2, `notification` x2, `number-field` x1, `paragraph` x1, `password-field` x1, `rich-text-area` x1, `side-nav` x2, `span` x29, `tabs` x9, `text-area` x2, `text-field` x19, `time-picker` x1, `upload` x8, `vertical-layout` x3
- Tokens `--ia-*` referenciados: 49
- Classes CSS usadas: 29

## Tokens

- Documentados em `tokens.json`: 97 - 48 referenciados no código e 49 órfãos.
- Referências fora da spec (aviso): 3.
- Órfãos aceitos no baseline: 49
- Órfãos novos (falham): 0
- Aceitos que deixaram de ser órfãos (redução): 0

### Tokens órfãos (documentados sem uso)

| Token | Situação |
|---|---|
| `--ia-base-color` | aceito no baseline |
| `--ia-color-focus-ring` | aceito no baseline |
| `--ia-color-primary-text` | aceito no baseline |
| `--ia-color-scrim` | aceito no baseline |
| `--ia-color-surface-container` | aceito no baseline |
| `--ia-color-text-disabled` | aceito no baseline |
| `--ia-contrast` | aceito no baseline |
| `--ia-contrast-background` | aceito no baseline |
| `--ia-contrast-border` | aceito no baseline |
| `--ia-contrast-text` | aceito no baseline |
| `--ia-elevation-0` | aceito no baseline |
| `--ia-elevation-1` | aceito no baseline |
| `--ia-elevation-3` | aceito no baseline |
| `--ia-elevation-4` | aceito no baseline |
| `--ia-elevation-5` | aceito no baseline |
| `--ia-error-color` | aceito no baseline |
| `--ia-font-family` | aceito no baseline |
| `--ia-font-size-m` | aceito no baseline |
| `--ia-font-size-xl` | aceito no baseline |
| `--ia-font-size-xxl` | aceito no baseline |
| `--ia-font-size-xxs` | aceito no baseline |
| `--ia-font-size-xxxl` | aceito no baseline |
| `--ia-font-weight-light` | aceito no baseline |
| `--ia-font-weight-medium` | aceito no baseline |
| `--ia-font-weight-normal` | aceito no baseline |
| `--ia-info-color` | aceito no baseline |
| `--ia-line-height-l` | aceito no baseline |
| `--ia-line-height-m` | aceito no baseline |
| `--ia-line-height-s` | aceito no baseline |
| `--ia-line-height-xs` | aceito no baseline |
| `--ia-motion-duration-long` | aceito no baseline |
| `--ia-motion-duration-medium` | aceito no baseline |
| `--ia-motion-duration-short` | aceito no baseline |
| `--ia-motion-easing-emphasized` | aceito no baseline |
| `--ia-motion-easing-legacy` | aceito no baseline |
| `--ia-motion-easing-standard` | aceito no baseline |
| `--ia-primary-color` | aceito no baseline |
| `--ia-primary-color-contrast` | aceito no baseline |
| `--ia-reduced-motion` | aceito no baseline |
| `--ia-secondary-color` | aceito no baseline |
| `--ia-secondary-color-contrast` | aceito no baseline |
| `--ia-secondary-text-color` | aceito no baseline |
| `--ia-shape-radius-full` | aceito no baseline |
| `--ia-shape-radius-m` | aceito no baseline |
| `--ia-space-l` | aceito no baseline |
| `--ia-space-xl` | aceito no baseline |
| `--ia-success-color` | aceito no baseline |
| `--ia-tertiary-text-color` | aceito no baseline |
| `--ia-warning-color` | aceito no baseline |

### Tokens referenciados fora da spec (aviso)

| Token | Módulos |
|---|---|
| `--ia-size-inexistente` | ia-core-view |
| `--ia-variant-color` | ia-core-view |
| `--ia-variant-contrast-color` | ia-core-view |

## Resultado

OK (0 drift, 3 aviso(s))
