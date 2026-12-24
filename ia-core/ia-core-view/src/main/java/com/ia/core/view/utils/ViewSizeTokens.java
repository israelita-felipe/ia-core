package com.ia.core.view.utils;

import com.vaadin.flow.component.Unit;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tamanhos da camada semântica de tokens ({@code --ia-size-*}).
 *
 * <p>A fonte única de verdade é {@value #IA_TOKENS_RESOURCE}, o mesmo CSS
 * carregado pelo tema: nenhum valor de tamanho é repetido em Java. O arquivo é
 * lido uma única vez e mantido em cache. Quando um token referencia outro
 * token ou usa função CSS, ele não pode ser convertido em {@link Size} e o
 * método falha com uma mensagem explícita.</p>
 *
 * @author Israel Araújo
 */
public final class ViewSizeTokens {
  /** Recurso de classpath com a camada semântica de tokens. */
  public static final String IA_TOKENS_RESOURCE =
    "/META-INF/resources/themes/core/ia-tokens.css";

  /** Token da largura padrão do editor de página. */
  private static final String EDITOR_WIDTH = "--ia-size-editor-width";
  /** Token da altura padrão do editor de página. */
  private static final String EDITOR_HEIGHT = "--ia-size-editor-height";

  /**
   * Limite de largura do editor em relação à viewport (B-04/D-17): o editor
   * nunca ocupa mais que 95% da largura, o que evita overflow em 320px.
   */
  public static final String EDITOR_MAX_WIDTH = "95vw";

  /**
   * Limite de altura do editor em relação à viewport (B-04/D-17): em tela
   * baixa (600px) o editor fica em 85% da altura.
   */
  public static final String EDITOR_MAX_HEIGHT = "85vh";
  /** Declaração CSS no formato {@code --nome: valor;}. */
  private static final Pattern DECLARATION =
    Pattern.compile("(--[a-z0-9-]+)\\s*:\\s*([^;]+);");

  /** Tokens lidos do CSS, na ordem de declaração. */
  private static Map<String, String> tokens;

  private ViewSizeTokens() {
  }

  /**
   * Largura padrão do editor de página.
   *
   * @return tamanho do token {@code --ia-size-editor-width}
   */
  public static Size editorWidth() {
    return size(EDITOR_WIDTH);
  }

  /**
   * Altura padrão do editor de página.
   *
   * @return tamanho do token {@code --ia-size-editor-height}
   */
  public static Size editorHeight() {
    return size(EDITOR_HEIGHT);
  }

  /**
   * Largura do editor com limite de viewport: {@code min(800px, 95vw)}.
   *
   * @return expressão CSS de largura responsiva
   */
  public static String editorWidthCss() {
    return fluid(editorWidth(), EDITOR_MAX_WIDTH);
  }

  /**
   * Altura do editor com limite de viewport: {@code min(600px, 85vh)}.
   *
   * @return expressão CSS de altura responsiva
   */
  public static String editorHeightCss() {
    return fluid(editorHeight(), EDITOR_MAX_HEIGHT);
  }

  /**
   * Compõe um tamanho com um limite de viewport usando {@code min()}.
   *
   * @param size          tamanho base
   * @param viewportLimit limite em unidade de viewport, como {@code 95vw}
   * @return expressão CSS {@code min(<tamanho>, <limite>)}
   */
  public static String fluid(Size size, String viewportLimit) {
    return "min(%s, %s)".formatted(size.toCss(), viewportLimit);
  }

  /**
   * Resolve um token de tamanho declarado em {@value #IA_TOKENS_RESOURCE}.
   *
   * @param token nome do token, como {@code --ia-size-editor-width}
   * @return tamanho com valor e unidade CSS
   * @throws IllegalStateException quando o token não existe, referencia outro
   *                               token ou não tem unidade CSS válida
   */
  public static Size size(String token) {
    String value = tokens().get(token);
    if (value == null) {
      throw new IllegalStateException(
        "Token não declarado em " + IA_TOKENS_RESOURCE + ": " + token);
    }
    if (value.contains("var(") || value.contains("(")) {
      throw new IllegalStateException(
        "Token sem valor numérico convertível em Size: " + token + " = " + value);
    }
    Unit unit = Unit.getUnit(value)
      .orElseThrow(() -> new IllegalStateException(
        "Token sem unidade CSS válida: " + token + " = " + value));
    return Size.builder().size(Unit.getSize(value)).unit(unit).build();
  }

  /**
   * Tokens do CSS, lidos uma única vez.
   *
   * @return mapa imutável de token para valor
   */
  private static synchronized Map<String, String> tokens() {
    if (tokens == null) {
      tokens = parse(readCss());
    }
    return tokens;
  }

  /**
   * Lê o CSS da camada semântica do classpath.
   *
   * @return conteúdo do recurso
   */
  private static String readCss() {
    try (InputStream input =
           ViewSizeTokens.class.getResourceAsStream(IA_TOKENS_RESOURCE)) {
      if (input == null) {
        throw new IllegalStateException(
          "Recurso não encontrado no classpath: " + IA_TOKENS_RESOURCE);
      }
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Falha ao ler " + IA_TOKENS_RESOURCE, e);
    }
  }

  /**
   * Extrai as declarações do CSS. A primeira declaração de cada token vence,
   * pois o bloco {@code :root} do modo Lumo vem antes do bloco MD3 e é a
   * referência padrão do Java.
   *
   * @param css conteúdo do arquivo de tokens
   * @return mapa imutável de token para valor
   */
  private static Map<String, String> parse(String css) {
    String source = css.replaceAll("(?s)/\\*.*?\\*/", "");
    Map<String, String> parsed = new LinkedHashMap<>();
    Matcher matcher = DECLARATION.matcher(source);
    while (matcher.find()) {
      parsed.putIfAbsent(matcher.group(1), matcher.group(2).trim());
    }
    return Collections.unmodifiableMap(parsed);
  }
}
