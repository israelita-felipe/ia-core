package com.ia.core.view.components.properties;

import com.ia.core.view.theme.Md3ThemeStrategy;
import com.ia.core.view.theme.ViewTheme;
import com.vaadin.flow.component.notification.NotificationVariant;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Intenção semântica de uma variante de view, independente do tema.
 *
 * <p>Cada intenção sabe qual variante nativa o tema ativo (Lumo ou MD3)
 * reconhece e qual classe CSS semântica é aplicada sempre. A classe CSS é o
 * contrato estável: ela sobrevive à troca de tema e é o gancho usado pelo CSS
 * de fallback quando o tema não tem variante equivalente.
 *
 * <p>Matriz de variantes (variante nativa por tema):
 * <table border="1">
 *   <caption>Intenção, Lumo e MD3</caption>
 *   <tr><th>Intenção</th><th>Lumo</th><th>MD3</th></tr>
 *   <tr><td>{@link #ERROR}</td><td>{@code error}</td><td>{@code error}</td></tr>
 *   <tr><td>{@link #SUCCESS}</td><td>{@code success}</td><td>{@code success}</td></tr>
 *   <tr><td>{@link #WARNING}</td><td>{@code warning}</td><td>{@code warning}</td></tr>
 *   <tr><td>{@link #INFO}</td><td>{@code primary} (fallback)</td><td>{@code info}</td></tr>
 *   <tr><td>{@link #PRIMARY}</td><td>{@code primary}</td><td>sem variante (CSS)</td></tr>
 *   <tr><td>{@link #CONTRAST}</td><td>{@code contrast}</td><td>sem variante (CSS)</td></tr>
 * </table>
 *
 * <p>Fallbacks documentados: o Lumo não define variante de informação, então
 * {@link #INFO} usa a variante primária (a cor de informação mapeia para a
 * primária em {@code ia-tokens.css}); o MD3 não define variantes primária nem
 * de contraste, então essas intenções usam a classe CSS própria
 * {@code .ia-variant-*} homologada em {@code md3-components.css}.
 *
 * <p>A aparência clara/escura não altera o nome da variante: as cores vêm dos
 * tokens {@code --ia-*}, que resolvem por tema e aparência em
 * {@code ia-tokens.css}. A matriz completa é verificada em teste
 * parametrizado por intenção × tema × aparência.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum ViewVariant {

  /**
   * Erro: falha de validação ou de operação.
   */
  ERROR(NotificationVariant.LUMO_ERROR, NotificationVariant.ERROR,
    "--ia-color-error", "--ia-color-error-container",
    "--ia-color-error-text"),

  /**
   * Sucesso: operação concluída.
   */
  SUCCESS(NotificationVariant.LUMO_SUCCESS, NotificationVariant.SUCCESS,
    "--ia-color-success", "--ia-color-success-container",
    "--ia-color-success-text"),

  /**
   * Aviso: atenção necessária, sem impedir a operação.
   */
  WARNING(NotificationVariant.LUMO_WARNING, NotificationVariant.WARNING,
    "--ia-color-warning", "--ia-color-warning-container",
    "--ia-color-warning-text"),

  /**
   * Informação: destaque neutro de contexto.
   *
   * <p>O Lumo não tem variante de informação; usa a primária como fallback.
   */
  INFO(NotificationVariant.LUMO_PRIMARY, NotificationVariant.INFO,
    "--ia-color-info", "--ia-color-info", "--ia-color-on-info"),

  /**
   * Primária: ação ou destaque principal.
   *
   * <p>O MD3 não tem variante primária de notificação; usa a classe CSS
   * {@code .ia-variant-primary}.
   */
  PRIMARY(NotificationVariant.LUMO_PRIMARY, null,
    "--ia-color-primary", "--ia-color-primary-container",
    "--ia-color-on-primary"),

  /**
   * Contraste: máximo destaque, como mensagem padrão.
   *
   * <p>O MD3 não tem variante de contraste; usa a classe CSS
   * {@code .ia-variant-contrast}.
   */
  CONTRAST(NotificationVariant.LUMO_CONTRAST, null,
    "--ia-color-text", "--ia-color-surface", "--ia-color-text");

  /** Prefixo das classes CSS semânticas aplicadas por esta abstração. */
  public static final String CSS_CLASS_PREFIX = "ia-variant-";

  private final NotificationVariant lumoVariant;
  private final NotificationVariant md3Variant;
  private final String colorToken;
  private final String containerToken;
  private final String onContainerToken;

  ViewVariant(NotificationVariant lumoVariant, NotificationVariant md3Variant,
              String colorToken, String containerToken,
              String onContainerToken) {
    this.lumoVariant = lumoVariant;
    this.md3Variant = md3Variant;
    this.colorToken = colorToken;
    this.containerToken = containerToken;
    this.onContainerToken = onContainerToken;
  }

  /**
   * @return classe CSS semântica estável, como {@code ia-variant-error}
   */
  public String cssClassName() {
    return CSS_CLASS_PREFIX + name().toLowerCase(Locale.ROOT);
  }

  /**
   * Variante nativa de notificação do tema informado.
   *
   * @param theme tema ativo ({@code null} resolve para {@link ViewTheme#LUMO})
   * @return a variante nativa, ou vazio quando o tema não tem equivalente e o
   *     CSS de fallback é o responsável
   */
  public Optional<NotificationVariant> notificationVariant(ViewTheme theme) {
    ViewTheme resolved = theme == null ? ViewTheme.LUMO : theme;
    return Optional.ofNullable(resolved.isMd3() ? md3Variant : lumoVariant);
  }

  /**
   * Nomes de tema nativos aplicados ao componente no tema informado.
   *
   * <p>No MD3 o nome {@code md3} é sempre incluído, pois é o seletor que o CSS
   * do tema usa para estilizar componentes. Em ambos os temas o nome da
   * variante nativa (quando existe) é incluído.
   *
   * @param theme tema ativo ({@code null} resolve para {@link ViewTheme#LUMO})
   * @return nomes de tema na ordem de aplicação
   */
  public List<String> themeNames(ViewTheme theme) {
    ViewTheme resolved = theme == null ? ViewTheme.LUMO : theme;
    List<String> names = new ArrayList<>();
    if (resolved.isMd3()) {
      names.add(Md3ThemeStrategy.NAME);
    }
    notificationVariant(resolved)
      .map(NotificationVariant::getVariantName)
      .ifPresent(names::add);
    return List.copyOf(names);
  }

  /**
   * Indica se o tema não tem variante nativa e a classe CSS de fallback é o
   * único estilo semântico aplicado.
   *
   * @param theme tema ativo ({@code null} resolve para {@link ViewTheme#LUMO})
   * @return {@code true} quando {@link #notificationVariant(ViewTheme)} é vazio
   */
  public boolean usesCssFallback(ViewTheme theme) {
    return notificationVariant(theme).isEmpty();
  }

  /**
   * @return cor de destaque da intenção na camada semântica {@code --ia-*}
   */
  public String colorToken() {
    return colorToken;
  }

  /**
   * @return cor de fundo de contêiner da intenção na camada {@code --ia-*}
   */
  public String containerToken() {
    return containerToken;
  }

  /**
   * @return cor de texto sobre o contêiner da intenção na camada {@code --ia-*}
   */
  public String onContainerToken() {
    return onContainerToken;
  }

  /**
   * Tokens {@code --ia-*} que dão suporte à intenção em qualquer tema e
   * aparência.
   *
   * <p>A camada semântica resolve cada token para o valor do tema ativo
   * (Lumo ou MD3) e da aparência (clara ou escura); a matriz é verificada no
   * teste de paridade.
   *
   * @return tokens usados pela intenção
   */
  public List<String> styleTokens() {
    return List.of(colorToken, containerToken, onContainerToken);
  }
}
