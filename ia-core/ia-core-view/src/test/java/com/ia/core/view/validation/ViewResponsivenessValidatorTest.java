package com.ia.core.view.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para ViewResponsivenessValidator (T-061)")
class ViewResponsivenessValidatorTest {

  @TempDir
  Path tempDir;

  @Test
  @DisplayName("Deve detectar FormView sem responsive steps")
  void deveDetectarFormViewSemResponsiveSteps() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioFormView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioFormView extends FormView<Usuario> {\n"
        + "}\n");

    ViewResponsivenessValidator validator = new ViewResponsivenessValidator(tempDir);
    validator.validate();

    assertTrue(validator.hasIssues());
    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("responsive steps")));
  }

  @Test
  @DisplayName("Não deve detectar problema para FormView com responsive steps")
  void naoDeveDetectarParaFormViewComResponsiveSteps() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioFormView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioFormView extends FormView<Usuario> {\n"
        + "  public void init() {\n"
        + "    getFormLayout().setResponsiveSteps(\n"
        + "        new ResponsiveStep(\"0\", 1),\n"
        + "        new ResponsiveStep(\"560px\", 2));\n"
        + "  }\n"
        + "}\n");

    ViewResponsivenessValidator validator = new ViewResponsivenessValidator(tempDir);
    validator.validate();

    assertFalse(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("responsive steps")));
  }

  @Test
  @DisplayName("Deve detectar PageView sem layout responsivo")
  void deveDetectarPageViewSemLayoutResponsivo() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "}\n");

    ViewResponsivenessValidator validator = new ViewResponsivenessValidator(tempDir);
    validator.validate();

    assertTrue(validator.hasIssues());
  }

  @Test
  @DisplayName("Diretório vazio não deve causar exceção")
  void diretorioVazioNaoDeveCausarExcecao() throws Exception {
    ViewResponsivenessValidator validator = new ViewResponsivenessValidator(tempDir);
    assertDoesNotThrow(validator::validate);
    assertFalse(validator.hasIssues());
  }
}
