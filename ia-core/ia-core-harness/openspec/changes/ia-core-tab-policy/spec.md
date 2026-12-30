# Spec: Politica de criacao de tabs (hasTabcreator)

## Objetivo

Estabelecer uma politica de criacao de tabs em formularios da camada View, garantindo que:

1. Tabs de mesmo dominio (entidade/contexto de negocio) sejam agrupadas sob uma mesma `TabSheet` de conteudo.
2. Cada tab tenha um `label` semântico (nao generico como "Tab de xxx") e um `Icon` adequado ao contexto.
3. A `TabSheet` principal do formulario tenha um `titulo` baseado no dominio da entidade.

## Contrato Atual

`HasTabSheetCreator` (em `ia-core-view/src/main/java/com/ia/core/view/properties/HasTabSheetCreator.java`) fornece:

- `createTab(Icon icon)` — tab sem label
- `createTab(Icon icon, String label)` — tab com label
- `createTab(String label)` — tab apenas com label
- `createTab(TabSheet, Icon, Component)` — tab em TabSheet sem label
- `createTab(TabSheet, Icon, String label, Component)` — tab em TabSheet com label
- `createTab(TabSheet, String label, Component)` — tab em TabSheet com label sem icone
- `createTabSheet()` — cria `IaTabSheet` sem titulo
- `createToolBarTabSheet()` — cria `IaTabSheet` de toolbar
- `createLazyTab(IaTabSheet, key, label, Supplier)` — tab lazy com label
- `createLazyTab(IaTabSheet, key, Icon, label, Supplier)` — tab lazy com icone e label

Nenhum desses metodos valida o `label` nem obriga a existencia de um `titulo` para a `TabSheet`.

## Contrato Desejado

### Nova assinatura em `HasTabSheetCreator`

```java
/**
 * Cria uma {@link IaTabSheet} com titulo baseado no dominio da entidade.
 *
 * @param title titulo da TabSheet (obrigatorio, nao pode ser vazio ou generico)
 * @return {@link IaTabSheet} configurada com o titulo
 */
default IaTabSheet createTabSheet(String title) {
    // validacao: title nao pode ser nulo, vazio, ou conter "Tab de"/"Tab N"
    return new IaTabSheet(TabSheetLevel.CONTAINER);
}
```

### Validacao de label em `createTab`

Todos os metodos `createTab` que recebem `String label` devem:

1. Rejeitar `label` nulo ou vazio.
2. Rejeitar `label` que contenha padroes genericos: "Tab de", "Tab ", "Aba de", "Aba ", seguido de numero ou generico.
3. Normalizar o label para Trim e Capitalize (primeira letra maiuscula).

### Agrupamento por dominio

Adicionar anotacao `@TabDomain(String value)` para marcar qual dominio (entidade/contexto) a tab pertence. Tabs com o mesmo `@TabDomain` devem ser agrupadas sob a mesma `TabSheet` de conteudo.

## Regras de Negocio

| Regra | Descricao |
|-------|-----------|
| TAB-001 | Toda `TabSheet` de conteudo deve ter um titulo definido via `createTabSheet(String title)` |
| TAB-002 | Todo `label` de tab deve ser semântico (ex: "Dados Pessoais", "Enderecos", "Contas") |
| TAB-003 | Labels genericos ("Tab de xxx", "Tab 1", "Aba 1") sao proibidos |
| TAB-004 | Toda tab deve ter um `Icon` associado, exceto quando justificado |
| TAB-005 | Tabs de mesmo `@TabDomain` devem estar na mesma `TabSheet` |

## Rastreabilidade AIUP

- UC: Formulario de cadastro de entidade (CDU do dominio correspondente)
- RN: TAB-001 a TAB-005 (regras de agrupamento e nomeacao de tabs)
- TC: TC-FORM-TAB-001 a TC-FORM-TAB-005 (testes de validacao de labels e agrupamento)

## Referencias

- `HasTabSheetCreator.java` — interface a ser estendida
- `IaTabSheet.java` — implementacao de TabSheet com hierarquia
- `TabSheetLevel.java` — niveis de hierarquia de TabSheet
- ADR-010: Padroes de Nomenclatura
- ADR-003: Translator para i18n
