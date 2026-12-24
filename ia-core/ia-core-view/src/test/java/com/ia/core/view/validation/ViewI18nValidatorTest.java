package com.ia.core.view.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para ViewI18nValidator")
class ViewI18nValidatorTest {

  @TempDir
  Path tempDir;

  @Test
  @DisplayName("Deve detectar string hardcoded em view")
  void deveDetectarStringHardcoded() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public String getLabel() {\n"
        + "    return \"Nome do Usuário\";\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertTrue(validator.hasViolations());
    assertEquals(1, validator.violationCount());
    assertEquals("Nome do Usuário", validator.getHardcodedStrings().get(0).value);
    assertEquals(4, validator.getHardcodedStrings().get(0).line);
  }

  @Test
  @DisplayName("Não deve detectar violação quando string usa Translator")
  void naoDeveDetectarQuandoUsaTranslator() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public String getLabel() {\n"
        + "    return $(CoreApplicationTranslator.LABEL.NOME);\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasViolations());
    assertEquals(0, validator.violationCount());
  }

  @Test
  @DisplayName("Não deve detectar strings curtas ou numéricas")
  void naoDeveDetectarStringsCurtaOuNumerica() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public void metodo() {\n"
        + "    int x = 1;\n"
        + "    String s = \"ID\";\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    // "ID" tem 2 caracteres, deve ser filtrado
    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("Literal vazio não deve engolir o código seguinte como literal")
  void literalVazioNaoDeveGerarFalsoPositivo() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public String getLabel(Object item) {\n"
        + "    String a = Objects.toString(item, \"\");\n"
        + "    String b = Objects.toString(item, \"\") + \"Nome do Usuário\";\n"
        + "    return a + b;\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    // O literal vazio ("") não vira ", Objects.toString(item, " e o literal
    // seguinte continua sendo detectado.
    assertEquals(1, validator.violationCount(),
        () -> "Violações: " + validator.getHardcodedStrings());
    assertEquals("Nome do Usuário", validator.getHardcodedStrings().get(0).value);
  }

  @Test
  @DisplayName("String em comentário não deve ser detectada")
  void comentarioNaoDeveSerDetectado() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  // retorno antigo: return \"Nome do Usuário\";\n"
        + "  /* bloco\n"
        + "     com \"Outro texto fixo\"\n"
        + "  */\n"
        + "  /** Javadoc com \"Texto documentado\". */\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("String em constante de classe não deve ser detectada")
  void constanteNaoDeveSerDetectada() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  private static final String TITULO = \"Nome do Usuário\";\n"
        + "  public static final String ROUTE = \"usuarios\";\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("Valores de CSS não devem ser detectados")
  void cssNaoDeveSerDetectado() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public void estilo() {\n"
        + "    getStyle().set(\"box-shadow\", \"-2px 0px var(--lumo-shade-5pct)\");\n"
        + "    getStyle().set(\"border\", \"1px solid var(--lumo-contrast-20pct)\");\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("Fragmentos de HTML e JavaScript não devem ser detectados")
  void htmlEjsNaoDevemSerDetectados() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public void script() {\n"
        + "    new Html(String.format(\"<div aria-live=\\\"polite\\\">%s</div>\", texto));\n"
        + "    getElement().executeJs(\"document.querySelector('.help')?.focus()\");\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("Mensagem de log não deve ser detectada")
  void logNaoDeveSerDetectado() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public void erro() {\n"
        + "    log.warn(\"Fonte nula ou vazia, diálogo ignorado\");\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("Translator na mesma linha não deve esconder outro literal")
  void translatorNaMesmaLinhaNaoDeveEsconderOutroLiteral() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public String getLabel() {\n"
        + "    return $(CoreApplicationTranslator.LABEL.NOME) + \"Nome do Usuário\";\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertEquals(1, validator.violationCount());
    assertEquals("Nome do Usuário", validator.getHardcodedStrings().get(0).value);
  }

  @Test
  @DisplayName("Literais repetidos na mesma linha devem ser deduplicados")
  void literaisRepetidosDevemSerDeduplicados() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public void metodo() {\n"
        + "    foo(\"Nome do Usuário\", \"Nome do Usuário\");\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    assertEquals(1, validator.violationCount());
  }

  @Test
  @DisplayName("Validar duas vezes não deve duplicar violações")
  void validarDuasVezesNaoDeveDuplicar() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  public String getLabel() {\n"
        + "    return \"Nome do Usuário\";\n"
        + "  }\n"
        + "}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();
    int primeiraExecucao = validator.violationCount();
    validator.validate();

    assertEquals(primeiraExecucao, validator.violationCount());
  }

  @Test
  @DisplayName("Diretório vazio não deve causar exceção")
  void diretorioVazioNaoDeveCausarExcecao() throws Exception {
    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    assertDoesNotThrow(validator::validate);
    assertFalse(validator.hasViolations());
  }

  @Test
  @DisplayName("Deve retornar lista vazia quando não há violações")
  void deveRetornarListaVaziaSemViolacoes() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {}\n");

    ViewI18nValidator validator = new ViewI18nValidator(tempDir);
    validator.validate();

    List<ViewI18nValidator.HardcodedString> strings = validator.getHardcodedStrings();
    assertNotNull(strings);
    assertTrue(strings.isEmpty());
  }
}
