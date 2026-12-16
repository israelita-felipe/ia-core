# Spec de UI: FormView (Formulário Padrão)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 a VIW_006 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome da View | FormView |
| Classe Java | `com.ia.core.view.components.form.FormView` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/form/` |
| Tipo | Abstração abstrata de formulário (CustomField) |
| UC Vinculado | UC-085 |

## Descrição

A `FormView<T>` é a abstração base para formulários de edição no padrão MVVM do ia-core. Estende `CustomField<T>` e implementa `IFormView<T>` e `HasHelp`. Utiliza `FormLayout` com `Binder` para binding de dados via ViewModel.

## Estrutura da Interface

### Layout Principal

- `CustomField<T>` com tag `form-view`
- `FormLayout` com responsive steps para 5 breakpoints (XSM, SM, MD, LG, XLG)
- `HelpOnlineComponent` (botão de ajuda) adicionado no topo via `viewFactory.help()`
- Layout do formulário adicionado abaixo do componente de ajuda

### Binder

- `Binder<IFormViewModel<T>>` com bean do ViewModel
- `setReadOnly()` propagado para o binder e campos
- `refreshFields()` atualiza estado de somente leitura

### Breakpoints Responsivos

| Breakpoint | Colunas | Método |
|------------|---------|--------|
| XSM (< 640px) | 1 | `xsm()` |
| SM | 6 | `sm()` |
| MD | 6 | `md()` |
| LG | 6 | `lg()` |
| XLG | 6 | `xlg()` |

## Validações e Regras (VIW_*)

- VIW_001: Deve usar CSS custom properties do tema (Lumo/Aura ou MD3)
- VIW_002: Contraste WCAG 2.2 AA, focus indicators, labels em todos os campos
- VIW_003: Responsividade mobile-first (FormLayout com responsive steps adequados)
- VIW_004: Textos internacionalizados via Translator (ADR-003)
- VIW_005: Binding via DTO.CAMPOS (ADR-040), segue padrão de 5 camadas
- VIW_006: Tokens de design em docs/design-system/

## Estados de Exceção

- viewFactory nulo: null safety aplicada (BUG-004) - `viewFactory != null ? viewFactory.help() : null`
- ViewModel nulo: comportamento depende da implementação concreta

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (FormView.java, linhas 29-264).
