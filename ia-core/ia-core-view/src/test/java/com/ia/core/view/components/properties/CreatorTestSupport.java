package com.ia.core.view.components.properties;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.i18n.I18NProvider;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Implementação única dos criadores para os testes de defaults.
 *
 * <p>Fornece o {@link Element} exigido por {@link HasHelp} e um
 * {@link I18NProvider} determinístico exigido por {@link HasTranslator}, sem
 * depender de uma UI ou de um provider real.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
final class CreatorTestSupport implements HasButtonCreator, HasBadgeCreator,
  HasDatePickerCreator, HasGridColumnCreator, HasNotificationCreator,
  HasNumberFieldCreator {

  /**
   * Chave de tradução usada nos testes de header de coluna.
   */
  static final String HEADER_KEY = "test.header";

  /**
   * Tradução devolvida para {@link #HEADER_KEY}.
   */
  static final String HEADER_TRANSLATION = "Cabeçalho traduzido";

  private static final Map<String, String> TRANSLATIONS =
    Map.of(HEADER_KEY, HEADER_TRANSLATION);

  private final Div root = new Div();

  private final I18NProvider i18nProvider = new I18NProvider() {
    @Override
    public List<Locale> getProvidedLocales() {
      return List.of(Locale.forLanguageTag("pt-BR"));
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
      return TRANSLATIONS.getOrDefault(key, key);
    }
  };

  @Override
  public Element getElement() {
    return root.getElement();
  }

  @Override
  public I18NProvider getI18NProvider() {
    return i18nProvider;
  }

  /**
   * Recupera o texto do helper text anexado a um componente.
   *
   * @param component componente que pode ter um filho com slot "helper"
   * @return o texto do helper, ou null se o componente não tem ajuda
   */
  static String helperText(Component component) {
    return component.getElement().getChildren()
      .filter(child -> "helper".equals(child.getAttribute("slot")))
      .findFirst()
      .map(Element::getText)
      .orElse(null);
  }
}
