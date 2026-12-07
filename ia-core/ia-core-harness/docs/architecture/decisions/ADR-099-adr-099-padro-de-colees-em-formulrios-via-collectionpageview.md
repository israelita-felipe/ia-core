---
adr: ADR-099
title: adr-099:-padrão-de-coleções-em-formulários-via-collectionpageview
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-099
title: "ADR-099: Padrão de Coleções em Formulários via CollectionPageView"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-099: Padrão de Coleções em Formulários via CollectionPageView

## Status

✅ Aceito

## Contexto

No padrão MVVM da ia-core (ADR-008), formulários (`FormView`) podem conter coleções de objetos associados (ex: versões de um perfil, campos de uma versão, expressões de reconhecimento de uma versão). Inicialmente, alguns desenvolvedores estavam adicionando `Grid` ou componentes Vaadin diretamente no `FormView` para exibir essas coleções, o que viola o padrão de separação de responsabilidades e dificulta a reutilização, teste e manutenção.

A `ia-core-view` já fornece a infraestrutura `CollectionPageView` / `CollectionPageViewModel` / `CollectionPageViewModelConfig` para manipulação de coleções em memória (adição, edição, exclusão, reordenação via `up`/`down`), mas não havia um ADR explicitando seu uso obrigatório em formulários.

## Decisão

**Toda coleção de objetos associados a um formulário deve ser manipulada através de uma `CollectionPageView` específica**, nunca através de `Grid` ou componentes Vaadin adicionados diretamente ao `FormView`.

### Estrutura Obrigatória

Para cada tipo de coleção `T` em um formulário, devem ser criadas as seguintes classes:

```
com.ia.biblia.view.<modulo>.collection.<Tipo>CollectionPageView.java        # View (estende CollectionPageView<T>)
com.ia.biblia.view.<modulo>.collection.<Tipo>CollectionPageViewModel.java   # ViewModel (estende CollectionPageViewModel<T>)
com.ia.biblia.view.<modulo>.collection.<Tipo>CollectionPageViewModelConfig.java # Config (estende CollectionPageViewModelConfig<T>)
```

O `CollectionPageView` deve ser embutido no `FormView` pai como um componente Vaadin, não como uma página separada com rota.

### Regras

1. **NUNCA** adicionar `Grid`, `ListBox`, `ComboBox` multi-seleção ou componentes similares diretamente no `FormView` para manipular coleções de objetos associados
2. **SEMPRE** usar `CollectionPageView<T>` para coleções em memória dentro de formulários
3. O `CollectionPageViewModelConfig` deve receber um `DefaultCollectionBaseManager<T>` como serviço
4. O `DefaultCollectionBaseManager` deve receber um `DefaultCollectionBaseClient<T>` como cliente
5. A coleção é mantida em memória pelo cliente durante a vida do formulário e persistida quando o formulário pai é salvo
6. Reordenação (up/down) é fornecida automaticamente pela `CollectionPageView` quando o botão de setas está visível

### Exemplo de Implementação

```java
// View da coleção
public class ExpressaoReconhecimentoCollectionPageView
        extends CollectionPageView<ExpressaoReconhecimentoDTO> {

    public ExpressaoReconhecimentoCollectionPageView(
            ICollectionPageViewModel<ExpressaoReconhecimentoDTO> viewModel,
            ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    protected void createLayout() {
        super.createLayout();
        addColumn(ExpressaoReconhecimentoDTO::getSeletor)
                .setHeader($(ExpressaoReconhecimentoTranslator.LABEL.SELETOR));
        addColumn(ExpressaoReconhecimentoDTO::getValorEsperado)
                .setHeader($(ExpressaoReconhecimentoTranslator.LABEL.VALOR_ESPERADO));
    }

    @Override
    public ExpressaoReconhecimentoCollectionPageViewModel getViewModel() {
        return super.getViewModel().cast();
    }
}

// ViewModel da coleção
@UIScope
@Component
public class ExpressaoReconhecimentoCollectionPageViewModel
        extends CollectionPageViewModel<ExpressaoReconhecimentoDTO> {

    public ExpressaoReconhecimentoCollectionPageViewModel(
            ExpressaoReconhecimentoCollectionPageViewModelConfig config) {
        super(config);
    }

    @Override
    public ExpressaoReconhecimentoCollectionPageViewModelConfig getConfig() {
        return super.getConfig().cast();
    }
}

// Config da coleção
@Component
public class ExpressaoReconhecimentoCollectionPageViewModelConfig
        extends CollectionPageViewModelConfig<ExpressaoReconhecimentoDTO> {

    public ExpressaoReconhecimentoCollectionPageViewModelConfig(
            ExpressaoReconhecimentoCollectionManagerConfig config) {
        super(config);
    }
}

// No FormView do pai
@Override
public void createLayout() {
    super.createLayout();
    // ... outros campos ...
    
    ExpressaoReconhecimentoCollectionPageView expressoesView =
            new ExpressaoReconhecimentoCollectionPageView(
                    expressoesViewModel, viewFactory);
    add(expressoesView, 12);
}
```

## Consequências

### Positivas

- ✅ Separação clara de responsabilidades (coleção tem sua própria View/ViewModel/Config)
- ✅ Reutilização: mesma `CollectionPageView` pode ser usada em múltiplos formulários
- ✅ Funcionalidades prontas: adicionar, editar, excluir, reordenar (up/down)
- ✅ Consistência: todas as coleções seguem o mesmo padrão visual e comportamental
- ✅ Testabilidade: ViewModel da coleção pode ser testado independentemente

### Negativas

- ❌ Mais classes para criar por coleção (View, ViewModel, Config)
- ❌ Curva de aprendizado para desenvolvedores não familiarizados com `CollectionPageView`

## Data

2026-11-18

## Revisores

- Team Lead
- Architect

## Referências

1. **ADR-008**: Arquitetura MVVM com ViewModel e ViewModelConfig
2. **ia-core-view**: `CollectionPageView`, `CollectionPageViewModel`, `CollectionPageViewModelConfig`, `ICollectionPageView`, `ICollectionPageViewModel`
3. **ia-core-view**: `DefaultCollectionBaseManager`, `DefaultCollectionBaseClient`
