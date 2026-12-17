package com.ia.core.view.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para ViewI18nValidator (T-062)")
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
