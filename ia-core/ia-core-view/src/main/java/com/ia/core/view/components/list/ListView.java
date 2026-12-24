package com.ia.core.view.components.list;

import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingService;
import com.ia.core.view.components.form.IFormView.ScreenSize;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.theme.DesignSystemApplier;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.card.CardVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.data.binder.PropertyDefinition;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.shared.Registration;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementação padrão da uma lista de itens
 * <p>
 * Abaixo do breakpoint S (640px) a lista muda para o modo Card: as colunas
 * de dados são ocultadas e cada item é exibido em um {@link Card} com as
 * mesmas propriedades (rótulo do cabeçalho e valor mascarado conforme a LGPD).
 * A troca usa a fonte única de breakpoints ({@link ScreenSize}) e responde ao
 * redimensionamento da janela via {@code Page.addBrowserWindowResizeListener}.
 *
 * @author Israel Araújo
 * @param <T> Tipo de dado da lista
 */
public abstract class ListView<T extends Serializable>
  extends Grid<T>
  implements IListView<T> {
  /** Serial UID */
  private static final long serialVersionUID = -6185281846653265556L;
  /** Classe CSS aplicada ao Grid quando o modo Card está ativo. */
  private static final String CARD_MODE_CLASS = "list-view--card-mode";
  /** Logger. */
  private static final Logger log = LoggerFactory.getLogger(ListView.class);
  /** ViewModel da lista */
  @Getter
  private IListViewModel<T> viewModel;
  /** Colunas de dados criadas pela view, antes da coluna de card. */
  private final List<Column<T>> contentColumns = new ArrayList<>();
  /** Coluna que renderiza um Card por item; criada ao entrar no modo Card. */
  private Column<T> cardColumn;
  /** Indica se o modo Card está ativo. */
  private boolean cardModeActive;
  /** Visibilidade das colunas antes de entrar no modo Card. */
  private transient Map<Column<T>, Boolean> columnVisibilityBeforeCard;
  /** Registro do listener de redimensionamento da janela. */
  private transient Registration resizeRegistration;

  /**
   * Construtor padrão
   *
   * @param viewModel ViewModel da lista
   */
    public ListView(IListViewModel<T> viewModel) {
    super(viewModel.getType(), false);
    setId(createId());
    this.viewModel = viewModel;
    createColumns();
    configureColumns();
    // Aplica design system (MD3 / Lumo) à lista sem alterar a estrutura existente
    DesignSystemApplier.applyToList(this);
    }

  /**
   * Configura as colunas
   */
  private void configureColumns() {
    getColumns().forEach(column -> {
      contentColumns.add(column);
      column.setAutoWidth(isColumnAutoWidth());
      column.setResizable(isColumnResizeable());
      column.setFlexGrow(1);
      if (!isColumnAutoWidth()) {
        column.setWidth(getDefaultColumnWidth());
      }
    });
    // UC-085 VIW_012: mascara colunas de propriedades anotadas com LGPD (o valor
    // completo não vai ao DOM)
    LgpdGridMaskingConfigurer.configure(this, viewModel.getType());
    setMultiSort(true);
    // Variante estrutural agnóstica de tema (Vaadin 25): o mesmo nome de tema
    // "wrap-cell-content" vale para Lumo e MD3, sem constante específica de tema.
    addThemeVariants(GridVariant.WRAP_CELL_CONTENT);
  }

  /**
   * @return <code>true</code> por padrão: colunas com largura automática e
   *         {@code flexGrow}, sem percentual fixo da viewport (B-08)
   */
  public boolean isColumnAutoWidth() {
    return true;
  }

  /**
   * Largura padrão das colunas quando {@link #isColumnAutoWidth()} retorna
   * <code>false</code>.
   *
   * @return {@code "12em"}: largura relativa à fonte, não à viewport (B-08)
   */
  public String getDefaultColumnWidth() {
    return "12em";
  }

  /**
   * @return <code>true</code> por padrão
   */
  public boolean isColumnResizeable() {
    return true;
  }

  /**
   * Indica se o modo Card (abaixo de 640px) está habilitado.
   *
   * @return <code>true</code> por padrão
   */
  public boolean isCardModeEnabled() {
    return true;
  }

  /**
   * Indica se a coluna deve aparecer no Card. Colunas sem chave de propriedade
   * (renderer customizado) nunca aparecem.
   *
   * @param column coluna de dados
   * @return <code>true</code> por padrão
   */
  protected boolean isColumnShownInCard(Column<T> column) {
    return true;
  }

  /**
   * Alterna entre a tabela e o modo Card conforme a largura da janela.
   * <p>
   * Abaixo do breakpoint S (640px) as colunas de dados são ocultadas e a
   * coluna de card é exibida; a partir dele a visibilidade anterior de cada
   * coluna é restaurada. Larguras não positivas (cliente ainda não respondeu)
   * mantêm o modo tabela.
   *
   * @param viewportWidth largura da janela em pixels
   */
  protected void applyResponsiveMode(int viewportWidth) {
    if (!isCardModeEnabled()) {
      return;
    }
    boolean cardMode = viewportWidth > 0
      && viewportWidth < ScreenSize.SM.getWidth();
    if (cardMode == cardModeActive) {
      return;
    }
    if (cardMode) {
      ensureCardColumn();
      columnVisibilityBeforeCard = new HashMap<>();
      contentColumns.forEach(column -> {
        columnVisibilityBeforeCard.put(column, column.isVisible());
        column.setVisible(false);
      });
      cardColumn.setVisible(true);
      addClassName(CARD_MODE_CLASS);
    } else {
      contentColumns.forEach(column -> column.setVisible(
        columnVisibilityBeforeCard == null
          || columnVisibilityBeforeCard.getOrDefault(column, true)));
      columnVisibilityBeforeCard = null;
      if (cardColumn != null) {
        cardColumn.setVisible(false);
      }
      removeClassName(CARD_MODE_CLASS);
    }
    cardModeActive = cardMode;
  }

  /**
   * Cria a coluna de card na primeira entrada no modo Card.
   */
  private void ensureCardColumn() {
    if (cardColumn != null) {
      return;
    }
    cardColumn = addColumn(new ComponentRenderer<>(this::createCard));
    cardColumn.setAutoWidth(false);
    cardColumn.setWidth("100%");
    cardColumn.setFlexGrow(1);
    cardColumn.setVisible(false);
  }

  /**
   * Cria o Card de um item com uma linha por coluna de dados que tenha chave
   * de propriedade.
   *
   * @param item item da linha
   * @return card com rótulo do cabeçalho e valor de cada propriedade
   */
  protected Card createCard(T item) {
    Card card = new Card();
    card.addThemeVariants(CardVariant.OUTLINED);
    card.addClassName("list-view-card");
    List<Span> rows = new ArrayList<>();
    contentColumns.forEach(column -> {
      String propertyPath = column.getKey();
      if (propertyPath == null || propertyPath.isBlank()
        || !isColumnShownInCard(column)
        || !visibilityBeforeCard(column)) {
        return;
      }
      Span row = createCardRow(columnHeader(column),
        cardValue(item, propertyPath));
      rows.add(row);
      card.add(row);
    });
    if (rows.isEmpty()) {
      // Sem coluna de propriedade (renderer customizado): preserva ao menos
      // a representação textual do item, em vez de um card vazio.
      card.add(createCardRow("", Objects.toString(item, "")));
    }
    return card;
  }

  /**
   * Visibilidade da coluna antes de entrar no modo Card.
   *
   * @param column coluna de dados
   * @return visibilidade registrada, ou {@code true} fora do modo Card
   */
  private boolean visibilityBeforeCard(Column<T> column) {
    return columnVisibilityBeforeCard == null
      || columnVisibilityBeforeCard.getOrDefault(column, true);
  }

  /**
   * @param label rótulo da propriedade
   * @param value valor já mascarado
   * @return linha do card
   */
  private Span createCardRow(String label, String value) {
    Span labelSpan = new Span(label);
    labelSpan.addClassName("list-view-card__label");
    Span valueSpan = new Span(value);
    valueSpan.addClassName("list-view-card__value");
    Span row = new Span(labelSpan, valueSpan);
    row.addClassName("list-view-card__row");
    return row;
  }

  /**
   * Texto do cabeçalho da coluna, com o caption da propriedade como
   * fallback.
   *
   * @param column coluna de dados
   * @return rótulo legível
   */
  private String columnHeader(Column<T> column) {
    HeaderRow headerRow = getDefaultHeaderRow();
    if (headerRow != null) {
      String text = headerRow.getCell(column).getText();
      if (text != null && !text.isBlank()) {
        return text;
      }
    }
    String key = column.getKey();
    return getPropertySet().getProperty(key)
      .map(PropertyDefinition::getCaption)
      .orElse(key);
  }

  /**
   * Valor da propriedade para o card, mascarado quando o campo é anotado com
   * LGPD (mesmo mascaramento no servidor da coluna do Grid).
   *
   * @param item         item da linha
   * @param propertyPath caminho da propriedade
   * @return valor seguro para exibição
   */
  private String cardValue(T item, String propertyPath) {
    Optional<MaskType> maskType = LgpdMaskingIntrospector
      .maskTypeFor(getBeanType(), propertyPath);
    if (maskType.isPresent()) {
      String masked = LgpdMaskingService.mask(maskType.get(),
        LgpdMaskingIntrospector.readStringValue(item, propertyPath));
      return masked == null ? "" : masked;
    }
    return getPropertySet().getProperty(propertyPath)
      .map(property -> Objects.toString(property.getGetter().apply(item), ""))
      .orElse("");
  }

  @Override
  protected void onAttach(AttachEvent attachEvent) {
    super.onAttach(attachEvent);
    if (!isCardModeEnabled()) {
      return;
    }
    UI ui = attachEvent.getUI();
    try {
      applyResponsiveMode(
        ui.getPage().getExtendedClientDetails().getWindowInnerWidth());
      resizeRegistration = ui.getPage().addBrowserWindowResizeListener(
        event -> applyResponsiveMode(event.getWidth()));
    } catch (RuntimeException ex) {
      // Sem cliente (testes browserless): mantém o modo tabela.
      log.debug("Largura da janela indisponível; modo Card não alternado", ex);
    }
  }

  @Override
  protected void onDetach(DetachEvent detachEvent) {
    if (resizeRegistration != null) {
      resizeRegistration.remove();
      resizeRegistration = null;
    }
    super.onDetach(detachEvent);
  }

  /**
   * Método gancho para criação de colunas
   */
  protected void createColumns() {
  }

  @Override
  public Locale getLocale() {
    return super.getLocale();
  }

  @Override
  public void refreshAll() {
    getDataProvider().refreshAll();
  }

  @Override
  public void refreshItem(T item) {
    getDataProvider().refreshItem(item);
  }

}
