# Spec: MD3 Design Tokens for ia-core-view

## Token Naming Convention

Follows Material Web official specification. All tokens use the `--md-sys-*` prefix for system tokens and `--md3-*` for custom utility tokens.

**Reference:** Material Web CSS Custom Properties (`--md-sys-color-*`, `--md-ref-typeface-*`) as defined in the [Material Design 3 specification](https://m3.material.io/develop/web/css/custom-properties).

## System Tokens (Composite Leaf Nodes)

These are the foundational values. All component tokens must derive from these.

### Color Tokens

```css
:root {
  /* Primary */
  --md-sys-color-primary: #6750A4;
  --md-sys-color-on-primary: #FFFFFF;
  --md-sys-color-primary-container: #EADDFF;
  --md-sys-color-on-primary-container: #21005D;

  /* Secondary */
  --md-sys-color-secondary: #625B71;
  --md-sys-color-on-secondary: #FFFFFF;
  --md-sys-color-secondary-container: #E8DEF8;
  --md-sys-color-on-secondary-container: #1C1B1F;

  /* Tertiary */
  --md-sys-color-tertiary: #7D5260;
  --md-sys-color-on-tertiary: #FFFFFF;
  --md-sys-color-tertiary-container: #FFD8E4;
  --md-sys-color-on-tertiary-container: #31111D;

  /* Error */
  --md-sys-color-error: #B3261E;
  --md-sys-color-on-error: #FFFFFF;
  --md-sys-color-error-container: #F9DEDC;
  --md-sys-color-on-error-container: #410E0B;

  /* Surface & Background */
  --md-sys-color-background: #FFFBFE;
  --md-sys-color-surface: #FFFBFE;
  --md-sys-color-surface-variant: #E7E0EC;
  --md-sys-color-on-surface: #1C1B1F;
  --md-sys-color-on-surface-variant: #49454F;
  --md-sys-color-surface-container-lowest: #FFFFFF;
  --md-sys-color-surface-container-low: #F7F2FA;
  --md-sys-color-surface-container: #F3EDF7;
  --md-sys-color-surface-container-high: #ECE6F0;
  --md-sys-color-surface-container-highest: #E6E0E9;
  --md-sys-color-inverse-surface: #313033;
  --md-sys-color-inverse-on-surface: #F4EFF4;
  --md-sys-color-inverse-primary: #D0BCFF;

  /* Outline */
  --md-sys-color-outline: #79747E;
  --md-sys-color-outline-variant: #CAC4D0;

  /* Scrim */
  --md-sys-color-scrim: #000000;
}
```

### Typography Tokens

```css
:root {
  /* Display */
  --md-sys-typescale-display-large-size: 57px;
  --md-sys-typescale-display-large-line-height: 64px;
  --md-sys-typescale-display-large-weight: 400;
  --md-sys-typescale-display-large-tracking: -0.25px;
  
  --md-sys-typescale-display-medium-size: 45px;
  --md-sys-typescale-display-medium-line-height: 52px;
  --md-sys-typescale-display-medium-weight: 400;
  
  --md-sys-typescale-display-small-size: 36px;
  --md-sys-typescale-display-small-line-height: 44px;
  --md-sys-typescale-display-small-weight: 400;

  /* Headline */
  --md-sys-typescale-headline-large-size: 32px;
  --md-sys-typescale-headline-large-line-height: 40px;
  --md-sys-typescale-headline-large-weight: 400;
  
  --md-sys-typescale-headline-medium-size: 28px;
  --md-sys-typescale-headline-medium-line-height: 36px;
  --md-sys-typescale-headline-medium-weight: 400;
  
  --md-sys-typescale-headline-small-size: 24px;
  --md-sys-typescale-headline-small-line-height: 32px;
  --md-sys-typescale-headline-small-weight: 400;

  /* Title */
  --md-sys-typescale-title-large-size: 22px;
  --md-sys-typescale-title-large-line-height: 28px;
  --md-sys-typescale-title-large-weight: 400;
  
  --md-sys-typescale-title-medium-size: 16px;
  --md-sys-typescale-title-medium-line-height: 24px;
  --md-sys-typescale-title-medium-weight: 500;
  
  --md-sys-typescale-title-small-size: 14px;
  --md-sys-typescale-title-small-line-height: 20px;
  --md-sys-typescale-title-small-weight: 500;

  /* Body */
  --md-sys-typescale-body-large-size: 16px;
  --md-sys-typescale-body-large-line-height: 24px;
  --md-sys-typescale-body-large-weight: 400;
  
  --md-sys-typescale-body-medium-size: 14px;
  --md-sys-typescale-body-medium-line-height: 20px;
  --md-sys-typescale-body-medium-weight: 400;
  
  --md-sys-typescale-body-small-size: 12px;
  --md-sys-typescale-body-small-line-height: 16px;
  --md-sys-typescale-body-small-weight: 400;

  /* Label */
  --md-sys-typescale-label-large-size: 14px;
  --md-sys-typescale-label-large-line-height: 20px;
  --md-sys-typescale-label-large-weight: 500;
  
  --md-sys-typescale-label-medium-size: 12px;
  --md-sys-typescale-label-medium-line-height: 16px;
  --md-sys-typescale-label-medium-weight: 500;
  
  --md-sys-typescale-label-small-size: 11px;
  --md-sys-typescale-label-small-line-height: 16px;
  --md-sys-typescale-label-small-weight: 500;
}
```

### Shape Tokens

```css
:root {
  --md3-shape-extra-small: 4px;
  --md3-shape-small: 8px;
  --md3-shape-medium: 12px;
  --md3-shape-large: 16px;
  --md3-shape-extra-large: 28px;
  --md3-shape-full: 9999px;
}
```

### Elevation Tokens

```css
:root {
  --md3-elevation-0: none;
  --md3-elevation-1: 0 1px 2px rgba(0,0,0,0.3), 0 1px 3px 1px rgba(0,0,0,0.15);
  --md3-elevation-2: 0 1px 2px rgba(0,0,0,0.3), 0 2px 6px 2px rgba(0,0,0,0.15);
  --md3-elevation-3: 0 4px 8px 3px rgba(0,0,0,0.15), 0 1px 3px rgba(0,0,0,0.3);
  --md3-elevation-4: 0 6px 10px 4px rgba(0,0,0,0.15), 0 2px 3px rgba(0,0,0,0.3);
  --md3-elevation-5: 0 8px 12px 6px rgba(0,0,0,0.15), 0 4px 4px rgba(0,0,0,0.3);
}
```

### Motion Tokens

```css
:root {
  --md3-motion-short: 150ms;
  --md3-motion-medium: 250ms;
  --md3-motion-long: 400ms;
  --md3-easing-standard: cubic-bezier(0.2, 0, 0, 1);
  --md3-easing-emphasized: cubic-bezier(0.05, 0.7, 0.1, 1);
  --md3-easing-legacy: cubic-bezier(0.4, 0, 0.2, 1);
}
```

### State Layer Tokens

```css
:root {
  --md-sys-state-hover: 0.08;
  --md-sys-state-focus: 0.12;
  --md-sys-state-pressed: 0.12;
  --md-sys-state-dragged: 0.16;
  --md-sys-state-disabled: 0.38;
  --md-sys-state-disabled-container: 0.12;
}
```

## Component Token Mappings (Decorator Layer)

These map MD3 system tokens to Vaadin component states using `::part()` and attribute selectors.

### Button Token Mapping

| Vaadin Component Part | MD3 Component Token | System Token |
|-----------------------|---------------------|--------------|
| Filled container | `--md-filled-button-container-color` | `--md-sys-color-primary` |
| Filled content | `--md-filled-button-label-text-color` | `--md-sys-color-on-primary` |
| Tonal container | `--md-tonal-button-container-color` | `--md-sys-color-secondary-container` |
| Tonal content | `--md-tonal-button-label-text-color` | `--md-sys-color-on-secondary-container` |
| Outlined border | `--md-outlined-button-outline-color` | `--md-sys-color-outline` |
| Outlined content | `--md-outlined-button-label-text-color` | `--md-sys-color-primary` |

```css
/* Decorator: apply component tokens to Vaadin button */
vaadin-button[theme~="md3-filled"] {
  --md-filled-button-container-color: var(--md-sys-color-primary);
  --md-filled-button-label-text-color: var(--md-sys-color-on-primary);
  border-radius: var(--md3-shape-small);
  box-shadow: var(--md3-elevation-0);
  transition: box-shadow 280ms var(--md3-easing-standard);
}
```

### TextField Token Mapping

| Vaadin Component Part | MD3 Component Token | System Token |
|-----------------------|---------------------|--------------|
| Outlined border | `--md-outlined-text-field-outline-color` | `--md-sys-color-outline` |
| Focused border | `--md-outlined-text-field-focus-outline-color` | `--md-sys-color-primary` |
| Filled bg | `--md-filled-text-field-container-color` | `--md-sys-color-surface-variant` |

```css
/* Decorator: apply tokens to Vaadin TextField */
vaadin-text-field[theme~="md3-outlined"]::part(input-field) {
  --md-outlined-text-field-outline-color: var(--md-sys-color-outline);
  --md-outlined-text-field-focus-outline-color: var(--md-sys-color-primary);
  border: 1px solid var(--md-outlined-text-field-outline-color);
  border-radius: var(--md3-shape-extra-small);
}
```

### Dialog Token Mapping

| Component Part | Component Token | System Token |
|----------------|-----------------|--------------|
| Dialog surface | `--md-dialog-container-color` | `--md-sys-color-surface-container-high` |
| Dialog elevation | `--md-dialog-container-elevation` | `--md3-elevation-3` |

```css
vaadin-dialog-overlay[theme~="md3"]::part(dialog) {
  --md-dialog-container-color: var(--md-sys-color-surface-container-high);
  --md-dialog-container-elevation: var(--md3-elevation-3);
  border-radius: var(--md3-shape-large);
}
```

## Java API Token Registry (Md3TokenRegistry - Composite)

The `Md3TokenRegistry` class manages all MD3 tokens, treating individual tokens and composed token systems uniformly.

```java
package com.ia.core.view.theme;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Composite: registry treats individual tokens and composed systems uniformly (ADR-076).
 * This class holds all MD3 tokens and can generate CSS or resolve token references.
 */
public class Md3TokenRegistry {
    private final Map<String, String> tokens = new LinkedHashMap<>();

    /** Register a single token. */
    public void register(String key, String value) {
        tokens.put(key, value);
    }

    /** Get a token value by key, returns null if not found. */
    public String get(String key) {
        return tokens.get(key);
    }

    /** Get all tokens as an immutable map. */
    public Map<String, String> asMap() {
        return Map.copyOf(tokens);
    }

    /** Generate CSS :root block with all registered tokens. */
    public String asCss() {
        StringBuilder sb = new StringBuilder(":root {\n");
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            sb.append("  ")
              .append(entry.getKey())
              .append(": ")
              .append(entry.getValue())
              .append(";\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    /** Load default MD3 light theme tokens (Clean Code: single source of truth). */
    public void loadDefaults() {
        // Colors
        register("--md-sys-color-primary", "#6750A4");
        register("--md-sys-color-on-primary", "#FFFFFF");
        register("--md-sys-color-primary-container", "#EADDFF");
        register("--md-sys-color-on-primary-container", "#21005D");
        register("--md-sys-color-secondary", "#625B71");
        register("--md-sys-color-on-secondary", "#FFFFFF");
        register("--md-sys-color-secondary-container", "#E8DEF8");
        register("--md-sys-color-tertiary", "#7D5260");
        register("--md-sys-color-error", "#B3261E");
        register("--md-sys-color-on-error", "#FFFFFF");
        register("--md-sys-color-error-container", "#F9DEDC");
        register("--md-sys-color-on-error-container", "#410E0B");
        register("--md-sys-color-background", "#FFFBFE");
        register("--md-sys-color-surface", "#FFFBFE");
        register("--md-sys-color-surface-variant", "#E7E0EC");
        register("--md-sys-color-on-surface", "#1C1B1F");
        register("--md-sys-color-outline", "#79747E");
        register("--md-sys-color-outline-variant", "#CAC4D0");

        // Shapes - named constants (Clean Code: no magic numbers)
        register("--md3-shape-extra-small", "4px");
        register("--md3-shape-small", "8px");
        register("--md3-shape-medium", "12px");
        register("--md3-shape-large", "16px");
        register("--md3-shape-extra-large", "28px");
        register("--md3-shape-full", "9999px");

        // Elevation - Strategy (tonal + shadow hybrid)
        register("--md3-elevation-0", "none");
        register("--md3-elevation-1", 
            "0 1px 2px rgba(0,0,0,0.3), 0 1px 3px 1px rgba(0,0,0,0.15)");
        register("--md3-elevation-2", 
            "0 1px 2px rgba(0,0,0,0.3), 0 2px 6px 2px rgba(0,0,0,0.15)");
        register("--md3-elevation-3", 
            "0 4px 8px 3px rgba(0,0,0,0.15), 0 1px 3px rgba(0,0,0,0.3)");
        register("--md3-elevation-4", 
            "0 6px 10px 4px rgba(0,0,0,0.15), 0 2px 3px rgba(0,0,0,0.3)");
        register("--md3-elevation-5", 
            "0 8px 12px 6px rgba(0,0,0,0.15), 0 4px 4px rgba(0,0,0,0.3)");

        // Typography
        register("--md-sys-typescale-headline-medium-size", "28px");
        register("--md-sys-typescale-headline-medium-line-height", "36px");
        register("--md-sys-typescale-title-large-size", "22px");
        register("--md-sys-typescale-title-large-line-height", "28px");
        register("--md-sys-typescale-body-large-size", "16px");
        register("--md-sys-typescale-body-large-line-height", "24px");
        register("--md-sys-typescale-label-large-size", "14px");
        register("--md-sys-typescale-label-large-weight", "500");

        // Motion
        register("--md3-motion-short", "150ms");
        register("--md3-motion-medium", "250ms");
        register("--md3-motion-long", "400ms");
        register("--md3-easing-standard", "cubic-bezier(0.2, 0, 0, 1)");
        register("--md3-easing-emphasized", "cubic-bezier(0.05, 0.7, 0.1, 1)");
    }
}
```

## Dynamic Color Integration (material-color-utilities)

For applications requiring dynamic color generation from a source color, use Google's official `material-color-utilities` Java library.

**Dependency:**
```xml
<dependency>
    <groupId>dev.mccue</groupId>
    <artifactId>material-color-utilities</artifactId>
    <version>0.2.0</version>
</dependency>
```

**Usage (Factory Method):**

```java
import dev.mccue.materialcolorutilities.scheme.SchemeTonalSpot;
import dev.mccue.materialcolorutilities.hct.Hct;
import dev.mccue.materialcolorutilities.palettes.CorePalette;
import dev.mccue.materialcolorutilities.scheme.Scheme;

/**
 * Factory: creates MD3 color schemes from source color (ADR-087).
 * Supports tonal spot, vibrant, content, and neutral schemes.
 */
public class Md3SchemeFactory {
    public static Scheme createTonalSpot(int sourceColorArgb, boolean darkMode, double contrastLevel) {
        Hct hct = Hct.fromInt(sourceColorArgb);
        return new SchemeTonalSpot(hct, darkMode, contrastLevel);
    }

    public static Md3TokenRegistry generateTokens(int sourceColorArgb, boolean darkMode) {
        Scheme scheme = createTonalSpot(sourceColorArgb, darkMode, 0.0);
        CorePalette palette = CorePalette.of(sourceColorArgb);
        Md3TokenRegistry registry = new Md3TokenRegistry();

        registry.register("--md-sys-color-primary", String.format("#%06X", scheme.getPrimary() & 0xFFFFFF));
        registry.register("--md-sys-color-on-primary", String.format("#%06X", scheme.getOnPrimary() & 0xFFFFFF));
        registry.register("--md-sys-color-primary-container", String.format("#%06X", palette.getPrimary().getTones(20).get(30) & 0xFFFFFF));
        registry.register("--md-sys-color-secondary", String.format("#%06X", scheme.getSecondary() & 0xFFFFFF));
        registry.register("--md-sys-color-tertiary", String.format("#%06X", scheme.getTertiary() & 0xFFFFFF));
        registry.register("--md-sys-color-error", String.format("#%06X", scheme.getError() & 0xFFFFFF));
        registry.register("--md-sys-color-background", String.format("#%06X", scheme.getBackground() & 0xFFFFFF));
        registry.register("--md-sys-color-surface", String.format("#%06X", scheme.getSurface() & 0xFFFFFF));
        registry.register("--md-sys-color-surface-variant", String.format("#%06X", scheme.getSurfaceVariant() & 0xFFFFFF));
        registry.register("--md-sys-color-on-surface", String.format("#%06X", scheme.getOnSurface() & 0xFFFFFF));
        registry.register("--md-sys-color-outline", String.format("#%06X", scheme.getOutline() & 0xFFFFFF));
        registry.register("--md-sys-color-outline-variant", String.format("#%06X", scheme.getOutlineVariant() & 0xFFFFFF));

        return registry;
    }
}
```

## CSS Cascade Layers Architecture (Martin Fowler + Composite)

Following Martin Fowler's design token architecture and CSS Cascade Layers:

```css
/* Layer 1: Base primitives - never reassigned */
@layer base {
  :root {
    --palette-primary-40: #6750A4;
    --palette-primary-80: #D0BCFF;
    --palette-neutral-10: #FFFBFE;
    --palette-neutral-90: #1C1B1F;
    --space-base: 0.25rem;
  }
}

/* Layer 2: Semantic aliases - reassigned per theme */
@layer theme {
  :root {
    --md-sys-color-primary: var(--palette-primary-40);
    --md-sys-color-on-primary: #FFFFFF;
    --md-sys-color-surface: var(--palette-neutral-10);
    --space-inline-md: calc(var(--space-base) * 4);
  }

  [data-theme="dark"] {
    --md-sys-color-primary: var(--palette-primary-80);
    --md-sys-color-surface: var(--palette-neutral-90);
  }
}

/* Layer 3: Component tokens - scoped to component */
@layer components {
  .md3-card {
    --card-surface: var(--md-sys-color-surface);
    --card-padding: var(--space-inline-md);
    background: var(--card-surface);
    padding: var(--card-padding);
    border-radius: var(--md3-shape-medium);
    box-shadow: var(--md3-elevation-1);
  }
}
```

**Pattern applied:** Composite (layers compose visual behavior uniformly) + Facade (`Md3ThemeManager` hides cascade complexity).

## Validation Rules

| Rule | Rationale | ADR |
|------|-----------|-----|
| All token keys use `--md-sys-*` or `--md3-*` prefix | Consistency and discoverability | ADR-010 |
| All numeric values defined as named tokens | Clean Code: no magic numbers | ADR-068 |
| No hardcoded hex values in component styles | DRY: single source of truth | ADR-056 |
| All component selectors use `::part()` or `theme` attribute | Vaadin 25 best practice | Vaadin 25 Primer |
| Contrast ratio >= 4.5:1 for text, >= 3:1 for large text | WCAG 2.2 AA | ADR-057 |

## Confirmation

- [ ] Token names validated against Material Web official documentation
- [ ] Contrast ratios validated for default palette
- [ ] Java API signatures reviewed for `Md3TokenRegistry` and `Md3SchemeFactory`
- [ ] Alignment with ADR-056 (CSS), ADR-057 (WCAG), ADR-068 (Clean Code), ADR-076 (Composite), ADR-077 (Decorator), ADR-078 (Facade), ADR-089 (Strategy), ADR-088 (State)
