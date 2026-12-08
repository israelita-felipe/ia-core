# Regras de Negócio - Módulo MD3 (Material Design 3)

## Visão Geral

Regras de negócio relacionadas à aplicação do sistema de design Material Design 3 no ia-core-view, garantindo consistência visual, acessibilidade e retrocompatibilidade.

## Referência

- **CDU**: CDU022-GerenciamentoViews
- **Service**: Md3ThemeManager
- **Módulo**: ia-core-view

## Regras de Negócio

### MD3_001 - Tokens Únicos como Fonte Única de Verdade
**Nome**: Tokens Únicos como Fonte Única de Verdade  
**Descrição**: Todos os valores de design (cores, tipografia, shape, elevation, motion) devem ser definidos como tokens CSS custom properties em `md3-tokens.css`. Nenhum valor hardcodado deve aparecer em estilos de componentes.  
**Critérios**:
- Verificar que `md3-tokens.css` contém todos os tokens do sistema
- Verificar que nenhum arquivo CSS de componente contém valores hexadecimais hardcodados
- Verificar que todos os componentes referenciam tokens via `var(--md-sys-*)`
**Severidade**: ERRO  
**Referência CDU**: [MD3_001]

### MD3_002 - Compatibilidade WCAG 2.2 AA
**Nome**: Compatibilidade WCAG 2.2 AA  
**Descrição**: Todas as combinações de cores (texto sobre fundo) devem atender ao contraste mínimo de 4.5:1 para texto normal e 3:1 para texto grande, conforme WCAG 2.2 AA.  
**Critérios**:
- Validar contraste para cada par de cor de texto e fundo
- Usar ferramenta de validação de contraste (ex: axe-core, Lighthouse)
- Documentar resultados de validação
**Severidade**: ERRO  
**Referência CDU**: [MD3_002]

### MD3_003 - Retrocompatibilidade com Temas Existentes
**Nome**: Retrocompatibilidade com Temas Existentes  
**Descrição**: A aplicação de MD3 não deve quebrar views existentes que usam Lumo ou Aura diretamente. A adoção de MD3 deve ser incremental e opcional.  
**Critérios**:
- Verificar que views existentes continuam funcionando sem modificações
- Verificar que `Md3ThemeManager` permite alternância de tema em runtime
- Verificar que o tema padrão continua sendo Lumo/Aura
**Severidade**: ERRO  
**Referência CDU**: [MD3_003]

### MD3_004 - Alternância de Tema em Runtime
**Nome**: Alternância de Tema em Runtime  
**Descrição**: O tema claro/escuro deve poder ser alternado em runtime sem necessidade de recarregamento da página, usando `@StyleSheet` e CSS custom properties.  
**Critérios**:
- Verificar que `Md3ThemeManager.setTheme()` altera o tema sem reload
- Verificar que `data-theme="dark"` é aplicado no `documentElement`
- Verificar que todos os tokens são atualizados corretamente
**Severidade**: AVISO  
**Referência CDU**: [MD3_004]

## Padrão de Implementação

As regras devem ser implementadas usando os padrões definidos nos ADRs:

```java
// Strategy Pattern (ADR-089)
public interface ThemeStrategy {
    void apply(Md3ThemeManager manager);
}

// State Pattern (ADR-088)
public enum ThemeState {
    LIGHT {
        @Override
        public void apply(Md3ThemeManager manager) {
            manager.setAttribute("data-theme", "light");
        }
    },
    DARK {
        @Override
        public void apply(Md3ThemeManager manager) {
            manager.setAttribute("data-theme", "dark");
        }
    }
}
```

## Referências

- ADR-056: Customização CSS
- ADR-057: WCAG 2.2 AA
- ADR-068: Clean Code
- ADR-076: Composite Pattern
- ADR-077: Decorator Pattern
- ADR-078: Facade Pattern
- ADR-088: State Pattern
- ADR-089: Strategy Pattern
